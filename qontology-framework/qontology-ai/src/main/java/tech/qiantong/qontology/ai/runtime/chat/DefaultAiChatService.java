/*
 * This file is part of qOntology.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qOntology logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html
 */

package tech.qiantong.qontology.ai.runtime.chat;

import tech.qiantong.qontology.ai.api.chat.AiChatChunk;
import tech.qiantong.qontology.ai.api.chat.AiChatRequest;
import tech.qiantong.qontology.ai.api.chat.AiChatResponse;
import tech.qiantong.qontology.ai.api.chat.AiChatService;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.ai.enums.AiCapability;
import tech.qiantong.qontology.ai.core.model.AiModelConfig;
import tech.qiantong.qontology.ai.core.routing.ProviderRegistry;
import tech.qiantong.qontology.ai.core.spi.AiModelConfigProvider;
import tech.qiantong.qontology.ai.core.spi.AiProviderAdapter;
import tech.qiantong.qontology.ai.runtime.governance.AiInvocation;
import tech.qiantong.qontology.ai.runtime.governance.GovernedInvocationExecutor;

import javax.net.ssl.SSLHandshakeException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * AI 对话服务默认实现。
 *
 * @author qontology
 * @date 2026-10-14
 */
public final class DefaultAiChatService implements AiChatService {
    private final AiModelConfigProvider configProvider;
    private final ProviderRegistry providerRegistry;
    private final GovernedInvocationExecutor invocationExecutor;
    private final Set<AiModelRef> thinkingUnsupportedModels = ConcurrentHashMap.newKeySet();

    public DefaultAiChatService(AiModelConfigProvider configProvider, ProviderRegistry providerRegistry,
                                GovernedInvocationExecutor invocationExecutor) {
        this.configProvider = configProvider;
        this.providerRegistry = providerRegistry;
        this.invocationExecutor = invocationExecutor;
    }

    @Override
    public AiChatResponse chat(AiChatRequest request) {
        request = withoutUnsupportedThinking(request);
        AiModelConfig config = configProvider.getModelConfig(request.model());
        AiProviderAdapter adapter = providerRegistry.require(config.providerCode(), AiCapability.CHAT);
        AiInvocation invocation = invocation(config, request, AiCapability.CHAT);
        long startedAt = System.nanoTime();
        AiChatRequest currentRequest = request;
        AiChatResponse response;
        try {
            response = invocationExecutor.execute(invocation, () -> adapter.chat(config, currentRequest));
        } catch (RuntimeException failure) {
            if (!shouldFallbackThinking(currentRequest, failure)) throw failure;
            thinkingUnsupportedModels.add(currentRequest.model());
            AiChatRequest fallback = removeThinking(currentRequest);
            response = invocationExecutor.execute(invocation, () -> adapter.chat(config, fallback));
        }
        return response.withDuration((System.nanoTime() - startedAt) / 1_000_000);
    }

    @Override
    public void stream(AiChatRequest request, Consumer<AiChatChunk> consumer) {
        request = withoutUnsupportedThinking(request);
        AiModelConfig config = configProvider.getModelConfig(request.model());
        AiProviderAdapter adapter = providerRegistry.require(config.providerCode(), AiCapability.CHAT_STREAM);
        AiInvocation invocation = invocation(config, request, AiCapability.CHAT_STREAM);
        AtomicBoolean emitted = new AtomicBoolean();
        AiChatRequest currentRequest = request;
        try {
            executeStream(invocation, adapter, config, currentRequest, consumer, emitted);
        } catch (RuntimeException failure) {
            if (emitted.get() || !shouldFallbackThinking(currentRequest, failure)) throw failure;
            thinkingUnsupportedModels.add(currentRequest.model());
            executeStream(invocation, adapter, config, removeThinking(currentRequest), consumer, emitted);
        }
    }

    @Override
    public boolean isThinkingUnsupported(AiModelRef model) {
        return thinkingUnsupportedModels.contains(model);
    }

    private void executeStream(AiInvocation invocation, AiProviderAdapter adapter, AiModelConfig config,
                               AiChatRequest request, Consumer<AiChatChunk> consumer, AtomicBoolean emitted) {
        invocationExecutor.executeStream(invocation, () -> {
            adapter.stream(config, request, chunk -> {
                emitted.set(true);
                consumer.accept(chunk);
            });
            return null;
        }, failure -> !emitted.get() && isHandshakeFailure(failure));
    }

    private AiChatRequest withoutUnsupportedThinking(AiChatRequest request) {
        return isThinkingUnsupported(request.model()) ? removeThinking(request) : request;
    }

    private static AiChatRequest removeThinking(AiChatRequest request) {
        if (!request.attributes().containsKey("enable_thinking")
                && !request.attributes().containsKey("thinking_budget")) return request;
        Map<String, Object> attributes = new HashMap<>(request.attributes());
        attributes.remove("enable_thinking");
        attributes.remove("thinking_budget");
        return new AiChatRequest(request.model(), request.messages(), request.temperature(), request.maxTokens(), attributes);
    }

    private static boolean shouldFallbackThinking(AiChatRequest request, Throwable failure) {
        if (!request.attributes().containsKey("enable_thinking")
                && !request.attributes().containsKey("thinking_budget")) return false;
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            String message = cause.getMessage();
            if (message == null) continue;
            String lower = message.toLowerCase(Locale.ROOT);
            if ((lower.contains("enable_thinking") || lower.contains("thinking_budget")
                    || lower.contains("thinking mode") || lower.contains("思考模式"))
                    && (lower.contains("unsupported") || lower.contains("not support")
                    || lower.contains("invalid") || lower.contains("unknown")
                    || lower.contains("不支持") || lower.contains("无效"))) return true;
        }
        return false;
    }

    private static boolean isHandshakeFailure(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SSLHandshakeException) {
                return true;
            }
        }
        return false;
    }

    private static AiInvocation invocation(AiModelConfig config, AiChatRequest request, AiCapability capability) {
        return new AiInvocation(config.id(), config.providerCode(), request.model().modelName(), capability);
    }
}

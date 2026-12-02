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
import tech.qiantong.qontology.ai.enums.AiCapability;
import tech.qiantong.qontology.ai.core.model.AiModelConfig;
import tech.qiantong.qontology.ai.core.routing.ProviderRegistry;
import tech.qiantong.qontology.ai.core.spi.AiModelConfigProvider;
import tech.qiantong.qontology.ai.core.spi.AiProviderAdapter;
import tech.qiantong.qontology.ai.runtime.governance.AiInvocation;
import tech.qiantong.qontology.ai.runtime.governance.GovernedInvocationExecutor;

import javax.net.ssl.SSLHandshakeException;
import java.util.concurrent.atomic.AtomicBoolean;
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

    public DefaultAiChatService(AiModelConfigProvider configProvider, ProviderRegistry providerRegistry,
                                GovernedInvocationExecutor invocationExecutor) {
        this.configProvider = configProvider;
        this.providerRegistry = providerRegistry;
        this.invocationExecutor = invocationExecutor;
    }

    @Override
    public AiChatResponse chat(AiChatRequest request) {
        AiModelConfig config = configProvider.getModelConfig(request.model());
        AiProviderAdapter adapter = providerRegistry.require(config.providerCode(), AiCapability.CHAT);
        AiInvocation invocation = invocation(config, request, AiCapability.CHAT);
        long startedAt = System.nanoTime();
        AiChatResponse response = invocationExecutor.execute(invocation, () -> adapter.chat(config, request));
        return response.withDuration((System.nanoTime() - startedAt) / 1_000_000);
    }

    @Override
    public void stream(AiChatRequest request, Consumer<AiChatChunk> consumer) {
        AiModelConfig config = configProvider.getModelConfig(request.model());
        AiProviderAdapter adapter = providerRegistry.require(config.providerCode(), AiCapability.CHAT_STREAM);
        AiInvocation invocation = invocation(config, request, AiCapability.CHAT_STREAM);
        AtomicBoolean emitted = new AtomicBoolean();
        invocationExecutor.executeStream(invocation, () -> {
            adapter.stream(config, request, chunk -> {
                emitted.set(true);
                consumer.accept(chunk);
            });
            return null;
        }, failure -> !emitted.get() && isHandshakeFailure(failure));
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

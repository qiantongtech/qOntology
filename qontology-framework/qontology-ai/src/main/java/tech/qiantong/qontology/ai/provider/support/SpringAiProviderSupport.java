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

package tech.qiantong.qontology.ai.provider.support;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.MimeTypeUtils;
import tech.qiantong.qontology.ai.api.chat.AiChatChunk;
import tech.qiantong.qontology.ai.api.chat.AiChatMessage;
import tech.qiantong.qontology.ai.api.chat.AiChatRequest;
import tech.qiantong.qontology.ai.api.chat.AiChatResponse;
import tech.qiantong.qontology.ai.api.chat.AiTokenUsage;
import tech.qiantong.qontology.ai.api.embedding.AiEmbeddingRequest;
import tech.qiantong.qontology.ai.api.embedding.AiEmbeddingResponse;
import tech.qiantong.qontology.ai.enums.AiErrorCode;
import tech.qiantong.qontology.ai.core.exception.AiException;
import tech.qiantong.qontology.ai.core.exception.AiInvocationErrors;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 供应商公共基类，封装模型缓存和 Spring AI 调用逻辑。
 *
 * @author qontology
 * @date 2026-10-14
 */
public abstract class SpringAiProviderSupport {
    private static final Logger LOGGER = LoggerFactory.getLogger(SpringAiProviderSupport.class);
    private static final int MAX_CACHED_MODELS = 256;
    private final ConcurrentHashMap<ModelCacheKey, Object> modelCache = new ConcurrentHashMap<>();

    protected <T> T cachedModel(ModelCacheKey key, Class<T> type, Supplier<T> factory) {
        if (modelCache.size() >= MAX_CACHED_MODELS && !modelCache.containsKey(key)) {
            modelCache.clear();
        }
        Object model = modelCache.computeIfAbsent(key, ignored -> factory.get());
        return type.cast(model);
    }

    protected AiChatResponse chat(ChatModel model, AiChatRequest request, String providerCode) {
        Prompt prompt = toPrompt(request);
        ChatResponse response;
        try {
            response = model.call(prompt);
        } catch (RuntimeException exception) {
            throw AiInvocationErrors.classify(exception);
        }
        Generation result = response == null ? null : response.getResult();
        AssistantMessage output = result == null ? null : result.getOutput();
        if (output == null) {
            throw new AiException(AiErrorCode.INVALID_MODEL_RESPONSE, "模型服务未返回有效的对话结果。");
        }
        return new AiChatResponse(output.getText(), providerCode, request.model().modelName(), null,
                AiTokenUsage.UNKNOWN, 0);
    }

    protected void stream(ChatModel model, AiChatRequest request, Consumer<AiChatChunk> consumer,
                          String providerCode) {
        Prompt prompt = toPrompt(request);
        try {
            int[] responseCount = {0};
            int[] reasoningChunkCount = {0};
            int[] contentChunkCount = {0};
            model.stream(prompt)
                    .toIterable()
                    .forEach(response -> {
                        responseCount[0]++;
                        forwardStreamChunk(response, consumer, reasoningChunkCount, contentChunkCount);
                    });
            LOGGER.info("AI流结束，provider={}，model={}，响应={}，思考分片={}，正文分片={}",
                    providerCode, request.model().modelName(), responseCount[0],
                    reasoningChunkCount[0], contentChunkCount[0]);
            deliverChunk(consumer, new AiChatChunk("", null, true));
        } catch (RuntimeException exception) {
            throw AiInvocationErrors.classify(exception);
        }
    }

    /**
     * 转发正文和供应商显式返回的 reasoning content。
     * 思考模型可能返回多个 Generation，也可能出现仅包含推理字段的分片。
     */
    private static void forwardStreamChunk(ChatResponse response, Consumer<AiChatChunk> consumer,
                                           int[] reasoningChunkCount, int[] contentChunkCount) {
        if (response == null || response.getResults() == null) {
            return;
        }
        for (Generation generation : response.getResults()) {
            AssistantMessage output = generation == null ? null : generation.getOutput();
            if (output == null) {
                continue;
            }
            String content = output.getText();
            Object rawReasoning = output.getMetadata().get("reasoningContent");
            if (rawReasoning == null) {
                rawReasoning = output.getMetadata().get("reasoning_content");
            }
            String reasoning = rawReasoning == null ? null : String.valueOf(rawReasoning);
            if ((content == null || content.isEmpty()) && (reasoning == null || reasoning.isEmpty())) {
                continue;
            }
            if (content != null && !content.isEmpty()) {
                contentChunkCount[0]++;
            }
            if (reasoning != null && !reasoning.isEmpty()) {
                reasoningChunkCount[0]++;
            }
            deliverChunk(consumer, new AiChatChunk(content, reasoning, false));
        }
    }

    private static void deliverChunk(Consumer<AiChatChunk> consumer, AiChatChunk chunk) {
        try {
            consumer.accept(chunk);
        } catch (RuntimeException exception) {
            throw new AiException(AiErrorCode.RESULT_PROCESSING_ERROR, "系统处理模型流式结果失败。", exception);
        }
    }

    protected AiEmbeddingResponse embed(org.springframework.ai.embedding.EmbeddingModel model,
                                        AiEmbeddingRequest request, String providerCode) {
        try {
            List<float[]> embeddings = request.inputs().stream().map(model::embed).toList();
            return new AiEmbeddingResponse(embeddings, providerCode, request.model().modelName(), 0);
        } catch (RuntimeException exception) {
            throw AiInvocationErrors.classify(exception);
        }
    }

    protected static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new AiException(AiErrorCode.INVALID_REQUEST, name + " 不能为空");
        }
    }

    private static Prompt toPrompt(AiChatRequest request) {
        try {
            List<Message> messages = request.messages().stream().map(SpringAiProviderSupport::toMessage).toList();
            return new Prompt(messages);
        } catch (IllegalArgumentException exception) {
            throw new AiException(AiErrorCode.INVALID_REQUEST, "模型请求中的消息或媒体参数无效。", exception);
        }
    }

    private static Message toMessage(AiChatMessage message) {
        return switch (message.role()) {
            case SYSTEM -> new SystemMessage(message.content());
            case USER -> message.media().isEmpty() ? new UserMessage(message.content()) : UserMessage.builder()
                    .text(message.content() == null ? "请识别媒体内容" : message.content())
                    .media(message.media().stream().map(item -> new Media(
                            MimeTypeUtils.parseMimeType(item.mimeType()),
                            new ByteArrayResource(item.data()) {
                                @Override public String getFilename() { return item.name(); }
                            })).toList())
                    .build();
            case ASSISTANT -> new AssistantMessage(message.content());
        };
    }

    protected record ModelCacheKey(String configId, String providerCode, String baseUrl, String secretFingerprint,
                                   String modelName, String capability) {
        public static ModelCacheKey of(String configId, String providerCode, String baseUrl, String apiKey,
                                       String modelName, String capability) {
            return new ModelCacheKey(configId, providerCode, baseUrl, Integer.toHexString(apiKey.hashCode()),
                    modelName, capability);
        }
    }
}

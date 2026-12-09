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

import org.junit.jupiter.api.Test;
import tech.qiantong.qontology.ai.api.chat.AiChatChunk;
import tech.qiantong.qontology.ai.api.chat.AiChatMessage;
import tech.qiantong.qontology.ai.api.chat.AiChatRequest;
import tech.qiantong.qontology.ai.api.chat.AiChatResponse;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.ai.core.model.AiModelConfig;
import tech.qiantong.qontology.ai.core.routing.ProviderRegistry;
import tech.qiantong.qontology.ai.core.spi.AiModelConfigProvider;
import tech.qiantong.qontology.ai.core.spi.AiProviderAdapter;
import tech.qiantong.qontology.ai.enums.AiCapability;
import tech.qiantong.qontology.ai.runtime.governance.GovernedInvocationExecutor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DefaultAiChatServiceTest {
    private final AiModelRef model = new AiModelRef("1", "plain-model");
    private final AiModelConfig config = new AiModelConfig("1", "test", "", "", Map.of());

    @Test
    void retriesWithoutThinkingAndRemembersUnsupportedChatModel() throws Exception {
        AiProviderAdapter adapter = adapter();
        GovernedInvocationExecutor executor = mock(GovernedInvocationExecutor.class);
        when(executor.execute(any(), any())).thenAnswer(call -> ((Callable<?>) call.getArgument(1)).call());
        when(adapter.chat(any(), any())).thenAnswer(call -> {
            AiChatRequest request = call.getArgument(1);
            if (request.attributes().containsKey("enable_thinking")) {
                throw new IllegalArgumentException("enable_thinking is not supported for this model");
            }
            return new AiChatResponse("ok", "test", model.modelName(), "stop", null, 0);
        });
        DefaultAiChatService service = service(adapter, executor);

        assertEquals("ok", service.chat(request()).content());
        assertTrue(service.isThinkingUnsupported(model));
        assertEquals("ok", service.chat(request()).content());
        verify(adapter, times(3)).chat(any(), any());
    }

    @Test
    void retriesStreamOnlyBeforeAnyChunkAndRemembersResult() throws Exception {
        AiProviderAdapter adapter = adapter();
        GovernedInvocationExecutor executor = mock(GovernedInvocationExecutor.class);
        when(executor.executeStream(any(), any(), any()))
                .thenAnswer(call -> ((Callable<?>) call.getArgument(1)).call());
        doAnswer(call -> {
            AiChatRequest request = call.getArgument(1);
            if (request.attributes().containsKey("enable_thinking")) {
                throw new IllegalArgumentException("enable_thinking is not supported for this model");
            }
            Consumer<AiChatChunk> consumer = call.getArgument(2);
            consumer.accept(new AiChatChunk("ok", true));
            return null;
        }).when(adapter).stream(any(), any(), any());
        DefaultAiChatService service = service(adapter, executor);
        List<String> chunks = new ArrayList<>();

        service.stream(request(), chunk -> chunks.add(chunk.content()));
        service.stream(request(), chunk -> chunks.add(chunk.content()));

        assertEquals(List.of("ok", "ok"), chunks);
        assertTrue(service.isThinkingUnsupported(model));
        verify(adapter, times(3)).stream(any(), any(), any());
    }

    private AiProviderAdapter adapter() {
        AiProviderAdapter adapter = mock(AiProviderAdapter.class);
        when(adapter.providerCode()).thenReturn("test");
        when(adapter.capabilities()).thenReturn(Set.of(AiCapability.CHAT, AiCapability.CHAT_STREAM));
        when(adapter.aliases()).thenReturn(Set.of());
        return adapter;
    }

    private DefaultAiChatService service(AiProviderAdapter adapter, GovernedInvocationExecutor executor) {
        AiModelConfigProvider provider = mock(AiModelConfigProvider.class);
        when(provider.getModelConfig(model)).thenReturn(config);
        return new DefaultAiChatService(provider, new ProviderRegistry(List.of(adapter)), executor);
    }

    private AiChatRequest request() {
        return new AiChatRequest(model, List.of(AiChatMessage.user("hello")), null, null,
                Map.of("enable_thinking", true));
    }
}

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

package tech.qiantong.qontology.module.ai.service.modelMarket.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.context.ApplicationEventPublisher;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.ai.api.chat.AiChatService;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.module.ai.api.modelMarket.AiSystemModelConfigChangedEvent;
import tech.qiantong.qontology.module.ai.dal.dataobject.modelMarket.AiModelDO;
import tech.qiantong.qontology.module.ai.dal.dataobject.modelMarket.AiSystemModelConfigDO;
import tech.qiantong.qontology.module.ai.dal.mapper.modelMarket.AiModelMapper;
import tech.qiantong.qontology.module.ai.dal.mapper.modelMarket.AiSystemModelConfigMapper;

import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AiModelServiceImplTest {
    private static final String MODELS_URL = "https://dashscope.aliyuncs.com/api/v1/models?page_size=200&page_no=";
    private final AiModelServiceImpl service = new AiModelServiceImpl();
    private final Map<String, String> headers = Map.of("Authorization", "Bearer test-key");

    @Test
    void savesBothDefaultModelIdsInTheSingleSystemConfigRow() {
        AiModelMapper modelMapper = mock(AiModelMapper.class);
        AiSystemModelConfigMapper configMapper = mock(AiSystemModelConfigMapper.class);
        ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
        AiChatService chatService = mock(AiChatService.class);
        ReflectionTestUtils.setField(service, "modelMapper", modelMapper);
        ReflectionTestUtils.setField(service, "systemModelConfigMapper", configMapper);
        ReflectionTestUtils.setField(service, "applicationEventPublisher", events);
        ReflectionTestUtils.setField(service, "chatService", chatService);
        AiSystemModelConfigDO existing = new AiSystemModelConfigDO();
        existing.setId(1);
        existing.setChatModelId(2L);
        existing.setEmbeddingModelId(8L);
        existing.setEmbeddingIndexReady(true);
        when(configMapper.selectById(1)).thenReturn(existing);
        when(configMapper.updateById(any(AiSystemModelConfigDO.class))).thenReturn(1);
        when(modelMapper.selectOne(any(Wrapper.class))).thenReturn(
                AiModelDO.builder().id(3L).keyId(1L).name("chat").type(1).status(1).validFlag(true).build(),
                AiModelDO.builder().id(9L).type(5).status(1).validFlag(true).build());
        when(chatService.isThinkingUnsupported(new AiModelRef("1", "chat"))).thenReturn(true);

        tech.qiantong.qontology.module.ai.api.modelMarket.AiSystemModelConfigDTO config =
                new tech.qiantong.qontology.module.ai.api.modelMarket.AiSystemModelConfigDTO();
        config.setChatModelId(3L);
        config.setEmbeddingModelId(9L);
        config.setStreamMaxConcurrency(8);
        config.setEnableThinking(true);
        service.saveSystemModelConfig(config);

        ArgumentCaptor<AiSystemModelConfigDO> saved = ArgumentCaptor.forClass(AiSystemModelConfigDO.class);
        verify(configMapper).updateById(saved.capture());
        assertEquals(1, saved.getValue().getId());
        assertEquals(3L, saved.getValue().getChatModelId());
        assertEquals(9L, saved.getValue().getEmbeddingModelId());
        assertFalse(saved.getValue().getEmbeddingIndexReady());
        assertFalse(saved.getValue().getEnableThinking());
        verify(events).publishEvent(new AiSystemModelConfigChangedEvent(8L, 9L, 8, false));
    }

    @Test
    void rejectsSavingWithoutEitherRequiredModel() {
        AiSystemModelConfigMapper configMapper = mock(AiSystemModelConfigMapper.class);
        ReflectionTestUtils.setField(service, "systemModelConfigMapper", configMapper);
        tech.qiantong.qontology.module.ai.api.modelMarket.AiSystemModelConfigDTO config =
                new tech.qiantong.qontology.module.ai.api.modelMarket.AiSystemModelConfigDTO();

        assertEquals("请选择对话模型", assertThrows(ServiceException.class,
                () -> service.saveSystemModelConfig(config)).getMessage());
        config.setChatModelId(3L);
        assertEquals("请选择向量模型", assertThrows(ServiceException.class,
                () -> service.saveSystemModelConfig(config)).getMessage());
        verifyNoInteractions(configMapper);
    }

    @Test
    void doesNotCreateAConfigurationRowWhenSeedDataIsMissing() {
        AiSystemModelConfigMapper configMapper = mock(AiSystemModelConfigMapper.class);
        ReflectionTestUtils.setField(service, "systemModelConfigMapper", configMapper);

        assertThrows(ServiceException.class, service::getSystemModelConfig);
        verify(configMapper).selectById(1);
        verify(configMapper, never()).insert(any(AiSystemModelConfigDO.class));
    }

    @Test
    void usesNativeEndpointAndStopsAtExactPageBoundary() {
        JSONArray models = new JSONArray();
        IntStream.range(0, 200).forEach(i -> models.add(Map.of("model", "qwen-" + i)));
        try (MockedStatic<HttpUtil> http = mockStatic(HttpUtil.class)) {
            HttpRequest request = request(http, 1, 200,
                    "{\"output\":{\"total\":200,\"models\":" + models + "}}");

            JSONArray result = fetch();

            assertEquals(200, result.size());
            assertEquals("qwen-0", result.getJSONObject(0).getString("id"));
            verify(request).addHeaders(headers);
            http.verify(() -> HttpUtil.createGet(MODELS_URL + 1));
            http.verifyNoMoreInteractions();
        }
    }

    @Test
    void collectsAllPages() {
        JSONArray models = new JSONArray();
        IntStream.range(0, 200).forEach(i -> models.add(Map.of("model", "qwen-" + i)));
        try (MockedStatic<HttpUtil> http = mockStatic(HttpUtil.class)) {
            request(http, 1, 200, "{\"output\":{\"total\":201,\"models\":" + models + "}}");
            request(http, 2, 200, "{\"output\":{\"total\":201,\"models\":[{\"model\":\"qwen-last\"}]}}");

            JSONArray result = fetch();

            assertEquals(201, result.size());
            assertEquals("qwen-last", result.getJSONObject(200).getString("id"));
        }
    }

    @Test
    void rejectsFailedPageInsteadOfReturningPartialModels() {
        JSONArray models = new JSONArray();
        IntStream.range(0, 200).forEach(i -> models.add(Map.of("model", "qwen-" + i)));
        try (MockedStatic<HttpUtil> http = mockStatic(HttpUtil.class)) {
            request(http, 1, 200, "{\"output\":{\"total\":201,\"models\":" + models + "}}");
            request(http, 2, 401, "{\"code\":\"InvalidApiKey\"}");

            assertThrows(ServiceException.class, this::fetch);
        }
    }

    @Test
    void rejectsInvalidResponseInsteadOfReturningEmptyModels() {
        try (MockedStatic<HttpUtil> http = mockStatic(HttpUtil.class)) {
            request(http, 1, 200, "{\"data\":[]}");
            assertThrows(ServiceException.class, this::fetch);
        }
    }

    @Test
    void rejectsPrematureEmptyPage() {
        try (MockedStatic<HttpUtil> http = mockStatic(HttpUtil.class)) {
            request(http, 1, 200, "{\"output\":{\"total\":1,\"models\":[]}}");
            assertThrows(ServiceException.class, this::fetch);
        }
    }

    private JSONArray fetch() {
        return ReflectionTestUtils.invokeMethod(service, "getTongYiModel", headers);
    }

    private HttpRequest request(MockedStatic<HttpUtil> http, int page, int status, String body) {
        HttpRequest request = mock(HttpRequest.class);
        HttpResponse response = mock(HttpResponse.class);
        http.when(() -> HttpUtil.createGet(MODELS_URL + page)).thenReturn(request);
        when(request.execute()).thenReturn(response);
        when(response.isOk()).thenReturn(status == 200);
        when(response.getStatus()).thenReturn(status);
        when(response.body()).thenReturn(body);
        return request;
    }
}

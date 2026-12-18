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

package tech.qiantong.qontology.module.app.service.extraction;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import tech.qiantong.qontology.ai.api.chat.AiChatMessage;
import tech.qiantong.qontology.ai.api.chat.AiChatRequest;
import tech.qiantong.qontology.ai.api.chat.AiChatResponse;
import tech.qiantong.qontology.ai.api.chat.AiChatService;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.ai.core.exception.AiException;
import tech.qiantong.qontology.ai.enums.AiErrorCode;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.common.utils.StringUtils;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * 知识抽取大模型服务，统一维护结构化与非结构化抽取使用的模型和提示词。
 */
@Slf4j
@Service
public class AppExtractionModelService {
    /** 按完整 TTL 内容缓存，修改本体后自动失效，限制缓存数量防止无限增长。 */
    private final Map<String, String> schemaCache = new LinkedHashMap<>(16, 0.75f, true);
    private volatile String promptTemplate;

    @Resource
    private AiChatService aiChatService;

    @Resource
    private IAiModelApiService modelApiService;

    @Value("classpath:prompts/extraction-prompt.md")
    private org.springframework.core.io.Resource extractionPrompt;

    /**
     * 根据 TTL 本体和文本分段执行知识抽取。
     *
     * @param ttl TTL 本体内容
     * @param segment 待抽取的文本分段
     * @return 标准实体和关系结果
     */
    public JSONObject extract(String ttl, String segment) {
        String schema = compactSchema(ttl);
        String prompt = buildPrompt(schema);
        AiModelRef model;
        try {
            model = modelApiService.getDefaultChatModelRef();
        } catch (ServiceException exception) {
            ServiceException failure = new ServiceException("模型配置问题，" + exception.getMessage());
            failure.initCause(exception);
            throw failure;
        }
        log.info("开始知识抽取，模型={}，原本体字符数={}，压缩后字符数={}，文本字符数={}，请求字符数={}",
                model.modelName(), ttl.length(), schema.length(), segment.length(), prompt.length() + segment.length());
        AiChatRequest request = new AiChatRequest(
                model,
                List.of(AiChatMessage.system(prompt), AiChatMessage.user(segment)),
                0.7, null, Map.of("enable_thinking", false));
        AiChatResponse response = aiChatService.chat(request);
        if (response == null || StringUtils.isBlank(response.content())) {
            throw new AiException(AiErrorCode.INVALID_MODEL_RESPONSE, "模型未返回抽取结果。");
        }
        log.info("大模型抽取完成，平台={}，模型={}，耗时={}ms",
                response.providerCode(), response.modelName(), response.durationMillis());
        try {
            return normalizeResult(response.content());
        } catch (JSONException exception) {
            throw new AiException(AiErrorCode.INVALID_MODEL_RESPONSE, "模型返回的抽取结果不是有效的 JSON 对象。", exception);
        }
    }

    private synchronized String compactSchema(String ttl) {
        String cached = schemaCache.get(ttl);
        if (cached != null) {
            return cached;
        }
        String compact = ExtractionSchemaCompactor.compact(ttl);
        if (schemaCache.size() >= 16) {
            schemaCache.remove(schemaCache.keySet().iterator().next());
        }
        schemaCache.put(ttl, compact);
        return compact;
    }

    /** 稳定的规则和本体作为系统消息，文本单独作为用户消息，便于供应商复用前缀。 */
    private String buildPrompt(String schema) {
        if (promptTemplate == null) {
            synchronized (this) {
                if (promptTemplate == null) {
                    try (java.io.InputStream input = extractionPrompt.getInputStream()) {
                        promptTemplate = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                    } catch (java.io.IOException exception) {
                        ServiceException failure = new ServiceException("系统读取知识抽取提示词失败，请联系管理员。");
                        failure.initCause(exception);
                        throw failure;
                    }
                }
            }
        }
        return promptTemplate.replace("{{TTL_SCHEMA}}", schema);
    }

    /** 将大模型回答统一为实体和关系结果格式。 */
    private JSONObject normalizeResult(String output) {
        String content = output.strip().replaceFirst("(?i)^```(?:json)?\\s*([\\s\\S]*?)\\s*```$", "$1");
        JSONObject result = JSONObject.parseObject(content);
        if (result == null) {
            throw new JSONException("抽取结果缺少 JSON 对象");
        }
        if (result.getJSONArray("entities") == null) {
            result.put("entities", new JSONArray());
        }
        if (result.getJSONArray("relations") == null) {
            result.put("relations", new JSONArray());
        }
        return result;
    }
}

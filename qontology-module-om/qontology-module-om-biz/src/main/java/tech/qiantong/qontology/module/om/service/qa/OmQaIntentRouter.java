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

package tech.qiantong.qontology.module.om.service.qa;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.qiantong.qontology.ai.api.chat.AiChatMessage;
import tech.qiantong.qontology.ai.api.chat.AiChatRequest;
import tech.qiantong.qontology.ai.api.chat.AiChatService;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeMapper;
import tech.qiantong.qontology.module.om.util.OmPromptLoader;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;

/** 在本体检索前区分普通聊天和系统业务问答。 */
@Component
@RequiredArgsConstructor
public class OmQaIntentRouter {
    public enum Route { GENERAL_CHAT, ONTOLOGY_QA }

    public record Decision(Route route, String answer) {
    }

    private final AiChatService chatService;
    private final OmObjectTypeMapper objectTypeMapper;
    private final OmPromptLoader promptLoader;
    private final IAiModelApiService modelApiService;

    public Decision route(String question, Long versionId, AiModelRef model) {
        var config = modelApiService.getSystemModelConfig();
        List<String> names = objectTypeMapper.selectList(new QueryWrapper<OmObjectTypeDO>()
                        .select("name").eq("version_id", versionId).eq("valid_flag", true)
                        .orderByAsc("id").last("LIMIT " + config.getIntentObjectTypeLimit()))
                .stream().map(OmObjectTypeDO::getName).toList();
        String prompt = promptLoader.load("qa/intent-classification.md").formatted(JSON.toJSONString(names));
        String result = chatService.chat(new AiChatRequest(model,
                List.of(AiChatMessage.system(prompt), AiChatMessage.user(question)),
                config.getIntentTemperature(), config.getIntentMaxTokens(),
                Map.of("enable_thinking", config.getEnableThinking(),
                        "response_format", Map.of("type", "json_object")))).content();
        try {
            var decision = JSON.parseObject(result);
            Route route = Route.valueOf(decision.getString("route"));
            String answer = decision.getString("answer");
            if (route == Route.ONTOLOGY_QA) {
                return new Decision(route, "");
            }
            if (answer != null && !answer.isBlank()) {
                return new Decision(route, answer.trim());
            }
        } catch (RuntimeException ignored) {
            // 格式无效时沿用原有意图识别失败提示。
        }
        throw new ServiceException("未能识别问题意图，请换一种说法重试", 601);
    }
}

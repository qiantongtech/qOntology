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
import java.util.regex.Pattern;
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

/** 先识别完整清单请求，再由模型判断其他问题需要的证据来源。 */
@Component
@RequiredArgsConstructor
public class OmQaIntentRouter {
    public enum Route {
        GENERAL_CHAT, OBJECT_TYPES, RELATION_TYPES, OBJECTS_AND_RELATIONS, MODEL_TARGETS,
        SEMANTIC_ASSETS, TERMS, DATA_TYPES, ENUM_TYPES, KNOWLEDGE_QA, INSTANCE_QUERY, HYBRID_QA;

        public boolean needsGraph() {
            return this == INSTANCE_QUERY || this == HYBRID_QA;
        }

        public String catalogName() {
            return switch (this) {
                case OBJECT_TYPES -> "对象类型";
                case RELATION_TYPES -> "关系类型";
                case OBJECTS_AND_RELATIONS -> "实体类型和实体关系";
                case SEMANTIC_ASSETS -> "语义资产";
                case TERMS -> "术语";
                case DATA_TYPES -> "业务数据类型";
                case ENUM_TYPES -> "枚举类型";
                case MODEL_TARGETS -> "建模目标";
                default -> "";
            };
        }
    }

    // 整句匹配，避免截断“有哪些对象类型，各有多少实例”等复合问题。
    private static final Pattern CATALOG = Pattern.compile(
            "^(?:你好[，,]?)?(?:请问|麻烦)?(?:请|帮我)?(?:列出|查询|查看|展示|统计|告诉我)?"
            + "(?:(?:当前|这个|本)?(?:项目|版本|本体|模型|本体模型)(?:中|里|下)?的?)?"
            + "(?:一共|总共|共)?(?:包含|包括|定义|配置|创建|建立|涉及|含有)?(?:了)?(?:有)?"
            + "(?:哪些|什么|多少[个种项]?|几种|几个|全部|所有|所有的)?"
            + "((?:对象|实体)(?:类型)?(?:及其|以及|及|和|与|、)(?:对象|实体)?关系(?:类型)?"
            + "|对象类型|实体类型|(?:对象|实体)?关系类型|建模目标|语义资产|(?:业务)?术语|业务数据类型|枚举(?:类型)?)"
            + "(?:列表|清单|数量|总数|有哪些|有多少[个种项]?|有几种)?"
            + "(?:呢|吗)?[？?。！!]*$");

    public static Route catalogRoute(String question) {
        var match = CATALOG.matcher(question.replaceAll("\\s+", ""));
        if (!match.matches()) return null;
        return switch (match.group(1)) {
            case "对象类型", "实体类型" -> Route.OBJECT_TYPES;
            case "关系类型", "实体关系类型", "对象关系类型" -> Route.RELATION_TYPES;
            case "建模目标" -> Route.MODEL_TARGETS;
            case "语义资产" -> Route.SEMANTIC_ASSETS;
            case "术语", "业务术语" -> Route.TERMS;
            case "业务数据类型" -> Route.DATA_TYPES;
            case "枚举", "枚举类型" -> Route.ENUM_TYPES;
            default -> Route.OBJECTS_AND_RELATIONS;
        };
    }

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
            String label = decision.getString("route");
            // 兼容旧分类结果。没有明确的实例需求时不发起全图查询。
            Route route = "ONTOLOGY_QA".equals(label) ? Route.KNOWLEDGE_QA : Route.valueOf(label);
            String answer = decision.getString("answer");
            if (route != Route.GENERAL_CHAT) {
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

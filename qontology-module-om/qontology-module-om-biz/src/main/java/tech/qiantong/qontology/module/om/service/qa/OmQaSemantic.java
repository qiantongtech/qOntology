/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.om.service.qa;

import java.util.List;

/** 自然语言问题经大模型抽取后的语义概念。 */
public record OmQaSemantic(List<String> concepts, List<String> mentions, String intent) {

    /**
     * 去除空概念并限制提示词规模。
     *
     * @param concepts 概念列表
     * @param mentions 实体或属性值列表
     * @param intent   查询意图
     * @return 规范化语义结果
     */
    public OmQaSemantic {
        concepts = concepts == null ? List.of() : concepts.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim).distinct().limit(12).toList();
        mentions = mentions == null ? List.of() : mentions.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim).distinct().limit(20).toList();
        intent = intent == null || intent.isBlank() ? "LOOKUP" : intent.trim();
    }

    /**
     * 大模型输出不可用时保留原始问题作为检索词。
     *
     * @param question 原始问题
     * @return 最小语义结果
     */
    public static OmQaSemantic fallback(String question) {
        return new OmQaSemantic(List.of(question), List.of(), "LOOKUP");
    }
}

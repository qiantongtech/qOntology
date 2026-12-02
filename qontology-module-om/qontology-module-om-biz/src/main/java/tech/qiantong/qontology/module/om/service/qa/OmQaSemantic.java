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

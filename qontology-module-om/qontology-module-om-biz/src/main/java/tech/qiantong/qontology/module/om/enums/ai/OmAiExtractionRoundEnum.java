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

package tech.qiantong.qontology.module.om.enums.ai;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** AI 辅助建模抽取轮次字典。 */
@Getter
@AllArgsConstructor
public enum OmAiExtractionRoundEnum {
    FOUNDATION("FOUNDATION", "基础要素抽取", OmAiModelingStageEnum.ROUND_1_FOUNDATION, "round-1-foundation.md"),
    OBJECT("OBJECT", "对象类型抽取", OmAiModelingStageEnum.ROUND_2_OBJECT, "round-2-object.md"),
    MEMBERS("MEMBERS", "属性关系抽取", OmAiModelingStageEnum.ROUND_3_MEMBERS, "round-3-members.md"),
    RULES("RULES", "公理规则抽取", OmAiModelingStageEnum.ROUND_4_RULES, "round-4-rules.md");

    private final String code;
    private final String label;
    private final OmAiModelingStageEnum stage;
    private final String promptResource;
}

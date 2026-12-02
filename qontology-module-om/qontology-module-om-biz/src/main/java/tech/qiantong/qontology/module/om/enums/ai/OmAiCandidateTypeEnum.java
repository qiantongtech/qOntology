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

import java.util.Arrays;
import lombok.AllArgsConstructor;
import lombok.Getter;
import tech.qiantong.qontology.common.exception.ServiceException;

/**
 * AI 候选数据类型。
 */
@Getter
@AllArgsConstructor
public enum OmAiCandidateTypeEnum {

    TARGET("target", "建模目标"),
    TERM("term", "术语"),
    ENUM_TYPE("enum_type", "枚举类型"),
    ENUM_DATA("enum_data", "枚举数据"),
    OBJECT("object", "对象类型"),
    ATTRIBUTE("attribute", "对象属性"),
    RELATION("relation", "对象关系"),
    AXIOM("axiom", "模型公理"),
    DATA_RULE("data_rule", "数据规则");

    private final String code;
    private final String label;

    /**
     * 根据编码获得候选数据类型。
     *
     * @param code 候选数据类型编码
     * @return 候选数据类型
     */
    public static OmAiCandidateTypeEnum fromCode(String code) {
        return Arrays.stream(values())
                .filter(item -> item.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ServiceException("不支持的候选类型：" + code));
    }
}

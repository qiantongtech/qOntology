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

/** AI 模型公理类型。 */
@Getter
@AllArgsConstructor
public enum OmAiAxiomTypeEnum {
    SUBCLASS("SUBCLASS", "子类约束"),
    EQUIVALENT("EQUIVALENT", "等价类约束"),
    DISJOINT("DISJOINT", "互斥类约束"),
    DOMAIN_RANGE("DOMAIN_RANGE", "关系定义域和值域约束"),
    PROPERTY_RANGE("PROPERTY_RANGE", "属性值域约束");

    private final String code;
    private final String label;

    /** 判断编码是否为受支持的模型公理类型。 */
    public static boolean contains(String code) {
        return Arrays.stream(values()).anyMatch(item -> item.code.equals(code));
    }
}

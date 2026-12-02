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

package tech.qiantong.qontology.module.om.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 基础数据类型编码与显示名称
 */
@Getter
@AllArgsConstructor
public enum DataTypeEnum {
    TEXT("0", "文本"),
    INTEGER("1", "整数"),
    DECIMAL("2", "小数"),
    BOOLEAN("3", "布尔"),
    DATE("4", "日期"),
    ENUM("5", "枚举");

    /** 基础数据类型编码，序列化为 0～5 的字符串 */
    @EnumValue
    @JsonValue
    final String code;

    /** 基础数据类型的中文名称 */
    final String label;
}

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

/** AI 数据规则支持的日期格式。 */
@Getter
@AllArgsConstructor
public enum OmAiDateFormatEnum {
    YEAR("yyyy", "年份"),
    YEAR_MONTH("yyyy-MM", "年月"),
    DATE("yyyy-MM-dd", "日期"),
    SLASH_DATE("yyyy/MM/dd", "斜线日期"),
    COMPACT_DATE("yyyyMMdd", "紧凑日期"),
    MINUTE("yyyy-MM-dd HH:mm", "日期时间（分钟）"),
    SECOND("yyyy-MM-dd HH:mm:ss", "日期时间（秒）"),
    SLASH_SECOND("yyyy/MM/dd HH:mm:ss", "斜线日期时间"),
    ISO_SECOND("yyyy-MM-dd'T'HH:mm:ss", "ISO 日期时间");

    private final String pattern;
    private final String label;

    /** 判断格式是否在系统允许范围内。 */
    public static boolean contains(String pattern) {
        return Arrays.stream(values()).anyMatch(item -> item.pattern.equals(pattern));
    }
}

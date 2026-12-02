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

package tech.qiantong.qontology.arangodb.core.domain;

import lombok.Data;

/**
 * 动态参数
 * @author wang
 * @date 2025/11/14 11:28
 **/
@Data
public class ArangodbCondition {

    /** 属性名 */
    private String propertyName;

    /** 列名 */
    private String column;

    /** map属性名 */
    private String key;

    /** 操作符 */
    private String operator;

    /** 值 */
    private Object value;

    /** 参数名 */
    private String parameterName;

    /** 连接符 */
    private String separator;
}

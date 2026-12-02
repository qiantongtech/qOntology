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

package tech.qiantong.qontology.graphis.core.wrapper;

import tech.qiantong.qontology.common.utils.LambdaUtils;

import java.util.Collection;

/**
 * @description: map字段查询
 * @author: jinwang
 * @create: 2025-11-11
 */
public interface MapField<T> {

    AbstractExecutor<T> eq(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object value);

    AbstractExecutor<T> like(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object value);

    AbstractExecutor<T> gt(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object value);

    AbstractExecutor<T> lt(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object value);

    AbstractExecutor<T> in(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Collection<?> values);

    AbstractExecutor<T> notIn(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Collection<?> values);

    AbstractExecutor<T> between(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object start, Object end);

    AbstractExecutor<T> any(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Collection<?> values);
}

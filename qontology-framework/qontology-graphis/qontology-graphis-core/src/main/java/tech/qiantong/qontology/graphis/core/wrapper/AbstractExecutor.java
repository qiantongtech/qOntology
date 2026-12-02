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
 * @program: qKnow-pro
 * @description: 通用执行器接口
 * @author: jinwang
 * @create: 2025-11-12
 */
public interface AbstractExecutor<T> extends MapField<T> {
    /**
     * 添加标签
     */
    AbstractExecutor<T> addLabels(String... labels);

    /**
     * 等于
     */
    AbstractExecutor<T> eq(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object value);

    /**
     * 模糊匹配
     */
    AbstractExecutor<T> like(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object value);

    /**
     * 大于
     */
    AbstractExecutor<T> gt(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object value);

    /**
     * 小于
     */
    AbstractExecutor<T> lt(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object value);

    /**
     * 匹配范围
     */
    AbstractExecutor<T> in(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Collection<?> values);

    /**
     * 不匹配范围
     */
    AbstractExecutor<T> notIn(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Collection<?> values);

    /**
     * 匹配范围
     */
    AbstractExecutor<T> between(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object start, Object end);

    /**
     * 升序
     */
    AbstractExecutor<T> orderByAsc(String propertyName);

    /**
     * 降序
     */
    AbstractExecutor<T> orderByDesc(String propertyName);

    /**
     * 分页
     */
    AbstractExecutor<T> page(int offset, int limit);

    /**
     * 匹配任意
     */
    AbstractExecutor<T> any(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Collection<?> values);

    /**
     * 或
     */
    AbstractExecutor<T> or();
}

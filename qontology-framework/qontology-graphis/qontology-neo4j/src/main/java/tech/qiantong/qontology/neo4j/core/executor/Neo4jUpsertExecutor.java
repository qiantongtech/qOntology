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

package tech.qiantong.qontology.neo4j.core.executor;

import tech.qiantong.qontology.graphis.annotation.QueryEngine;
import tech.qiantong.qontology.graphis.core.wrapper.upsert.UpsertExecutor;
import tech.qiantong.qontology.neo4j.core.wrapper.upsert.LambdaUpsertWrapper;
import tech.qiantong.qontology.common.utils.LambdaUtils;

import java.util.Collection;

/**
 * 动态查询，方便neo4j查询方式
 *
 * @author wang
 * @date 2025/02/27 17:44
 **/
@QueryEngine("neo4j")
public class Neo4jUpsertExecutor<T> extends LambdaUpsertWrapper<T> implements UpsertExecutor<T> {

    public Neo4jUpsertExecutor(Class<T> entityClass) {
        super(entityClass);
    }

    @Override
    public Neo4jUpsertExecutor<T> addLabels(String... labels) {
        super.addLabels(labels);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> eq(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object value) {
        super.eq(propertyFunction, value);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> like(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object value) {
        super.like(propertyFunction, value);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> gt(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object value) {
        super.gt(propertyFunction, value);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> lt(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object value) {
        super.lt(propertyFunction, value);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> in(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Collection<?> values) {
        super.in(propertyFunction, values);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> notIn(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Collection<?> values) {
        super.notIn(propertyFunction, values);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> between(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Object start, Object end) {
        super.between(propertyFunction, start, end);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> orderByAsc(String propertyName) {
        super.orderByAsc(propertyName);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> orderByDesc(String propertyName) {
        super.orderByDesc(propertyName);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> page(int offset, int limit) {
        super.page(offset, limit);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> any(LambdaUtils.PropertyFunction<T, ?> propertyFunction, Collection<?> values) {
        super.any(propertyFunction, values);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> or() {
        super.or();
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> eq(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object value) {
        super.eq(propertyFunction, key, value);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> like(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object value) {
        super.like(propertyFunction, key, value);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> gt(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object value) {
        super.gt(propertyFunction, key, value);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> lt(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object value) {
        super.lt(propertyFunction, key, value);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> in(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Collection<?> values) {
        super.in(propertyFunction, key, values);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> notIn(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Collection<?> values) {
        super.notIn(propertyFunction, key, values);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> between(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Object start, Object end) {
        super.between(propertyFunction, key, start, end);
        return this;
    }

    @Override
    public Neo4jUpsertExecutor<T> any(LambdaUtils.PropertyFunction<T, ?> propertyFunction, String key, Collection<?> values) {
        super.any(propertyFunction, key, values);
        return this;
    }
}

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

import org.springframework.stereotype.Component;
import tech.qiantong.qontology.graphis.core.factory.ExecutorProvider;
import tech.qiantong.qontology.graphis.core.wrapper.query.QueryExecutor;
import tech.qiantong.qontology.graphis.core.wrapper.upsert.UpsertExecutor;

/**
 * Neo4j执行器提供者
 * @author wang
 */
@Component
public class Neo4jExecutorProvider implements ExecutorProvider {

    @Override
    public <T> QueryExecutor<T> createQuery(Class<T> entityType) {
        return new Neo4jQueryExecutor<>(entityType);
    }

    @Override
    public <T> UpsertExecutor<T> createUpsert(Class<T> entityType) {
        return new Neo4jUpsertExecutor<>(entityType);
    }

    @Override
    public String getEngineName() {
        return "neo4j";
    }
}

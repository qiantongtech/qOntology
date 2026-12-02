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

package tech.qiantong.qontology.graphis.core.factory;

import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import tech.qiantong.qontology.graphis.core.wrapper.query.QueryExecutor;
import tech.qiantong.qontology.graphis.core.wrapper.upsert.UpsertExecutor;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 创建工厂
 * @author wang
 * @date 2025/11/12 15:44
 **/
@Component
@ConfigurationProperties(prefix = "graphis")
public class ExecutorFactory {
    @Setter
    private String type = "neo4j";

    private final List<ExecutorProvider> providers;
    private Map<String, ExecutorProvider> providerMap = new ConcurrentHashMap<>();

    @Autowired
    public ExecutorFactory(List<ExecutorProvider> providers) {
        this.providers = providers;
    }

    @PostConstruct
    public void init() {
        providerMap = providers.stream()
                .collect(Collectors.toConcurrentMap(
                        ExecutorProvider::getEngineName,
                        p -> p
                ));
    }

    /**
     * 创建查询执行器
     * @param entityType
     * @param <T>
     * @return
     */
    public <T> QueryExecutor<T> createQueryExecutor(Class<T> entityType) {
        ExecutorProvider provider = providerMap.get(type);
        if (provider == null) {
            throw new IllegalArgumentException("Unsupported query engine: " + type +
                    ". Available: " + providerMap.keySet());
        }
        return provider.createQuery(entityType);
    }

    /**
     * 创建更新执行器
     * @param entityType
     * @param <T>
     * @return
     */
    public <T> UpsertExecutor<T> createUpsertExecutor(Class<T> entityType) {
        ExecutorProvider provider = providerMap.get(type);
        if (provider == null) {
            throw new IllegalArgumentException("Unsupported upsert engine: " + type +
                    ". Available: " + providerMap.keySet());
        }
        return provider.createUpsert(entityType);
    }

}

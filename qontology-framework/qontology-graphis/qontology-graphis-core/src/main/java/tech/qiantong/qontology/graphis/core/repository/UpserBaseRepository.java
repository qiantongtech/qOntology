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

package tech.qiantong.qontology.graphis.core.repository;

import tech.qiantong.qontology.graphis.core.wrapper.upsert.UpsertExecutor;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @program: qKnow-pro
 * @description: 操作
 * @author: wang
 * @create: 2025-11-17
 */
public interface UpserBaseRepository<T, ID> {
    /** 新增实体 */
    T save(T entity);

    /** 批量新增实体 */
    List<T> saveAll(List<T> entityList);

    /** 更新实体 */
    void update(T entity, UpsertExecutor<T> upsertWrapper);

    /** 根据属性进行新增或更新实体 */
    void merge(T entity, UpsertExecutor<T> upsertWrapper);

    /** 根据属性进行新增或更新指定关系关系 */
    void mergeRelationShip(String relationship, Map<String, Object> entity, UpsertExecutor<T> mergeSqlStart, UpsertExecutor<T> mergeSqlEnd);

    void extractTripleRelationShip(String relationship, ConcurrentHashMap<String, Object> relationshipParams);

    void unExtractTripleRelationShip(String relationship, ConcurrentHashMap<String, Object> relationshipParams);


}

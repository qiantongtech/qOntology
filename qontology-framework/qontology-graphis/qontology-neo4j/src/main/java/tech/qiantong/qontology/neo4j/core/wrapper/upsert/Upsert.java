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

package tech.qiantong.qontology.neo4j.core.wrapper.upsert;

/**
 * @program: qKnow-pro
 * @description: 查询接口模版
 * @author: wang
 * @create: 2025-11-18
 */
public interface Upsert<T> {

    /**
     * 根据条件修改（暂不支持关系更新）
     * TODO:计划功能：支持关系更新
     *
     * @param entity
     * @return
     */
    String updateSql(T entity);

    /**
     * 根据指定条件进行合并，没有则新增
     *
     * @param entity
     * @return
     */
    String mergeSql(T entity);

    /**
     * 根据指定条件进行合并关系，没有则新增
     *
     * @return
     */
    String mergeRelationship(String titleName);
}

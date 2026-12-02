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

package tech.qiantong.qontology.neo4j.core.wrapper.query;

import java.util.Set;

/**
 * @program: qKnow-pro
 * @description: 查询接口模版
 * @author: wang
 * @create: 2025-11-18
 */
public interface Query<T> {

    /**
     * 根据条件获取查询语句
     * @return 查询实体关系语句
     */
    String getCypherQuerySql();

    /**
     * 根据条件生成关系链查询语句
     * @param depth 链深度
     * @return 查询语句
     */
    String getRelationChainCypherQuerySql(Integer depth);

    /**
     * 根据条件生成count关系语句
     * @return 统计关系语句
     */
    String getCypherCountQuerySql();

    /**
     * 根据条件生成count关系语句
     * @return 统计关系语句
     */
    String getCypherCountRelationQuerySql();

    /**
     * 查询节点
     * @return
     */
    String getNodeQuerySql(Set<String> labels);

    /**
     * 查询关系
     * @return
     */
    public String getRelQuerySql(Set<String> labels);
}

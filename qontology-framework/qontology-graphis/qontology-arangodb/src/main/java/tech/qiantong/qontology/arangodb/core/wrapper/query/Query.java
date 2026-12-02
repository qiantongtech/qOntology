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


package tech.qiantong.qontology.arangodb.core.wrapper.query;

/**
 * @program: qKnow-pro
 * @description: 接口模版
 * @author: wang
 * @create: 2025-11-19
 */
public interface Query<T> {

    /**
     * 根据条件生成基本查询语句
     * @return 完成的查询语句
     */
    String getAqlQuerySql();

    /**
     * 根据条件生成基本统计语句
     * @return 完成的统计语句
     */
    String getAqlCountQuerySql();

    /**
     * 根据条件生成关系统计语句
     * @return 完成的关系统计语句
     */
    String getAqlCountRelationQuerySql();

    /**
     * 根据条件生成链查询语句
     * @param depth 链深度
     * @return 完成的链查询语句
     */
    String getAqlChainQuerySql(Integer depth);
}

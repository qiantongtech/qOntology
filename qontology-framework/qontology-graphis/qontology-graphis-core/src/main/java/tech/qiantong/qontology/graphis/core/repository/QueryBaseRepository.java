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

import tech.qiantong.qontology.graphis.core.wrapper.query.QueryExecutor;
import tech.qiantong.qontology.graphis.domain.GraphEntity;
import tech.qiantong.qontology.core.page.PageResult;

import java.util.Collection;
import java.util.List;

/**
 * 抽象基础仓库
 *
 * @author wang
 */
public interface QueryBaseRepository<T, ID> {
    /**
     * id查询
     */
    T findEntityById(ID id);

    /**
     * id批量查询
     */
    List<T> findEntityByIds(Collection<ID> idList);

    /**
     * 条件查询
     */
    List<T> find(QueryExecutor<T> queryWrapper);

    /**
     * 查询所有
     */
    List<T> findAll();

    /**
     * 分页查询
     */
    PageResult<T> findPage(QueryExecutor<T> queryWrapper);

    /**
     * 关系链查询
     */
    List<T> relationChain(QueryExecutor<T> queryWrapper, Integer depth);

    /**
     * 统计
     */
    Long count(QueryExecutor<T> queryWrapper);

    /**
     * 统计关系
     */
    Long countRelation(QueryExecutor<T> queryWrapper);

    /**
     * 根据关系名称查询（模糊匹配）
     */
    List<GraphEntity> findRelationName(List<String> relationNameList);

    /**
     * 全局检索（根据词组跟属性进行模糊对比，拿到所有的数据）
     */
    List<T> globalSearch(String... name);
}

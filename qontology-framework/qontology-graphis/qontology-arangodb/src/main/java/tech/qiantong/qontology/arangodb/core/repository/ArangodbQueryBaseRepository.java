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


package tech.qiantong.qontology.arangodb.core.repository;

import com.arangodb.springframework.core.template.ArangoTemplate;
import org.springframework.data.repository.NoRepositoryBean;
import tech.qiantong.qontology.arangodb.core.wrapper.query.LambdaQueryWrapper;
import tech.qiantong.qontology.common.utils.spring.SpringUtils;
import tech.qiantong.qontology.core.page.PageResult;

import java.util.List;
import java.util.Map;

/**
 * @author wang
 */
@NoRepositoryBean  // 关键注解：阻止Spring实例化此基础仓库
public interface ArangodbQueryBaseRepository<T, ID> {

    /**
     * 条件查询
     *
     * @param wrapper
     * @return
     */
    default List<T> find(LambdaQueryWrapper<T> wrapper) {
        ArangoTemplate arangoTemplate = SpringUtils.getBean(ArangoTemplate.class);
        String aqlQuery = wrapper.getAqlQuerySql();
        Map<String, Object> params = wrapper.getParams();
        return arangoTemplate.query(aqlQuery, params, wrapper.getEntityClass()).asListRemaining();
    }

    /**
     * 分页查询
     *
     * @param wrapper
     * @return
     */
    default PageResult<T> findPage(LambdaQueryWrapper<T> wrapper) {
        List<T> row = this.find(wrapper);
        Long count = this.count(wrapper);
        return new PageResult<>(row, count);
    }

    /**
     * 统计
     *
     * @param wrapper
     * @return
     */
    default Long count(LambdaQueryWrapper<T> wrapper) {
        ArangoTemplate arangoTemplate = SpringUtils.getBean(ArangoTemplate.class);
        String aqlQuery = wrapper.getAqlCountQuerySql();
        Map<String, Object> params = wrapper.getParams();
        return arangoTemplate.query(aqlQuery, params, Long.class).next();
    }

    /**
     * 统计关系
     *
     * @param wrapper
     * @return
     */
    default Long countRelation(LambdaQueryWrapper<T> wrapper) {
        ArangoTemplate arangoTemplate = SpringUtils.getBean(ArangoTemplate.class);
        String aqlQuery = wrapper.getAqlCountRelationQuerySql();
        Map<String, Object> params = wrapper.getParams();
        return arangoTemplate.query(aqlQuery, params, Long.class).next();
    }

    /**
     * 关系链
     *
     * @param wrapper
     * @param depth
     * @return
     */
    default List<T> relationChain(LambdaQueryWrapper<T> wrapper, Integer depth) {
        ArangoTemplate arangoTemplate = SpringUtils.getBean(ArangoTemplate.class);
        String aqlQuery = wrapper.getAqlChainQuerySql(depth);
        Map<String, Object> params = wrapper.getParams();
        return arangoTemplate.query(aqlQuery, params, wrapper.getEntityClass()).asListRemaining();
    }
}

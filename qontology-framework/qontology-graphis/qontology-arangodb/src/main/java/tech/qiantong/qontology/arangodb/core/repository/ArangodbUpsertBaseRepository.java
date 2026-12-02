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
import tech.qiantong.qontology.arangodb.core.wrapper.upsert.LambdaUpsertWrapper;
import tech.qiantong.qontology.common.utils.spring.SpringUtils;

import java.util.Map;

/**
 * @author wang
 */
@NoRepositoryBean  // 关键注解：阻止Spring实例化此基础仓库
public interface ArangodbUpsertBaseRepository<T, ID> {

    /**
     * 更新
     *
     * @param entity        实体
     * @param upsertWrapper 动态参数
     */
    default void update(T entity, LambdaUpsertWrapper<T> upsertWrapper) {
        ArangoTemplate arangoTemplate = SpringUtils.getBean(ArangoTemplate.class);
        String aqlQuery = upsertWrapper.updateSql(entity);
        Map<String, Object> params = upsertWrapper.getParams();
        arangoTemplate.query(aqlQuery, params, null);
    }
}

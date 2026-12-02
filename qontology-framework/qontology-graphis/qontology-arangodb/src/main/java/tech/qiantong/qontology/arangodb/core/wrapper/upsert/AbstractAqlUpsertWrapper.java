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


package tech.qiantong.qontology.arangodb.core.wrapper.upsert;


import com.google.common.base.CaseFormat;
import lombok.extern.slf4j.Slf4j;
import tech.qiantong.qontology.arangodb.core.wrapper.AbstractWrapper;
import tech.qiantong.qontology.arangodb.utils.Utils;

import java.util.Map;

/**
 * 语法生成
 * @author wang
 * @date 2025/11/18 10:29
 **/
@Slf4j
public abstract class AbstractAqlUpsertWrapper<T, R, Children extends AbstractAqlUpsertWrapper<T, R, Children>>
        extends AbstractWrapper<T, R, Children> {

    public AbstractAqlUpsertWrapper(Class<T> entityClass) {
        super(entityClass);
    }

    public String updateSql(T entity) {
        StringBuilder sql = new StringBuilder("FOR n IN ").append(Utils.getCollectionName(entityClass));
        sql.append(Utils.getWhereSql(conditions));
        sql.append(" UPDATE n WITH { ");
        Map<String, Object> map = Utils.getEntityProperties(entity);
        map.forEach((key, value) -> {
            String valueString = Utils.getValueString(value);
            if (valueString != null) {
                sql.append(CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, key))
                        .append(": ").append(valueString).append(", ");
            }
        });
        sql.delete(sql.length() - 2, sql.length());
        sql.append(" } IN ").append(Utils.getCollectionName(entityClass));
        return sql.toString();
    }


    public String deleteSql() {
        // 获取集合名称
        String entityCollection = Utils.getCollectionName(entityClass);
        String relationCollection = Utils.getEdgeName(relationEntityClass);

        // 构建完整的 AQL 语句，完全按照您提供的语句结构
        StringBuilder sql = new StringBuilder();

        // 主循环：遍历实体
        sql.append("FOR n IN ").append(entityCollection);
        sql.append(Utils.getWhereSql(conditions));

        // 删除关联关系（使用 LET 子查询）
        sql.append("\nLET removed_rels = (");
        sql.append("\n  FOR v IN ").append(relationCollection);
        sql.append("\n    FILTER v._from == n._id OR v._to == n._id");
        sql.append("\n    REMOVE v IN ").append(relationCollection).append(" OPTIONS { ignoreErrors: true }");
        sql.append("\n)");

        // 删除实体本身
        sql.append("\nREMOVE n IN ").append(entityCollection).append(" OPTIONS { ignoreErrors: true }");

        return sql.toString();
    }

}

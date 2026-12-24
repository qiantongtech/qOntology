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

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import tech.qiantong.qontology.neo4j.core.domain.Neo4jCondition;
import tech.qiantong.qontology.neo4j.core.wrapper.AbstractWrapper;
import tech.qiantong.qontology.neo4j.utils.AnnotationProcessorUtils;
import tech.qiantong.qontology.neo4j.utils.Utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 语法生成
 * @author wang
 * @date 2025/11/18 10:29
 **/
@Slf4j
public abstract class AbstractCypherUpsertWrapper<T, R, Children extends AbstractCypherUpsertWrapper<T, R, Children>>
        extends AbstractWrapper<T, R, Children> {

    private static final String MERGE_PROPERTIES_PARAMETER = "mergeProperties";

    public AbstractCypherUpsertWrapper(Class<T> entityClass) {
        super(entityClass);
    }

    public String mergeRelationship(String titleName) {
        Map<String, Object> params = this.getParams();
        String mergeClause = getMergeClause();
        String result = " MERGE (" + titleName + ":" + getLabel() + replaceParametersWithValues(mergeClause, params) + ")";
        return result;
    }

    private String replaceParametersWithValues(String mergeClause, Map<String, Object> params) {
        String result = mergeClause;

        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String paramName = entry.getKey();
            Object paramValue = entry.getValue();
            String placeholder = "\\$" + paramName; // 转义$符号

            result = result.replaceAll(placeholder, formatValue(paramValue));
        }

        return result;
    }

    private String formatValue(Object value) {
        if (value == null) {
            return "null";
        }

        if (value instanceof String string) {
            return "'" + escapeString(string) + "'";
        } else if (value instanceof Boolean) {
            return value.toString().toLowerCase();
        } else if (value instanceof Number) {
            return value.toString();
        } else {
            return "'" + escapeString(value.toString()) + "'";
        }
    }

    private String escapeString(String str) {
        return str.replace("'", "\\'");
    }

    public String mergeSql(T entity) {
        StringBuilder query = new StringBuilder("MERGE (n:" + getLabel() + getMergeClause() + ")");
        params.remove(MERGE_PROPERTIES_PARAMETER);

        if (entity != null) {
            Map<String, Object> entityProperties = AnnotationProcessorUtils.getEntityProperties(entity);
            Map<String, Object> properties = new HashMap<>();
            collectMergeProperties(entityProperties, properties, "");

            if (!properties.isEmpty()) {
                params.put(MERGE_PROPERTIES_PARAMETER, properties);
                query.append(" SET n += $").append(MERGE_PROPERTIES_PARAMETER);
            }
        }
        return query.toString();
    }

    /**
     * 递归处理属性，将Map展开为扁平结构
     */
    private void collectMergeProperties(Map<?, ?> properties, Map<String, Object> target, String prefix) {
        properties.forEach((key, value) -> {
            String fullKey = getColumn((String) key);
            if (value instanceof Map<?, ?> nestedProperties) {
                // 递归处理Map，展开其内容
                collectMergeProperties(nestedProperties, target, fullKey);
            } else {
                target.put(prefix + fullKey, Utils.toMergePropertyValue(value));
            }
        });
    }

    public String updateSql(T entity) {
        StringBuilder query = new StringBuilder("MATCH (n:" + getLabel() + ")");
        query.append(Utils.getWhereClause(super.conditions));

        // 获取参数
        Map<String, Object> params = this.getParams();
        // 执行参数替换
        StringBuilder finalQuery = new StringBuilder(replaceParametersWithValues(query.toString(), params));

        if (entity != null) {
            Map<String, Object> entityProperties = AnnotationProcessorUtils.getEntityProperties(entity);
            List<String> rList = Lists.newArrayList();
            entityProperties.forEach((key, value) -> {
                //字段命名规范处理
                String fullKey = getColumn(key);
                rList.add("n." + fullKey + "=" + Utils.getValueString(value));
            });
            finalQuery.append(" SET ").append(String.join(",", rList));
        }
        return finalQuery.toString();
    }

    /**
     * 获取标签
     * @return
     */
    private String getLabel() {
        StringBuilder labelBuilder = new StringBuilder();
        String simpleName = entityClass.getSimpleName();
        labelBuilder.append(simpleName);
        labels.forEach(label -> labelBuilder.append(":").append(label));
        return labelBuilder.toString();
    }

    private String getMergeClause() {
        StringBuilder mergeClause = new StringBuilder(" {");
        for (Neo4jCondition condition : conditions) {
            String propertyName = condition.getPropertyName();
            String operator = condition.getOperator();
            String parameterName = condition.getParameterName();

            if (!"=".equals(operator)) {
                log.warn("合并子句不支持除'='以外的判断,已自动忽略。");
                continue;
            }

            // 处理特殊属性：id(n)
//            if ("id".equalsIgnoreCase(propertyName)) {
//                mergeClause.append(" id(n):").append(" $").append(parameterName).append(",");
//                continue;
//            }
            // 处理普通属性
            mergeClause.append(propertyName)
                    .append(":")
                    .append(" $")
                    .append(parameterName).append(",");
        }
        // 删除最后一个逗号
        mergeClause.deleteCharAt(mergeClause.length() - 1);

        mergeClause.append("}");
        return mergeClause.toString();
    }
}

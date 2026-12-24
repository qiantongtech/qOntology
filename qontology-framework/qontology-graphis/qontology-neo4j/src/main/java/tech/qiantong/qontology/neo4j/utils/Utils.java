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

package tech.qiantong.qontology.neo4j.utils;

import tech.qiantong.qontology.neo4j.core.domain.Neo4jCondition;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 工具
 * @author wang
 * @date 2025/11/18 16:02
 **/
public class Utils {

    private static final DateTimeFormatter PROPERTY_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 保留 MERGE 属性原有的存储格式，并转换驱动不直接支持的类型。 */
    public static Object toMergePropertyValue(Object value) {
        if (value instanceof Date date) {
            return formatPropertyDate(date);
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime.format(PROPERTY_DATE_FORMAT);
        }
        if (value instanceof BigInteger integer) {
            return integer.longValueExact();
        }
        if (value instanceof BigDecimal decimal) {
            if (decimal.scale() == 0) {
                return decimal.longValueExact();
            }
            return decimal.doubleValue();
        }
        if (value instanceof Map<?, ?> map) {
            return formatPropertyMap(map);
        }
        if (value instanceof Collection<?> values) {
            return values.isEmpty() ? null : values.stream().map(Utils::toMergePropertyValue).toList();
        }
        return value;
    }

    private static String formatPropertyDate(Date date) {
        Instant instant = Instant.ofEpochMilli(date.getTime());
        return instant.atZone(ZoneId.systemDefault()).format(PROPERTY_DATE_FORMAT);
    }

    private static String formatPropertyMap(Map<?, ?> map) {
        if (map.isEmpty()) {
            return "";
        }
        try {
            return new ObjectMapper().writeValueAsString(map);
        } catch (Exception exception) {
            return "";
        }
    }

    /**
     * 判断值的类型并格式化
     * @param value
     * @return
     **/
    public static String getValueString(Object value) {

        String valueString;
        if (value instanceof String) {
            valueString = "'" + value + "'";
        } else if (value instanceof Map<?, ?> map) {
            valueString = "'" + formatPropertyMap(map).replace("'", "\\'") + "'";
        } else if (value instanceof LocalDateTime) {
            // 处理 LocalDateTime 类型
            LocalDateTime dateTime = (LocalDateTime) value;
            valueString = "'" + dateTime.format(PROPERTY_DATE_FORMAT) + "'";
        } else if (value instanceof Date) {
            valueString = "'" + formatPropertyDate((Date) value) + "'";
        } else if (value instanceof Collection) {
            Collection<?> coll = (Collection<?>) value;
            if (coll.isEmpty()) {
                return null;
            }
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object item : coll) {
                if (!first) sb.append(", ");
                String itemStr = getValueString(item);
                sb.append(itemStr);
                first = false;
            }
            sb.append("]");
            return sb.toString();
        }  else if(value == null) {
            valueString = "null";
        } else {
            valueString = value.toString();
        }
        return valueString;
    }

    /**
     * 根据条件生成WHERE子句
     * @return WHERE子句
     */
    public static String getWhereClause(List<Neo4jCondition> conditions) {
        if (conditions.isEmpty()) {
            return "";
        }

        StringBuilder whereClause = new StringBuilder(" WHERE ");
        String separator = "";
        for (Neo4jCondition condition : conditions) {
            String propertyName = condition.getPropertyName();
            String operator = condition.getOperator();
            String parameterName = condition.getParameterName();

            if (condition.getSeparator() != null) {
                separator =  " " + condition.getSeparator() + " ";
                continue;
            } else {
                whereClause.append(separator);
                separator = " AND ";
            }
            // 特殊比较any
            if ("any".equalsIgnoreCase(operator)) {
                whereClause.append("ANY(keyword IN " + "$" +parameterName + " WHERE(n. " + propertyName + " CONTAINS keyword))");
                continue;
            }

            // 处理特殊属性：id(n)
            if ("id".equalsIgnoreCase(propertyName)) {
                whereClause.append("toString(id(n)) ").append(operator).append(" $").append(parameterName);
                continue;
            }
            // 处理需要转字符串的特殊情况
            if (isStringLikeOperator(operator)) {
                whereClause.append("toString(n.").append(propertyName).append(") CONTAINS $").append(parameterName);
                continue;
            }
            // 处理普通属性
            whereClause.append("n.")
                    .append(propertyName)
                    .append(" ")
                    .append(operator)
                    .append(" $")
                    .append(parameterName);
        }
        return whereClause.toString();
    }

    // 判断是否是字符串上下文的操作符
    private static boolean isStringLikeOperator(String op) {
        return "CONTAINS".equalsIgnoreCase(op)
                || "STARTS WITH".equalsIgnoreCase(op)
                || "ENDS WITH".equalsIgnoreCase(op);
    }
}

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

package tech.qiantong.qontology.neo4j.core.wrapper;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import tech.qiantong.qontology.neo4j.utils.Utils;

import java.util.List;
import java.util.Map;

/**
 * 语法生成
 * @author wang
 * @date 2025/11/18 10:29
 **/
@Slf4j
public class SpecialWrapper {

    /**
     * 获取合并关系语法
     * @return
     */
    public static String mergeRelationship(String relationship, Map<String, Object> params, String mergeSqlStart, String mergeSqlEnd) {
        StringBuilder query = new StringBuilder();
        query.append(mergeSqlStart).append(mergeSqlEnd);
        query.append(" MERGE (a)-[r:").append(relationship).append("]->(b) ");

        List<String> rList = Lists.newArrayList();
        params.forEach((key, value) -> {
            rList.add("r." + key + "=" + Utils.getValueString(value));
        });
        if(!rList.isEmpty()){
            query.append("ON CREATE SET ").append(String.join(",", rList));
        }
        return query.toString();
    }

}

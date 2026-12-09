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

package tech.qiantong.qontology.module.om.service.qa;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.types.Node;
import org.neo4j.driver.types.Path;
import org.neo4j.driver.types.Relationship;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Component;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;

/** 执行已校验的只读 Cypher，并将 Neo4j 值转换为可流式输出的 JSON 数据。 */
@Component
@RequiredArgsConstructor
public class OmQaGraphExecutor {

    private final ObjectProvider<Neo4jClient> neo4jClientProvider;
    private final IAiModelApiService modelApiService;
    /**
     * 在固定项目版本范围内执行查询。
     *
     * @param cypher    已通过白名单校验的 Cypher
     * @param projectId 项目编号
     * @param versionId 项目版本编号
     * @return 配置上限内的可序列化结果
     */
    public List<Map<String, Object>> execute(String cypher, Long projectId, Long versionId) {
        int effectiveRowLimit = modelApiService.getSystemModelConfig().getRowLimit();
        Neo4jClient client = neo4jClientProvider.getIfAvailable();
        if (client == null) {
            throw new ServiceException("Neo4j 图谱服务未启用", 601);
        }
        List<Map<String, Object>> rows = new ArrayList<>(client.query(cypher).bindAll(Map.of(
                "projectId", projectId,
                "versionId", versionId,
                "rowLimit", effectiveRowLimit)).fetch().all());
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            if (result.size() >= effectiveRowLimit) {
                break;
            }
            result.add(toMap(row));
        }
        return result;
    }

    /** 将查询行转换为普通 Map。 */
    private Map<String, Object> toMap(Map<String, Object> row) {
        Map<String, Object> result = new LinkedHashMap<>();
        row.forEach((key, value) -> result.put(key, toValue(value, 0)));
        return result;
    }

    /** 递归转换 Neo4j 值并限制单值长度。 */
    private Object toValue(Object value, int depth) {
        if (value == null || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        if (value instanceof String text) {
            return text.length() <= 2000 ? text : text.substring(0, 2000);
        }
        if (depth >= 4) {
            return String.valueOf(value);
        }
        if (value instanceof Node node) {
            return toMap(node.asMap(), depth);
        }
        if (value instanceof Relationship relationship) {
            Map<String, Object> relation = toMap(relationship.asMap(), depth);
            relation.put("_type", relationship.type());
            relation.put("_startNodeId", relationship.startNodeId());
            relation.put("_endNodeId", relationship.endNodeId());
            return relation;
        }
        if (value instanceof Path path) {
            List<Object> nodes = new ArrayList<>();
            for (Node node : path.nodes()) {
                nodes.add(toValue(node, depth + 1));
            }
            List<Object> relationships = new ArrayList<>();
            for (Relationship relation : path.relationships()) {
                relationships.add(toValue(relation, depth + 1));
            }
            return Map.of("nodes", nodes, "relationships", relationships);
        }
        if (value instanceof Map<?, ?> map) {
            return toMap(map, depth);
        }
        if (value instanceof Iterable<?> values) {
            List<Object> list = new ArrayList<>();
            for (Object item : values) {
                if (list.size() >= 50) {
                    break;
                }
                list.add(toValue(item, depth + 1));
            }
            return list;
        }
        return String.valueOf(value);
    }

    /** 将任意键 Map 转换为字符串键 Map。 */
    private Map<String, Object> toMap(Map<?, ?> map, int depth) {
        Map<String, Object> result = new LinkedHashMap<>();
        map.entrySet().stream().limit(100).forEach(entry ->
                result.put(String.valueOf(entry.getKey()), toValue(entry.getValue(), depth + 1)));
        return result;
    }
}

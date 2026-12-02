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

package tech.qiantong.qontology.graphis.domain;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import tech.qiantong.qontology.core.domain.BaseEntity;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 图谱实体
 *
 * @author wang
 * @date 2025/11/12 14:14
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class GraphEntity extends BaseEntity {

    private String id;

    // 实体名称
    private String name;

    // 发布状态
    private Integer releaseStatus;

    // 图ID
    private Long graphId;

    // 标签
    private Set<String> labels;

    // 动态属性
    private Map<String, Object> dynamicProperties;

    // 关系
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Collection<GraphRelationship> graphRelationships;

    public void addLabels(String label) {
        if (this.labels == null) {
            this.labels = Sets.newHashSet();
        }
        this.labels.add(label);
    }

    public void putDynamicProperties(String key, Object value) {
        if (this.dynamicProperties == null) {
            this.dynamicProperties = Maps.newHashMap();
        }
        this.dynamicProperties.put(key, value);
    }

    // 获取实体的属性
    public Object getProperty(String key) {
        return dynamicProperties.get(key);
    }

    public void addRelationship(String relationshipName, GraphEntity endNode) {
        GraphRelationship relationship = new GraphRelationship();
        relationship.setName(relationshipName);
        relationship.setStartNode(this);
        relationship.setEndNode(endNode);
        relationship.setCreateTime(new Date());
        if (this.graphRelationships == null) {
            this.graphRelationships = Lists.newArrayList();
        }
        this.graphRelationships.add(relationship);
    }

    // 合并 relationshipEntityMap
    public void mergeRelationshipEntityMap(Collection<GraphRelationship> otherList) {
        Map<String, List<GraphRelationship>> otherMap = otherList.stream()
                .collect(Collectors.groupingBy(GraphRelationship::getName));

        Map<String, List<GraphRelationship>> relationshipEntityMap = graphRelationships.stream()
                .collect(Collectors.groupingBy(GraphRelationship::getName));

        for (Map.Entry<String, List<GraphRelationship>> entry : otherMap.entrySet()) {
            String key = entry.getKey();
            List<GraphRelationship> value = entry.getValue();
            relationshipEntityMap.computeIfAbsent(key, k -> Lists.newArrayList()).addAll(value);
        }
        graphRelationships = relationshipEntityMap.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
    }

}

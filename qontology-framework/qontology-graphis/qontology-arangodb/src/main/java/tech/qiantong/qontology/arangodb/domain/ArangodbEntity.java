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


package tech.qiantong.qontology.arangodb.domain;

import com.arangodb.springframework.annotation.*;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import tech.qiantong.qontology.core.domain.BaseEntity;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * 对接的实体
 *
 * @author wang
 * @date 2025/11/10 10:14
 **/
@Data
@Document("arangodb_entity")
@PersistentIndex(fields = {"surname"})
public class ArangodbEntity extends BaseEntity {
    @Id
    private String id;

    @ArangoId
    private String arangoId;

    private String name;

    @Field("release_status")
    private Integer releaseStatus;

    @Field("graph_id")
    private Long graphId;

    @Field("labels")
    private Set<String> labels;

    @Field("dynamic_properties")
    private Map<String, Object> dynamicProperties = Maps.newHashMap();

    @Relations(edges = ArangodbEntityRelationship.class, lazy = true)
    private Collection<ArangodbEntity> childs;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Collection<ArangodbEntityRelationship> dynamicEntityRelationships;

    // 获取实体的属性
    public Object getProperty(String key) {
        return dynamicProperties.get(key);
    }

    public void putDynamicProperties(String key, Object value) {
        this.dynamicProperties.put(key, value);
    }

    public void addLabels(String label) {
        if (this.labels == null) {
            this.labels = Sets.newHashSet();
        }
        this.labels.add(label);
    }

}

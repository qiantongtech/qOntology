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

import com.arangodb.springframework.annotation.Edge;
import com.arangodb.springframework.annotation.From;
import com.arangodb.springframework.annotation.To;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.data.annotation.Id;

import java.util.Map;

/**
 * @author wang
 */
@Data
@Edge("arangodb_entity_relationship") // 声明为边实体（对应 ArangoDB 的边集合）
public class ArangodbEntityRelationship {

    @Id
    private String id;

    private String name;

    // 其他关系属性
    private Map<String, Object> dynamicProperties;

    @From // 起点（对应 Neo4j 的关系起点）
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ArangodbEntity startNode;

    @To // 终点（对应 Neo4j 的关系终点）
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ArangodbEntity endNode;
}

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

import com.google.common.collect.Maps;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import tech.qiantong.qontology.core.domain.BaseEntity;

import java.util.Map;

/**
 * 图谱关系
 *
 * @author wang
 * @date 2025/11/12 14:14
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class GraphRelationship extends BaseEntity {

    private String id;

    // 关系名称
    private String name;

    // 动态属性
    private Map<String, Object> dynamicProperties;

    // 关系起点
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private GraphEntity startNode;

    // 关系终点
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private GraphEntity endNode;

    public void putDynamicProperties(String key, Object value) {
        if (this.dynamicProperties == null) {
            this.dynamicProperties = Maps.newHashMap();
        }
        this.dynamicProperties.put(key, value);
    }
}

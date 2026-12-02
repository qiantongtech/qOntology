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

package tech.qiantong.qontology.neo4j.convert;

import com.google.common.collect.Maps;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import org.neo4j.driver.Value;
import tech.qiantong.qontology.graphis.domain.GraphEntity;
import tech.qiantong.qontology.neo4j.domain.DynamicEntity;

import java.util.List;
import java.util.Map;

/**
 * 转换
 * @author wang
 * @date 2025/11/17 09:26
 **/
@Mapper(uses = Neo4jRelationshipsConvert.class)
public interface Neo4jEntityConvert {
    Neo4jEntityConvert INSTANCE = Mappers.getMapper(Neo4jEntityConvert.class);

    // 定义从 GraphEntity 到 DynamicEntity 的映射
    @Mapping(source = "graphRelationships", target = "relationships")
    DynamicEntity toDynamicEntity(GraphEntity graphEntity);

    // 定义从 DynamicEntity 到 GraphEntity 的映射
    @Mapping(source = "dynamicProperties", target = "dynamicProperties", qualifiedByName = "dynamicPropertiesConvert")
    @Mapping(source = "relationships", target = "graphRelationships")
    GraphEntity toGraphEntity(DynamicEntity dynamicEntity);

    List<GraphEntity> toGraphEntityList(List<DynamicEntity> dynamicEntities);

    List<DynamicEntity> toDynamicEntityList(List<GraphEntity> graphEntities);

    @Named("dynamicPropertiesConvert")
    default Map<String, Object> dynamicPropertiesConvert(Map<String, Object> dynamicProperties) {
        if (dynamicProperties == null) {
            return null;
        }
        Map<String, Object> properties = Maps.newHashMap();
        dynamicProperties.forEach((key, value) -> {
            if (value instanceof Value obj) {
                properties.put(key, obj.asObject());
            } else {
                properties.put(key, value);
            }
        });
        return properties;
    }

}

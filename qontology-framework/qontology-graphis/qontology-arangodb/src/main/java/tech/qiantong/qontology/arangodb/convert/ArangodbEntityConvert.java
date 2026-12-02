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

package tech.qiantong.qontology.arangodb.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.arangodb.domain.ArangodbEntity;
import tech.qiantong.qontology.graphis.domain.GraphEntity;

import java.util.List;

/**
 * 转换
 * @author wang
 * @date 2025/11/17 09:26
 **/
@Mapper(uses = ArangodbRelationshipsConvert.class)
public interface ArangodbEntityConvert {
    ArangodbEntityConvert INSTANCE = Mappers.getMapper(ArangodbEntityConvert.class);

    @Mapping(source = "graphRelationships", target = "dynamicEntityRelationships")
    ArangodbEntity toArangodbEntity(GraphEntity graphEntity);

    @Mapping(source = "dynamicEntityRelationships", target = "graphRelationships")
    GraphEntity toGraphEntity(ArangodbEntity arangodbEntity);

    List<GraphEntity> toGraphEntityList(List<ArangodbEntity> dynamicEntities);

    List<ArangodbEntity> toArangodbEntityList(List<GraphEntity> graphEntities);

}

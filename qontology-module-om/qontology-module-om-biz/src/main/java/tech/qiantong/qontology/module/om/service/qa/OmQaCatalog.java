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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.qiantong.qontology.module.om.dal.dataobject.dataType.OmDataTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.enumeration.OmEnumTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmTargetDO;
import tech.qiantong.qontology.module.om.dal.dataobject.relation.OmObjectTypeRelationDO;
import tech.qiantong.qontology.module.om.dal.dataobject.term.OmTermDO;
import tech.qiantong.qontology.module.om.dal.mapper.dataType.OmDataTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.enumeration.OmEnumTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.omtarget.OmTargetMapper;
import tech.qiantong.qontology.module.om.dal.mapper.relation.OmObjectTypeRelationMapper;
import tech.qiantong.qontology.module.om.dal.mapper.term.OmTermMapper;
import tech.qiantong.qontology.module.om.service.qa.OmQaIntentRouter.Route;

/** 按已校验版本读取完整定义清单，语义资产类别与本体建模菜单一致。 */
@Component
@RequiredArgsConstructor
public class OmQaCatalog {
    private final OmObjectTypeMapper types;
    private final OmObjectTypeRelationMapper relations;
    private final OmTargetMapper targets;
    private final OmTermMapper terms;
    private final OmDataTypeMapper dataTypes;
    private final OmEnumTypeMapper enums;

    public record Section(String label, List<String> names) {
        public Section {
            names = names.stream().filter(n -> n != null && !n.isBlank()).map(String::trim).toList();
        }

        public String sentence(boolean count) {
            if (names.isEmpty()) return "当前版本尚未定义" + label + "。";
            if (count) return "当前本体共包含 " + names.size() + " 项" + label + "。";
            int last = names.size() - 1;
            String text = last == 0 ? names.get(0) : String.join("、", names.subList(0, last)) + "和" + names.get(last);
            return "当前本体包含的" + label + "有：" + text + "。";
        }
    }

    public List<Section> read(Long versionId, Route route) {
        if (route == Route.SEMANTIC_ASSETS) {
            return List.of(single(versionId, Route.TERMS), single(versionId, Route.DATA_TYPES),
                    single(versionId, Route.ENUM_TYPES));
        }
        if (route == Route.OBJECTS_AND_RELATIONS) {
            var objects = types.selectList(query(versionId, "id", "name"));
            Map<Long, String> names = objects.stream().filter(t -> t.getName() != null)
                    .collect(Collectors.toMap(OmObjectTypeDO::getId, OmObjectTypeDO::getName));
            var edges = relations.selectList(query(versionId, "name", "start_type_id", "end_type_id"));
            List<String> descriptions = new ArrayList<>();
            for (var edge : edges) {
                String start = names.get(edge.getStartTypeId());
                String end = names.get(edge.getEndTypeId());
                descriptions.add(start == null || end == null ? edge.getName()
                        : start + " —" + edge.getName() + "→ " + end);
            }
            return List.of(new Section("实体类型", objects.stream().map(OmObjectTypeDO::getName).toList()),
                    new Section("实体关系", descriptions));
        }
        return List.of(single(versionId, route));
    }

    private Section single(Long versionId, Route route) {
        List<String> names = switch (route) {
            case OBJECT_TYPES -> types.selectList(query(versionId, "name")).stream().map(OmObjectTypeDO::getName).toList();
            case RELATION_TYPES -> relations.selectList(query(versionId, "name")).stream().map(OmObjectTypeRelationDO::getName).toList();
            case MODEL_TARGETS -> targets.selectList(query(versionId, "question")).stream().map(OmTargetDO::getQuestion).toList();
            case TERMS -> terms.selectList(query(versionId, "std_name")).stream().map(OmTermDO::getStdName).toList();
            case DATA_TYPES -> dataTypes.selectList(query(versionId, "name")).stream().map(OmDataTypeDO::getName).toList();
            case ENUM_TYPES -> enums.selectList(this.<OmEnumTypeDO>validDefinitions(versionId, "enum_name")
                    .orderByAsc("enum_id")).stream().map(OmEnumTypeDO::getEnumName).toList();
            default -> throw new IllegalArgumentException("非单类清单请求");
        };
        return new Section(route.catalogName(), names);
    }

    private <T> QueryWrapper<T> query(Long versionId, String... columns) {
        return this.<T>validDefinitions(versionId, columns).orderByAsc("id");
    }

    private <T> QueryWrapper<T> validDefinitions(Long versionId, String... columns) {
        return new QueryWrapper<T>().select(columns).eq("version_id", versionId).eq("valid_flag", true);
    }
}

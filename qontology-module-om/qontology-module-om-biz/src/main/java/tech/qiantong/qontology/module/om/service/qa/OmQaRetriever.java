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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tech.qiantong.qontology.ai.api.knowledge.AiKnowledgeService;
import tech.qiantong.qontology.ai.api.knowledge.AiSearchRequest;
import tech.qiantong.qontology.ai.api.knowledge.AiSearchResult;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectVersionDO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeAttributeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmObjectTypeTargetDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmRelationTargetDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmTargetDO;
import tech.qiantong.qontology.module.om.dal.dataobject.relation.OmObjectTypeRelationDO;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeAttributeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.omtarget.OmObjectTypeTargetMapper;
import tech.qiantong.qontology.module.om.dal.mapper.omtarget.OmRelationTargetMapper;
import tech.qiantong.qontology.module.om.dal.mapper.omtarget.OmTargetMapper;
import tech.qiantong.qontology.module.om.dal.mapper.relation.OmObjectTypeRelationMapper;
import tech.qiantong.qontology.module.om.listener.OmVectorDocuments;

/** 本体元素直检、建模目标桥接及对象类型层级扩展。 */
@Component
@RequiredArgsConstructor
public class OmQaRetriever {

    private final AiKnowledgeService knowledgeService;
    private final IAiModelApiService modelApiService;
    private final OmObjectTypeMapper objectTypeMapper;
    private final OmObjectTypeAttributeMapper attributeMapper;
    private final OmObjectTypeRelationMapper relationMapper;
    private final OmTargetMapper targetMapper;
    private final OmObjectTypeTargetMapper objectTypeTargetMapper;
    private final OmRelationTargetMapper relationTargetMapper;

    /** 向量索引和检索共用的模型配置记录 ID。 */
    @Value("${qontology.qa.embedding-model-key-id}")
    private Long embeddingModelKeyId;
    /** 向量索引和检索共用的模型名称。 */
    @Value("${qontology.qa.embedding-model-name}")
    private String embeddingModelName;
    /** 本体元素直接检索的最大召回条数。 */
    @Value("${qontology.qa.direct-top-k}")
    private int directTopK;
    /** 建模目标检索的最大召回条数。 */
    @Value("${qontology.qa.target-top-k}")
    private int targetTopK;
    /** 两路向量检索的最低相似度分数。 */
    @Value("${qontology.qa.search-min-score}")
    private double searchMinScore;
    /** 纳入本体上下文的对象类型上限。 */
    @Value("${qontology.qa.max-types}")
    private int maxTypes;
    /** 纳入本体上下文的属性上限。 */
    @Value("${qontology.qa.max-attributes}")
    private int maxAttributes;
    /** 纳入本体上下文的关系上限。 */
    @Value("${qontology.qa.max-relations}")
    private int maxRelations;

    /**
     * 执行两路向量检索，并补齐绑定元素和类层级上下文。
     *
     * @param version  已校验的项目版本
     * @param semantic 语义抽取结果
     * @param question 原始问题
     * @return 可审计的本体上下文
     */
    public OmQaContext retrieve(BasicProjectVersionDO version, OmQaSemantic semantic, String question) {
        String query = java.util.stream.Stream.concat(
                        java.util.stream.Stream.of(question),
                        java.util.stream.Stream.concat(semantic.concepts().stream(), semantic.mentions().stream()))
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim).distinct().collect(Collectors.joining(" "));
        Map<String, Object> versionScope = Map.of(
                "project_id", version.getProjectId(), "version_id", version.getVersion());
        Map<String, Object> targetScope = Map.of(
                "project_id", version.getProjectId(),
                "version_id", version.getVersion(),
                "element_type", "TARGET");
        AiModelRef embeddingModel = modelApiService.getModelRef(embeddingModelKeyId, embeddingModelName);
        List<AiSearchResult> direct = knowledgeService.search(new AiSearchRequest(
                embeddingModel, query, directTopK, searchMinScore, versionScope));
        List<AiSearchResult> targetHits = knowledgeService.search(new AiSearchRequest(
                embeddingModel, query, targetTopK, searchMinScore, targetScope));

        List<OmObjectTypeDO> types = objectTypeMapper.selectList(new QueryWrapper<OmObjectTypeDO>()
                .eq("version_id", version.getId()).eq("valid_flag", true).orderByAsc("id"));
        Map<Long, OmObjectTypeDO> typeMap = types.stream()
                .collect(Collectors.toMap(OmObjectTypeDO::getId, Function.identity(), (left, right) -> left));
        List<OmObjectTypeRelationDO> relations = relationMapper.selectList(
                new QueryWrapper<OmObjectTypeRelationDO>().eq("version_id", version.getId())
                        .eq("valid_flag", true).orderByAsc("id"));
        Map<Long, OmObjectTypeRelationDO> relationMap = relations.stream()
                .collect(Collectors.toMap(OmObjectTypeRelationDO::getId, Function.identity(), (left, right) -> left));
        Set<Long> directTypes = ids(direct, OmVectorDocuments.OBJECT_TYPE_ELEMENT_TYPE, typeMap);
        Set<Long> directAttributes = ids(direct, OmVectorDocuments.ATTRIBUTE_ELEMENT_TYPE);
        Set<Long> directRelations = ids(direct, OmVectorDocuments.RELATION_ELEMENT_TYPE);

        Set<Long> targetIds = targetHits.stream().map(hit -> metadataId(hit, "id"))
                .filter(Objects::nonNull).collect(Collectors.toCollection(LinkedHashSet::new));
        List<OmTargetDO> targets = targetIds.isEmpty() ? List.of()
                : targetMapper.selectList(new QueryWrapper<OmTargetDO>().in("id", targetIds)
                        .eq("version_id", version.getId()).eq("valid_flag", true).orderByAsc("id"));
        Set<Long> validTargetIds = targets.stream().map(OmTargetDO::getId).collect(Collectors.toSet());
        String normalizedQuery = normalize(query);
        Set<Long> bridgeTypes = validTargetIds.isEmpty() ? Set.of()
                : objectTypeTargetMapper.selectList(new QueryWrapper<OmObjectTypeTargetDO>()
                        .in("target_id", validTargetIds).eq("version_id", version.getId()).eq("valid_flag", true))
                .stream().map(OmObjectTypeTargetDO::getObjectTypeId).filter(Objects::nonNull)
                .filter(typeMap::containsKey)
                .filter(id -> matchesQuery(typeMap.get(id).getName(), normalizedQuery))
                .collect(Collectors.toSet());
        Set<Long> bridgeRelations = validTargetIds.isEmpty() ? Set.of()
                : relationTargetMapper.selectList(new QueryWrapper<OmRelationTargetDO>()
                        .in("target_id", validTargetIds).eq("version_id", version.getId()).eq("valid_flag", true))
                .stream().map(OmRelationTargetDO::getRelationId).filter(Objects::nonNull)
                .filter(relationMap::containsKey)
                .filter(id -> matchesQuery(relationMap.get(id).getName(), normalizedQuery)
                        || matchesQuery(relationMap.get(id).getReverseName(), normalizedQuery))
                .collect(Collectors.toSet());

        Set<Long> typeSeeds = new HashSet<>(directTypes);
        typeSeeds.addAll(bridgeTypes);
        typeSeeds.retainAll(typeMap.keySet());
        Set<Long> expandedTypes = expandHierarchy(typeSeeds, typeMap);

        List<OmObjectTypeAttributeDO> attributes = attributeMapper.selectList(
                new QueryWrapper<OmObjectTypeAttributeDO>().eq("version_id", version.getId())
                        .eq("valid_flag", true).orderByAsc("id"));

        List<OmQaContext.Element> typeElements = types.stream()
                .filter(type -> expandedTypes.contains(type.getId()))
                .limit(maxTypes)
                .map(type -> element(type, typeMap,
                        typeSeeds.contains(type.getId())
                                ? source(directTypes.contains(type.getId()), bridgeTypes.contains(type.getId()))
                                : "HIERARCHY"))
                .toList();
        List<OmQaContext.Element> attributeElements = attributes.stream()
                .filter(attribute -> directAttributes.contains(attribute.getId())
                        || expandedTypes.contains(attribute.getObjectTypeId()))
                .limit(maxAttributes)
                .map(attribute -> element(attribute, typeMap,
                        source(directAttributes.contains(attribute.getId()), false)))
                .toList();
        List<OmQaContext.Element> relationElements = relations.stream()
                .filter(relation -> directRelations.contains(relation.getId())
                        || bridgeRelations.contains(relation.getId())
                        || expandedTypes.contains(relation.getStartTypeId())
                        || expandedTypes.contains(relation.getEndTypeId()))
                .limit(maxRelations)
                .map(relation -> element(relation, typeMap,
                        source(directRelations.contains(relation.getId()), bridgeRelations.contains(relation.getId()))))
                .toList();
        List<OmQaContext.Element> targetElements = targets.stream()
                .map(target -> new OmQaContext.Element(target.getId(), target.getQuestion(),
                        join(target.getBusinessScenarios(), target.getAcceptCriterion()), "", "", "", "TARGET_BRIDGE"))
                .toList();

        double score = direct.stream().mapToDouble(AiSearchResult::score).max().orElse(0.0);
        return new OmQaContext(version.getProjectId(), version.getId(), version.getVersion(),
                targetElements, typeElements, attributeElements, relationElements,
                Math.max(0.0, Math.min(1.0, score)), !bridgeTypes.isEmpty() || !bridgeRelations.isEmpty());
    }

    /** 从向量元数据读取指定类型的有效元素编号。 */
    private Set<Long> ids(List<AiSearchResult> hits, String type) {
        return hits.stream().filter(hit -> type.equals(hit.metadata().get("element_type")))
                .map(hit -> metadataId(hit, "id")).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /** 从向量元数据读取指定类型且仍存在于当前版本的编号。 */
    private Set<Long> ids(List<AiSearchResult> hits, String type, Map<Long, OmObjectTypeDO> existing) {
        return ids(hits, type).stream().filter(existing::containsKey).collect(Collectors.toSet());
    }

    /** 读取向量元数据中的数字主键。 */
    private Long metadataId(AiSearchResult hit, String key) {
        Object value = hit.metadata().get(key);
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return value == null ? null : Long.valueOf(value.toString());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /** 扩展命中类型的祖先和直接子级，避免递归带入兄弟节点及整个本体。 */
    private Set<Long> expandHierarchy(Set<Long> seeds, Map<Long, OmObjectTypeDO> typeMap) {
        Set<Long> result = new LinkedHashSet<>();
        Map<Long, List<Long>> children = new HashMap<>();
        for (OmObjectTypeDO type : typeMap.values()) {
            if (type.getParentId() != null) {
                children.computeIfAbsent(type.getParentId(), key -> new ArrayList<>()).add(type.getId());
            }
        }
        for (Long seed : seeds) {
            Set<Long> path = new HashSet<>();
            Long current = seed;
            while (current != null && path.add(current)) {
                result.add(current);
                OmObjectTypeDO type = typeMap.get(current);
                current = type == null ? null : type.getParentId();
            }
            result.addAll(children.getOrDefault(seed, List.of()));
        }
        return result;
    }

    /** 规范化检索文本，忽略大小写和空白。 */
    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }

    /** 判断绑定元素名称是否被问题或语义明确提及。 */
    private boolean matchesQuery(String name, String normalizedQuery) {
        String normalizedName = normalize(name);
        return !normalizedName.isEmpty() && normalizedQuery.contains(normalizedName);
    }

    /** 构造对象类型上下文元素。 */
    private OmQaContext.Element element(OmObjectTypeDO type, Map<Long, OmObjectTypeDO> types, String source) {
        return new OmQaContext.Element(type.getId(), type.getName(), type.getDescription(),
                parentPath(type, types), "", "", source);
    }

    /** 构造属性上下文元素。 */
    private OmQaContext.Element element(OmObjectTypeAttributeDO attribute, Map<Long, OmObjectTypeDO> types,
                                        String source) {
        OmObjectTypeDO type = types.get(attribute.getObjectTypeId());
        return new OmQaContext.Element(attribute.getId(), attribute.getName(), attribute.getDescription(),
                type == null ? "" : parentPath(type, types), type == null ? "" : type.getName(),
                attribute.getCode(), source);
    }

    /** 构造关系上下文元素。 */
    private OmQaContext.Element element(OmObjectTypeRelationDO relation, Map<Long, OmObjectTypeDO> types,
                                        String source) {
        OmObjectTypeDO start = types.get(relation.getStartTypeId());
        OmObjectTypeDO end = types.get(relation.getEndTypeId());
        return new OmQaContext.Element(relation.getId(), relation.getName(), relation.getDescription(),
                "", start == null ? "" : start.getName(), end == null ? "" : end.getName(), source);
    }

    /** 根据父级路径和当前类型生成名称路径。 */
    private String parentPath(OmObjectTypeDO type, Map<Long, OmObjectTypeDO> types) {
        List<String> path = new ArrayList<>();
        if (type.getAncestors() != null && !type.getAncestors().isBlank()) {
            for (String id : type.getAncestors().split(",")) {
                if (id.isBlank() || "0".equals(id)) {
                    continue;
                }
                OmObjectTypeDO parent = types.get(Long.valueOf(id));
                if (parent != null) {
                    path.add(parent.getName());
                }
            }
        }
        path.add(type.getName());
        return String.join(" > ", path);
    }

    /** 合并召回来源。 */
    private String source(boolean direct, boolean bridged) {
        if (direct && bridged) {
            return "DIRECT+TARGET_BRIDGE";
        }
        return direct ? "DIRECT" : bridged ? "TARGET_BRIDGE" : "HIERARCHY";
    }

    /** 拼接非空文本。 */
    private String join(String left, String right) {
        return java.util.stream.Stream.of(left, right).filter(value -> value != null && !value.isBlank())
                .collect(Collectors.joining("；"));
    }
}

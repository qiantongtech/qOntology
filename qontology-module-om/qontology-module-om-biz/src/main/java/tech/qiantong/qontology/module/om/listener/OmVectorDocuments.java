/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * This file is part of qOntology Ontology Engineering Platform (Open Source Edition).
 *
 * qOntology is licensed under Apache License 2.0 with additional qOntology terms.
 * You may use qOntology for commercial purposes, but you may not remove, hide,
 * modify, or replace the qOntology logo, copyright notices, license notices,
 * or attribution information without a separate commercial license.
 *
 * White-label use, OEM distribution, rebranding, or presenting qOntology as
 * another product requires separate commercial authorization from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * Business License: https://community.qontology.ai/business/policy.html
 * See the LICENSE file in the project root for full license information.
 */

package tech.qiantong.qontology.module.om.listener;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.qiantong.qontology.ai.api.knowledge.AiVectorDocument;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectVersionDO;
import tech.qiantong.qontology.module.basic.service.project.IBasicProjectVersionService;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmTargetDO;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeMapper;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 建模模块统一向量文档构造器。
 *
 * @author qOntology
 * @date 2026-11-24
 */
@Component
@RequiredArgsConstructor
public class OmVectorDocuments {

    public static final String TARGET_ELEMENT_TYPE = "TARGET";
    public static final String OBJECT_TYPE_ELEMENT_TYPE = "OBJECT_TYPE";

    private final IBasicProjectVersionService projectVersionService;
    private final OmObjectTypeMapper objectTypeMapper;

    /**
     * 根据业务类型和业务编号生成稳定的向量文档 ID。
     *
     * @param bizType 业务类型
     * @param id 业务编号
     * @return 稳定的向量文档 ID
     */
    public static String documentId(String bizType, Long id) {
        return UUID.nameUUIDFromBytes((bizType + ":" + id).getBytes(StandardCharsets.UTF_8)).toString();
    }

    /**
     * 将建模目标转换为统一格式的向量文档。
     *
     * @param target 建模目标
     * @return 建模目标向量文档
     */
    public AiVectorDocument target(OmTargetDO target) {
        BasicProjectVersionDO version = requireVersion(target.getVersionId());
        String content = String.format("目标问题：%s\n问题来源：%s\n业务场景：%s\n验收标准：%s\n备注：%s",
                target.getQuestion(), target.getQuestionSource(), target.getBusinessScenarios(),
                target.getAcceptCriterion(), target.getRemark());
        return new AiVectorDocument(documentId(TARGET_ELEMENT_TYPE, target.getId()), content,
                metadata(version, target.getId(), TARGET_ELEMENT_TYPE, target.getQuestion(),
                        target.getAcceptCriterion(), null));
    }

    /**
     * 将对象类型转换为统一格式的向量文档。
     *
     * @param objectType 对象类型
     * @return 对象类型向量文档
     */
    public AiVectorDocument objectType(OmObjectTypeDO objectType) {
        BasicProjectVersionDO version = requireVersion(objectType.getVersionId());
        String content = String.format("对象类型名称：%s\n对象类型描述：%s\n备注：%s",
                objectType.getName(), objectType.getDescription(), objectType.getRemark());
        return new AiVectorDocument(documentId(OBJECT_TYPE_ELEMENT_TYPE, objectType.getId()), content,
                metadata(version, objectType.getId(), OBJECT_TYPE_ELEMENT_TYPE, objectType.getName(),
                        objectType.getDescription(), parentPath(objectType)));
    }

    /**
     * 获取向量文档所属的项目版本。
     *
     * @param versionId 项目版本编号
     * @return 项目版本
     * @throws ServiceException 版本编号为空或版本不存在
     */
    private BasicProjectVersionDO requireVersion(Long versionId) {
        if (versionId == null || versionId <= 0) {
            throw new ServiceException("请选择项目版本", 601);
        }
        BasicProjectVersionDO version = projectVersionService.getBasicProjectVersionById(versionId);
        if (version == null) {
            throw new ServiceException("项目版本不存在", 601);
        }
        return version;
    }

    /**
     * 构造统一格式的向量元数据。
     *
     * @param version 项目版本
     * @param id 元素编号
     * @param elementType 元素类型
     * @param name 元素名称
     * @param definition 元素定义
     * @param parentPath 父级名称路径
     * @return 向量元数据
     */
    private Map<String, Object> metadata(BasicProjectVersionDO version, Long id, String elementType,
                                         String name, String definition, String parentPath) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("id", id);
        metadata.put("project_id", version.getProjectId());
        metadata.put("version_id", version.getVersion());
        metadata.put("element_type", elementType);
        metadata.put("name", name);
        metadata.put("definition", definition);
        metadata.put("aliases", List.of());
        metadata.put("parent_path", parentPath);
        metadata.put("domain", null);
        metadata.put("range", null);
        return metadata;
    }

    /**
     * 根据祖级编号查询名称并生成对象类型父级路径。
     *
     * @param objectType 对象类型
     * @return 从顶级祖先到当前对象的名称路径
     * @throws ServiceException 祖先数据缺失
     */
    private String parentPath(OmObjectTypeDO objectType) {
        List<String> path = new ArrayList<>();
        String ancestors = objectType.getAncestors();
        if (ancestors != null && !ancestors.isBlank()) {
            List<Long> ancestorIds = Arrays.stream(ancestors.split(","))
                    .filter(id -> !"0".equals(id))
                    .map(Long::valueOf)
                    .toList();
            if (!ancestorIds.isEmpty()) {
                Map<Long, String> names = objectTypeMapper.selectList(new QueryWrapper<OmObjectTypeDO>()
                                .select("id", "name")
                                .eq("workspace_id", objectType.getWorkspaceId())
                                .eq("version_id", objectType.getVersionId())
                                .in("id", ancestorIds))
                        .stream()
                        .collect(Collectors.toMap(OmObjectTypeDO::getId, OmObjectTypeDO::getName));
                for (Long ancestorId : ancestorIds) {
                    String name = names.get(ancestorId);
                    if (name == null) {
                        throw new ServiceException("对象类型祖级路径缺失，请先修复数据", 601);
                    }
                    path.add(name);
                }
            }
        }
        path.add(objectType.getName());
        return String.join(" > ", path);
    }
}

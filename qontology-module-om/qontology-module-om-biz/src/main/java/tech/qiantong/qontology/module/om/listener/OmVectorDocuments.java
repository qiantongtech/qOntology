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

package tech.qiantong.qontology.module.om.listener;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.qiantong.qontology.ai.api.knowledge.AiVectorDocument;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.module.basic.api.dto.dataType.BasicDataTypeOptionDTO;
import tech.qiantong.qontology.module.basic.api.service.dataType.IBasicDataTypeApiService;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectVersionDO;
import tech.qiantong.qontology.module.basic.service.project.IBasicProjectVersionService;
import tech.qiantong.qontology.module.om.dal.dataobject.dataType.OmDataTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeAttributeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmTargetDO;
import tech.qiantong.qontology.module.om.dal.dataobject.relation.OmObjectTypeRelationDO;
import tech.qiantong.qontology.module.om.dal.mapper.dataType.OmDataTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeMapper;
import tech.qiantong.qontology.module.om.enums.DataTypeEnum;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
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
    public static final String ATTRIBUTE_ELEMENT_TYPE = "ATTRIBUTE";
    public static final String RELATION_ELEMENT_TYPE = "RELATION";

    private final IBasicProjectVersionService projectVersionService;
    private final OmObjectTypeMapper objectTypeMapper;
    private final OmDataTypeMapper dataTypeMapper;
    private final IBasicDataTypeApiService dataTypeApiService;

    /**
     * 根据业务类型和业务编号生成稳定的向量文档 ID。
     *
     * @param bizType 业务类型
     * @param id      业务编号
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
                        target.getAcceptCriterion(), null, null, null));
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
                        objectType.getDescription(), parentPath(objectType), null, null));
    }

    /**
     * 将对象类型属性转换为统一格式的向量文档。
     *
     * @param attribute 对象类型属性
     * @return 对象类型属性向量文档
     */
    public AiVectorDocument attribute(OmObjectTypeAttributeDO attribute) {
        BasicProjectVersionDO version = requireVersion(attribute.getVersionId());
        OmObjectTypeDO domain = requireObjectTypes(List.of(attribute.getObjectTypeId())).get(attribute.getObjectTypeId());
        String range = attributeRange(attribute);
        String content = String.format("属性名称：%s\n属性代码：%s\n所属对象类型：%s\n数据类型：%s\n属性描述：%s\n备注：%s",
                attribute.getName(), attribute.getCode(), domain.getName(), range,
                attribute.getDescription(), attribute.getRemark());
        return new AiVectorDocument(documentId(ATTRIBUTE_ELEMENT_TYPE, attribute.getId()), content,
                metadata(version, attribute.getId(), ATTRIBUTE_ELEMENT_TYPE, attribute.getName(),
                        attribute.getDescription(), parentPath(domain), domain.getName(), range));
    }

    /**
     * 将对象类型关系转换为统一格式的向量文档。
     *
     * @param relation 对象类型关系
     * @return 对象类型关系向量文档
     */
    public AiVectorDocument relation(OmObjectTypeRelationDO relation) {
        BasicProjectVersionDO version = requireVersion(relation.getVersionId());
        Map<Long, OmObjectTypeDO> types = requireObjectTypes(List.of(relation.getStartTypeId(), relation.getEndTypeId()));
        OmObjectTypeDO domain = types.get(relation.getStartTypeId());
        OmObjectTypeDO range = types.get(relation.getEndTypeId());
        String content = String.format("关系名称：%s\n关系描述：%s\n起点对象类型：%s\n终点对象类型：%s\n反向关系：%s\n备注：%s",
                relation.getName(), relation.getDescription(), domain.getName(), range.getName(),
                relation.getReverseName(), relation.getRemark());
        return new AiVectorDocument(documentId(RELATION_ELEMENT_TYPE, relation.getId()), content,
                metadata(version, relation.getId(), RELATION_ELEMENT_TYPE, relation.getName(),
                        relation.getDescription(), parentPath(domain), domain.getName(), range.getName()));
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
     * @param version     项目版本
     * @param id          元素编号
     * @param elementType 元素类型
     * @param name        元素名称
     * @param definition  元素定义
     * @param parentPath  父级名称路径
     * @param domain      属性或关系所属对象类型名称
     * @param range       属性数据类型或关系终点对象类型名称
     * @return 向量元数据
     */
    private Map<String, Object> metadata(BasicProjectVersionDO version, Long id, String elementType,
                                         String name, String definition, String parentPath,
                                         String domain, String range) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("id", id);
        metadata.put("project_id", version.getProjectId());
        metadata.put("version_id", version.getVersion());
        metadata.put("element_type", elementType);
        metadata.put("name", name);
        metadata.put("definition", definition);
        metadata.put("aliases", List.of());
        metadata.put("parent_path", parentPath);
        metadata.put("domain", domain);
        metadata.put("range", range);
        return metadata;
    }

    /**
     * 批量获取属性或关系引用的对象类型。
     *
     * @param ids 对象类型编号
     * @return 按对象类型编号索引的数据
     * @throws ServiceException 引用对象类型缺失
     */
    private Map<Long, OmObjectTypeDO> requireObjectTypes(Collection<Long> ids) {
        List<Long> distinctIds = ids.stream().distinct().toList();
        Map<Long, OmObjectTypeDO> types = objectTypeMapper.selectList(
                        new QueryWrapper<OmObjectTypeDO>().in("id", distinctIds))
                .stream()
                .collect(Collectors.toMap(OmObjectTypeDO::getId, Function.identity()));
        for (Long id : distinctIds) {
            if (!types.containsKey(id)) {
                throw new ServiceException("属性或关系引用的对象类型不存在", 601);
            }
        }
        return types;
    }

    /**
     * 解析属性数据类型的可检索名称。
     *
     * @param attribute 对象类型属性
     * @return 基础类型或业务数据类型名称
     */
    private String attributeRange(OmObjectTypeAttributeDO attribute) {
        if (Integer.valueOf(2).equals(attribute.getTypeCategory())) {
            if ("GLOBAL".equals(attribute.getBusinessTypeSource())) {
                BasicDataTypeOptionDTO type = dataTypeApiService.getAvailableDataType(attribute.getBusinessTypeId());
                if (type == null) {
                    throw new ServiceException("属性引用的全局业务数据类型不存在", 601);
                }
                return type.getName();
            }
            OmDataTypeDO type = dataTypeMapper.selectById(attribute.getBusinessTypeId());
            if (type == null) {
                throw new ServiceException("属性引用的项目业务数据类型不存在", 601);
            }
            return type.getName();
        }
        return Arrays.stream(DataTypeEnum.values())
                .filter(type -> type.getCode().equals(String.valueOf(attribute.getBasicTypeCode())))
                .map(DataTypeEnum::getLabel)
                .findFirst()
                .orElseThrow(() -> new ServiceException("属性基础数据类型无效", 601));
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

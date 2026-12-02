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

package tech.qiantong.qontology.module.om.service.object.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.basic.api.dto.dataType.BasicDataTypeOptionDTO;
import tech.qiantong.qontology.module.basic.api.service.dataType.IBasicDataTypeApiService;
import tech.qiantong.qontology.module.om.api.constraint.ConstraintReferenceGuard;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeEnumOptionRespVO;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmAttributeBusinessTypeOptionRespVO;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypeAttributePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypeAttributeSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.dataType.OmDataTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeAttributeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.module.om.dal.mapper.dataType.OmDataTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeAttributeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeMapper;
import tech.qiantong.qontology.module.om.listener.OmVectorDocuments;
import tech.qiantong.qontology.module.om.listener.event.OmVectorDeleteEvent;
import tech.qiantong.qontology.module.om.listener.event.OmVectorIndexEvent;
import tech.qiantong.qontology.module.om.service.dataType.IOmDataTypeService;
import tech.qiantong.qontology.module.om.service.object.IOmObjectTypeAttributeService;

import java.util.*;

/**
 * 对象类型属性 Service 实现
 *
 * @author qOntology
 * @date 2026-10-13
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmObjectTypeAttributeServiceImpl
    extends ServiceImpl<OmObjectTypeAttributeMapper, OmObjectTypeAttributeDO>
    implements IOmObjectTypeAttributeService {

    @Resource
    private ConstraintReferenceGuard constraintReferenceGuard;

    @Resource
    private OmObjectTypeAttributeMapper omObjectTypeAttributeMapper;

    @Resource
    private OmObjectTypeMapper objectTypeMapper;

    @Resource
    private IBasicDataTypeApiService dataTypeApiService;

    @Resource
    private OmDataTypeMapper projectDataTypeMapper;

    @Resource
    private IOmDataTypeService omDataTypeService;

    @Resource
    private ApplicationEventPublisher eventPublisher;
    @Resource
    private OmVectorDocuments vectorDocuments;

    @Override
    public List<OmAttributeBusinessTypeOptionRespVO> getBusinessDataTypes(
        Long objectTypeId,
        Long versionId,
        Long workspaceId,
        String source
    ) {
        // 原属性页面仍通过对象类型定位版本，模型公理可直接传入当前项目版本
        Long resolvedVersionId = objectTypeId == null
            ? versionId
            : requireObjectType(objectTypeId, workspaceId).getVersionId();
        if (resolvedVersionId == null || resolvedVersionId <= 0) throw new ServiceException("请选择项目版本", 601);
        requireSource(source);
        List<OmAttributeBusinessTypeOptionRespVO> result = new ArrayList<>();
        if ("GLOBAL".equals(source)) {
            dataTypeApiService.getAvailableDataTypes().forEach(type -> result.add(toGlobalOption(type)));
        } else {
            projectDataTypeMapper
                .selectList(
                    new QueryWrapper<OmDataTypeDO>()
                        .eq("version_id", resolvedVersionId)
                        .eq("valid_flag", true)
                        .orderByDesc("create_time", "id")
                )
                .forEach(type -> result.add(toProjectOption(type)));
        }
        return result;
    }

    @Override
    public List<OmDataTypeEnumOptionRespVO> getEnumOptions(Long objectTypeId, Long workspaceId, String source) {
        OmObjectTypeDO parent = requireObjectType(objectTypeId, workspaceId);
        return omDataTypeService.getEnumOptions(parent.getVersionId(), source);
    }

    /**
     * 校验来源为 PROJECT 或 GLOBAL
     *
     * @param source 数据来源，PROJECT 当前项目版本，GLOBAL 全局
     */
    private void requireSource(String source) {
        if (!Set.of("PROJECT", "GLOBAL").contains(source == null ? "" : source)) {
            throw new ServiceException("类型来源只能为当前项目或全局", 601);
        }
    }

    /**
     * 将全局业务数据类型转换为可选项，并标记全局来源
     *
     * @param type 对象类型信息
     * @return 业务处理结果
     */
    private OmAttributeBusinessTypeOptionRespVO toGlobalOption(BasicDataTypeOptionDTO type) {
        OmAttributeBusinessTypeOptionRespVO option = BeanUtils.toBean(type, OmAttributeBusinessTypeOptionRespVO.class);
        option.setBusinessTypeSource("GLOBAL");
        option.setEnumSource("GLOBAL");
        return option;
    }

    /**
     * 将项目业务数据类型转换为可选项，并标记项目来源
     *
     * @param type 对象类型信息
     * @return 业务处理结果
     */
    private OmAttributeBusinessTypeOptionRespVO toProjectOption(OmDataTypeDO type) {
        OmAttributeBusinessTypeOptionRespVO option = BeanUtils.toBean(type, OmAttributeBusinessTypeOptionRespVO.class);
        option.setDataType(type.getDataType() == null ? null : type.getDataType().getCode());
        option.setBusinessTypeSource("PROJECT");
        return option;
    }

    /**
     * 校验业务类型的来源、有效状态及项目版本归属
     *
     * @param id 记录 ID
     * @param source 数据来源，PROJECT 当前项目版本，GLOBAL 全局
     * @param parent 所属对象类型
     * @return 业务处理结果
     */
    private OmAttributeBusinessTypeOptionRespVO requireBusinessType(Long id, String source, OmObjectTypeDO parent) {
        requireSource(source);
        if (id == null) throw new ServiceException("请选择业务数据类型", 601);
        if ("GLOBAL".equals(source)) {
            BasicDataTypeOptionDTO type = dataTypeApiService.getAvailableDataType(id);
            if (type == null) throw new ServiceException("全局业务数据类型不存在或已停用", 601);
            return toGlobalOption(type);
        }
        OmDataTypeDO type = projectDataTypeMapper.selectById(id);
        if (
            type == null ||
            !Boolean.TRUE.equals(type.getValidFlag()) ||
            parent.getVersionId() == null ||
            !Objects.equals(type.getVersionId(), parent.getVersionId())
        ) {
            throw new ServiceException("业务数据类型不存在、已停用或不属于当前项目版本", 601);
        }
        return toProjectOption(type);
    }

    @Override
    public PageResult<OmObjectTypeAttributeDO> getOmObjectTypeAttributePage(OmObjectTypeAttributePageReqVO request) {
        requireObjectType(request.getObjectTypeId(), request.getWorkspaceId());
        request.setName(request.getName() == null ? null : request.getName().trim());
        return omObjectTypeAttributeMapper.selectPage(request);
    }

    @Override
    public OmObjectTypeAttributeDO getOmObjectTypeAttributeById(Long id, Long objectTypeId, Long workspaceId) {
        requireObjectType(objectTypeId, workspaceId);
        OmObjectTypeAttributeDO attribute = omObjectTypeAttributeMapper.selectById(id);
        if (
            attribute == null ||
            !Objects.equals(attribute.getObjectTypeId(), objectTypeId) ||
            !Objects.equals(attribute.getWorkspaceId(), workspaceId)
        ) {
            throw new ServiceException("对象类型属性不存在或不属于当前对象类型", 601);
        }
        return attribute;
    }

    @Override
    public Long createOmObjectTypeAttribute(OmObjectTypeAttributeSaveReqVO request) {
        request.setId(null);
        request.setId(null);
        OmObjectTypeDO parent = requireObjectType(request.getObjectTypeId(), request.getWorkspaceId());
        OmObjectTypeAttributeDO attribute = buildAttribute(request, parent);
        omObjectTypeAttributeMapper.insert(attribute);
        eventPublisher.publishEvent(new OmVectorIndexEvent(vectorDocuments.attribute(attribute)));
        return attribute.getId();
    }

    @Override
    public int updateOmObjectTypeAttribute(OmObjectTypeAttributeSaveReqVO request) {
        if (request.getId() == null) {
            throw new ServiceException("属性id不能为空", 601);
        }
        OmObjectTypeDO parent = requireObjectType(request.getObjectTypeId(), request.getWorkspaceId());
        OmObjectTypeAttributeDO existing = getOmObjectTypeAttributeById(
            request.getId(),
            request.getObjectTypeId(),
            request.getWorkspaceId()
        );
        OmObjectTypeAttributeDO attribute = buildAttribute(request, parent);
        attribute.setId(request.getId());
        attribute.setValidFlag(existing.getValidFlag());
        attribute.setVersionId(existing.getVersionId());
        if (request.getRemark() == null) {
            attribute.setRemark(existing.getRemark());
        }
        int rows = omObjectTypeAttributeMapper.updateById(attribute);
        if (rows > 0) {
            eventPublisher.publishEvent(new OmVectorIndexEvent(vectorDocuments.attribute(attribute)));
        }
        return rows;
    }

    @Override
    public int removeOmObjectTypeAttribute(Collection<Long> idList, Long objectTypeId, Long workspaceId) {
        if (idList == null || idList.isEmpty() || idList.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ServiceException("请选择需要删除的属性", 601);
        }
        requireObjectType(objectTypeId, workspaceId);
        Set<Long> ids = new LinkedHashSet<>(idList);
        List<OmObjectTypeAttributeDO> attributes = omObjectTypeAttributeMapper.selectList(
            new QueryWrapper<OmObjectTypeAttributeDO>()
                .eq("object_type_id", objectTypeId)
                .eq("workspace_id", workspaceId)
                .in("id", ids)
                .last("FOR UPDATE")
        );
        if (attributes.size() != ids.size()) {
            throw new ServiceException("部分属性已不存在或不属于当前对象类型，请刷新后重试", 601);
        }
        constraintReferenceGuard.checkAttributes(ids);
        int rows = omObjectTypeAttributeMapper.delete(
            new QueryWrapper<OmObjectTypeAttributeDO>()
                .eq("object_type_id", objectTypeId)
                .eq("workspace_id", workspaceId)
                .in("id", ids)
        );
        if (rows > 0) {
            eventPublisher.publishEvent(new OmVectorDeleteEvent(ids.stream()
                    .map(id -> OmVectorDocuments.documentId(OmVectorDocuments.ATTRIBUTE_ELEMENT_TYPE, id))
                    .toList()));
        }
        return rows;
    }

    @Override
    public Map<Long, Long> getOmObjectTypeAttributeCounts(Collection<Long> objectTypeIds) {
        Map<Long, Long> counts = new HashMap<>();
        if (objectTypeIds == null || objectTypeIds.isEmpty()) {
            return counts;
        }
        // 对当前列表的对象类型一次性聚合，避免逐行查询数量
        for (Map<String, Object> row : omObjectTypeAttributeMapper.selectMaps(
            new QueryWrapper<OmObjectTypeAttributeDO>()
                .select("object_type_id", "COUNT(*) AS attribute_count")
                .in("object_type_id", objectTypeIds)
                .groupBy("object_type_id")
        )) {
            Long objectTypeId = ((Number) row.get("object_type_id")).longValue();
            counts.put(objectTypeId, ((Number) row.get("attribute_count")).longValue());
        }
        return counts;
    }

    /**
     * 校验所属对象类型存在且属于当前工作区
     *
     * @param id 记录 ID
     * @param workspaceId 工作区 ID
     * @return 经校验的业务数据
     */
    private OmObjectTypeDO requireObjectType(Long id, Long workspaceId) {
        if (id == null || workspaceId == null) {
            throw new ServiceException("对象类型id和工作区id不能为空", 601);
        }
        OmObjectTypeDO parent = objectTypeMapper.selectById(id);
        if (parent == null || !Objects.equals(parent.getWorkspaceId(), workspaceId)) {
            throw new ServiceException("对象类型不存在或不属于当前工作区", 601);
        }
        return parent;
    }

    /**
     * 校验属性代码和类型配置，从服务端解析业务类型配置并构建属性
     *
     * @param request 业务请求参数
     * @param parent 所属对象类型
     * @return 待保存的对象类型属性
     */
    private OmObjectTypeAttributeDO buildAttribute(OmObjectTypeAttributeSaveReqVO request, OmObjectTypeDO parent) {
        String name = request.getName() == null ? "" : request.getName().trim();
        String description = request.getDescription() == null ? "" : request.getDescription().trim();
        String remark = request.getRemark() == null ? "" : request.getRemark().trim();
        if (name.isEmpty() || name.length() > 128) {
            throw new ServiceException("属性名称不能为空，长度不能超过128个字符", 601);
        }
        if (request.getTypeCategory() == null || (request.getTypeCategory() != 1 && request.getTypeCategory() != 2)) {
            throw new ServiceException("请选择基础数据类型或业务数据类型", 601);
        }
        String code = request.getCode() == null ? "" : request.getCode().trim();
        if (code.length() > 128 || !code.matches("[A-Za-z][A-Za-z0-9_]*")) {
            throw new ServiceException("属性代码须以字母开头，仅允许字母、数字和下划线，长度不超过128", 601);
        }
        QueryWrapper<OmObjectTypeAttributeDO> duplicate = new QueryWrapper<OmObjectTypeAttributeDO>()
            .eq("object_type_id", parent.getId())
            .eq("code", code);
        if (request.getId() != null) duplicate.ne("id", request.getId());
        if (omObjectTypeAttributeMapper.selectCount(duplicate) > 0) throw new ServiceException(
            "当前对象类型下属性代码已存在，请修改属性代码", 601
        );
        Integer basicTypeCode;
        Long businessTypeId = null;
        String businessSource = null;
        String unit = null;
        Integer decimalPlaces = null;
        String format = null;
        String enumType = null;
        String enumSource = null;
        if (request.getTypeCategory() == 1) {
            basicTypeCode = request.getBasicTypeCode();
            if (basicTypeCode == null || !Set.of(0, 1, 2, 3, 4, 5).contains(basicTypeCode)) {
                throw new ServiceException("请选择有效的基础数据类型", 601);
            }
            if (basicTypeCode == 1 || basicTypeCode == 2) {
                unit = request.getUnit() == null || request.getUnit().isBlank() ? null : request.getUnit().trim();
                if (unit != null && unit.length() > 32) throw new ServiceException("单位长度不超过32", 601);
            }
            if (basicTypeCode == 2) {
                decimalPlaces = request.getDecimalPlaces();
                if (decimalPlaces != null && decimalPlaces < 0) throw new ServiceException("请填写有效的小数位数", 601);
            }
            if (basicTypeCode == 4) {
                format = request.getFormat() == null || request.getFormat().isBlank()
                    ? null
                    : request.getFormat().trim();
                if (format != null && format.length() > 128) throw new ServiceException("日期格式长度不超过128", 601);
            }
            if (basicTypeCode == 5 && request.getEnumType() != null && !request.getEnumType().isBlank()) {
                enumType = request.getEnumType().trim();
                enumSource = request.getEnumSource() == null ? "PROJECT" : request.getEnumSource();
                requireSource(enumSource);
                final String selectedCode = enumType;
                if (
                    enumType == null ||
                    omDataTypeService
                        .getEnumOptions(parent.getVersionId(), enumSource)
                        .stream()
                        .noneMatch(option -> Objects.equals(option.getEnumType(), selectedCode))
                ) {
                    throw new ServiceException("请选择对应来源下的有效枚举类型", 601);
                }
            }
        } else {
            businessTypeId = request.getBusinessTypeId();
            businessSource = request.getBusinessTypeSource() == null ? "GLOBAL" : request.getBusinessTypeSource();
            OmAttributeBusinessTypeOptionRespVO selected = requireBusinessType(businessTypeId, businessSource, parent);
            if (selected.getDataType() == null || !selected.getDataType().matches("[0-5]")) {
                throw new ServiceException("所选业务数据类型配置无效", 601);
            }
            // 只读配置一律从服务端来源读取，不采用客户端提交的配置
            basicTypeCode = Integer.valueOf(selected.getDataType());
            unit = selected.getUnit();
            decimalPlaces = selected.getDecimalPlaces();
            format = selected.getFormat();
            enumType = selected.getEnumType();
            enumSource = selected.getEnumSource();
        }
        if (description.length() > 512) {
            throw new ServiceException("属性描述长度不能超过512个字符", 601);
        }
        if (remark.length() > 512) {
            throw new ServiceException("备注长度不能超过512个字符", 601);
        }
        OmObjectTypeAttributeDO attribute = OmObjectTypeAttributeDO.builder()
            .workspaceId(parent.getWorkspaceId())
            .versionId(parent.getVersionId())
            .objectTypeId(parent.getId())
            .name(name)
            .code(code)
            .typeCategory(request.getTypeCategory())
            .basicTypeCode(basicTypeCode)
            .businessTypeId(businessTypeId)
            .businessTypeSource(businessSource)
            .unit(unit)
            .decimalPlaces(decimalPlaces)
            .format(format)
            .enumType(enumType)
            .enumSource(enumSource)
            .description(description)
            .build();
        attribute.setRemark(remark);
        return attribute;
    }
}

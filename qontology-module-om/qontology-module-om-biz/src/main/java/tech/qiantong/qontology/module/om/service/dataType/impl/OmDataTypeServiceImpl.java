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

package tech.qiantong.qontology.module.om.service.dataType.impl;

import tech.qiantong.qontology.common.enums.DataConstant;
import tech.qiantong.qontology.module.om.api.constraint.ConstraintReferenceGuard;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.basic.api.service.enumeration.IBasicEnumTypeApiService;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeEnumOptionRespVO;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.dataType.OmDataTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.enumeration.OmEnumTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeAttributeDO;
import tech.qiantong.qontology.module.om.dal.mapper.dataType.OmDataTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.enumeration.OmEnumTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeAttributeMapper;
import tech.qiantong.qontology.module.om.enums.DataTypeEnum;
import tech.qiantong.qontology.module.om.enums.TypeCategoryEnum;
import tech.qiantong.qontology.module.om.service.dataType.IOmDataTypeService;

/**
 * 数据类型Service业务层处理
 *
 * @author qOntology
 * @date 2026-10-16
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class OmDataTypeServiceImpl extends ServiceImpl<OmDataTypeMapper, OmDataTypeDO> implements IOmDataTypeService {

    @Resource
    private ConstraintReferenceGuard constraintReferenceGuard;

    @Resource
    private OmDataTypeMapper omDataTypeMapper;

    @Resource
    private OmEnumTypeMapper enumTypeMapper;

    @Resource
    private IBasicEnumTypeApiService basicEnumTypeApiService;

    @Resource
    private OmObjectTypeAttributeMapper omObjectTypeAttributeMapper;

    @Override
    public List<OmDataTypeEnumOptionRespVO> getEnumOptions(Long versionId, String enumSource) {
        requireVersion(versionId);
        if (!"PROJECT".equals(enumSource) && !"GLOBAL".equals(enumSource)) {
            throw new ServiceException("枚举来源只能为当前项目或全局", 601);
        }
        List<OmDataTypeEnumOptionRespVO> options = new ArrayList<>();
        // 分别查询两个来源，任一来源为空或查询失败均不影响另一个来源的请求
        if ("PROJECT".equals(enumSource)) {
            enumTypeMapper
                .selectList(
                    new QueryWrapper<OmEnumTypeDO>()
                        .eq("version_id", versionId)
                        .eq("status", "0")
                        .eq("valid_flag", true)
                        .orderByAsc("enum_id")
                )
                .forEach(type ->
                    options.add(new OmDataTypeEnumOptionRespVO(type.getEnumName(), type.getEnumType(), "PROJECT"))
                );
        } else {
            basicEnumTypeApiService
                .getAvailableEnumTypes()
                .forEach(type ->
                    options.add(new OmDataTypeEnumOptionRespVO(type.getEnumName(), type.getEnumType(), "GLOBAL"))
                );
        }
        return options;
    }

    @Override
    public PageResult<OmDataTypeDO> getOmDataTypePage(OmDataTypePageReqVO pageReqVO) {
        requireVersion(pageReqVO.getVersionId());
        return omDataTypeMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createOmDataType(OmDataTypeSaveReqVO createReqVO) {
        createReqVO.setId(null);
        validateDataType(createReqVO);
        OmDataTypeDO dictType = BeanUtils.toBean(createReqVO, OmDataTypeDO.class);
        dictType.setId(null);
        omDataTypeMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateOmDataType(OmDataTypeSaveReqVO updateReqVO) {
        if (updateReqVO.getId() == null) throw new ServiceException("数据类型编号不能为空", 601);
        OmDataTypeDO existing = getOmDataTypeById(updateReqVO.getId(), updateReqVO.getVersionId());
        if (updateReqVO.getStatus() == null) updateReqVO.setStatus(existing.getStatus());
        validateDataType(updateReqVO);
        // 更新数据类型
        OmDataTypeDO updateObj = BeanUtils.toBean(updateReqVO, OmDataTypeDO.class);
        return omDataTypeMapper.updateById(updateObj);
    }

    @Override
    public int updateOmDataTypeStatus(Long id, Long versionId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new ServiceException("状态只能为启用或禁用", 601);
        }
        getOmDataTypeById(id, versionId);
        // 仅更新状态，避免配置字段的 ALWAYS 更新策略清空已有取值配置。
        return omDataTypeMapper.update(null,
            new UpdateWrapper<OmDataTypeDO>()
                .eq("id", id).eq("version_id", versionId).set("status", status));
    }

    @Override
    public int removeOmDataType(Collection<Long> idList, Long versionId) {
        if (idList == null || idList.isEmpty()) {
            return 0;
        }
        requireVersion(versionId);
        // 仅删除可删除（停用且未被引用）的数据类型，不可删除部分交由前端“删除可删部分”交互过滤。
        List<Long> deletableIds = new ArrayList<>();
        for (Long id : idList) {
            if (dataTypeDeleteBlockReason(omDataTypeMapper.selectById(id), versionId) == null) {
                deletableIds.add(id);
            }
        }
        if (deletableIds.isEmpty()) {
            return 0;
        }
        return omDataTypeMapper.deleteBatchIds(deletableIds);
    }

    @Override
    public Map<Long, String> checkDeletable(Collection<Long> idList, Long versionId) {
        Map<Long, String> blocked = new LinkedHashMap<>();
        if (idList == null || idList.isEmpty()) {
            return blocked;
        }
        requireVersion(versionId);
        for (Long id : idList) {
            if (id == null) {
                continue;
            }
            String reason = dataTypeDeleteBlockReason(omDataTypeMapper.selectById(id), versionId);
            if (reason != null) {
                blocked.put(id, reason);
            }
        }
        return blocked;
    }

    /**
     * 计算业务数据类型不可删除的原因，可删除时返回 null。
     *
     * @param record 业务数据类型，不存在或不属于当前版本时视为不可删除
     * @param versionId 项目版本 ID
     * @return 不可删除原因；可删除时为 null
     */
    private String dataTypeDeleteBlockReason(OmDataTypeDO record, Long versionId) {
        if (record == null || !java.util.Objects.equals(record.getVersionId(), versionId)) {
            return "业务数据类型不存在或不属于当前项目版本";
        }
        // 启用中（status=1）不允许删除。
        if (record.getStatus() != null && DataConstant.EnableState.ENABLE.getKey().equals(record.getStatus().toString())) {
            return "业务数据类型“" + record.getName() + "”处于启用状态，请先停用后再删除";
        }
        // 被对象类型属性引用（类型分类=业务数据类型，同版本，项目来源）。
        if (
            omObjectTypeAttributeMapper.selectCount(
                new QueryWrapper<OmObjectTypeAttributeDO>()
                    .eq("type_category", TypeCategoryEnum.BUSINESS.getCode())
                    .eq("business_type_id", record.getId())
                    .eq("version_id", versionId)
                    .and(q -> q.eq("business_type_source", "PROJECT").or().isNull("business_type_source").or().eq("business_type_source", ""))
            ) >
            0
        ) {
            return "业务数据类型“" + record.getName() + "”已被对象类型属性引用，无法删除";
        }
        // 被公理/规则引用（复用约束守卫，命中时抛出异常转为原因）。
        try {
            constraintReferenceGuard.checkBusinessTypes(java.util.Collections.singletonList(record.getId()), "PROJECT");
        } catch (ServiceException ex) {
            return ex.getMessage();
        }
        return null;
    }

    @Override
    public OmDataTypeDO getOmDataTypeById(Long id, Long versionId) {
        requireVersion(versionId);
        OmDataTypeDO record = omDataTypeMapper.selectById(id);
        if (record == null || !versionId.equals(record.getVersionId())) {
            throw new ServiceException("当前版本下数据类型不存在", 601);
        }
        return record;
    }

    /**
     * 校验项目业务数据类型及其枚举来源，清理不适用的枚举配置
     *
     * @param request 业务请求参数
     */
    private void validateDataType(OmDataTypeSaveReqVO request) {
        requireVersion(request.getVersionId());
        OmDataTypeConfigValidator.normalize(request);
        String name = request.getName() == null ? "" : request.getName().trim();
        if (name.isEmpty()) throw new ServiceException("业务数据类型名称不能为空", 601);
        request.setName(name);
        QueryWrapper<OmDataTypeDO> duplicate = new QueryWrapper<OmDataTypeDO>()
            .eq("version_id", request.getVersionId()).eq("name", name);
        if (request.getId() != null) duplicate.ne("id", request.getId());
        if (omDataTypeMapper.selectCount(duplicate) > 0) {
            throw new ServiceException("当前项目版本已存在同名业务数据类型，请修改名称", 601);
        }
        if (request.getDataType() != DataTypeEnum.ENUM) {
            request.setEnumType(null);
            request.setEnumSource("PROJECT");
            return;
        }
        if (request.getEnumType() == null || request.getEnumType().isBlank()) {
            throw new ServiceException("请选择枚举类型", 601);
        }
        request.setEnumType(request.getEnumType().trim());
        String source = request.getEnumSource() == null ? "PROJECT" : request.getEnumSource();
        request.setEnumSource(source);
        if (!"PROJECT".equals(source) && !"GLOBAL".equals(source)) {
            throw new ServiceException("枚举来源只能为当前项目或全局", 601);
        }
        boolean available =
            request.getEnumType() != null &&
            ("GLOBAL".equals(source)
                    ? basicEnumTypeApiService.isAvailableEnumType(request.getEnumType())
                    : enumTypeMapper.selectCount(
                        new QueryWrapper<OmEnumTypeDO>()
                            .eq("version_id", request.getVersionId())
                            .eq("enum_type", request.getEnumType())
                            .eq("status", "0")
                            .eq("valid_flag", true)
                    ) >
                    0);
        if (!available) throw new ServiceException("请选择所选来源下的有效枚举类型", 601);
    }

    /**
     * 校验项目版本 ID 为正数
     *
     * @param versionId 项目版本 ID
     */
    private void requireVersion(Long versionId) {
        if (versionId == null || versionId <= 0) throw new ServiceException("请选择项目版本", 601);
    }
}

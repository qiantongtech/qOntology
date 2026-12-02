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

package tech.qiantong.qontology.module.basic.service.enumeration.impl;

import tech.qiantong.qontology.module.om.api.constraint.ConstraintReferenceGuard;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo.BasicEnumTypePageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo.BasicEnumTypeRespVO;
import tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo.BasicEnumTypeSaveReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.enumeration.BasicEnumDataDO;
import tech.qiantong.qontology.module.basic.dal.dataobject.enumeration.BasicEnumTypeDO;
import tech.qiantong.qontology.module.basic.dal.mapper.enumeration.BasicEnumDataMapper;
import tech.qiantong.qontology.module.basic.dal.mapper.enumeration.BasicEnumTypeMapper;
import tech.qiantong.qontology.module.basic.service.enumeration.IBasicEnumTypeService;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 枚举类型Service业务层处理
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class BasicEnumTypeServiceImpl extends ServiceImpl<BasicEnumTypeMapper, BasicEnumTypeDO> implements IBasicEnumTypeService {
    @Resource
    private ConstraintReferenceGuard constraintReferenceGuard;
    @Resource
    private BasicEnumDataMapper basicEnumDataMapper;

    /** 分页加载枚举，并以一次分组查询补齐当前页所有枚举的业务数据类型引用数。 */
    @Override
    public PageResult<BasicEnumTypeDO> getBasicEnumTypePage(BasicEnumTypePageReqVO pageReqVO) {
        PageResult<BasicEnumTypeDO> page = baseMapper.selectPage(pageReqVO);
        List<BasicEnumTypeDO> rows = page.getList();
        // 空页不执行统计查询，避免空的 IN 条件；分页总数保持原查询结果。
        if (CollUtil.isEmpty(rows)) return page;

        List<String> enumTypes = rows.stream()
                .map(BasicEnumTypeDO::getEnumType)
                .distinct()
                .collect(Collectors.toList());
        // 每页只发起一次聚合查询，避免每行单独查询造成数据库请求随页大小增长。
        Map<String, Long> referenceCounts = baseMapper.selectReferenceCounts(enumTypes).stream()
                .collect(Collectors.toMap(BasicEnumTypeDO::getEnumType, BasicEnumTypeDO::getReferenceCount));
        // 分组结果不包含零引用的枚举，统一补零，保证前端可以区分零与字段缺失。
        rows.forEach(row -> row.setReferenceCount(referenceCounts.getOrDefault(row.getEnumType(), 0L)));
        return page;
    }

    @Override
    public Long createBasicEnumType(BasicEnumTypeSaveReqVO createReqVO) {
        validateType(createReqVO);
        BasicEnumTypeDO dictType = BeanUtils.toBean(createReqVO, BasicEnumTypeDO.class);
        dictType.setEnumId(null);
        baseMapper.insert(dictType);
        return dictType.getEnumId();
    }

    @Override
    public int updateBasicEnumType(BasicEnumTypeSaveReqVO updateReqVO) {
        if (updateReqVO.getEnumId() == null) throw new ServiceException("枚举编号不能为空");
        BasicEnumTypeDO existing = baseMapper.selectById(updateReqVO.getEnumId());
        if (existing == null) throw new ServiceException("枚举类型不存在");
        updateReqVO.setWorkspaceId(existing.getWorkspaceId());
        validateType(updateReqVO);
        if (!existing.getEnumType().equals(updateReqVO.getEnumType()) && basicEnumDataMapper.selectCount(
                Wrappers.lambdaQuery(BasicEnumDataDO.class)
                        .eq(BasicEnumDataDO::getEnumType, existing.getEnumType())
                        .eq(existing.getWorkspaceId() != null, BasicEnumDataDO::getWorkspaceId, existing.getWorkspaceId())
                        .isNull(existing.getWorkspaceId() == null, BasicEnumDataDO::getWorkspaceId)) > 0) {
            throw new ServiceException("该枚举类型已有数据，不能修改类型编码");
        }

        // 更新枚举类型
        BasicEnumTypeDO updateObj = BeanUtils.toBean(updateReqVO, BasicEnumTypeDO.class);
        return baseMapper.updateById(updateObj);
    }

    @Override
    public int removeBasicEnumType(Collection<Long> idList) {
        for (Long id : idList) {
            BasicEnumTypeDO type = baseMapper.selectById(id);
            if (type != null && basicEnumDataMapper.selectCount(
                    Wrappers.lambdaQuery(BasicEnumDataDO.class)
                            .eq(BasicEnumDataDO::getEnumType, type.getEnumType())
                            .eq(type.getWorkspaceId() != null, BasicEnumDataDO::getWorkspaceId, type.getWorkspaceId())
                            .isNull(type.getWorkspaceId() == null, BasicEnumDataDO::getWorkspaceId)) > 0) {
                throw new ServiceException("枚举类型“" + type.getEnumName() + "”存在枚举数据，请先删除数据");
            }
        }
        for (Long id : idList) {
            BasicEnumTypeDO type = baseMapper.selectById(id);
            if (type != null) constraintReferenceGuard.checkEnum(type.getEnumType(), "GLOBAL", null);
        }
        // 批量删除枚举类型
        return baseMapper.deleteByIds(idList);
    }

    @Override
    public BasicEnumTypeDO getBasicEnumTypeById(Long id) {
        return baseMapper.selectById(id);
    }

    private void validateType(BasicEnumTypeSaveReqVO request) {
        if (!"0".equals(request.getStatus()) && !"1".equals(request.getStatus())) {
            throw new ServiceException("状态只能为正常或停用");
        }
        if (!request.getEnumType().matches("[A-Za-z][A-Za-z0-9_]*")) {
            throw new ServiceException("枚举类型须以字母开头，仅允许字母、数字和下划线");
        }
        LambdaQueryWrapper<BasicEnumTypeDO> query = Wrappers.lambdaQuery(BasicEnumTypeDO.class)
                .eq(BasicEnumTypeDO::getEnumType, request.getEnumType())
                .eq(BasicEnumTypeDO::getWorkspaceId, request.getWorkspaceId())
                .isNull(BasicEnumTypeDO::getWorkspaceId);

        if (request.getEnumId() != null) query.ne(BasicEnumTypeDO::getEnumId, request.getEnumId());
        if (baseMapper.selectCount(query) > 0) throw new ServiceException("枚举类型编码已存在");
    }

    @Override
    public List<BasicEnumTypeDO> getBasicEnumTypeList() {
        return baseMapper.selectList();
    }

    @Override
    public Map<Long, BasicEnumTypeDO> getBasicEnumTypeMap() {
        List<BasicEnumTypeDO> basicEnumTypeList = baseMapper.selectList();
        return basicEnumTypeList.stream()
                .collect(Collectors.toMap(
                        BasicEnumTypeDO::getEnumId,
                        basicEnumTypeDO -> basicEnumTypeDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }

    /**
     * 获得枚举类型列表
     *
     * @return 枚举类型列表
     */
    @Override
    public List<BasicEnumTypeRespVO> queryEnumTypeDict() {
        LambdaQueryWrapper<BasicEnumTypeDO> queryWrapper = Wrappers.lambdaQuery(BasicEnumTypeDO.class);
        List<BasicEnumTypeDO> list = super.list(queryWrapper);
        if (CollUtil.isEmpty(list)){
            return new ArrayList<>(0);
        }
        return list.stream()
                .map(item -> BeanUtils.toBean(item, BasicEnumTypeRespVO.class))
                .collect(Collectors.toList());
    }
}

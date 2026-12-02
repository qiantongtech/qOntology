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

package tech.qiantong.qontology.module.basic.service.dataType.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import tech.qiantong.qontology.module.om.api.constraint.ConstraintReferenceGuard;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.common.utils.StringUtils;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypePageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypeRespVO;
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypeSaveReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.dataType.BasicDataTypeDO;
import tech.qiantong.qontology.module.basic.dal.mapper.dataType.BasicDataTypeMapper;
import tech.qiantong.qontology.module.basic.service.dataType.IBasicDataTypeService;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据类型Service业务层处理
 *
 * @author qOntology
 * @date 2026-10-16
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class BasicDataTypeServiceImpl extends ServiceImpl<BasicDataTypeMapper, BasicDataTypeDO> implements IBasicDataTypeService {
    @Resource
    private ConstraintReferenceGuard constraintReferenceGuard;

    @Resource
    private BasicDataTypeMapper basicDataTypeMapper;

    @Override
    public PageResult<BasicDataTypeDO> getBasicDataTypePage(BasicDataTypePageReqVO pageReqVO) {
        return basicDataTypeMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createBasicDataType(BasicDataTypeSaveReqVO createReqVO) {
        LambdaQueryWrapper<BasicDataTypeDO> queryWrapper = Wrappers.lambdaQuery(BasicDataTypeDO.class)
                .eq(BasicDataTypeDO::getName, createReqVO.getName());
        if (baseMapper.selectCount(queryWrapper) > 0) {
            throw new ServiceException("当前已存在同名业务数据类型，请修改名称", 601);
        }
        BasicDataTypeDO dictType = BeanUtils.toBean(createReqVO, BasicDataTypeDO.class);
        basicDataTypeMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateBasicDataType(BasicDataTypeSaveReqVO updateReqVO) {
        // 相关校验
        LambdaQueryWrapper<BasicDataTypeDO> queryWrapper = Wrappers.lambdaQuery(BasicDataTypeDO.class)
                .eq(BasicDataTypeDO::getName, updateReqVO.getName())
                .ne(BasicDataTypeDO::getId, updateReqVO.getId());
        if (baseMapper.selectCount(queryWrapper) > 0) {
            throw new ServiceException("当前已存在同名业务数据类型，请修改名称", 601);
        }
        // 更新数据类型
        BasicDataTypeDO updateObj = BeanUtils.toBean(updateReqVO, BasicDataTypeDO.class);
        return baseMapper.updateById(updateObj);
    }

    @Override
    public int removeBasicDataType(Collection<Long> idList) {
        constraintReferenceGuard.checkBusinessTypes(idList, "GLOBAL");
        // 批量删除数据类型
        return basicDataTypeMapper.deleteBatchIds(idList);
    }

    @Override
    public BasicDataTypeDO getBasicDataTypeById(Long id) {
        return basicDataTypeMapper.selectById(id);
    }

}

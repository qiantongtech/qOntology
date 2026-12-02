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

package tech.qiantong.qontology.module.basic.dal.mapper.dataType;

import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypePageReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.dataType.BasicDataTypeDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 数据类型Mapper接口
 *
 * @author qOntology
 * @date 2026-10-16
 */
public interface BasicDataTypeMapper extends BaseMapperX<BasicDataTypeDO> {
    /** 查询可供 AI 建模使用的全局业务数据类型。 */
    List<Map<String, Object>> selectAiOptions();

    /** 查询全局业务数据类型对应的基础类型编码。 */
    Integer selectBasicTypeCode(Long businessTypeId);


    default PageResult<BasicDataTypeDO> selectPage(BasicDataTypePageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<BasicDataTypeDO>()
                .likeIfPresent(BasicDataTypeDO::getName, reqVO.getName())
                .eqIfPresent(BasicDataTypeDO::getDataType, reqVO.getDataType())
                .eqIfPresent(BasicDataTypeDO::getStatus, reqVO.getStatus())
                // 枚举详情按关联键精确查询引用方；未传入时保持原业务数据类型列表的查询范围。
                .eqIfPresent(BasicDataTypeDO::getEnumType, reqVO.getEnumType())
                .eqIfPresent(BasicDataTypeDO::getDescription, reqVO.getDescription())
                .eqIfPresent(BasicDataTypeDO::getUnit, reqVO.getUnit())
                .eqIfPresent(BasicDataTypeDO::getDecimalPlaces, reqVO.getDecimalPlaces())
                .eqIfPresent(BasicDataTypeDO::getFormat, reqVO.getFormat())
                .eqIfPresent(BasicDataTypeDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(BasicDataTypeDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}

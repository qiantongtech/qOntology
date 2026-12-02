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

package tech.qiantong.qontology.module.basic.dal.mapper.enumeration;

import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo.BasicEnumDataPageReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.enumeration.BasicEnumDataDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.apache.ibatis.annotations.Param;

/**
 * 枚举数据Mapper接口
 *
 * @author qOntology
 * @date 2026-10-10
 */
public interface BasicEnumDataMapper extends BaseMapperX<BasicEnumDataDO> {
    /** 统计全局枚举值是否存在。 */
    Integer countAiValue(@Param("enumType") String enumType, @Param("value") String value);


    default PageResult<BasicEnumDataDO> selectPage(BasicEnumDataPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("enum_code", "enum_sort", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<BasicEnumDataDO>()
                .eqIfPresent(BasicEnumDataDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(BasicEnumDataDO::getEnumSort, reqVO.getEnumSort())
                .likeIfPresent(BasicEnumDataDO::getEnumLabel, reqVO.getEnumLabel())
                .eqIfPresent(BasicEnumDataDO::getEnumValue, reqVO.getEnumValue())
                .eqIfPresent(BasicEnumDataDO::getEnumType, reqVO.getEnumType())
                .eqIfPresent(BasicEnumDataDO::getStatus, reqVO.getStatus())
                .eqIfPresent(BasicEnumDataDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(OmEnumDataDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}

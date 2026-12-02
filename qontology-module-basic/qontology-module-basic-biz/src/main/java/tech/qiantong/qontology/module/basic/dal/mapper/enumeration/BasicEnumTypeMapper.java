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

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo.BasicEnumTypePageReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.enumeration.BasicEnumTypeDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 枚举类型Mapper接口
 *
 * @author qOntology
 * @date 2026-10-10
 */
public interface BasicEnumTypeMapper extends BaseMapperX<BasicEnumTypeDO> {
    /** 查询可供 AI 建模使用的全局枚举类型。 */
    List<Map<String, Object>> selectAiOptions();


    /**
     * 批量统计指定枚举的业务数据类型引用数；结果仅包含枚举编码和引用数。
     * 调用方应传入非空编码集合，避免生成空的 IN 条件。
     */
    List<BasicEnumTypeDO> selectReferenceCounts(@Param("enumTypes") List<String> enumTypes);

    default PageResult<BasicEnumTypeDO> selectPage(BasicEnumTypePageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("enum_id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<BasicEnumTypeDO>()
                .eqIfPresent(BasicEnumTypeDO::getWorkspaceId, reqVO.getWorkspaceId())
                .likeIfPresent(BasicEnumTypeDO::getEnumName, reqVO.getEnumName())
                .eqIfPresent(BasicEnumTypeDO::getEnumType, reqVO.getEnumType())
                .eqIfPresent(BasicEnumTypeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(BasicEnumTypeDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(OmEnumTypeDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}

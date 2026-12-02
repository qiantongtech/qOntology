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

package tech.qiantong.qontology.module.basic.dal.mapper.project;

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectVersionPageReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectVersionDO;
import tech.qiantong.qontology.module.basic.dto.VersionDiffStatsCountDTO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 项目版本Mapper接口
 *
 * @author qOntology
 * @date 2026-10-12
 */
public interface BasicProjectVersionMapper extends BaseMapperX<BasicProjectVersionDO> {

    default PageResult<BasicProjectVersionDO> selectPage(BasicProjectVersionPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<BasicProjectVersionDO>()
                .eqIfPresent(BasicProjectVersionDO::getProjectId, reqVO.getProjectId())
                .likeIfPresent(BasicProjectVersionDO::getVersion, reqVO.getVersion())
                .eqIfPresent(BasicProjectVersionDO::getDescription, reqVO.getDescription())
                .eqIfPresent(BasicProjectVersionDO::getBaseVersion, reqVO.getBaseVersion())
                .eqIfPresent(BasicProjectVersionDO::getStatus, reqVO.getStatus())
                .eqIfPresent(BasicProjectVersionDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(BasicProjectVersionDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }

    /**
     * 根据版本ID一次性获取各业务表统计数据
     *
     * @param versionId 版本ID
     * @return 版本差异统计数量
     */
    VersionDiffStatsCountDTO selectVersionDiffStatsCount(@Param("versionId") Long versionId);
}

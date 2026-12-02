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

package tech.qiantong.qontology.module.app.dal.mapper.appTag;

import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagPageReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appTag.AppTagDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 知识标签Mapper接口
 *
 * @author qknow
 * @date 2025-11-13
 */
public interface AppTagMapper extends BaseMapperX<AppTagDO> {

    default PageResult<AppTagDO> selectPage(AppTagPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 从 reqVO 中获取传递的时间参数
        Map<String, Object> params = reqVO.getParams();
        String beginTimeStr = (String) params.get("beginTime");
        String endTimeStr = (String) params.get("endTime");

        LocalDateTime beginTime = null;
        LocalDateTime endTime = null;

        // 判断并转换时间格式
        if (beginTimeStr != null && !beginTimeStr.isEmpty()) {
            beginTime = LocalDateTime.parse(beginTimeStr + "T00:00:00");  // 设置为开始时刻
        }
        if (endTimeStr != null && !endTimeStr.isEmpty()) {
            endTime = LocalDateTime.parse(endTimeStr + "T23:59:59");  // 设置为结束时刻
        }
        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<AppTagDO>()
                .eqIfPresent(AppTagDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(AppTagDO::getModelId, reqVO.getModelId())
                .likeIfPresent(AppTagDO::getName, reqVO.getName())
                .eqIfPresent(AppTagDO::getDescription, reqVO.getDescription())
                .eqIfPresent(AppTagDO::getCategory, reqVO.getCategory())
                .eqIfPresent(AppTagDO::getStatus, reqVO.getStatus())
                .eqIfPresent(AppTagDO::getCreateTime, reqVO.getCreateTime())
                .likeIfPresent(AppTagDO::getCreateBy, reqVO.getCreateBy())
                // 时间范围筛选
                .geIfPresent(AppTagDO::getCreateTime, beginTime)  // startTime 大于等于
                .leIfPresent(AppTagDO::getCreateTime, endTime)    // endTime 小于等于
                .inIfPresent(AppTagDO::getId, reqVO.getIds())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(AppTagDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}

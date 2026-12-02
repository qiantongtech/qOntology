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

package tech.qiantong.qontology.module.app.dal.mapper.appTaskLog;

import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.appTaskLog.vo.AppTaskLogPageReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appTaskLog.AppTaskLogDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;
import java.util.*;

/** 抽取任务执行日志 Mapper 接口。 */
public interface AppTaskLogMapper extends BaseMapperX<AppTaskLogDO> {
    /** 查询抽取任务执行日志分页列表。 */
    default PageResult<AppTaskLogDO> selectPage(AppTaskLogPageReqVO reqVO) {
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "start_time", "end_time", "create_time"));
        return selectPage(reqVO, new LambdaQueryWrapperX<AppTaskLogDO>()
                .eqIfPresent(AppTaskLogDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(AppTaskLogDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(AppTaskLogDO::getTaskType, reqVO.getTaskType())
                .likeIfPresent(AppTaskLogDO::getTaskName, reqVO.getTaskName())
                .eqIfPresent(AppTaskLogDO::getStatus, reqVO.getStatus())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}

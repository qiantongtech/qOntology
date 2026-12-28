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

package tech.qiantong.qontology.module.app.dal.mapper.appUnstructTask;

import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTask.vo.AppUnstructTaskPageReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appUnstructTask.AppUnstructTaskDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;
import java.util.*;

/** 非结构化抽取任务 Mapper 接口。 */
public interface AppUnstructTaskMapper extends BaseMapperX<AppUnstructTaskDO> {
    /** 清空取消发布后的发布审计信息。 */
    @Update("UPDATE app_unstruct_task SET publish_time = NULL, publisher_id = NULL, publish_by = NULL WHERE id = #{id}")
    int clearPublishInfo(@Param("id") Long id);

    /** 查询非结构化抽取任务分页列表。 */
    default PageResult<AppUnstructTaskDO> selectPage(AppUnstructTaskPageReqVO reqVO) {
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "publish_time", "create_time", "update_time"));
        return selectPage(reqVO, new LambdaQueryWrapperX<AppUnstructTaskDO>()
                .eqIfPresent(AppUnstructTaskDO::getId, reqVO.getId())
                .eqIfPresent(AppUnstructTaskDO::getWorkspaceId, reqVO.getWorkspaceId())
                .likeIfPresent(AppUnstructTaskDO::getName, reqVO.getName())
                .likeIfPresent(AppUnstructTaskDO::getTtlFileName, reqVO.getTtlFileName())
                .eqIfPresent(AppUnstructTaskDO::getStatus, reqVO.getStatus())
                .eqIfPresent(AppUnstructTaskDO::getPublishStatus, reqVO.getPublishStatus())
                .betweenIfPresent(AppUnstructTaskDO::getCreateTime, reqVO.getParamByKey("beginCreateTime"), reqVO.getParamByKey("endCreateTime"))
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
    /** 选择性更新任务执行状态。 */
    @Update("<script>UPDATE app_unstruct_task <set><if test='updaterId != null'>updater_id=#{updaterId},update_by=#{updateBy},</if><if test='status != null'>status=#{status},</if><if test='lastExecuteTime != null'>last_execute_time=#{lastExecuteTime},</if><if test='executeDuration != null'>execute_duration=#{executeDuration},</if></set> WHERE id=#{id}</script>")
    int updateAppUnstructTask(AppUnstructTaskDO taskDO);
}

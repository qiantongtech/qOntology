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

package tech.qiantong.qontology.module.app.dal.mapper.appStructTask;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.data.neo4j.repository.query.Query;
import tech.qiantong.qontology.module.app.dal.dataobject.appStructTask.AppStructTaskDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qontology.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qontology.module.app.controller.admin.appStructTask.vo.AppStructTaskPageReqVO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

import jakarta.websocket.server.PathParam;

/**
 * 结构化抽取任务Mapper接口
 *
 * @author qknow
 * @date 2025-02-25
 */
public interface AppStructTaskMapper extends BaseMapperX<AppStructTaskDO> {

    /** 清空取消发布后的发布审计信息。 */
    @Update("UPDATE app_struct_task SET publish_time = NULL, publisher_id = NULL, publish_by = NULL WHERE id = #{id}")
    int clearPublishInfo(@Param("id") Long id);

    /** 按查询条件分页获取映射或任务列表。 */
    default PageResult<AppStructTaskDO> selectPage(AppStructTaskPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "publish_time","create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<AppStructTaskDO>()
                .eqIfPresent(AppStructTaskDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(AppStructTaskDO::getId, reqVO.getId())
                .likeIfPresent(AppStructTaskDO::getName, reqVO.getName())
                .eqIfPresent(AppStructTaskDO::getStatus, reqVO.getStatus())
                .eqIfPresent(AppStructTaskDO::getPublishStatus, reqVO.getPublishStatus())
                .eqIfPresent(AppStructTaskDO::getPublishTime, reqVO.getPublishTime())
                .eqIfPresent(AppStructTaskDO::getPublisherId, reqVO.getPublisherId())
                .eqIfPresent(AppStructTaskDO::getPublishBy, reqVO.getPublishBy())
                .eqIfPresent(AppStructTaskDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfPresent(AppStructTaskDO::getDatasourceName, reqVO.getDatasourceName())
                .eqIfPresent(AppStructTaskDO::getCreateTime, reqVO.getCreateTime())
                .betweenIfPresent(AppStructTaskDO::getCreateTime, reqVO.getParamByKey("beginCreateTime"), reqVO.getParamByKey("endCreateTime"))
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(AppStructTaskDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }

}


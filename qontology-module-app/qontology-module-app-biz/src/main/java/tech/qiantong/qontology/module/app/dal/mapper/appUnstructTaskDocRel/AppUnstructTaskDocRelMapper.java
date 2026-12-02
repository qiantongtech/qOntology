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

package tech.qiantong.qontology.module.app.dal.mapper.appUnstructTaskDocRel;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTaskDocRel.vo.AppUnstructTaskDocRelPageReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appUnstructTaskDocRel.AppUnstructTaskDocRelDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;
import java.util.*;

/** 任务文件关联 Mapper 接口。 */
public interface AppUnstructTaskDocRelMapper extends BaseMapperX<AppUnstructTaskDocRelDO> {
    /** 物理删除指定任务的旧文件关联，释放任务-文件唯一键。 */
    @Delete("DELETE FROM app_unstruct_task_doc_rel WHERE task_id = #{taskId}")
    int deleteByTaskId(@Param("taskId") Long taskId);

    /** 查询任务文件关联分页列表。 */
    default PageResult<AppUnstructTaskDocRelDO> selectPage(AppUnstructTaskDocRelPageReqVO reqVO) {
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
        return selectPage(reqVO, new LambdaQueryWrapperX<AppUnstructTaskDocRelDO>()
                .eqIfPresent(AppUnstructTaskDocRelDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(AppUnstructTaskDocRelDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(AppUnstructTaskDocRelDO::getDocId, reqVO.getDocId())
                .likeIfPresent(AppUnstructTaskDocRelDO::getDocName, reqVO.getDocName())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}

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

package tech.qiantong.qontology.module.app.dal.mapper.appUnstructTaskText;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTaskText.vo.AppUnstructTaskTextPageReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appUnstructTaskText.AppUnstructTaskTextDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;
import java.util.*;

/** 任务文件段落关联 Mapper 接口。 */
public interface AppUnstructTaskTextMapper extends BaseMapperX<AppUnstructTaskTextDO> {
    /** 查询任务文件段落关联分页列表。 */
    default PageResult<AppUnstructTaskTextDO> selectPage(AppUnstructTaskTextPageReqVO reqVO) {
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
        return selectPage(reqVO, new LambdaQueryWrapperX<AppUnstructTaskTextDO>()
                .eqIfPresent(AppUnstructTaskTextDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(AppUnstructTaskTextDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(AppUnstructTaskTextDO::getDocId, reqVO.getDocId())
                .eqIfPresent(AppUnstructTaskTextDO::getParagraphIndex, reqVO.getParagraphIndex())
                .likeIfPresent(AppUnstructTaskTextDO::getText, reqVO.getText())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
    /** 根据任务 ID 删除旧的段落数据。 */
    @Delete("DELETE FROM app_unstruct_task_text WHERE task_id=#{taskId}")
    int deleteByTaskId(@Param("taskId") Long taskId);
}

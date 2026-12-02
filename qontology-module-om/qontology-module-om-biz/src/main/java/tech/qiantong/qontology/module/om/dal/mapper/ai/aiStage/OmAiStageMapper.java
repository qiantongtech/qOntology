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

package tech.qiantong.qontology.module.om.dal.mapper.ai.aiStage;

import java.util.Set;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiStage.vo.OmAiStagePageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiStage.OmAiStageDO;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/** AI解析阶段记录 Mapper 接口。 */
public interface OmAiStageMapper extends BaseMapperX<OmAiStageDO> {
    /** 根据分页条件查询AI解析阶段记录。 */
    default PageResult<OmAiStageDO> selectPage(OmAiStagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OmAiStageDO>()
                .eqIfPresent(OmAiStageDO::getId, reqVO.getId())
                .eqIfPresent(OmAiStageDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(OmAiStageDO::getStatus, reqVO.getStatus())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), Set.of("id", "create_time", "update_time")));
    }
}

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

package tech.qiantong.qontology.module.om.dal.mapper.ai.aiEvidence;

import java.util.List;
import java.util.Set;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiEvidence.vo.OmAiEvidencePageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiEvidence.OmAiEvidenceDO;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/** AI解析来源证据 Mapper 接口。 */
public interface OmAiEvidenceMapper extends BaseMapperX<OmAiEvidenceDO> {
    /** 查询指定证据编号对应的原文内容。 */
    List<String> selectContents(@Param("taskId") Long taskId,
                                @Param("evidenceIds") List<Long> evidenceIds);

    /** 根据分页条件查询AI解析来源证据。 */
    default PageResult<OmAiEvidenceDO> selectPage(OmAiEvidencePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OmAiEvidenceDO>()
                .eqIfPresent(OmAiEvidenceDO::getId, reqVO.getId())
                .eqIfPresent(OmAiEvidenceDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(OmAiEvidenceDO::getFileId, reqVO.getFileId())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), Set.of("id", "create_time", "update_time")));
    }
}

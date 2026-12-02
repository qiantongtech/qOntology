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

package tech.qiantong.qontology.module.om.dal.mapper.ai.aiDataEvidence;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiDataEvidence.vo.OmAiDataEvidencePageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiDataEvidence.OmAiDataEvidenceDO;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/** AI候选数据证据关联 Mapper 接口。 */
public interface OmAiDataEvidenceMapper extends BaseMapperX<OmAiDataEvidenceDO> {
    /** 查询候选数据关联的原始证据和文件信息。 */
    List<Map<String, Object>> selectEvidence(@Param("dataType") String dataType,
                                             @Param("dataId") Long dataId);

    /** 新增候选数据与证据关联，重复关联直接忽略。 */
    int insertOrIgnore(OmAiDataEvidenceDO link);

    /** 根据分页条件查询AI候选数据证据关联。 */
    default PageResult<OmAiDataEvidenceDO> selectPage(OmAiDataEvidencePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OmAiDataEvidenceDO>()
                .eqIfPresent(OmAiDataEvidenceDO::getId, reqVO.getId())
                .eqIfPresent(OmAiDataEvidenceDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(OmAiDataEvidenceDO::getDataType, reqVO.getDataType())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), Set.of("id", "create_time", "update_time")));
    }
}

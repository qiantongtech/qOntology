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

package tech.qiantong.qontology.module.om.dal.mapper.ai.aiRelationTarget;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiRelationTarget.vo.OmAiRelationTargetPageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiRelationTarget.OmAiRelationTargetDO;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/** AI候选关系目标关联 Mapper 接口。 */
public interface OmAiRelationTargetMapper extends BaseMapperX<OmAiRelationTargetDO> {
    /** 查询关系候选关联的建模目标。 */
    List<Map<String, Object>> selectTargets(Long relationCandidateId);

    /** 查询关系候选关联的建模目标编号。 */
    List<Long> selectTargetIds(Long relationCandidateId);

    /** 批量新增关系候选与建模目标关联。 */
    int insertBatch(@Param("taskId") Long taskId,
                    @Param("relationCandidateId") Long relationCandidateId,
                    @Param("targetIds") List<Long> targetIds);

    /** 新增关系候选与建模目标关联，重复关联直接忽略。 */
    int insertOrIgnore(OmAiRelationTargetDO link);

    /** 根据分页条件查询AI候选关系目标关联。 */
    default PageResult<OmAiRelationTargetDO> selectPage(OmAiRelationTargetPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OmAiRelationTargetDO>()
                .eqIfPresent(OmAiRelationTargetDO::getId, reqVO.getId())
                .eqIfPresent(OmAiRelationTargetDO::getTaskId, reqVO.getTaskId())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), Set.of("id", "create_time", "update_time")));
    }
}

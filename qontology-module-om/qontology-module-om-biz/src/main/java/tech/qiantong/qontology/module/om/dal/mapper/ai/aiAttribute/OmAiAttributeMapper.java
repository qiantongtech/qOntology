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

package tech.qiantong.qontology.module.om.dal.mapper.ai.aiAttribute;

import java.util.List;
import java.util.Map;
import java.util.Set;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiAttribute.vo.OmAiAttributePageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiAttribute.OmAiAttributeDO;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/** AI候选对象类型属性 Mapper 接口。 */
public interface OmAiAttributeMapper extends BaseMapperX<OmAiAttributeDO> {
    /**
     * 仅更新采纳结果和审计字段，保留候选属性的数据类型配置。
     *
     * @param candidate 包含主键和采纳结果的候选属性
     * @return 更新行数
     */
    int updateAdoptStatus(@Param(Constants.ENTITY) OmAiAttributeDO candidate);

    /** 查询任务下的候选属性索引。 */
    List<Map<String, Object>> selectCandidateIndex(Long taskId);

    /** 查询指定对象类型下的候选属性。 */
    List<Map<String, Object>> selectByObjectCandidate(@Param("taskId") Long taskId,
                                                      @Param("objectCandidateId") Long objectCandidateId);

    /** 查询指定候选属性的权威类型配置。 */
    Map<String, Object> selectTypeConfiguration(@Param("taskId") Long taskId,
                                                @Param("attributeCandidateId") Long attributeCandidateId);

    /** 根据分页条件查询AI候选对象类型属性。 */
    default PageResult<OmAiAttributeDO> selectPage(OmAiAttributePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OmAiAttributeDO>()
                .eqIfPresent(OmAiAttributeDO::getId, reqVO.getId())
                .eqIfPresent(OmAiAttributeDO::getTaskId, reqVO.getTaskId())
                .likeIfPresent(OmAiAttributeDO::getName, reqVO.getName())
                .eqIfPresent(OmAiAttributeDO::getTypeCategory, reqVO.getTypeCategory())
                .eqIfPresent(OmAiAttributeDO::getAdoptStatus, reqVO.getAdoptStatus())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), Set.of("id", "create_time", "update_time"))
                .orderByDesc(reqVO.getOrderByColumn() == null || reqVO.getOrderByColumn().isBlank(),
                        OmAiAttributeDO::getCreateTime, OmAiAttributeDO::getId));
    }
}

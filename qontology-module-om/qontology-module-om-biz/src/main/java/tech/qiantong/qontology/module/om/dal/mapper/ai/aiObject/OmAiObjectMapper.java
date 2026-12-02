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

package tech.qiantong.qontology.module.om.dal.mapper.ai.aiObject;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiObject.vo.OmAiObjectPageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiObject.OmAiObjectDO;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/** AI候选对象类型 Mapper 接口。 */
public interface OmAiObjectMapper extends BaseMapperX<OmAiObjectDO> {
    /** 查询任务下的候选对象类型索引。 */
    List<Map<String, Object>> selectCandidateIndex(Long taskId);

    @Select("SELECT COALESCE(MAX(order_num), 0) FROM om_ai_object WHERE task_id = #{taskId} AND del_flag = 0")
    Long selectMaxOrderNum(Long taskId);

    /** 根据分页条件查询AI候选对象类型。 */
    default PageResult<OmAiObjectDO> selectPage(OmAiObjectPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OmAiObjectDO>()
                .eqIfPresent(OmAiObjectDO::getId, reqVO.getId())
                .eqIfPresent(OmAiObjectDO::getTaskId, reqVO.getTaskId())
                .likeIfPresent(OmAiObjectDO::getName, reqVO.getName())
                .eqIfPresent(OmAiObjectDO::getAdoptStatus, reqVO.getAdoptStatus())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), Set.of("id", "order_num", "create_time", "update_time"))
                .orderByAsc(reqVO.getOrderByColumn() == null || reqVO.getOrderByColumn().isBlank(),
                        OmAiObjectDO::getOrderNum, OmAiObjectDO::getId));
    }
}

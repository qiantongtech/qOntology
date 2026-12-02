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

package tech.qiantong.qontology.module.om.dal.mapper.ai.aiEnumData;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiEnumData.vo.OmAiEnumDataPageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiEnumData.OmAiEnumDataDO;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/** AI候选枚举数据 Mapper 接口。 */
public interface OmAiEnumDataMapper extends BaseMapperX<OmAiEnumDataDO> {
    /** 查询任务下的候选枚举数据索引。 */
    List<Map<String, Object>> selectCandidateIndex(Long taskId);

    /** 统计候选枚举值是否存在。 */
    Integer countCandidateValue(@Param("taskId") Long taskId,
                                @Param("enumType") String enumType,
                                @Param("value") String value);

    /** 查询枚举类型下尚未采纳的枚举数据。 */
    List<Map<String, Object>> selectPendingByEnumType(@Param("enumTypeId") Long enumTypeId,
                                                      @Param("adoptedStatus") Integer adoptedStatus);

    /** 根据分页条件查询AI候选枚举数据。 */
    default PageResult<OmAiEnumDataDO> selectPage(OmAiEnumDataPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OmAiEnumDataDO>()
                .eqIfPresent(OmAiEnumDataDO::getId, reqVO.getId())
                .eqIfPresent(OmAiEnumDataDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(OmAiEnumDataDO::getEnumTypeId, reqVO.getEnumTypeId())
                .likeIfPresent(OmAiEnumDataDO::getEnumLabel, reqVO.getEnumLabel())
                .eqIfPresent(OmAiEnumDataDO::getStatus, reqVO.getStatus())
                .eqIfPresent(OmAiEnumDataDO::getAdoptStatus, reqVO.getAdoptStatus())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(),
                        Set.of("id", "enum_sort", "create_time", "update_time"))
                .orderByDesc(reqVO.getOrderByColumn() == null || reqVO.getOrderByColumn().isBlank(),
                        OmAiEnumDataDO::getCreateTime, OmAiEnumDataDO::getId));
    }
}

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

package tech.qiantong.qontology.module.om.dal.mapper.enumeration;

import com.github.yulichang.base.MPJBaseMapper;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypePageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.enumeration.OmEnumTypeDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 枚举类型Mapper接口
 *
 * @author qOntology
 * @date 2026-10-10
 */
public interface OmEnumTypeMapper extends BaseMapperX<OmEnumTypeDO> {
    /** 统计任务所属版本下指定编码的枚举类型。 */
    Integer countTaskEnumType(@Param("taskId") Long taskId, @Param("enumType") String enumType);
    /** 查询当前版本可供 AI 建模使用的枚举类型。 */
    List<Map<String, Object>> selectAiOptions(Long versionId);

    /**
     * 按请求条件分页查询枚举类型
     *
     * @param reqVO 分页查询条件
     * @return 分页查询结果
     */
    default PageResult<OmEnumTypeDO> selectPage(OmEnumTypePageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("enum_id", "create_time", "update_time"));
        // 构造动态查询条件
        return selectPage(
            reqVO,
            new LambdaQueryWrapperX<OmEnumTypeDO>()
                .eqIfPresent(OmEnumTypeDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(OmEnumTypeDO::getVersionId, reqVO.getVersionId())
                .likeIfPresent(OmEnumTypeDO::getEnumName, reqVO.getEnumName())
                .eqIfPresent(OmEnumTypeDO::getEnumType, reqVO.getEnumType())
                .eqIfPresent(OmEnumTypeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(OmEnumTypeDO::getCreateTime, reqVO.getCreateTime())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns)
        );
    }
}

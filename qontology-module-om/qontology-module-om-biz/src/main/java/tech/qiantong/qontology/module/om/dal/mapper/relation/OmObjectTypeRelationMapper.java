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

package tech.qiantong.qontology.module.om.dal.mapper.relation;

import java.util.Collection;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.relation.vo.OmObjectTypeRelationPageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.relation.OmObjectTypeRelationDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 对象类型关系 Mapper 接口
 *
 * @author qOntology
 * @date 2026-10-13
 */
public interface OmObjectTypeRelationMapper extends BaseMapperX<OmObjectTypeRelationDO> {
    /**
     * 按请求条件分页查询对象关系
     *
     * @param request 业务请求参数
     * @return 分页查询结果
     */
    default PageResult<OmObjectTypeRelationDO> selectPage(OmObjectTypeRelationPageReqVO request) {
        return selectPageWithLinkedIds(request, null);
    }

    /**
     * 结合已关联元素 ID 查询对象关系，保留版本、筛选和排序条件
     *
     * @param request 业务请求参数
     * @param linkedIds 已关联的元素 ID 集合
     * @return 分页查询结果
     */
    default PageResult<OmObjectTypeRelationDO> selectPageWithLinkedIds(
        OmObjectTypeRelationPageReqVO request,
        Collection<Long> linkedIds
    ) {
        if (linkedIds != null && linkedIds.isEmpty()) return PageResult.empty();
        LambdaQueryWrapperX<OmObjectTypeRelationDO> query = new LambdaQueryWrapperX<OmObjectTypeRelationDO>()
            .eq(OmObjectTypeRelationDO::getWorkspaceId, request.getWorkspaceId())
            .eqIfPresent(OmObjectTypeRelationDO::getVersionId, request.getVersionId())
            .likeIfPresent(OmObjectTypeRelationDO::getName, request.getName())
            .eqIfPresent(OmObjectTypeRelationDO::getReversibleFlag, request.getReversibleFlag())
            .eq(OmObjectTypeRelationDO::getValidFlag, true);
        query.in(linkedIds != null, OmObjectTypeRelationDO::getId, linkedIds);
        boolean ascending = !"desc".equalsIgnoreCase(request.getIsAsc());
        if ("id".equals(request.getOrderByColumn())) {
            query.orderBy(true, ascending, OmObjectTypeRelationDO::getId);
        } else if (
            "createTime".equals(request.getOrderByColumn()) || "create_time".equals(request.getOrderByColumn())
        ) {
            query
                .orderBy(true, ascending, OmObjectTypeRelationDO::getCreateTime)
                .orderByDesc(OmObjectTypeRelationDO::getId);
        } else {
            query.orderByDesc(OmObjectTypeRelationDO::getCreateTime).orderByDesc(OmObjectTypeRelationDO::getId);
        }
        return selectPage(request, query);
    }
}

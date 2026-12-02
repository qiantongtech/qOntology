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

package tech.qiantong.qontology.module.om.dal.mapper.object;

import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypeAttributePageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeAttributeDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 对象类型属性 Mapper 接口
 *
 * @author qOntology
 * @date 2026-10-13
 */
public interface OmObjectTypeAttributeMapper extends BaseMapperX<OmObjectTypeAttributeDO> {
    /**
     * 按请求条件分页查询对象类型属性
     *
     * @param request 业务请求参数
     * @return 分页查询结果
     */
    default PageResult<OmObjectTypeAttributeDO> selectPage(OmObjectTypeAttributePageReqVO request) {
        LambdaQueryWrapperX<OmObjectTypeAttributeDO> query = new LambdaQueryWrapperX<OmObjectTypeAttributeDO>()
            .eq(OmObjectTypeAttributeDO::getWorkspaceId, request.getWorkspaceId())
            .eq(OmObjectTypeAttributeDO::getObjectTypeId, request.getObjectTypeId())
            .likeIfPresent(OmObjectTypeAttributeDO::getName, request.getName())
            .eqIfPresent(OmObjectTypeAttributeDO::getTypeCategory, request.getTypeCategory());
        boolean ascending = !"desc".equalsIgnoreCase(request.getIsAsc());
        // 仅允许按编号或创建时间排序；同一创建时间以编号保证分页顺序稳定
        if ("createTime".equals(request.getOrderByColumn()) || "create_time".equals(request.getOrderByColumn())) {
            query
                .orderBy(true, ascending, OmObjectTypeAttributeDO::getCreateTime)
                .orderByDesc(OmObjectTypeAttributeDO::getId);
        } else if ("id".equals(request.getOrderByColumn())) {
            query.orderBy(true, ascending, OmObjectTypeAttributeDO::getId);
        } else {
            query.orderByDesc(OmObjectTypeAttributeDO::getCreateTime).orderByDesc(OmObjectTypeAttributeDO::getId);
        }
        if (request.getVersionId() != null) {
            query.eq(OmObjectTypeAttributeDO::getVersionId, request.getVersionId());
        }
        return selectPage(request, query);
    }
}

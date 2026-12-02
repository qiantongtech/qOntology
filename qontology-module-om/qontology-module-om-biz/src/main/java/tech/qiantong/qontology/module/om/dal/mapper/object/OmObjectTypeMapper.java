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

import java.util.Collection;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypePageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 对象类型Mapper接口
 *
 * @author qOntology
 * @date 2026-10-12
 */
public interface OmObjectTypeMapper extends BaseMapperX<OmObjectTypeDO> {
    /**
     * 按请求条件分页查询对象类型
     *
     * @param reqVO 分页查询条件
     * @return 分页查询结果
     */
    default PageResult<OmObjectTypeDO> selectPage(OmObjectTypePageReqVO reqVO) {
        return selectPageWithLinkedIds(reqVO, null);
    }

    /**
     * 结合已关联元素 ID 查询对象类型，保留版本、筛选和排序条件
     *
     * @param reqVO 分页查询条件
     * @param linkedIds 已关联的元素 ID 集合
     * @return 分页查询结果
     */
    default PageResult<OmObjectTypeDO> selectPageWithLinkedIds(
        OmObjectTypePageReqVO reqVO,
        Collection<Long> linkedIds
    ) {
        if (linkedIds != null && linkedIds.isEmpty()) return PageResult.empty();
        // 构造动态查询条件
        return selectPage(
            reqVO,
            new LambdaQueryWrapperX<OmObjectTypeDO>()
                .eqIfPresent(OmObjectTypeDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(OmObjectTypeDO::getVersionId, reqVO.getVersionId())
                .likeIfPresent(OmObjectTypeDO::getName, reqVO.getName())
                .eqIfPresent(OmObjectTypeDO::getDescription, reqVO.getDescription())
                .eqIfPresent(OmObjectTypeDO::getParentId, reqVO.getParentId())
                .eqIfPresent(OmObjectTypeDO::getAncestors, reqVO.getAncestors())
                .eqIfPresent(OmObjectTypeDO::getOrderNum, reqVO.getOrderNum())
                .eqIfPresent(OmObjectTypeDO::getCreateTime, reqVO.getCreateTime())
                .eq(OmObjectTypeDO::getValidFlag, true)
                .in(linkedIds != null, OmObjectTypeDO::getId, linkedIds)
                .orderByAsc(OmObjectTypeDO::getOrderNum)
                .orderByAsc(OmObjectTypeDO::getId)
        );
    }
}

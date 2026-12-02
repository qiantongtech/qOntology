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

package tech.qiantong.qontology.module.om.dal.mapper.term;

import com.github.yulichang.base.MPJBaseMapper;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.term.vo.OmTermPageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.term.OmTermDO;
import tech.qiantong.qontology.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qontology.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 术语Mapper接口
 *
 * @author qOntology
 * @date 2026-10-10
 */
public interface OmTermMapper extends BaseMapperX<OmTermDO> {
    /**
     * 按请求条件分页查询术语
     *
     * @param reqVO 分页查询条件
     * @return 分页查询结果
     */
    default PageResult<OmTermDO> selectPage(OmTermPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
        // 构造动态查询条件
        return selectPage(
            reqVO,
            new LambdaQueryWrapperX<OmTermDO>()
                .eqIfPresent(OmTermDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(OmTermDO::getVersionId, reqVO.getVersionId())
                .eqIfPresent(OmTermDO::getStatus, reqVO.getStatus())
                .likeIfPresent(OmTermDO::getStdName, reqVO.getStdName())
                .likeIfPresent(OmTermDO::getEnName, reqVO.getEnName())
                .eqIfPresent(OmTermDO::getAlias, reqVO.getAlias())
                .eqIfPresent(OmTermDO::getAbbr, reqVO.getAbbr())
                .eqIfPresent(OmTermDO::getSource, reqVO.getSource())
                .eqIfPresent(OmTermDO::getDescription, reqVO.getDescription())
                .eqIfPresent(OmTermDO::getCreateTime, reqVO.getCreateTime())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns)
        );
    }
}

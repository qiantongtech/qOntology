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

package tech.qiantong.qontology.module.om.service.relation;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.relation.vo.OmObjectTypeRelationPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.relation.vo.OmObjectTypeRelationSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.relation.OmObjectTypeRelationDO;

/**
 * 对象类型关系 Service 接口
 *
 * @author qOntology
 * @date 2026-10-13
 */
public interface IOmObjectTypeRelationService extends IService<OmObjectTypeRelationDO> {

    /**
     * 获得对象类型关系分页列表
     *
     * @param request 分页请求
     * @return 对象类型关系分页列表
     */
    PageResult<OmObjectTypeRelationDO> getOmObjectTypeRelationPage(OmObjectTypeRelationPageReqVO request);

    /**
     * 获得对象类型关系详情
     *
     * @param id 关系编号
     * @param workspaceId 工作区编号
     * @return 对象类型关系
     */
    OmObjectTypeRelationDO getOmObjectTypeRelationById(Long id, Long workspaceId);

    /**
     * 创建对象类型关系
     *
     * @param request 关系信息
     * @return 关系编号
     */
    Long createOmObjectTypeRelation(OmObjectTypeRelationSaveReqVO request);

    /**
     * 更新对象类型关系
     *
     * @param request 关系信息
     * @return 影响行数
     */
    int updateOmObjectTypeRelation(OmObjectTypeRelationSaveReqVO request);

    /**
     * 删除对象类型关系
     *
     * @param idList 关系编号集合
     * @param workspaceId 工作区编号
     * @return 影响行数
     */
    int removeOmObjectTypeRelation(Collection<Long> idList, Long workspaceId);

    /**
     * 批量校验对象类型关系是否可删除，返回编号到不可删除原因的映射（仅包含不可删除项）。
     *
     * @param idList 待校验的关系编号集合
     * @param workspaceId 工作区编号
     * @return 编号到不可删除原因的映射
     */
    Map<Long, String> checkDeletable(Collection<Long> idList, Long workspaceId);

    /**
     * 获得关系起点、终点的对象类型候选列表
     *
     * @param workspaceId 工作区编号
     * @param versionId 版本编号，可为空
     * @return 对象类型列表
     */
    List<OmObjectTypeDO> getObjectTypeOptions(Long workspaceId, Long versionId);

    /**
     * 批量统计对象类型的关系数量，自关联仅计一次
     *
     * @param objectTypeIds 对象类型编号集合
     * @return 对象类型编号与关系数量的映射
     */
    Map<Long, Long> getOmObjectTypeRelationCounts(Collection<Long> objectTypeIds);
}

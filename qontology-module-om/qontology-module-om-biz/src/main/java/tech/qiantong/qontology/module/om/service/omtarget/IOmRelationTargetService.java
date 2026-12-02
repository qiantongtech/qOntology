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

package tech.qiantong.qontology.module.om.service.omtarget;

import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetPageReqVO;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypeTargetRespVO;
import tech.qiantong.qontology.module.om.dal.dataobject.relation.OmObjectTypeRelationDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmRelationTargetDO;

/**
 * 对象类型关系与建模目标关联 Service 接口
 *
 * @author qOntology
 * @date 2026-10-13
 */
public interface IOmRelationTargetService extends IService<OmRelationTargetDO> {
    /** 查询关系已关联的建模目标。 */
    List<OmObjectTypeTargetRespVO> getTargets(Long relationId, Long workspaceId);

    /** 分页查询关系已关联的建模目标。 */
    PageResult<OmObjectTypeTargetRespVO> getTargetsPage(Long relationId, Long workspaceId, OmTargetPageReqVO request);

    /** 在关系保存事务内按差异同步关联。 */
    void saveTargets(OmObjectTypeRelationDO relation, List<Long> targetIds);

    /** 删除关系时清理关联。 */
    void removeByRelations(Collection<Long> relationIds, Long workspaceId);

    /** 查询建模目标关联的真实关系列表。 */
    List<OmObjectTypeRelationDO> getRelations(Long targetId, Long workspaceId);
}

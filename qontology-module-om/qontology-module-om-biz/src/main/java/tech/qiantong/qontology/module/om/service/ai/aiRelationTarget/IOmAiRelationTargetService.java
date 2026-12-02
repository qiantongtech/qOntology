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

package tech.qiantong.qontology.module.om.service.ai.aiRelationTarget;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiRelationTarget.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiRelationTarget.OmAiRelationTargetDO;
import tech.qiantong.qontology.core.page.PageResult;

/** AI候选关系目标关联 Service 接口。 */
public interface IOmAiRelationTargetService extends IService<OmAiRelationTargetDO> {
    /**
     * 获得AI候选关系目标关联分页列表。
     *
     * @param pageReqVO 分页查询参数
     * @return AI候选关系目标关联分页列表
     */
    PageResult<OmAiRelationTargetDO> getOmAiRelationTargetPage(OmAiRelationTargetPageReqVO pageReqVO);

    /**
     * 创建AI候选关系目标关联。
     *
     * @param createReqVO 创建参数
     * @return 新增记录编号
     */
    Long createOmAiRelationTarget(OmAiRelationTargetSaveReqVO createReqVO);

    /**
     * 更新AI候选关系目标关联。
     *
     * @param updateReqVO 更新参数
     * @return 更新记录数
     */
    int updateOmAiRelationTarget(OmAiRelationTargetSaveReqVO updateReqVO);

    /**
     * 批量删除AI候选关系目标关联。
     *
     * @param idList 记录编号集合
     * @return 删除记录数
     */
    int removeOmAiRelationTarget(Collection<Long> idList);

    /**
     * 获得AI候选关系目标关联详情。
     *
     * @param id 记录编号
     * @return AI候选关系目标关联
     */
    OmAiRelationTargetDO getOmAiRelationTargetById(Long id);
}

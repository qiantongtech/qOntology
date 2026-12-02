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

package tech.qiantong.qontology.module.om.service.ai.aiEnumType;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiEnumType.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiEnumType.OmAiEnumTypeDO;
import tech.qiantong.qontology.core.page.PageResult;

/** AI候选枚举类型 Service 接口。 */
public interface IOmAiEnumTypeService extends IService<OmAiEnumTypeDO> {
    /**
     * 获得AI候选枚举类型分页列表。
     *
     * @param pageReqVO 分页查询参数
     * @return AI候选枚举类型分页列表
     */
    PageResult<OmAiEnumTypeDO> getOmAiEnumTypePage(OmAiEnumTypePageReqVO pageReqVO);

    /**
     * 创建AI候选枚举类型。
     *
     * @param createReqVO 创建参数
     * @return 新增记录编号
     */
    Long createOmAiEnumType(OmAiEnumTypeSaveReqVO createReqVO);

    /**
     * 更新AI候选枚举类型。
     *
     * @param updateReqVO 更新参数
     * @return 更新记录数
     */
    int updateOmAiEnumType(OmAiEnumTypeSaveReqVO updateReqVO);

    /**
     * 批量删除AI候选枚举类型。
     *
     * @param idList 记录编号集合
     * @return 删除记录数
     */
    int removeOmAiEnumType(Collection<Long> idList);

    /**
     * 获得AI候选枚举类型详情。
     *
     * @param id 记录编号
     * @return AI候选枚举类型
     */
    OmAiEnumTypeDO getOmAiEnumTypeById(Long id);
}

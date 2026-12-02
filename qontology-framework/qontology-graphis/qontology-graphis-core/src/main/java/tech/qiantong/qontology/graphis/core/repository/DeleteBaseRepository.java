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

package tech.qiantong.qontology.graphis.core.repository;

import tech.qiantong.qontology.core.domain.AjaxResult;

import java.util.Collection;

/**
 * 抽象基础仓库
 *
 * @author wang
 */
public interface DeleteBaseRepository<T, ID> {
    /**
     * 删除实体
     */
    void deleteEntityById(ID id);

    /**
     * 批量删除实体
     */
    void deleteEntityByIds(Collection<ID> idList);

    /**
     * 删除关系
     */
    void deleteRelationshipById(ID id);

    /**
     * 批量删除关系
     */
    void deleteRelationshipByIds(Collection<ID> idList);

    /**
     * 删除实体属性
     */
    void deleteEntityAttributeById(ID id, String attributeName);

    /**
     * 根据任务id删除之前的抽取结果 非结构化抽取
     *
     * @param taskId
     * @return
     */
    public AjaxResult deleteExtUnStruck(Long taskId);

    /**
     * 根据任务id删除之前的抽取结果 结构化抽取
     *
     * @param taskId
     * @return
     */
    public AjaxResult deleteExtStruck(Long taskId);

}

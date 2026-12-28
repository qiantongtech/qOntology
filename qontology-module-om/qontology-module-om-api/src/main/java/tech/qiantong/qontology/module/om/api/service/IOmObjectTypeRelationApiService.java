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

package tech.qiantong.qontology.module.om.api.service;

import java.util.Collection;
import java.util.Set;

/**
 * 向应用模块提供本体关系方向。
 *
 * @author qOntology
 * @since 2026-12-28
 */
public interface IOmObjectTypeRelationApiService {

    /**
     * 查询指定工作区和版本中有效的关系定义。
     *
     * @param workspaceId 工作区 ID
     * @param versionId 本体版本 ID
     * @param names 关系名称集合
     * @return 关系名及其有方向的起止类型
     */
    Set<RelationDirection> listDirections(Long workspaceId, Long versionId, Collection<String> names);

    /** 本体定义的正向关系。 */
    record RelationDirection(String name, Long startTypeId, Long endTypeId) {}
}

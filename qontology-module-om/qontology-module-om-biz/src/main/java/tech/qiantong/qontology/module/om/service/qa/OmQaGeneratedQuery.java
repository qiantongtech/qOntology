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

package tech.qiantong.qontology.module.om.service.qa;

import java.util.List;

/** 大模型生成并通过校验的只读 Neo4j 查询。 */
public record OmQaGeneratedQuery(String cypher, List<Long> usedElementIds, String explanation) {

    /**
     * 限制证据编号规模并移除空值。
     *
     * @param cypher         Cypher 查询
     * @param usedElementIds 实际使用的本体元素编号
     * @param explanation    查询思路
     * @return 规范化查询结果
     */
    public OmQaGeneratedQuery {
        usedElementIds = usedElementIds == null ? List.of() : usedElementIds.stream()
                .filter(java.util.Objects::nonNull).distinct().limit(100).toList();
        explanation = explanation == null ? "" : explanation;
    }
}

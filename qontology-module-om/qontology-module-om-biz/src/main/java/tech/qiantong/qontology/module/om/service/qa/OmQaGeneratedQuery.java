/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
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

/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.om.service.qa;

import java.util.List;

/** 双路向量召回及层级扩展后提供给查询生成的上下文。 */
public record OmQaContext(Long projectId, Long versionId, String versionName,
                          List<Element> targets, List<Element> objectTypes,
                          List<Element> attributes, List<Element> relations,
                          double directScore, boolean targetBridged) {

    /** 可审计的本体上下文元素。 */
    public record Element(Long id, String name, String description, String parentPath,
                          String domain, String range, String source) {

        /**
         * 返回稳定的证据标识。
         *
         * @return 元素类型与编号组合
         */
        public String evidenceId() {
            return id.toString();
        }
    }

    /**
     * 汇总本体元素的稳定证据编号。
     *
     * @return 所有上下文元素编号
     */
    public List<Long> allElementIds() {
        return java.util.stream.Stream.of(targets, objectTypes, attributes, relations)
                .flatMap(List::stream).map(Element::id).distinct().toList();
    }
}

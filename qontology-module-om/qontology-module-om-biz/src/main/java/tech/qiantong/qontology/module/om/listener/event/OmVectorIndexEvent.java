package tech.qiantong.qontology.module.om.listener.event;

import tech.qiantong.qontology.ai.api.knowledge.AiVectorDocument;

/**
 * 向量文档新增或更新事件。
 *
 * @author qOntology
 * @date 2026-11-24
 * @param document 待写入或覆盖的向量文档
 */
public record OmVectorIndexEvent(AiVectorDocument document) {
}

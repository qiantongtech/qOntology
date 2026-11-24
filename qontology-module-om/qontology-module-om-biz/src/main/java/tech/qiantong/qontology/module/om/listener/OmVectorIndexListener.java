package tech.qiantong.qontology.module.om.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tech.qiantong.qontology.ai.api.knowledge.AiKnowledgeService;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;
import tech.qiantong.qontology.module.om.listener.event.OmVectorDeleteEvent;
import tech.qiantong.qontology.module.om.listener.event.OmVectorIndexEvent;

import java.util.List;

/**
 * 建模模块向量索引事件监听器。
 *
 * @author qOntology
 * @date 2026-11-24
 */
@Component
@RequiredArgsConstructor
public class OmVectorIndexListener {

    private static final Long EMBEDDING_MODEL_KEY_ID = 1L;
    private static final String EMBEDDING_MODEL_NAME = "text-embedding-v3";

    private final AiKnowledgeService aiKnowledgeService;
    private final IAiModelApiService aiModelApiService;


    /**
     * 接收向量文档新增或更新事件并写入向量库。
     *
     * @param event 向量索引事件
     */
    @EventListener
    public void onVectorIndex(OmVectorIndexEvent event) {
        aiKnowledgeService.index(aiModelApiService.getModelRef(EMBEDDING_MODEL_KEY_ID, EMBEDDING_MODEL_NAME),
                List.of(event.document()));
    }

    /**
     * 接收向量文档删除事件并从向量库移除对应文档。
     *
     * @param event 向量删除事件
     */
    @EventListener
    public void onVectorDelete(OmVectorDeleteEvent event) {
        aiKnowledgeService.delete(event.documentIds());
    }
}

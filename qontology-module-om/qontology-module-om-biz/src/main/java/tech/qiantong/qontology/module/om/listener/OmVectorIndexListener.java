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

package tech.qiantong.qontology.module.om.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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

    private final AiKnowledgeService aiKnowledgeService;
    private final IAiModelApiService aiModelApiService;

    /** 向量索引使用的模型配置记录 ID，须与问答检索一致。 */
    @Value("${qontology.qa.embedding-model-key-id}")
    private Long embeddingModelKeyId;
    /** 向量索引使用的模型名称，须与问答检索一致。 */
    @Value("${qontology.qa.embedding-model-name}")
    private String embeddingModelName;


    /**
     * 接收向量文档新增或更新事件并写入向量库。
     *
     * @param event 向量索引事件
     */
    @EventListener
    public void onVectorIndex(OmVectorIndexEvent event) {
        aiKnowledgeService.index(aiModelApiService.getModelRef(
                        embeddingModelKeyId, embeddingModelName),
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

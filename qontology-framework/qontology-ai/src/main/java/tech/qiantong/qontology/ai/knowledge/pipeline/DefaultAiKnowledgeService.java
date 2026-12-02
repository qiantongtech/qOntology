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

package tech.qiantong.qontology.ai.knowledge.pipeline;

import tech.qiantong.qontology.ai.api.knowledge.AiKnowledgeService;
import tech.qiantong.qontology.ai.api.knowledge.AiSearchRequest;
import tech.qiantong.qontology.ai.api.knowledge.AiSearchResult;
import tech.qiantong.qontology.ai.api.knowledge.AiVectorDocument;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.ai.knowledge.vector.AiVectorStore;

import java.util.Collection;
import java.util.List;

/**
 * 知识库服务默认实现，委托向量存储完成索引、检索和删除。
 *
 * @author qontology
 * @date 2026-10-14
 */
public final class DefaultAiKnowledgeService implements AiKnowledgeService {
    private final AiVectorStore vectorStore;

    public DefaultAiKnowledgeService(AiVectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void index(AiModelRef embeddingModel, Collection<AiVectorDocument> documents) {
        vectorStore.upsert(embeddingModel, documents);
    }

    @Override
    public List<AiSearchResult> search(AiSearchRequest request) {
        return vectorStore.search(request);
    }

    @Override
    public void delete(Collection<String> documentIds) {
        vectorStore.delete(documentIds);
    }
}

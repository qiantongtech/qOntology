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

package tech.qiantong.qontology.module.ai.api.modelMarket;

import tech.qiantong.qontology.ai.api.model.AiModelRef;


/**
 * AI 模型Service接口
 *
 * @author qontology
 * @date 2025-12-23
 */
public interface IAiModelApiService {


    /** 默认向量模型对应的索引是否可用于问答检索。 */
    boolean isDefaultEmbeddingIndexReady();

    /** 向量索引重建成功后确认当前默认模型已就绪。 */
    void markDefaultEmbeddingIndexReady(AiModelRef model);

    AiSystemModelConfigDTO getSystemModelConfig();

    AiModelRef getDefaultChatModelRef();

    /** 解析已从系统配置中读取的对话模型 ID。 */
    AiModelRef resolveChatModelRef(Long modelId);

    AiModelRef getDefaultEmbeddingModelRef();


}

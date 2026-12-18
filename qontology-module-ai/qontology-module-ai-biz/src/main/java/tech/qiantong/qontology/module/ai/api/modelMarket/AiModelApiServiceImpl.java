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

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.module.ai.dal.enums.AiModelTypeEnum;
import tech.qiantong.qontology.module.ai.service.modelMarket.IAiModelService;

/**
 * AI 模型Service业务层处理
 *
 * @author qontology
 * @date 2025-12-23
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class AiModelApiServiceImpl implements IAiModelApiService {

    @Resource
    private IAiModelService aiModelService;

    @Override
    public boolean isDefaultEmbeddingIndexReady() {
        return aiModelService.isDefaultEmbeddingIndexReady();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markDefaultEmbeddingIndexReady(AiModelRef model) {
        aiModelService.markDefaultEmbeddingIndexReady(model);
    }

    @Override
    public AiSystemModelConfigDTO getSystemModelConfig() {
        return aiModelService.getSystemModelConfig();
    }

    @Override
    public AiModelRef getDefaultChatModelRef() {
        return aiModelService.getDefaultChatModelRef();
    }

    @Override
    public AiModelRef getDefaultEmbeddingModelRef() {
        return aiModelService.getDefaultEmbeddingModelRef();
    }

    @Override
    public AiModelRef resolveChatModelRef(Long modelId) {
        return aiModelService.resolveEnabledModelRef(modelId, AiModelTypeEnum.CHAT.getType());
    }

}

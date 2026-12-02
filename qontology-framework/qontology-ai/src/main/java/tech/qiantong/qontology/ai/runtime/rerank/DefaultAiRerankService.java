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

package tech.qiantong.qontology.ai.runtime.rerank;

import tech.qiantong.qontology.ai.api.rerank.AiRerankRequest;
import tech.qiantong.qontology.ai.api.rerank.AiRerankResponse;
import tech.qiantong.qontology.ai.api.rerank.AiRerankService;
import tech.qiantong.qontology.ai.enums.AiCapability;
import tech.qiantong.qontology.ai.core.model.AiModelConfig;
import tech.qiantong.qontology.ai.core.routing.ProviderRegistry;
import tech.qiantong.qontology.ai.core.spi.AiModelConfigProvider;
import tech.qiantong.qontology.ai.core.spi.AiProviderAdapter;
import tech.qiantong.qontology.ai.runtime.governance.AiInvocation;
import tech.qiantong.qontology.ai.runtime.governance.GovernedInvocationExecutor;

/**
 * AI 重排序服务默认实现。
 *
 * @author qontology
 * @date 2026-10-14
 */
public final class DefaultAiRerankService implements AiRerankService {
    private final AiModelConfigProvider configProvider;
    private final ProviderRegistry providerRegistry;
    private final GovernedInvocationExecutor invocationExecutor;

    public DefaultAiRerankService(AiModelConfigProvider configProvider, ProviderRegistry providerRegistry,
                                  GovernedInvocationExecutor invocationExecutor) {
        this.configProvider = configProvider;
        this.providerRegistry = providerRegistry;
        this.invocationExecutor = invocationExecutor;
    }

    @Override
    public AiRerankResponse rerank(AiRerankRequest request) {
        AiModelConfig config = configProvider.getModelConfig(request.model());
        AiProviderAdapter adapter = providerRegistry.require(config.providerCode(), AiCapability.RERANK);
        AiInvocation invocation = new AiInvocation(config.id(), config.providerCode(),
                request.model().modelName(), AiCapability.RERANK);
        long startedAt = System.nanoTime();
        AiRerankResponse response = invocationExecutor.execute(invocation, () -> adapter.rerank(config, request));
        return response.withDuration((System.nanoTime() - startedAt) / 1_000_000);
    }
}

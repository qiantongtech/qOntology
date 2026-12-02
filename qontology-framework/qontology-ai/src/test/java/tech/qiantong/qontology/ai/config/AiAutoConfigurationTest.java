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

package tech.qiantong.qontology.ai.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import tech.qiantong.qontology.ai.api.chat.AiChatService;
import tech.qiantong.qontology.ai.api.embedding.AiEmbeddingService;
import tech.qiantong.qontology.ai.api.knowledge.AiKnowledgeService;
import tech.qiantong.qontology.ai.api.rerank.AiRerankService;
import tech.qiantong.qontology.ai.core.routing.ProviderRegistry;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AI 自动装配测试。
 *
 * @author qontology
 * @date 2026-10-14
 */
class AiAutoConfigurationTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AiAutoConfiguration.class));

    @Test
    void assemblesPublicServicesAndAllBuiltInProviders() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(AiChatService.class);
            assertThat(context).hasSingleBean(AiEmbeddingService.class);
            assertThat(context).hasSingleBean(AiRerankService.class);
            assertThat(context).hasSingleBean(AiKnowledgeService.class);
            ProviderRegistry registry = context.getBean(ProviderRegistry.class);
            assertThat(registry.adapters().keySet())
                    .contains("openai", "tongyi", "deepseek", "ollama", "dashscope");
        });
    }
}

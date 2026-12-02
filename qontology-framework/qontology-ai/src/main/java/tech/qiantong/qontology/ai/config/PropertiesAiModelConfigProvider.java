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

import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.ai.enums.AiErrorCode;
import tech.qiantong.qontology.ai.core.exception.AiException;
import tech.qiantong.qontology.ai.core.model.AiModelConfig;
import tech.qiantong.qontology.ai.core.spi.AiModelConfigProvider;

/**
 * 基于配置文件的 AI 模型配置提供者。
 *
 * @author qontology
 * @date 2026-10-14
 */
public final class PropertiesAiModelConfigProvider implements AiModelConfigProvider {
    private final AiProperties properties;

    public PropertiesAiModelConfigProvider(AiProperties properties) {
        this.properties = properties;
    }

    @Override
    public AiModelConfig getModelConfig(AiModelRef modelRef) {
        AiProperties.Model model = properties.getModels().get(modelRef.configId());
        if (model == null) {
            throw new AiException(AiErrorCode.MODEL_CONFIG_NOT_FOUND,
                    "未找到 AI 模型配置: " + modelRef.configId());
        }
        return new AiModelConfig(modelRef.configId(), model.getProviderCode(), model.getBaseUrl(),
                model.getApiKey(), model.getOptions());
    }
}

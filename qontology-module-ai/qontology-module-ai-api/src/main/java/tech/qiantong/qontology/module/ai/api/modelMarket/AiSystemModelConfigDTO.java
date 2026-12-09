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

import lombok.Data;

/** 系统默认模型及运行参数，由系统模型配置表提供。 */
@Data
public class AiSystemModelConfigDTO {
    private Long chatModelId;
    private Long embeddingModelId;
    private Boolean embeddingIndexReady;
    private Long modelTimeoutSeconds;
    private Boolean enableThinking;
    private Integer inputMaxChars;
    private Integer intentObjectTypeLimit;
    private Double intentTemperature;
    private Integer intentMaxTokens;
    private Double semanticTemperature;
    private Integer semanticMaxTokens;
    private Double cypherTemperature;
    private Integer cypherMaxTokens;
    private Double summaryTemperature;
    private Integer summaryMaxTokens;
    private Integer directTopK;
    private Integer targetTopK;
    private Double searchMinScore;
    private Integer maxTypes;
    private Integer maxAttributes;
    private Integer maxRelations;
    private Integer rowLimit;
    private Long streamTimeoutSeconds;
    private Integer streamMaxConcurrency;
    private Integer modelingInputMaxChars;
    private Integer evidenceWindowMaxChars;
    private Integer thinkingTokenBudget;
    private Integer reasoningMaxChars;
}

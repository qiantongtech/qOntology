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

package tech.qiantong.qontology.ai.api.knowledge;

import tech.qiantong.qontology.ai.api.model.AiModelRef;

import java.util.Map;
import java.util.Objects;

/**
 * AI 知识库检索请求。
 *
 * @author qontology
 * @date 2026-10-14
 */
public record AiSearchRequest(AiModelRef embeddingModel, String query, int topK, double minScore,
                              Map<String, Object> filters) {
    public AiSearchRequest {
        Objects.requireNonNull(embeddingModel, "embeddingModel 不能为空");
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("query 不能为空");
        }
        if (topK <= 0) {
            throw new IllegalArgumentException("topK 必须为正数");
        }
        if (minScore < -1 || minScore > 1) {
            throw new IllegalArgumentException("minScore 必须在 -1 到 1 之间");
        }
        filters = filters == null ? Map.of() : Map.copyOf(filters);
    }
}

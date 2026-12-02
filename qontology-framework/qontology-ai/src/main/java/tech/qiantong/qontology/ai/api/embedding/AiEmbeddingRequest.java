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

package tech.qiantong.qontology.ai.api.embedding;

import tech.qiantong.qontology.ai.api.model.AiModelRef;

import java.util.List;
import java.util.Objects;

/**
 * AI 向量嵌入请求。
 *
 * @author qontology
 * @date 2026-10-14
 */
public record AiEmbeddingRequest(AiModelRef model, List<String> inputs) {
    public AiEmbeddingRequest {
        Objects.requireNonNull(model, "model 不能为空");
        if (inputs == null || inputs.isEmpty() || inputs.stream().anyMatch(value -> value == null || value.isBlank())) {
            throw new IllegalArgumentException("inputs 不能包含空白文本");
        }
        inputs = List.copyOf(inputs);
    }
}

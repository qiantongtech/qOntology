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

package tech.qiantong.qontology.ai.knowledge.enricher;

import tech.qiantong.qontology.ai.api.knowledge.AiVectorDocument;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 文本清洗器，移除邮箱、URL 和多余空白。
 *
 * @author qontology
 * @date 2026-10-14
 */
public final class TextSanitizingEnricher {
    private static final Pattern EMAIL = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern URL = Pattern.compile(
            "(https?://|www\\.)[a-zA-Z0-9\\-._~:/?#\\[\\]@!$&'()*+,;=]+", Pattern.CASE_INSENSITIVE);
    private static final Pattern WHITESPACE = Pattern.compile("[ \\t]{2,}");
    private static final Pattern NEWLINES = Pattern.compile("(?:\\r?\\n){3,}");

    public List<AiVectorDocument> apply(List<AiVectorDocument> documents) {
        if (documents == null || documents.isEmpty()) {
            return List.of();
        }
        List<AiVectorDocument> result = new ArrayList<>(documents.size());
        for (AiVectorDocument document : documents) {
            String text = EMAIL.matcher(document.content()).replaceAll("");
            text = URL.matcher(text).replaceAll("");
            text = WHITESPACE.matcher(text).replaceAll(" ");
            text = NEWLINES.matcher(text).replaceAll("\n\n").trim();
            if (!text.isEmpty()) {
                result.add(new AiVectorDocument(document.id(), text, document.metadata()));
            }
        }
        return List.copyOf(result);
    }
}

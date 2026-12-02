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

package tech.qiantong.qontology.ai.knowledge.splitter;

import tech.qiantong.qontology.ai.api.knowledge.AiVectorDocument;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 通用文档切分器，支持正则分节和重叠切分。
 *
 * @author qontology
 * @date 2026-10-14
 */
public final class GeneralDocumentSplitter {
    private final Pattern separator;
    private final int maxChunkSize;
    private final int chunkOverlapSize;

    public GeneralDocumentSplitter(String regex, int maxChunkSize, int chunkOverlapSize) {
        if (maxChunkSize <= 0) {
            throw new IllegalArgumentException("maxChunkSize 必须为正数");
        }
        if (chunkOverlapSize < 0 || chunkOverlapSize >= maxChunkSize) {
            throw new IllegalArgumentException("chunkOverlapSize 必须在 0 到 maxChunkSize-1 之间");
        }
        this.separator = regex == null || regex.isBlank() ? null : Pattern.compile(regex);
        this.maxChunkSize = maxChunkSize;
        this.chunkOverlapSize = chunkOverlapSize;
    }

    public List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String[] sections = separator == null ? new String[]{text} : separator.split(text);
        List<String> chunks = new ArrayList<>();
        for (String section : sections) {
            String trimmed = section.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            splitSection(trimmed, chunks);
        }
        return List.copyOf(chunks);
    }

    public List<AiVectorDocument> split(AiVectorDocument document) {
        List<String> chunks = split(document.content());
        List<AiVectorDocument> result = new ArrayList<>(chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            Map<String, Object> metadata = new java.util.LinkedHashMap<>(document.metadata());
            metadata.put("sourceDocumentId", document.id());
            metadata.put("chunkIndex", i);
            result.add(new AiVectorDocument(document.id() + "-" + i, chunks.get(i), metadata));
        }
        return List.copyOf(result);
    }

    private void splitSection(String section, List<String> target) {
        if (section.length() <= maxChunkSize) {
            target.add(section);
            return;
        }
        int step = maxChunkSize - chunkOverlapSize;
        for (int start = 0; start < section.length(); start += step) {
            int end = Math.min(section.length(), start + maxChunkSize);
            target.add(section.substring(start, end));
            if (end == section.length()) {
                break;
            }
        }
    }
}

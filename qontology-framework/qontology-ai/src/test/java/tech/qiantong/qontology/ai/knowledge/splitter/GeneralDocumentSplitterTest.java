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

import org.junit.jupiter.api.Test;
import tech.qiantong.qontology.ai.api.knowledge.AiVectorDocument;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 通用文档切分器测试。
 *
 * @author qontology
 * @date 2026-10-14
 */
class GeneralDocumentSplitterTest {
    @Test
    void keepsSingleChunkWithoutReadingANonexistentSecondChunk() {
        GeneralDocumentSplitter splitter = new GeneralDocumentSplitter("\\n+", 20, 5);

        assertEquals(List.of("short text"), splitter.split("short text"));
    }

    @Test
    void createsStableOverlappingChunks() {
        GeneralDocumentSplitter splitter = new GeneralDocumentSplitter(null, 5, 2);

        assertEquals(List.of("abcde", "defgh", "ghij"), splitter.split("abcdefghij"));
    }

    @Test
    void carriesSourceMetadataIntoChunks() {
        GeneralDocumentSplitter splitter = new GeneralDocumentSplitter(null, 4, 0);
        AiVectorDocument source = new AiVectorDocument("doc", "abcdefgh", Map.of("tenant", 7));

        List<AiVectorDocument> chunks = splitter.split(source);

        assertEquals("doc-0", chunks.get(0).id());
        assertEquals("doc", chunks.get(0).metadata().get("sourceDocumentId"));
        assertEquals(7, chunks.get(1).metadata().get("tenant"));
    }
}

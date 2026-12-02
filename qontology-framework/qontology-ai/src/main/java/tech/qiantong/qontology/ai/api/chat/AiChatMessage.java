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

package tech.qiantong.qontology.ai.api.chat;

import tech.qiantong.qontology.ai.enums.MessageRole;

import java.util.List;
import java.util.Objects;

/**
 * AI 对话消息。
 *
 * @author qontology
 * @date 2026-10-14
 */
public record AiChatMessage(MessageRole role, String content, List<AiChatMedia> media) {
    public AiChatMessage(MessageRole role, String content) {
        this(role, content, List.of());
    }

    public AiChatMessage {
        Objects.requireNonNull(role, "role 不能为空");
        media = media == null ? List.of() : List.copyOf(media);
        if ((content == null || content.isBlank()) && media.isEmpty()) {
            throw new IllegalArgumentException("content 和 media 不能同时为空");
        }
    }

    public static AiChatMessage system(String content) {
        return new AiChatMessage(MessageRole.SYSTEM, content);
    }

    public static AiChatMessage user(String content) {
        return new AiChatMessage(MessageRole.USER, content);
    }

    public static AiChatMessage assistant(String content) {
        return new AiChatMessage(MessageRole.ASSISTANT, content);
    }

    public static AiChatMessage user(String content, List<AiChatMedia> media) {
        return new AiChatMessage(MessageRole.USER, content, media);
    }
}

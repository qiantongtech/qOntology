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

import java.util.function.Consumer;
import tech.qiantong.qontology.ai.api.model.AiModelRef;

/**
 * AI 对话服务接口。
 *
 * @author qontology
 * @date 2026-10-14
 */
public interface AiChatService {
    AiChatResponse chat(AiChatRequest request);

    void stream(AiChatRequest request, Consumer<AiChatChunk> consumer);

    /** 模型明确拒绝思考参数后，当前进程是否已记录该能力限制。 */
    default boolean isThinkingUnsupported(AiModelRef model) {
        return false;
    }
}

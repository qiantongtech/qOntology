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

import com.alibaba.fastjson2.JSONArray;
import tech.qiantong.qontology.ai.api.model.AiModelRef;


/**
 * AI 模型Service接口
 *
 * @author qontology
 * @date 2025-12-23
 */
public interface IAiModelApiService {


    /**
     * 获取 qontology-ai 使用的模型引用。
     *
     * @param keyId     模型凭证配置 id
     * @param modelName 模型名称
     * @return 模型引用
     */
    AiModelRef getModelRef(Long keyId, String modelName);

    /**
     * 获取模型字典
     *
     * @param type 模型类型
     */
    JSONArray getModelDict(Integer type);

}

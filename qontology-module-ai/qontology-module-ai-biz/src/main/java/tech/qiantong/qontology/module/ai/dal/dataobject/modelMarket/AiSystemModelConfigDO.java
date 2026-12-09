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

package tech.qiantong.qontology.module.ai.dal.dataobject.modelMarket;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/** 系统模型及其运行参数，固定使用一条主键为 1 的配置记录。 */
@Data
@TableName("ai_system_model_config")
public class AiSystemModelConfigDO {

    /** 固定主键，系统配置为 1。 */
    @TableId
    private Integer id;
    /** 系统默认对话模型 ID。 */
    private Long chatModelId;
    /** 系统默认向量模型 ID。 */
    private Long embeddingModelId;
    /** 当前默认向量模型的索引是否就绪。 */
    private Boolean embeddingIndexReady;
    /** 问答模型调用超时秒数。 */
    private Long modelTimeoutSeconds;
    /** 是否启用思考模式。 */
    private Boolean enableThinking;
    /** 回答汇总输入字符上限。 */
    private Integer inputMaxChars;
    /** 意图识别对象类型上限。 */
    private Integer intentObjectTypeLimit;
    /** 意图识别温度。 */
    private Double intentTemperature;
    /** 意图识别最大输出 token 数。 */
    private Integer intentMaxTokens;
    /** 语义抽取温度。 */
    private Double semanticTemperature;
    /** 语义抽取最大输出 token 数。 */
    private Integer semanticMaxTokens;
    /** Cypher 生成温度。 */
    private Double cypherTemperature;
    /** Cypher 生成最大输出 token 数。 */
    private Integer cypherMaxTokens;
    /** 回答汇总温度。 */
    private Double summaryTemperature;
    /** 回答汇总最大输出 token 数。 */
    private Integer summaryMaxTokens;
    /** 本体元素向量召回数量。 */
    private Integer directTopK;
    /** 建模目标向量召回数量。 */
    private Integer targetTopK;
    /** 向量检索相似度阈值。 */
    private Double searchMinScore;
    /** 查询上下文对象类型上限。 */
    private Integer maxTypes;
    /** 查询上下文属性上限。 */
    private Integer maxAttributes;
    /** 查询上下文关系上限。 */
    private Integer maxRelations;
    /** 图查询结果行数上限。 */
    private Integer rowLimit;
    /** AI 建模流式调用超时秒数。 */
    private Long streamTimeoutSeconds;
    /** AI 建模流式调用并发上限。 */
    private Integer streamMaxConcurrency;
    /** AI 建模单次请求输入字符上限。 */
    private Integer modelingInputMaxChars;
    /** AI 建模单个证据窗口字符上限。 */
    private Integer evidenceWindowMaxChars;
    /** AI 建模思考 token 上限。 */
    private Integer thinkingTokenBudget;
    /** AI 建模思考内容保留字符上限。 */
    private Integer reasoningMaxChars;
}

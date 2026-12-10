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
-- 系统级模型配置：固定一行同时保存模型选择与模型/问答运行参数。
CREATE TABLE IF NOT EXISTS `ai_system_model_config` (
                                                        `id` int NOT NULL COMMENT 'ID',
                                                        `chat_model_id` bigint NULL COMMENT '默认对话模型 ID',
                                                        `embedding_model_id` bigint NULL COMMENT '默认向量模型 ID',
                                                        `embedding_index_ready` tinyint(1) NOT NULL DEFAULT 1 COMMENT '默认向量索引是否就绪',
                                                        `model_timeout_seconds` bigint NULL COMMENT '问答模型调用超时秒数',
                                                        `enable_thinking` tinyint(1) NULL COMMENT '是否启用思考模式',
                                                        `input_max_chars` int NULL COMMENT '回答汇总输入字符上限',
                                                        `intent_object_type_limit` int NULL COMMENT '意图识别对象类型上限',
                                                        `intent_temperature` double NULL COMMENT '意图识别温度',
                                                        `intent_max_tokens` int NULL COMMENT '意图识别最大输出 token 数',
                                                        `semantic_temperature` double NULL COMMENT '语义抽取温度',
                                                        `semantic_max_tokens` int NULL COMMENT '语义抽取最大输出 token 数',
                                                        `cypher_temperature` double NULL COMMENT 'Cypher 生成温度',
                                                        `cypher_max_tokens` int NULL COMMENT 'Cypher 生成最大输出 token 数',
                                                        `summary_temperature` double NULL COMMENT '回答汇总温度',
                                                        `summary_max_tokens` int NULL COMMENT '回答汇总最大输出 token 数',
                                                        `direct_top_k` int NULL COMMENT '本体元素向量召回数量',
                                                        `target_top_k` int NULL COMMENT '建模目标向量召回数量',
                                                        `search_min_score` double NULL COMMENT '向量检索相似度阈值',
                                                        `max_types` int NULL COMMENT '查询上下文对象类型上限',
                                                        `max_attributes` int NULL COMMENT '查询上下文属性上限',
                                                        `max_relations` int NULL COMMENT '查询上下文关系上限',
                                                        `row_limit` int NULL COMMENT '图查询结果行数上限',
                                                        `stream_timeout_seconds` bigint NULL COMMENT 'AI 建模流式调用超时秒数',
                                                        `stream_max_concurrency` int NULL COMMENT 'AI 建模流式调用并发上限',
                                                        `modeling_input_max_chars` int NULL COMMENT 'AI 建模单次模型请求输入字符上限',
                                                        `evidence_window_max_chars` int NULL COMMENT 'AI 建模单个证据窗口字符上限',
                                                        `thinking_token_budget` int NULL COMMENT 'AI 建模思考 token 上限',
                                                        `reasoning_max_chars` int NULL COMMENT 'AI 建模思考内容保留字符上限',
                                                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统默认模型及运行参数配置';

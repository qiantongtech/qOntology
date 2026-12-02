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
-- qontology_dev.app_qa_message 定义

CREATE TABLE `app_qa_message` (
                                  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
                                  `session_id` bigint NOT NULL COMMENT '会话ID',
                                  `role` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色：user用户，assistant助手',
                                  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '消息内容（user=问题原文，assistant=done事件answer）',
                                  `status` tinyint NOT NULL DEFAULT '0' COMMENT '消息状态：0正常，1中断（流被取消或error事件，content为已输出部分）',
                                  `pipeline_stage` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'done事件处理阶段编号（OmQaStreamEventVO.stage，1~6）',
                                  `answer_level` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '回答证据级别：INSTANCE实例命中，ONTOLOGY_SCHEMA本体模式推理',
                                  `cypher` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '实际执行的只读Neo4j查询（ONTOLOGY_SCHEMA层级为空）',
                                  `entities` json DEFAULT NULL COMMENT '关联实体列表（List<String>）',
                                  `sources` json DEFAULT NULL COMMENT '回答依据列表（OmQaSourceRespVO：type/title/detail）',
                                  `reasoning_steps` json DEFAULT NULL COMMENT '本体推理步骤列表（List<String>）',
                                  `confidence` int DEFAULT NULL COMMENT '置信度百分比',
                                  `duration_ms` bigint DEFAULT NULL COMMENT '问答耗时毫秒（done事件timestamp减请求开始时间）',
                                  `del_flag` tinyint NOT NULL DEFAULT '0' COMMENT '删除标志',
                                  `create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
                                  `creator_id` bigint DEFAULT NULL COMMENT '创建人ID',
                                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
                                  `updater_id` bigint DEFAULT NULL COMMENT '更新人ID',
                                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
                                  PRIMARY KEY (`id`) USING BTREE,
                                  KEY `idx_app_qa_message_session` (`session_id`,`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='本体问答消息';

-- qontology_dev.app_qa_session 定义

CREATE TABLE `app_qa_session` (
                                  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话ID',
                                  `workspace_id` bigint DEFAULT NULL COMMENT '工作区ID',
                                  `user_id` bigint NOT NULL COMMENT '所属用户ID',
                                  `title` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话标题（首轮问题自动生成）',
                                  `project_id` bigint DEFAULT NULL COMMENT '项目ID',
                                  `version_id` bigint DEFAULT NULL COMMENT '项目版本ID',
                                  `last_message_time` datetime DEFAULT NULL COMMENT '最后一条消息时间（列表排序用）',
                                  `del_flag` tinyint NOT NULL DEFAULT '0' COMMENT '删除标志',
                                  `create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
                                  `creator_id` bigint DEFAULT NULL COMMENT '创建人ID',
                                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
                                  `updater_id` bigint DEFAULT NULL COMMENT '更新人ID',
                                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
                                  PRIMARY KEY (`id`) USING BTREE,
                                  KEY `idx_app_qa_session_user` (`user_id`,`del_flag`,`last_message_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='本体问答会话';

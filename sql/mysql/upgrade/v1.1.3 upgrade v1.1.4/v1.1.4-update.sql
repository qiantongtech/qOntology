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


ALTER TABLE `om_ai_task` ADD COLUMN `file_source` varchar(16) NOT NULL DEFAULT 'UPLOAD' COMMENT '文件来源：UPLOAD用户上传，SYSTEM系统文件'  AFTER `version_id`;
ALTER TABLE `om_ai_file`  ADD COLUMN `source_file_id` bigint NULL   COMMENT '系统文件编号；用户上传文件为空' AFTER `task_id`,   ADD INDEX `idx_om_ai_file_source` (`source_file_id`);
ALTER TABLE `om_ai_object` ADD COLUMN `color` varchar(7) NOT NULL DEFAULT '#3B68C2' COMMENT '对象类型颜色' AFTER `name`;
ALTER TABLE `om_object_type` ADD COLUMN `color` varchar(7) NOT NULL DEFAULT '#3B68C2' COMMENT '对象类型颜色' AFTER `name`;

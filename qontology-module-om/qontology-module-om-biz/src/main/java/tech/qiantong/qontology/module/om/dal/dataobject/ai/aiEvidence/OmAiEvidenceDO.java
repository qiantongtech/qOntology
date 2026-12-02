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

package tech.qiantong.qontology.module.om.dal.dataobject.ai.aiEvidence;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * AI解析来源证据 DO 对象，对应表 {@code om_ai_evidence}。
 *
 * @author qOntology
 * @date 2026-10-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("om_ai_evidence")
public class OmAiEvidenceDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务ID。 */
    private Long taskId;
    /** 文件ID。 */
    private Long fileId;
    /** 证据块编号。 */
    private Integer blockNo;
    /** 证据块类型。 */
    private String blockType;
    /** 页码。 */
    private Integer pageNo;
    /** 章节路径。 */
    private String chapterPath;
    /** 段落编号。 */
    private Integer paragraphNo;
    /** 表格编号。 */
    private Integer tableNo;
    /** 行号。 */
    private Integer rowNo;
    /** 列号。 */
    private Integer columnNo;
    /** 图片编号。 */
    private Integer imageNo;
    /** 起始行。 */
    private Integer lineStart;
    /** 结束行。 */
    private Integer lineEnd;
    /** 坐标信息。 */
    private String bboxJson;
    /** 原始证据内容。 */
    private String content;
    /** 内容哈希。 */
    private String contentHash;
}

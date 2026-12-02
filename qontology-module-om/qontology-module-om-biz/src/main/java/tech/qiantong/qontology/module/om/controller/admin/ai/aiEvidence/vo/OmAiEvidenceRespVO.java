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

package tech.qiantong.qontology.module.om.controller.admin.ai.aiEvidence.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/** AI解析来源证据 Response VO。 */
@Schema(description = "AI解析来源证据 Response VO")
@Data
public class OmAiEvidenceRespVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "任务ID")
    private Long taskId;
    @Schema(description = "文件ID")
    private Long fileId;
    @Schema(description = "证据块编号")
    private Integer blockNo;
    @Schema(description = "证据块类型")
    private String blockType;
    @Schema(description = "页码")
    private Integer pageNo;
    @Schema(description = "章节路径")
    private String chapterPath;
    @Schema(description = "段落编号")
    private Integer paragraphNo;
    @Schema(description = "表格编号")
    private Integer tableNo;
    @Schema(description = "行号")
    private Integer rowNo;
    @Schema(description = "列号")
    private Integer columnNo;
    @Schema(description = "图片编号")
    private Integer imageNo;
    @Schema(description = "起始行")
    private Integer lineStart;
    @Schema(description = "结束行")
    private Integer lineEnd;
    @Schema(description = "坐标信息")
    private String bboxJson;
    @Schema(description = "原始证据内容")
    private String content;
    @Schema(description = "内容哈希")
    private String contentHash;

    @Schema(description = "创建人")
    private String createBy;
    @Schema(description = "创建人ID")
    private Long creatorId;
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @Schema(description = "更新人")
    private String updateBy;
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}

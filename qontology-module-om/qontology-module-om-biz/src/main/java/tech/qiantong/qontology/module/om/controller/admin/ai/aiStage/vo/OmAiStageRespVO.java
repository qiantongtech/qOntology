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

package tech.qiantong.qontology.module.om.controller.admin.ai.aiStage.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/** AI解析阶段记录 Response VO。 */
@Schema(description = "AI解析阶段记录 Response VO")
@Data
public class OmAiStageRespVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "任务ID")
    private Long taskId;
    @Schema(description = "阶段编码")
    private String stageCode;
    @Schema(description = "阶段名称")
    private String stageName;
    @Schema(description = "阶段状态")
    private Integer status;
    @Schema(description = "阶段顺序")
    private Integer sequenceNo;
    @Schema(description = "阶段进度")
    private Integer progress;
    @Schema(description = "模型密钥ID")
    private Long modelKeyId;
    @Schema(description = "模型名称")
    private String modelName;
    @Schema(description = "提示词资源")
    private String promptResource;
    @Schema(description = "输入数量")
    private Integer inputCount;
    @Schema(description = "输出数量")
    private Integer outputCount;
    @Schema(description = "Token数量")
    private Integer tokenCount;
    @Schema(description = "耗时毫秒")
    private Long durationMs;
    @Schema(description = "阶段摘要")
    private String summary;
    @Schema(description = "模型流式思考过程")
    private String reasoningContent;
    @Schema(description = "错误信息")
    private String errorMessage;
    @Schema(description = "开始时间")
    private Date startedTime;
    @Schema(description = "完成时间")
    private Date finishedTime;

    @Schema(description = "创建人")
    private String createBy;
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @Schema(description = "更新人")
    private String updateBy;
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    @Schema(description = "创建人ID")
    private Long creatorId;
}

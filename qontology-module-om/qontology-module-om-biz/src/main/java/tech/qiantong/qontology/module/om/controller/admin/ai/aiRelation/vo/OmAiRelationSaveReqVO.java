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

package tech.qiantong.qontology.module.om.controller.admin.ai.aiRelation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * AI候选对象类型关系创建、修改 Request VO。
 * 系统状态、采纳结果、证据和审计字段不允许由前端直接维护。
 */
@Schema(description = "AI候选对象类型关系创建、修改 Request VO")
@Data
public class OmAiRelationSaveReqVO {
    @Schema(description = "主键ID，新增时为空")
    private Long id;

    @Schema(description = "任务ID")
    @Positive(message = "任务ID必须为正整数")
    private Long taskId;
    @Schema(description = "关系名称")
    @NotBlank(message = "关系名称不能为空")
    @Size(max = 128, message = "关系名称长度不能超过128个字符")
    private String name;
    @Schema(description = "关系描述")
    @Size(max = 1000, message = "关系描述长度不能超过1000个字符")
    private String description;
    @Schema(description = "起点对象候选ID")
    @NotNull(message = "起点对象候选ID不能为空")
    @Positive(message = "起点对象候选ID必须为正整数")
    private Long startObjectCandidateId;
    @Schema(description = "终点对象候选ID")
    @NotNull(message = "终点对象候选ID不能为空")
    @Positive(message = "终点对象候选ID必须为正整数")
    private Long endObjectCandidateId;
    @Schema(description = "是否可逆")
    @Min(value = 0, message = "是否可逆只能为0或1")
    @Max(value = 1, message = "是否可逆只能为0或1")
    private Integer reversibleFlag;
    @Schema(description = "反向名称")
    @Size(max = 128, message = "反向名称长度不能超过128个字符")
    private String reverseName;
}

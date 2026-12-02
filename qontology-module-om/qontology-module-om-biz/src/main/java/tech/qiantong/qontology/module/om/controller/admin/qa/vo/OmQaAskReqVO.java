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

package tech.qiantong.qontology.module.om.controller.admin.qa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 本体知识问答 Request VO。 */
@Schema(description = "本体知识问答 Request VO")
@Data
public class OmQaAskReqVO {

    @Schema(description = "问题内容")
    @NotBlank(message = "问题不能为空")
    @Size(max = 512, message = "问题长度不能超过512个字符")
    private String question;

    @Schema(description = "项目ID")
    @NotNull(message = "项目ID不能为空")
    @Positive(message = "项目ID必须为正整数")
    private Long projectId;

    @Schema(description = "项目版本ID")
    @NotNull(message = "项目版本ID不能为空")
    @Positive(message = "项目版本ID必须为正整数")
    private Long versionId;

    @Schema(description = "会话ID，为空时自动新建会话")
    @Positive(message = "会话ID必须为正整数")
    private Long sessionId;

    /** 服务端注入，忽略前端传值。 */
    @Schema(hidden = true)
    private Long userId;

    /** 服务端注入，忽略前端传值。 */
    @Schema(hidden = true)
    private Long workspaceId;
}

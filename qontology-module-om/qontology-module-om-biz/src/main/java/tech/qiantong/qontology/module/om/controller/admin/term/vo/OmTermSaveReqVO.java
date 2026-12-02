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

package tech.qiantong.qontology.module.om.controller.admin.term.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * 术语 创建/修改 Request VO om_term
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Schema(description = "术语创建/修改 Request VO")
@Data
public class OmTermSaveReqVO extends BaseEntity {

    @Schema(description = "工作区id")
    private Long workspaceId;

    @Schema(description = "版本id")
    @jakarta.validation.constraints.NotNull(message = "项目版本不能为空")
    @jakarta.validation.constraints.Positive(message = "项目版本必须为正整数")
    private Long versionId;

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "术语的标准名称", example = "")
    @NotBlank(message = "标准名称不能为空")
    @Size(max = 256, message = "标准名称长度不能超过256个字符")
    private String stdName;

    @Schema(description = "术语的英文名称", example = "")
    @NotBlank(message = "英文名称不能为空")
    @Size(max = 256, message = "英文名称长度不能超过256个字符")
    private String enName;

    @Schema(description = "术语别名", example = "")
    @NotBlank(message = "别名不能为空")
    @Size(max = 1024, message = "别名长度不能超过1024个字符")
    private String alias;

    @Schema(description = "术语缩写", example = "")
    @NotBlank(message = "缩写不能为空")
    @Size(max = 256, message = "缩写长度不能超过256个字符")
    private String abbr;

    @Schema(description = "术语来源", example = "")
    @NotBlank(message = "来源不能为空")
    @Size(max = 256, message = "来源长度不能超过256个字符")
    private String source;

    @Schema(description = "状态：0 禁用，1 启用")
    @jakarta.validation.constraints.Min(value = 0, message = "状态只能为0或1")
    @jakarta.validation.constraints.Max(value = 1, message = "状态只能为0或1")
    private Integer status;

    @Schema(description = "描述", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "备注信息", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;
}

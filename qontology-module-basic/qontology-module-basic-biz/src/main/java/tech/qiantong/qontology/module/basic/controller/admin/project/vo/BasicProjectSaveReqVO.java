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

package tech.qiantong.qontology.module.basic.controller.admin.project.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.Positive;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Date;

import tech.qiantong.qontology.core.annotation.Excel;
import tech.qiantong.qontology.core.domain.BaseEntity;
import tech.qiantong.qontology.module.basic.enums.ProjectStatusEnum;

/**
 * 项目管理 创建/修改 Request VO basic_project
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Schema(description = "项目管理 Response VO")
@Data
public class BasicProjectSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "项目名称", example = "")
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 128, message = "项目名称长度不能超过128个字符")
    private String name;

    /** 图标由上传组件返回路径，随项目新增或修改一起保存。 */
    @Schema(description = "项目图标路径")
    @Size(max = 512, message = "项目图标路径长度不能超过512个字符")
    private String icon;

    @Schema(description = "项目领域", example = "")
    @NotBlank(message = "项目领域不能为空")
    @Size(max = 128, message = "项目领域长度不能超过128个字符")
    private String domain;

    @Schema(description = "命名空间", example = "")
    @NotBlank(message = "命名空间不能为空")
    @Size(max = 256, message = "命名空间长度不能超过256个字符")
    private String namespace;

    @Schema(description = "状态", example = "")
    @NotNull(message = "状态不能为空")
    private ProjectStatusEnum status;

    /**
     * 客户端只提交用户编号，姓名和电话由后端读取系统用户资料。
     */
    @Schema(description = "责任人用户编号")
    @Positive(message = "责任人用户编号必须为正整数")
    private Long responsibleUserId;

    @Schema(description = "当前版本", example = "")
    @NotBlank(message = "当前版本不能为空")
    @Size(max = 128, message = "当前版本长度不能超过128个字符")
    private String currentVersion;

    @Excel(name = "包含范围")
    @Schema(description = "包含范围", example = "")
    @Size(max = 512, message = "包含范围长度不能超过512个字符")
    private String includeRange;

    @Excel(name = "排除范围")
    @Schema(description = "排除范围", example = "")
    @Size(max = 512, message = "排除范围长度不能超过512个字符")
    private String excludeRange;

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}

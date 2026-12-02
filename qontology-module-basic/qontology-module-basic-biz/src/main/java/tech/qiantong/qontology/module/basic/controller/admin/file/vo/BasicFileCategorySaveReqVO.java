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

package tech.qiantong.qontology.module.basic.controller.admin.file.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * 模型数据文件分类 创建/修改 Request VO model_data_category
 *
 * @author qModel
 * @date 2026-08-18
 */
@Schema(description = "模型数据文件分类 Response VO")
@Data
public class BasicFileCategorySaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "分类名称", example = "")
    @NotBlank(message = "分类名称不能为空")
    private String name;

    @Schema(description = "父级id", example = "")
    @NotNull(message = "父级id不能为空")
    private Long parentId;

    @Schema(description = "显示顺序", example = "")
    @NotNull(message = "显示顺序不能为空")
    private Long orderNum;

    /**
     * 文件分类启用状态，直接持久化到已有 valid_flag 字段。
     */
    @Schema(description = "状态，true启用、false禁用")
    private Boolean validFlag;

    @Schema(description = "祖级列表", example = "")
    @Size(max = 128, message = "祖级列表长度不能超过128个字符")
    private String ancestors;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;

    @Schema(description = "状态：0 禁用，1 启用", example = "")
    private Integer status;
}

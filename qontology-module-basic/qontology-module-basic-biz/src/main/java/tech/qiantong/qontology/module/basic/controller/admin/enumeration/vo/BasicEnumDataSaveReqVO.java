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

package tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * 枚举数据 创建/修改 Request VO om_enum_data
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Schema(description = "枚举数据 Response VO")
@Data
public class BasicEnumDataSaveReqVO extends BaseEntity {

    @Schema(description = "工作区id")
    private Long workspaceId;

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long enumCode;

    @Schema(description = "枚举排序", example = "")
    @NotNull(message = "枚举排序不能为空")
    @jakarta.validation.constraints.Min(value = 0, message = "枚举排序不能小于0")
    private Long enumSort;

    @Schema(description = "枚举标签", example = "")
    @NotBlank(message = "枚举标签不能为空")
    @Size(max = 128, message = "枚举标签长度不能超过128个字符")
    private String enumLabel;

    @Schema(description = "枚举键值", example = "")
    @NotBlank(message = "枚举键值不能为空")
    @Size(max = 128, message = "枚举键值长度不能超过128个字符")
    private String enumValue;

    @Schema(description = "枚举类型", example = "")
    @NotBlank(message = "枚举类型不能为空")
    @Size(max = 128, message = "枚举类型长度不能超过128个字符")
    private String enumType;

    @Schema(description = "状态", example = "")
    @NotBlank(message = "状态不能为空")
    private String status;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;

    @Schema(description = "描述")
    @Size(max = 256, message = "描述不能超过256个字符")
    private String description;
}

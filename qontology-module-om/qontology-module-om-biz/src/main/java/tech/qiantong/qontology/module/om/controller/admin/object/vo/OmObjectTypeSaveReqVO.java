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

package tech.qiantong.qontology.module.om.controller.admin.object.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import lombok.Data;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * 对象类型 创建/修改 Request VO om_object_type
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Schema(description = "对象类型新增、修改请求")
@Data
public class OmObjectTypeSaveReqVO extends BaseEntity {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "工作区 ID，用于限定数据所属工作区", example = "")
    private Long workspaceId;

    @Schema(description = "项目版本 ID，用于限定数据所属的本体版本", example = "")
    @jakarta.validation.constraints.NotNull(message = "项目版本不能为空")
    @jakarta.validation.constraints.Positive(message = "项目版本必须为正整数")
    private Long versionId;

    @Schema(description = "对象类型名称", example = "")
    @NotBlank(message = "对象类型名称不能为空")
    @Size(max = 128, message = "对象类型名称长度不能超过128个字符")
    private String name;

    @Schema(description = "对象类型颜色，省略时沿用原值或默认色", example = "#3B68C2")
    @jakarta.validation.constraints.Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "颜色必须为 #RRGGBB 格式")
    private String color;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "上级对象类型 ID；根节点的父级按对象类型树规则处理", example = "")
    private Long parentId;

    @Schema(description = "祖级对象类型 ID 路径，用于维护对象类型层级", example = "")
    @Size(max = 128, message = "祖级列表长度不能超过128个字符")
    private String ancestors;

    @Schema(description = "对象类型在同级节点中的显示顺序", example = "")
    private Long orderNum;

    @Schema(description = "关联的建模目标 ID 列表")
    @NotEmpty(message = "请至少关联一个建模目标")
    private List<@NotNull(message = "建模目标ID不能为空") @Positive(message = "建模目标ID必须为正整数") Long> targetIds;

    @Schema(description = "备注信息", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;
}

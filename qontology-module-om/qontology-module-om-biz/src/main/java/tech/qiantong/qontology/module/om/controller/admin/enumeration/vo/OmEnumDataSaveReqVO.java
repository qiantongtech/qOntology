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

package tech.qiantong.qontology.module.om.controller.admin.enumeration.vo;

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
@Schema(description = "枚举数据新增、修改请求")
@Data
public class OmEnumDataSaveReqVO extends BaseEntity {

    @Schema(description = "工作区 ID，用于限定数据所属工作区")
    private Long workspaceId;

    @Schema(description = "项目版本 ID，用于限定数据所属的本体版本")
    @jakarta.validation.constraints.NotNull(message = "项目版本不能为空")
    @jakarta.validation.constraints.Positive(message = "项目版本必须为正整数")
    private Long versionId;

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    @Schema(description = "枚举数据记录 ID")
    private Long enumCode;

    @Schema(description = "枚举项显示顺序", example = "")
    @NotNull(message = "枚举排序不能为空")
    @jakarta.validation.constraints.Min(value = 0, message = "枚举排序不能小于0")
    private Long enumSort;

    @Schema(description = "枚举项的显示标签", example = "")
    @NotBlank(message = "枚举标签不能为空")
    @Size(max = 128, message = "枚举标签长度不能超过128个字符")
    private String enumLabel;

    @Schema(description = "枚举项保存的业务键值", example = "")
    @NotBlank(message = "枚举键值不能为空")
    @Size(max = 128, message = "枚举键值长度不能超过128个字符")
    private String enumValue;

    @Schema(description = "枚举类型编码；与枚举来源共同定位枚举类型，不是枚举记录 ID", example = "")
    @NotBlank(message = "枚举类型不能为空")
    @Size(max = 128, message = "枚举类型长度不能超过128个字符")
    private String enumType;

    @Schema(description = "状态", example = "")
    @NotBlank(message = "状态不能为空")
    private String status;

    @Schema(description = "备注信息", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;
    @Schema(description = "描述")
    @Size(max = 256, message = "描述不能超过256个字符")
    private String description;
}

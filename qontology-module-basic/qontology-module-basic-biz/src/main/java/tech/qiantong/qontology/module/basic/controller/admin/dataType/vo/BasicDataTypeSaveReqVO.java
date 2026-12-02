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

package tech.qiantong.qontology.module.basic.controller.admin.dataType.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import tech.qiantong.qontology.core.domain.BaseEntity;
import tech.qiantong.qontology.module.basic.enums.DataTypeEnum;

/**
 * 数据类型 创建/修改 Request VO basic_data_type
 *
 * @author qOntology
 * @date 2026-10-16
 */
@Schema(description = "数据类型 Response VO")
@Data
public class BasicDataTypeSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "名称", example = "")
    @NotBlank(message = "名称不能为空")
    @Size(max = 128, message = "名称长度不能超过128个字符")
    private String name;

    @Schema(description = "数据类型", example = "")
    @NotNull(message = "数据类型不能为空")
    private DataTypeEnum dataType;

    @Schema(description = "描述", example = "")
    @Size(max = 200, message = "描述长度不能超过200个字符")
    private String description;

    @Schema(description = "单位", example = "")
    @Size(max = 32, message = "单位长度不能超过32个字符")
    private String unit;

    @Schema(description = "小数位数", example = "")
    private Integer decimalPlaces;

    @Schema(description = "格式", example = "")
    @Size(max = 128, message = "格式长度不能超过128个字符")
    private String format;

    @Schema(description = "枚举类型", example = "")
    @Size(max = 100, message = "枚举类型长度不能超过100个字符")
    private String enumType;

    @Schema(description = "最大长度", example = "")
    private Integer maxLength;

    @Schema(description = "最小长度", example = "")
    private Integer minLength;

    @Schema(description = "最早日期", example = "")
    private String earliestTime;

    @Schema(description = "最晚日期", example = "")
    private String latestTime;

    @Schema(description = "true 对应文案", example = "")
    private String trueLabel;

    @Schema(description = "false 对应文案", example = "")
    private String falseLabel;

    @Schema(description = "总位数", example = "")
    private Integer allPlaces;

    @Schema(description = "格式验证", example = "")
    private String validationType;

    @Schema(description = "正则表达式", example = "")
    @Size(max = 256, message = "正则表达式长度不能超过256个字符")
    private String validationPattern;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;

    /** 状态：0 禁用，1 启用。 */
    @jakarta.validation.constraints.Min(0)
    @jakarta.validation.constraints.Max(1)
    private Integer status;

    private String exampleValue;

    private java.math.BigDecimal minValue;

    private java.math.BigDecimal maxValue;
}

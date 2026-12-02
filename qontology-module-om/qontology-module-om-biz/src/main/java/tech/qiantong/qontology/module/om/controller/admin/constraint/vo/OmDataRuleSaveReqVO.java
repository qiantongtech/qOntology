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

package tech.qiantong.qontology.module.om.controller.admin.constraint.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * 数据规则 创建/修改 Request VO om_data_rule
 *
 * @author qOntology
 * @date 2026-10-28
 */
@Schema(description = "数据规则 创建/修改 Request VO")
@Data
public class OmDataRuleSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "项目版本id", example = "")
    @NotNull(message = "项目版本id不能为空")
    private Long versionId;

    @Schema(description = "数据规则名称", example = "")
    @NotBlank(message = "数据规则名称不能为空")
    private String name;

    // 描述和备注为选填；类型专属配置由页面按当前类型提交。
    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "规则类型", example = "")
    @NotBlank(message = "规则类型不能为空")
    private String type;

    @Schema(description = "级别", example = "")
    @NotBlank(message = "级别不能为空")
    private String level;

    @Schema(description = "失败条件关系", example = "")
    @NotBlank(message = "失败条件关系不能为空")
    private String conditionRelation;

    @Schema(description = "有序失败条件数组", example = "")
    @NotBlank(message = "有序失败条件数组不能为空")
    private String conditions;

    @Schema(description = "失败提示", example = "")
    @NotBlank(message = "失败提示不能为空")
    private String failureMessage;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;
}

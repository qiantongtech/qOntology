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
import lombok.Data;
import tech.qiantong.qontology.core.page.PageParam;

/**
 * 数据规则 Request VO 对象 om_data_rule
 *
 * @author qOntology
 * @date 2026-10-28
 */
@Schema(description = "数据规则 Request VO")
@Data
public class OmDataRulePageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID", example = "")
    private Long id;

    @Schema(description = "项目版本id", example = "")
    private Long versionId;

    @Schema(description = "数据规则名称", example = "")
    private String name;

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "规则类型", example = "")
    private String type;

    @Schema(description = "级别", example = "")
    private String level;

    @Schema(description = "失败条件关系", example = "")
    private String conditionRelation;

    @Schema(description = "有序失败条件数组", example = "")
    private String conditions;

    @Schema(description = "失败提示", example = "")
    private String failureMessage;
}

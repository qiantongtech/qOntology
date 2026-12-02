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

package tech.qiantong.qontology.module.om.controller.admin.omtarget.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import tech.qiantong.qontology.core.domain.BaseEntity;
import tech.qiantong.qontology.module.om.enums.AcceptStatusEnum;
import tech.qiantong.qontology.module.om.enums.TargetPriorityEnum;

/**
 * 建模目标 创建/修改 Request VO om_target
 *
 * @author qOntology
 * @date 2026-10-13
 */
@Schema(description = "建模目标 Response VO")
@Data
public class OmTargetSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "项目版本id", example = "")
    private Long versionId;

    @Schema(description = "目标问题：本次建模需要回答的具体业务问题", example = "")
    @NotBlank(message = "目标问题不能为空")
    @Size(max = 256, message = "目标问题长度不能超过256个字符")
    private String question;

    @Schema(description = "问题来源：提出问题的部门、业务角色或需求材料", example = "")
    @NotBlank(message = "问题来源不能为空")
    @Size(max = 256, message = "问题来源长度不能超过256个字符")
    private String questionSource;

    @Schema(description = "业务场景：问题发生的业务流程、参与角色和使用情境", example = "")
    @NotBlank(message = "业务场景不能为空")
    @Size(max = 256, message = "业务场景长度不能超过256个字符")
    private String businessScenarios;

    @Schema(description = "优先级", example = "")
    @NotNull(message = "优先级不能为空")
    private TargetPriorityEnum priority;

    @Schema(description = "验收标准：用于判断建模目标是否达成的明确条件", example = "")
    @NotBlank(message = "验收标准不能为空")
    @Size(max = 256, message = "验收标准长度不能超过256个字符")
    private String acceptCriterion;

    @Schema(description = "验证状态", example = "")
    private AcceptStatusEnum acceptStatus;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;
}

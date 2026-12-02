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
import lombok.Data;
import tech.qiantong.qontology.core.page.PageParam;
import tech.qiantong.qontology.module.om.enums.AcceptStatusEnum;
import tech.qiantong.qontology.module.om.enums.TargetPriorityEnum;

/**
 * 建模目标 Request VO 对象 om_target
 *
 * @author qOntology
 * @date 2026-10-13
 */
@Schema(description = "建模目标 Request VO")
@Data
public class OmTargetPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "ID", example = "")
    private Long id;
    @Schema(description = "项目版本id", example = "")
    private Long versionId;

    @Schema(description = "目标问题", example = "")
    private String question;

    @Schema(description = "问题来源", example = "")
    private String questionSource;

    @Schema(description = "业务场景", example = "")
    private String businessScenarios;

    @Schema(description = "优先级", example = "")
    private String priority;

    @Schema(description = "验收标准", example = "")
    private String acceptCriterion;

    @Schema(description = "验证状态", example = "")
    private String acceptStatus;


}

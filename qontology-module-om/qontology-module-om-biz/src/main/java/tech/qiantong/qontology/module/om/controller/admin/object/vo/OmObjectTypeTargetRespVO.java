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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qontology.core.domain.BaseEntity;
import tech.qiantong.qontology.module.om.enums.AcceptStatusEnum;
import tech.qiantong.qontology.module.om.enums.TargetPriorityEnum;

/**
 * 对象类型关联建模目标响应对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "对象类型关联建模目标响应")
public class OmObjectTypeTargetRespVO extends BaseEntity {

    @Schema(description = "建模目标ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @Schema(description = "目标问题")
    private String question;

    @Schema(description = "问题来源")
    private String questionSource;

    @Schema(description = "业务场景")
    private String businessScenarios;

    @Schema(description = "优先级")
    private TargetPriorityEnum priority;

    @Schema(description = "验证状态")
    private AcceptStatusEnum acceptStatus;

    @Schema(description = "建模目标关联的模型元素数量")
    private Long relatedElementCount;

    @Schema(description = "是否有效：true 有效，false 无效")
    private Boolean validFlag;
}

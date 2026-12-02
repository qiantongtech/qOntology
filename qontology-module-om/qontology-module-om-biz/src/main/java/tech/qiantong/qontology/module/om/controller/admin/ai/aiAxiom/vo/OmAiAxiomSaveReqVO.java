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

package tech.qiantong.qontology.module.om.controller.admin.ai.aiAxiom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** AI候选模型公理创建、修改参数。 */
@Data
@Schema(description = "AI候选模型公理创建、修改参数")
public class OmAiAxiomSaveReqVO {
    private Long id;
    @Positive
    private Long taskId;
    @NotBlank
    @Size(max = 128)
    private String name;
    @Size(max = 512)
    private String description;
    @NotBlank
    private String type;
    @NotBlank
    private String level;
    private Long objectCandidateId;
    private Long otherObjectCandidateId;
    @Size(max = 128)
    private String relationName;
    private Long domainCandidateId;
    private Long rangeCandidateId;
    private Long attributeCandidateId;
    private String typeCategory;
    private String basicTypeCode;
    private Long businessTypeId;
    private String businessTypeSource;
    private String unit;
    private Long decimalPlaces;
    private String format;
    private String enumType;
    private String enumSource;
}

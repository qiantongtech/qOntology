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
 * 模型公理 Request VO 对象 om_model_axiom
 *
 * @author qOntology
 * @date 2026-10-28
 */
@Schema(description = "模型公理 Request VO")
@Data
public class OmModelAxiomPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID", example = "")
    private Long id;

    @Schema(description = "项目版本id", example = "")
    private Long versionId;

    @Schema(description = "模型公理名称", example = "")
    private String name;

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "公理类型", example = "")
    private String type;

    @Schema(description = "级别", example = "")
    private String level;

    @Schema(description = "对象类型id", example = "")
    private Long objectTypeId;

    @Schema(description = "另一对象类型id", example = "")
    private Long otherTypeId;

    @Schema(description = "对象类型关系id", example = "")
    private Long relationId;

    @Schema(description = "Domain对象类型id", example = "")
    private Long domainId;

    @Schema(description = "Range对象类型id", example = "")
    private Long rangeId;

    @Schema(description = "数据属性id", example = "")
    private Long attributeId;

    @Schema(description = "属性值类型分类", example = "")
    private String typeCategory;

    @Schema(description = "基础类型编码", example = "")
    private String basicTypeCode;

    @Schema(description = "业务类型id", example = "")
    private Long businessTypeId;

    @Schema(description = "业务类型来源", example = "")
    private String businessTypeSource;

    @Schema(description = "单位", example = "")
    private String unit;

    @Schema(description = "小数位数", example = "")
    private Long decimalPlaces;

    @Schema(description = "日期格式", example = "")
    private String format;

    @Schema(description = "枚举类型编码", example = "")
    private String enumType;

    @Schema(description = "枚举来源", example = "")
    private String enumSource;
}

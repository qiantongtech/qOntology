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

package tech.qiantong.qontology.module.om.api.constraint.dto;

import lombok.*;

/**
 * 模型公理 DTO 对象 om_model_axiom
 *
 * @author qOntology
 * @date 2026-10-28
 */
@Data
public class OmModelAxiomRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 项目版本id */
    private Long versionId;

    /** 模型公理名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 公理类型 */
    private String type;

    /** 级别 */
    private String level;

    /** 对象类型id */
    private Long objectTypeId;

    /** 另一对象类型id */
    private Long otherTypeId;

    /** 对象类型关系id */
    private Long relationId;

    /** Domain对象类型id */
    private Long domainId;

    /** Range对象类型id */
    private Long rangeId;

    /** 数据属性id */
    private Long attributeId;

    /** 属性值类型分类 */
    private String typeCategory;

    /** 基础类型编码 */
    private String basicTypeCode;

    /** 业务类型id */
    private Long businessTypeId;

    /** 业务类型来源 */
    private String businessTypeSource;

    /** 单位 */
    private String unit;

    /** 小数位数 */
    private Long decimalPlaces;

    /** 日期格式 */
    private String format;

    /** 枚举类型编码 */
    private String enumType;

    /** 枚举来源 */
    private String enumSource;

    /** 是否有效 */
    private Boolean validFlag;

    /** 删除标志 */
    private Boolean delFlag;
}

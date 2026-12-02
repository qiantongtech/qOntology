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
 * 数据规则 DTO 对象 om_data_rule
 *
 * @author qOntology
 * @date 2026-10-28
 */
@Data
public class OmDataRuleRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 项目版本id */
    private Long versionId;

    /** 数据规则名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 规则类型 */
    private String type;

    /** 级别 */
    private String level;

    /** 失败条件关系 */
    private String conditionRelation;

    /** 有序失败条件数组 */
    private String conditions;

    /** 失败提示 */
    private String failureMessage;

    /** 是否有效 */
    private Boolean validFlag;

    /** 删除标志 */
    private Boolean delFlag;
}

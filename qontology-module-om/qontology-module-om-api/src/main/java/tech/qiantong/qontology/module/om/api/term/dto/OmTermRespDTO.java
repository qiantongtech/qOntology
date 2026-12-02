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

package tech.qiantong.qontology.module.om.api.term.dto;

import lombok.*;

/**
 * 术语 DTO 对象 om_term
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Data
public class OmTermRespDTO {

    private static final long serialVersionUID = 1L;

    /** 工作区id */
    private Long workspaceId;

    /** 版本id */
    private Long versionId;

    /** ID */
    private Long id;

    /** 标准名称 */
    private String stdName;

    /** 英文名称 */
    private String enName;

    /** 别名 */
    private String alias;

    /** 缩写 */
    private String abbr;

    /** 来源 */
    private String source;

    /** 描述 */
    private String description;

    /** 是否有效 */
    private Boolean validFlag;

    /** 删除标志 */
    private Boolean delFlag;


}

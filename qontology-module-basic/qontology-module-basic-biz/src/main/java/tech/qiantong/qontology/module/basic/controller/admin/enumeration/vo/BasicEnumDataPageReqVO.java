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

package tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qontology.core.page.PageParam;

/**
 * 枚举数据 Request VO 对象 om_enum_data
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Schema(description = "枚举数据 Request VO")
@Data
public class BasicEnumDataPageReqVO extends PageParam {

    @Schema(description = "工作区id")
    private Long workspaceId;

    private static final long serialVersionUID = 1L;

    @Schema(description = "枚举排序", example = "")
    private Long enumSort;

    @Schema(description = "枚举标签", example = "")
    private String enumLabel;

    @Schema(description = "枚举键值", example = "")
    private String enumValue;

    @Schema(description = "枚举类型", example = "")
    private String enumType;

    @Schema(description = "状态", example = "")
    private String status;




}

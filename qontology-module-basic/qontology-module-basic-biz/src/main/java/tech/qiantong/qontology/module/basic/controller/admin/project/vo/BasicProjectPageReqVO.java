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

package tech.qiantong.qontology.module.basic.controller.admin.project.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qontology.core.page.PageParam;
import tech.qiantong.qontology.module.basic.enums.ProjectStatusEnum;

/**
 * 项目管理 Request VO 对象 basic_project
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Schema(description = "项目管理 Request VO")
@Data
public class BasicProjectPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "ID", example = "")
    private Long id;
    @Schema(description = "项目名称", example = "")
    private String name;

    @Schema(description = "项目领域", example = "")
    private String domain;

    @Schema(description = "命名空间", example = "")
    private String namespace;

    @Schema(description = "状态", example = "")
    private String status;

    @Schema(description = "当前版本", example = "")
    private String currentVersion;




}

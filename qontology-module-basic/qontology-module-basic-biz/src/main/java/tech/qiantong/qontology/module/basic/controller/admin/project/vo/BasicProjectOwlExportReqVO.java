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
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Schema(description = "项目本体导出请求，支持 Turtle 和 RDF/XML")
public class BasicProjectOwlExportReqVO {

    @NotBlank(message = "请输入导出文件名称")
    @Size(max = 128, message = "文件名称不能超过128个字符")
    @Pattern(regexp = "[^\\\\/:*?\"<>|\\p{Cntrl}]+", message = "文件名称不能包含路径分隔符或特殊字符")
    private String fileName;

    @NotNull(message = "请选择导出版本")
    @Positive(message = "导出版本无效")
    private Long versionId;

    @NotBlank(message = "请选择导出格式")
    @Pattern(regexp = "OWL|TURTLE", message = "导出格式只能为OWL或TURTLE")
    private String format;
}

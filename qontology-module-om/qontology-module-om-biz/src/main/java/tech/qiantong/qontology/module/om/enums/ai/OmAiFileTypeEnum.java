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

package tech.qiantong.qontology.module.om.enums.ai;

import java.util.Arrays;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Getter;
import tech.qiantong.qontology.common.exception.ServiceException;

/** AI 辅助建模支持的上传文件类型。 */
@Getter
@AllArgsConstructor
public enum OmAiFileTypeEnum {

    TXT("txt", "TXT 文本"),
    PDF("pdf", "PDF 文档"),
    HTML("html", "HTML 文档"),
    XLSX("xlsx", "Excel 工作簿"),
    XLS("xls", "Excel 工作簿"),
    DOCX("docx", "Word 文档"),
    CSV("csv", "CSV 文本"),
    MD("md", "Markdown 文档"),
    MDX("mdx", "MDX 文档"),
    HTM("htm", "HTML 文档"),
    MARKDOWN("markdown", "Markdown 文档"),
    TTL("ttl", "Turtle 文档");

    private final String extension;
    private final String label;

    /** 根据文件后缀获得文件类型。 */
    public static OmAiFileTypeEnum fromExtension(String extension) {
        String normalized = extension == null ? "" : extension.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(item -> item.extension.equals(normalized))
                .findFirst()
                .orElseThrow(() -> new ServiceException("不支持的文件格式：" + normalized));
    }
}

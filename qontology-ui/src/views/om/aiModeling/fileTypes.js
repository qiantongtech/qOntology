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

export const AI_FILE_TYPES = [
  "txt",
  "pdf",
  "html",
  "xlsx",
  "xls",
  "docx",
  "csv",
  "md",
  "mdx",
  "htm",
  "markdown",
  "ttl",
];

export function getFileExtension(path = "") {
  const name = path.split(/[/\\]/).pop();
  const dot = name.lastIndexOf(".");
  return dot < 0 ? "" : name.slice(dot + 1).trim().toLowerCase();
}

/** 知识文件的显示名称可编辑，优先读取实际存储路径和文件元数据。 */
export function getSystemFileExtension(file) {
  const path = (file.filePath || file.fileUrl || "").split(/[?#]/, 1)[0];
  const suffix = (file.fileSuffix || "").trim().replace(/^\./, "").toLowerCase();
  return getFileExtension(path) || suffix || getFileExtension(file.fileName || "");
}

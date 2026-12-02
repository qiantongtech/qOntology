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

import { listDataType } from "@/api/om/dataType/dataType";

// 当前接口不支持按枚举来源筛选，汇总分页后精确匹配项目枚举，避免全局同名枚举混入关联列表。
export async function loadProjectEnumReferences(params) {
  if (!params.versionId) return [];
  const rows = [];
  // 接口每页最多允许 100 条；超过一页时继续分页读取。
  const pageSize = 100;
  for (let pageNum = 1; ; pageNum += 1) {
    const response = await listDataType({ ...params, dataType: "5", pageNum, pageSize });
    const page = response.data.rows || [];
    rows.push(...page);
    if (!page.length || rows.length >= Number(response.data.total || 0)) break;
  }
  return rows.filter((row) =>
    String(row.versionId) === String(params.versionId) &&
    String(row.dataType) === "5" &&
    (row.enumSource || "PROJECT") === "PROJECT" &&
    (params.enumType === undefined || row.enumType === params.enumType),
  );
}

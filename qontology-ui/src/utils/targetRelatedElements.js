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

import { listType as listObjectTypes } from "@/api/om/object/type";
import { listRelations } from "@/api/om/object/relation";

// 主列表和对象类型详情共用相同的关联元素统计口径。
export async function withTargetRelatedElements(rows, versionId) {
  return Promise.all(rows.map(async (row) => {
    const query = {
      versionId: versionId || row.versionId,
      targetIdList: [row.id],
      pageNum: 1,
      pageSize: 1,
    };
    const results = await Promise.allSettled([
      listObjectTypes(query),
      listRelations(query),
    ]);
    const labels = ["对象类型", "对象类型关系"];
    return {
      ...row,
      relatedElementTags: results.map((result, index) => {
        const count = result.status === "fulfilled" ? result.value.data?.total : null;
        return `${labels[index]}${count ?? "-"}`;
      }),
    };
  }));
}

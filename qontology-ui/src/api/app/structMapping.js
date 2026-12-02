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

import { listType } from '@/api/om/object/type';
import { listAttributes } from '@/api/om/object/attribute';
import { listRelations } from '@/api/om/object/relation';

// 查询当前项目版本的全部对象类型，并保持 qKnow 映射组件的数据结构。
export function getExtSchemaAllList(query = {}) {
    return listType({ pageNum: 1, pageSize: -1, versionId: query.versionId }).then((res) => ({
        ...res,
        data: res?.data?.rows || res?.data?.list || []
    }));
}

// 查询对象类型属性，并适配 qKnow 原有的 schemaId 参数。
export function listAttribute(query = {}) {
    return listAttributes({ pageNum: 1, pageSize: 100, versionId: query.versionId,
        objectTypeId: query.schemaId || query.objectTypeId }).then((res) => {
        const list = res?.data?.rows || res?.data?.list || [];
        return { ...res, data: { ...(res?.data || {}), list, rows: list } };
    });
}

// 查询对象类型关系，并适配 qKnow 原有字段名。
export function listRelation(query = {}) {
    return listRelations({ pageNum: 1, pageSize: 100, versionId: query.versionId }).then((res) => {
        const rows = res?.data?.rows || res?.data?.list || [];
        const startTypeId = query.startSchemaId || query.startTypeId;
        const list = rows.filter((item) => !startTypeId || String(item.startTypeId) === String(startTypeId))
            .map((item) => ({ ...item, relation: item.name }));
        return { ...res, data: { ...(res?.data || {}), list, rows: list } };
    });
}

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

import request from '@/utils/request';

// 查询对象类型属性列表
export function listAttributes(query) {
    return request({
        url: '/om/objectTypeAttribute/list',
        method: 'get',
        params: query
    });
}

// 查询对象类型属性详情
export function getAttribute(id, objectTypeId) {
    return request({
        url: '/om/objectTypeAttribute/' + id,
        method: 'get',
        params: { objectTypeId }
    });
}

// 新增对象类型属性
export function addAttribute(data) {
    return request({
        url: '/om/objectTypeAttribute',
        method: 'post',
        data
    });
}

// 修改对象类型属性
export function updateAttribute(data) {
    return request({
        url: '/om/objectTypeAttribute',
        method: 'put',
        data
    });
}

// 删除对象类型属性，支持批量删除
export function delAttribute(ids, objectTypeId) {
    const idList = Array.isArray(ids) ? ids.join(',') : ids;
    return request({
        url: '/om/objectTypeAttribute/' + idList,
        method: 'delete',
        params: { objectTypeId }
    });
}

// 查询可选业务数据类型
export function listAttributeBusinessDataTypes(objectTypeId, source, versionId) {
    return request({
        url: '/om/objectTypeAttribute/businessDataTypes',
        method: 'get',
        params: { objectTypeId, source, versionId }
    });
}

export function listAttributeEnums(objectTypeId, source) {
    return request({ url: '/om/objectTypeAttribute/enumOptions', method: 'get', params: { objectTypeId, source } });
}

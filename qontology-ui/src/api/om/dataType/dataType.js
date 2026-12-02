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

// 查询数据类型列表
export function listDataType(query) {
    return request({
        url: '/om/dataType/list',
        method: 'get',
        params: query
    });
}

// 查询数据类型详细
export function getDataType(id, versionId) {
    return request({
        url: '/om/dataType/' + id,
        method: 'get',
        params: { versionId }
    });
}

// 新增数据类型
export function addDataType(data) {
    return request({
        url: '/om/dataType',
        method: 'post',
        data: data
    });
}

// 修改数据类型
export function updateDataType(data) {
    return request({
        url: '/om/dataType',
        method: 'put',
        data: data
    });
}

// 删除数据类型
export function delDataType(id, versionId) {
    return request({
        url: '/om/dataType/' + id,
        method: 'delete',
        params: { versionId }
    });
}

// 批量校验业务数据类型是否可删除，返回编号到不可删除原因的映射
export function checkDataTypeDeletable(ids, versionId) {
    return request({
        url: '/om/dataType/checkDeletable',
        method: 'post',
        params: { versionId },
        data: ids
    });
}

export function getEnumTypeDict(versionId, enumSource) {
    return request({ url: '/om/dataType/enumOptions', method: 'get', params: { versionId, enumSource } });
}

// 单独保存状态，避免覆盖其他业务配置。
export function updateDataTypeStatus(data) {
    return request({ url: '/om/dataType/status', method: 'put', data });
}

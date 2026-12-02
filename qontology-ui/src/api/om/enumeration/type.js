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

// 查询枚举类型列表
export function listType(query) {
    return request({
        url: '/om/enumType/list',
        method: 'get',
        params: query
    });
}

// 查询枚举类型详细
export function getType(enumId) {
    return request({
        url: '/om/enumType/' + enumId,
        method: 'get'
    });
}

// 新增枚举类型
export function addType(data) {
    return request({
        url: '/om/enumType',
        method: 'post',
        data: data
    });
}

// 修改枚举类型
export function updateType(data) {
    return request({
        url: '/om/enumType',
        method: 'put',
        data: data
    });
}

// 删除枚举类型
export function delType(enumId) {
    return request({
        url: '/om/enumType/' + enumId,
        method: 'delete'
    });
}

// 批量校验枚举类型是否可删除，返回编号到不可删除原因的映射
export function checkEnumDeletable(enumIds) {
    return request({
        url: '/om/enumType/checkDeletable',
        method: 'post',
        data: enumIds
    });
}

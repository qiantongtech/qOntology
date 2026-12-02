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

// 查询术语列表
export function listTerm(query) {
    return request({
        url: '/om/term/list',
        method: 'get',
        params: query
    });
}

// 查询术语详细
export function getTerm(id) {
    return request({
        url: '/om/term/' + id,
        method: 'get'
    });
}

// 新增术语
export function addTerm(data) {
    return request({
        url: '/om/term',
        method: 'post',
        data: data
    });
}

// 修改术语
export function updateTerm(data) {
    return request({
        url: '/om/term',
        method: 'put',
        data: data
    });
}

// 删除术语
export function delTerm(id) {
    return request({
        url: '/om/term/' + id,
        method: 'delete'
    });
}

// 仅更新术语状态，避免覆盖名称、别名等其他字段。
export function updateTermStatus(data) {
    return request({ url: '/om/term/status', method: 'put', data });
}

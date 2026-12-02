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
import { normalizeModelAxiom, buildModelAxiom } from './convert';

// 查询模型公理列表
export async function listModelAxiom(query) {
    const response = await request({
        url: '/om/modelAxiom/list',
        method: 'get',
        params: query
    });
    response.data.rows = (response.data.rows || []).map(normalizeModelAxiom);
    return response;
}

// 查询模型公理详细
export async function getModelAxiom(id) {
    const response = await request({
        url: '/om/modelAxiom/' + id,
        method: 'get'
    });
    response.data = normalizeModelAxiom(response.data);
    return response;
}

// 新增模型公理
export function addModelAxiom(data) {
    return request({
        url: '/om/modelAxiom',
        method: 'post',
        data: buildModelAxiom(data)
    });
}

// 修改模型公理
export function updateModelAxiom(data) {
    return request({
        url: '/om/modelAxiom',
        method: 'put',
        data: buildModelAxiom(data)
    });
}

// 删除模型公理
export function delModelAxiom(ids) {
    const idList = Array.isArray(ids) ? ids.join(',') : ids;
    return request({
        url: '/om/modelAxiom/' + idList,
        method: 'delete'
    });
}

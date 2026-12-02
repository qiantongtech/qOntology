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

// 查询事件实体关联列表
export function listEvententity(query) {
    return request({
        url: '/app/evententity/list',
        method: 'get',
        params: query
    });
}

// 查询事件实体关联详细
export function getEvententity(id) {
    return request({
        url: '/app/evententity/' + id,
        method: 'get'
    });
}

// 新增事件实体关联
export function addEvententity(data) {
    return request({
        url: '/app/evententity',
        method: 'post',
        data: data
    });
}

// 修改事件实体关联
export function updateEvententity(data) {
    return request({
        url: '/app/evententity',
        method: 'put',
        data: data
    });
}

// 删除事件实体关联
export function delEvententity(id) {
    return request({
        url: '/app/evententity/' + id,
        method: 'delete'
    });
}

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

// 查询事件管理列表
export function listEvent(query) {
    return request({
        url: '/app/event/list',
        method: 'get',
        params: query
    });
}

// 查询事件管理详细
export function getEvent(id) {
    return request({
        url: '/app/event/' + id,
        method: 'get'
    });
}

// 查询事件实体关联详细
export function getEventData(id) {
    return request({
        url: '/app/event/getEventData/' + id,
        method: 'get'
    });
}

// 新增事件管理
export function addEvent(data) {
    return request({
        url: '/app/event',
        method: 'post',
        data: data
    });
}

// 修改事件管理
export function updateEvent(data) {
    return request({
        url: '/app/event',
        method: 'put',
        data: data
    });
}

// 删除事件管理
export function delEvent(id) {
    return request({
        url: '/app/event/' + id,
        method: 'delete'
    });
}

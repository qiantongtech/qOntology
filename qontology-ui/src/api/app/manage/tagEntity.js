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

// 查询实体标签列表
export function listTagEntity(query) {
    return request({
        url: '/kg/tagEntity/list',
        method: 'get',
        params: query
    });
}

// 查询实体标签详细
export function getTagEntity(id) {
    return request({
        url: '/kg/tagEntity/' + id,
        method: 'get'
    });
}

// 新增实体标签
export function addTagEntity(data) {
    return request({
        url: '/kg/tagEntity',
        method: 'post',
        data: data
    });
}

// 修改实体标签
export function updateTagEntity(data) {
    return request({
        url: '/kg/tagEntity',
        method: 'put',
        data: data
    });
}

// 删除实体标签
export function delTagEntity(id) {
    return request({
        url: '/kg/tagEntity/' + id,
        method: 'delete'
    });
}

// 查询实体标签
export function entity(entityId, graphId) {
    return request({
        url: '/kg/tagEntity/entity?entityId=' + entityId + '&graphId=' + graphId + '',
        method: 'get'
    });
}
// 编辑实体标签
export function updateEntityTags(data) {
    return request({
        url: '/kg/tagEntity/updateEntity',
        method: 'put',
        data: data
    });
}

// 删除实体标签
export function deleteEntity(data) {
    return request({
        url: '/kg/tagEntity/deleteEntity',
        method: 'post',
        data: data
    });
}

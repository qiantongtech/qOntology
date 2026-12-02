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

// 查询对象类型列表
export function listType(query) {
    return request({
        url: '/om/objectType/list',
        method: 'get',
        params: query
    });
}

// 查询排除自身及全部下级的对象类型列表
export function listTypeExcludeChild(id) {
    return request({
        url: '/om/objectType/list/exclude/' + id,
        method: 'get'
    });
}

// 查询对象类型详细
export function getType(id) {
    return request({
        url: '/om/objectType/' + id,
        method: 'get'
    });
}

// 新增对象类型
export function addType(data) {
    return request({
        url: '/om/objectType',
        method: 'post',
        data: data
    });
}

// 修改对象类型
export function updateType(data) {
    return request({
        url: '/om/objectType',
        method: 'put',
        data: data
    });
}

// 删除单个对象类型
export function delType(id) {
    return request({
        url: '/om/objectType/' + id,
        method: 'delete'
    });
}

// 批量校验对象类型是否可删除，返回编号到不可删除原因的映射
export function checkTypeDeletable(ids) {
    return request({
        url: '/om/objectType/checkDeletable',
        method: 'post',
        data: ids
    });
}

// 查询可供关联的有效建模目标
export function listTypeTargetOptions(query) {
    return request({
        url: '/om/objectType/targetOptions',
        method: 'get',
        params: query
    });
}

// 查询对象类型已关联的建模目标
export function listTypeTargets(id) {
    return request({
        url: '/om/objectType/' + id + '/targets',
        method: 'get'
    });
}

// 分页查询对象类型已关联的建模目标
export function pageTypeTargets(id, query) {
    return request({
        url: '/om/objectType/' + id + '/targets/page',
        method: 'get',
        params: query
    });
}

// 查询建模目标已关联的对象类型
export function listTypesByTarget(targetId) {
    return request({
        url: '/om/objectType/byTarget/' + targetId,
        method: 'get'
    });
}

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

// 查询对象关系列表
export function listRelations(query) {
    return request({
        url: '/om/objectTypeRelation/list',
        method: 'get',
        params: query
    });
}

// 查询对象关系详情
export function getRelation(id) {
    return request({
        url: '/om/objectTypeRelation/' + id,
        method: 'get'
    });
}

// 查询可选对象类型
export function listRelationTypes(versionId) {
    return request({
        url: '/om/objectTypeRelation/typeOptions',
        method: 'get',
        params: { versionId }
    });
}

// 新增对象关系
export function addRelation(data) {
    return request({
        url: '/om/objectTypeRelation',
        method: 'post',
        data
    });
}

// 修改对象关系
export function updateRelation(data) {
    return request({
        url: '/om/objectTypeRelation',
        method: 'put',
        data
    });
}

// 删除对象关系，支持批量删除
export function delRelation(ids) {
    const idList = Array.isArray(ids) ? ids.join(',') : ids;
    return request({
        url: '/om/objectTypeRelation/' + idList,
        method: 'delete'
    });
}

// 批量校验对象关系是否可删除，返回编号到不可删除原因的映射
export function checkRelationDeletable(ids) {
    return request({
        url: '/om/objectTypeRelation/checkDeletable',
        method: 'post',
        data: ids
    });
}

// 查询可供关联的有效建模目标
export function listRelationTargetOptions(query) {
    return request({
        url: '/om/objectTypeRelation/targetOptions',
        method: 'get',
        params: query
    });
}

// 查询对象关系已关联的建模目标
export function listRelationTargets(id) {
    return request({
        url: '/om/objectTypeRelation/' + id + '/targets',
        method: 'get'
    });
}

// 分页查询对象关系已关联的建模目标
export function pageRelationTargets(id, query) {
    return request({
        url: '/om/objectTypeRelation/' + id + '/targets/page',
        method: 'get',
        params: query
    });
}

// 查询建模目标已关联的对象关系
export function listRelationsByTarget(targetId) {
    return request({
        url: '/om/objectTypeRelation/byTarget/' + targetId,
        method: 'get'
    });
}

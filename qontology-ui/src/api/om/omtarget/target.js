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

import request from '@/utils/request'

// 查询建模目标列表
export function listTarget(query) {
  return request({
    url: '/om/target/list',
    method: 'get',
    params: query
  })
}

// 查询建模目标详细
export function getTarget(id) {
  return request({
    url: '/om/target/' + id,
    method: 'get'
  })
}

// 新增建模目标
export function addTarget(data) {
  return request({
    url: '/om/target',
    method: 'post',
    data: data
  })
}

// 修改建模目标
export function updateTarget(data) {
  return request({
    url: '/om/target',
    method: 'put',
    data: data
  })
}

// 删除建模目标
export function delTarget(id) {
  return request({
    url: '/om/target/' + id,
    method: 'delete'
  })
}

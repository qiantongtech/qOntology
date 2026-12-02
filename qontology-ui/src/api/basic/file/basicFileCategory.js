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

// 查询模型数据文件分类列表
export function listModelDataCategory(query) {
  return request({
    url: '/basic/file/category/list',
    method: 'get',
    params: query
  })
}

// 查询模型数据文件分类详细
export function getModelDataCategory(id) {
  return request({
    url: '/basic/file/category/' + id,
    method: 'get'
  })
}

// 新增模型数据文件分类
export function addModelDataCategory(data) {
  return request({
    url: '/basic/file/category',
    method: 'post',
    data: data
  })
}

// 修改模型数据文件分类
export function updateModelDataCategory(data) {
  return request({
    url: '/basic/file/category',
    method: 'put',
    data: data
  })
}

// 删除模型数据文件分类
export function delModelDataCategory(id) {
  return request({
    url: '/basic/file/category/' + id,
    method: 'delete'
  })
}

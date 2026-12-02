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

// 查询项目版本列表
export function listProjectVersion(query) {
  return request({
    url: '/basic/projectVersion/list',
    method: 'get',
    params: query
  })
}

// 查询项目版本详细
export function getProjectVersion(id) {
  return request({
    url: '/basic/projectVersion/' + id,
    method: 'get'
  })
}

// 新增项目版本
export function addProjectVersion(data) {
  return request({
    url: '/basic/projectVersion',
    method: 'post',
    data: data
  })
}

// 修改项目版本
export function updateProjectVersion(data) {
  return request({
    url: '/basic/projectVersion',
    method: 'put',
    data: data
  })
}

// 单独修改项目版本启用状态，避免覆盖版本号、基准版本等其他字段
export function updateProjectVersionStatus(data) {
  return request({
    url: '/basic/projectVersion/status',
    method: 'put',
    data: data
  })
}

// 删除项目版本
export function delProjectVersion(id) {
  return request({
    url: '/basic/projectVersion/' + id,
    method: 'delete'
  })
}

// 获取项目版本下拉选择框数据
export function getProjectVersionDict(projectId) {
  return request({
    url: '/basic/projectVersion/projectVersionDict',
    method: 'get',
    params: { projectId: projectId },
  })
}

// 获取项目版本下拉选择框数据
export function getVersionDiffStats(versionId) {
  return request({
    url: '/basic/projectVersion/versionDiffStats',
    method: 'get',
    params: { versionId: versionId },
  })
}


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

// 查询项目管理列表
export function listProject(query) {
  return request({
    url: '/basic/project/list',
    method: 'get',
    params: query
  })
}

// 查询项目管理详细
export function getProject(id) {
  return request({
    url: '/basic/project/' + id,
    method: 'get'
  })
}

// 新增项目管理
export function addProject(data) {
  return request({
    url: '/basic/project',
    method: 'post',
    data: data
  })
}

// 修改项目管理
export function updateProject(data) {
  return request({
    url: '/basic/project',
    method: 'put',
    data: data
  })
}

// 删除项目管理
export function delProject(id) {
  return request({
    url: '/basic/project/' + id,
    method: 'delete'
  })
}

// 获取所有项目字典
export function projectDict() {
  return request({
    url: '/basic/project/projectDict',
    method: 'get'
  })
}

// 仅查询当前项目的版本，复用项目导出权限。
export function listOwlExportVersions(projectId) {
  return request({url: `/basic/project/${projectId}/export/versions`, method: 'get'});
}

export function exportProjectOwl(projectId, data) {
  return request({
    url: `/basic/project/${projectId}/export/owl`, method: 'post', data,
    responseType: 'blob', timeout: 120000
  });
}

// 本体导出，按 format 返回 Turtle 或 RDF/XML。
export function exportProjectOntology(projectId, data) {
  return request({
    url: `/basic/project/${projectId}/export`, method: 'post', data,
    responseType: 'blob', timeout: 120000
  });
}

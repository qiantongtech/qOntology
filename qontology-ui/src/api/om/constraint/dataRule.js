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
import { normalizeDataRule, buildDataRule } from './convert';

// 查询数据规则列表
export async function listDataRule(query) {
  const response = await request({
    url: '/om/dataRule/list',
    method: 'get',
    params: query
  });
  response.data.rows = (response.data.rows || []).map(normalizeDataRule);
  return response;
}

// 查询数据规则详细
export async function getDataRule(id) {
  const response = await request({
    url: '/om/dataRule/' + id,
    method: 'get'
  });
  response.data = normalizeDataRule(response.data);
  return response;
}

// 新增数据规则
export function addDataRule(data) {
  return request({
    url: '/om/dataRule',
    method: 'post',
    data: buildDataRule(data)
  });
}

// 修改数据规则
export function updateDataRule(data) {
  return request({
    url: '/om/dataRule',
    method: 'put',
    data: buildDataRule(data)
  });
}

// 删除数据规则
export function delDataRule(ids) {
  const idList = Array.isArray(ids) ? ids.join(',') : ids;
  return request({
    url: '/om/dataRule/' + idList,
    method: 'delete'
  });
}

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

/*
 * @file qa.js
 * @description 本体知识问答接口。
 */

import { fetchEventSource } from '@microsoft/fetch-event-source'

import request from '@/utils/request'
import { getToken } from '@/utils/auth'

/**
 * 提交本体知识问答并持续接收 SSE 事件。
 * @param {AbortController} controller 请求取消控制器。
 * @param {Object} data 问题、项目ID和项目版本ID。
 * @param {Function} onMessage 已解析的问答事件回调。
 * @returns {Promise<void>} 连接结束后返回。
 */
export function askOntologyQa(controller, data, onMessage) {
  return fetchEventSource(`${import.meta.env.VITE_APP_BASE_API}/om/qa/ask`, {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${getToken()}`,
      Accept: 'text/event-stream',
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(data),
    openWhenHidden: true,
    signal: controller.signal,
    async onopen(response) {
      const contentType = response.headers.get('content-type') || ''
      if (!response.ok || !contentType.startsWith('text/event-stream')) {
        let message = `问答服务连接失败（${response.status}）`
        if (response.ok) {
          message = `问答服务响应类型异常（${contentType || '未知'}）`
        }
        try {
          const payload = JSON.parse(await response.text())
          message = payload.msg || payload.message || message
        } catch {
          // 非 JSON 错误响应保留 HTTP 状态提示。
        }
        throw new Error(message)
      }
    },
    onmessage(message) {
      if (!message.data) return
      onMessage(JSON.parse(message.data))
    },
    onerror(error) {
      throw error
    }
  })
}

/**
 * 查询当前用户的问答会话列表。
 * @param {string} [title] 标题模糊搜索关键字。
 * @returns {Promise} 会话列表响应。
 */
export function listQaSessions(title) {
  return request({
    url: '/om/qa/sessions',
    method: 'get',
    params: { title }
  })
}

/**
 * 查询指定会话的全部问答消息。
 * @param {number|string} sessionId 会话ID。
 * @returns {Promise} 消息列表响应。
 */
export function listQaSessionMessages(sessionId) {
  return request({
    url: `/om/qa/sessions/${sessionId}/messages`,
    method: 'get'
  })
}

/**
 * 删除指定问答会话。
 * @param {number|string} sessionId 会话ID。
 * @returns {Promise} 删除结果响应。
 */
export function deleteQaSession(sessionId) {
  return request({
    url: `/om/qa/sessions/${sessionId}`,
    method: 'delete'
  })
}

/** 删除消息；用户问题同时删除其后同轮回答。 */
export function deleteQaMessage(sessionId, messageId) {
  return request({
    url: `/om/qa/sessions/${sessionId}/messages/${messageId}`,
    method: 'delete'
  })
}

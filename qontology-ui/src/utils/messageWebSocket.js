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

// 未配置独立 WebSocket 服务时，走当前站点的 /websocket/ 反向代理。
export function getMessageWebSocketUrl(userId, base = import.meta.env.VITE_APP_WEBSOCKET_API, origin = window.location.origin) {
    if (userId == null || String(userId).trim() === '' || userId === 'undefined' || userId === 'null') return null;
    const url = new URL(base || '/', origin);
    url.protocol = url.protocol === 'https:' || url.protocol === 'wss:' ? 'wss:' : 'ws:';
    url.pathname = `${url.pathname.replace(/\/$/, '')}/websocket/message/${encodeURIComponent(userId)}`;
    url.search = '';
    url.hash = '';
    return url.href;
}

/**
 * 仅允许打开抽取任务详情，避免直接使用消息中的任意地址。
 * @param {object} message 站内消息
 * @returns {string} 任务详情地址，无关联任务时返回空串
 */
export function getExtractionTaskUrl(message) {
  const url = message?.entityUrl || '';
  return /^\/app\/(structTask|unstructTask)\/detail\?taskId=\d+$/.test(url) ? url : '';
}

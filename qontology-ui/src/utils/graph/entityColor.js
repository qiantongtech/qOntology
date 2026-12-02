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

const DEFAULT_ENTITY_COLOR = '#89B8FF';

/**
 * 使用节点已保存的类型颜色，缺少合法色值时使用统一默认色。
 * @param {Object} entity 图谱实体
 * @returns {string} 六位十六进制颜色
 */
export function getEntityTypeColor(entity) {
    const color = entity?.schemaColor;
    return typeof color === 'string' && /^#[0-9a-fA-F]{6}$/.test(color)
        ? color
        : DEFAULT_ENTITY_COLOR;
}

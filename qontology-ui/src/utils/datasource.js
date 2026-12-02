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

/**
 * 获取数据源类型对应图标
 * @param {string} type 数据源类型（字典 datasource_type 的 value）
 * @returns {string|null} 图标地址，无匹配时返回 null
 */
export function getDatasourceIcon(type) {
    switch (type) {
        case 'DM8':
            return new URL('@/assets/common/images/DM8.svg', import.meta.url).href;
        case 'Oracle':
        case 'Oracle11':
            return new URL('@/assets/common/images/Oracle.svg', import.meta.url).href;
        case 'MySql':
            return new URL('@/assets/common/images/MySQL.svg', import.meta.url).href;
        case 'Hive':
            return new URL('@/assets/common/images/Hive.svg', import.meta.url).href;
        case 'Sqlerver':
        case 'SQL_Server':
        case 'SQL_Server2008':
            return new URL('@/assets/common/images/SQL_Server.svg', import.meta.url).href;
        case 'Kafka':
            return new URL('@/assets/common/images/kafka.svg', import.meta.url).href;
        case 'HDFS':
            return new URL('@/assets/common/images/hdfs.svg', import.meta.url).href;
        case 'SHELL':
            return new URL('@/assets/common/images/SHELL.png', import.meta.url).href;
        case 'Kingbase8':
            return new URL('@/assets/common/images/Kingbase8.svg', import.meta.url).href;
        case 'Doris':
            return new URL('@/assets/common/images/doris.svg', import.meta.url).href;
        default:
            return null;
    }
}

/**
 * 数据源类型对应的标签颜色（el-tag 的 type）
 * key 用大写形式，兼容 SQL_Server / Sqlerver 等写法
 */
const TAG_TYPE_MAP = {
    MYSQL: 'primary',
    ORACLE: 'primary',
    ORACLE11: 'primary',
    DM8: 'info',
    KINGBASE8: 'info',
    DORIS: 'info',
    SQL_SERVER: 'info',
    SQL_SERVER2008: 'info',
    SQLERVER: 'info',
    HIVE: 'warning',
    KAFKA: 'warning',
    HDFS: 'success'
};

/**
 * 获取数据源类型对应的标签颜色
 * @param {string} type 数据源类型（字典 datasource_type 的 value）
 * @returns {string} el-tag 的 type，未配置时返回 primary
 */
export function getDatasourceTagType(type) {
    if (!type) return 'primary';
    return TAG_TYPE_MAP[String(type).toUpperCase()] || 'primary';
}

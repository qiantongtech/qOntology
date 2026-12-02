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

/* Layout */
import Layout from '@/layout/index.vue';

// 示例模块动公共路由
export default [
    {
        path: '/basic',
        component: Layout,
        hidden: true,
        children: [
            // 枚举详情沿用列表菜单高亮；禁用缓存，重新进入时加载最新概要与关联数据。
            {
                path: 'basicEnum/detail/:enumId(\\d+)',
                component: () => import('@/views/basic/enumeration/detail/index.vue'),
                permissions: ['basic:enumeration:type:query'],
                name: 'BasicEnumDetail',
                meta: { title: '枚举详情', activeMenu: '/basic/basicEnum', noCache: true }
            },
            // 项目详情沿用列表菜单高亮；禁用缓存，重新进入时加载最新概要与项目版本。
            {
                path: 'project/detail',
                component: () => import('@/views/basic/project/detail/index.vue'),
                permissions: ['basic:project:project:query'],
                name: 'BasicProjectDetail',
                meta: { title: '项目详情', activeMenu: '/basic/project', noCache: true }
            },
            {
                path: 'project/detail/versionDiff',
                hidden: true,
                component: () => import('@/views/basic/projectVersion/versionDiff.vue'),
                name: 'projectDetailVersionDiff',
                // 版本对比不属于项目详情入口，侧栏始终高亮版本管理；禁用缓存，避免对比结果沿用旧版本。
                meta: { title: '版本对比', activeMenu: '/basic/project', noCache: true }
            },
            // 文件详情已改为列表页弹窗只读态，不再占用独立路由。
            {
                path: 'basicEnum/enum/data/:enumId(\\d+)',
                component: () => import('@/views/basic/enumeration/data/index.vue'),
                permissions: ['basic:enumeration:data:list'],
                name: 'BasicEnumData',
                meta: { title: '枚举数据', activeMenu: '/basic/basicEnum' }
            },
            {
                path: 'llm/modelMarket/detail',
                hidden: true,
                component: () => import('@/views/basic/llm/modelMarket/detail/index.vue'),
                name: 'ModelMarketDetail',
                meta: { title: '模型详情', activeMenu: '/basic/llm/modelMarket' }
            },
            {
                path: 'llm/myModel/detail',
                hidden: true,
                component: () => import('@/views/basic/llm/modelMarket/detail/index.vue'),
                name: 'myModelDetail',
                meta: { title: '模型详情', activeMenu: '/basic/llm/myModel' }
            }
        ]
    },
];

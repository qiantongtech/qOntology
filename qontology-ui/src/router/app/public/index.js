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

import Layout from '@/layout/index.vue';

export default [
    {
        path: '/app/businessAgent/config/:id?',
        component: Layout,
        hidden: true,
        children: [{
            path: '',
            component: () => import('@/views/app/businessAgent/config.vue'),
            name: 'AppBusinessAgentConfig',
            meta: { title: '智能体配置', activeMenu: '/app/businessAgent' }
        }]
    },
    {
        path: '/app/unstructTask/detail',
        component: Layout,
        hidden: true,
        children: [{
            path: '',
            component: () => import('@/views/app/unstructTask/detail/index.vue'),
            name: 'AppUnstructTaskDetail',
            meta: { title: '非结构化抽取详情', activeMenu: '/app/graph/unstructTask' }
        }]
    },
    {
        path: '/app/structTask/add',
        component: Layout,
        hidden: true,
        children: [{
            path: '',
            component: () => import('@/views/app/structTask/add/index.vue'),
            name: 'AppStructTaskAdd',
            meta: { title: '结构化抽取配置', activeMenu: '/app/graph/structTask' }
        }]
    },
    {
        path: '/app/structTask/detail',
        component: Layout,
        hidden: true,
        children: [{
            path: '',
            component: () => import('@/views/app/structTask/detail/index.vue'),
            name: 'AppStructTaskDetail',
            meta: { title: '结构化抽取详情', activeMenu: '/app/graph/structTask' }
        }]
    },
    {
        path: '/app/extractResults',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/app/extractResults/index.vue'),
                hidden: true,
                name: 'AppExtractResults',
                meta: {title: '抽取结果', activeMenu: '/app/graph/structTask', noCache: true}
            }
        ]
    }
];

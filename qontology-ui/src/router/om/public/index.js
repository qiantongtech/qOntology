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
        path: '/om',
        component: Layout,
        hidden: true,
        children: [
            {
                path: ':versionId/target/detail',
                component: () => import('@/views/om/omtarget/detail/index.vue'),
                hidden: true,
                name: 'OmTargetDetail',
                meta: { title: '建模目标详情', activeMenu: '/om/:versionId/target' },
            },
            {
                path: ':versionId/target/detail/object/type/detail/:id(\\d+)',
                component: () => import('@/views/om/om/object/type/detail/index.vue'),
                hidden: true,
                name: 'OmTargetDetailObjectType',
                meta: { title: '对象类型详情', activeMenu: '/om/:versionId/target'},
            },
            {
                path: ':versionId/aiModeling',
                component: () => import('@/views/om/aiModeling/index.vue'),
                name: 'AiModeling',
                meta: { title: 'AI辅助建模', activeMenu: '/om/:versionId/aiModeling' }
            },
            {
                path: ':versionId/aiModeling/add',
                component: () => import('@/views/om/aiModeling/add/index.vue'),
                hidden: true,
                name: 'AiModelingAdd',
                meta: { title: 'AI辅助建模任务', activeMenu: '/om/:versionId/aiModeling' }
            },
            {
                path: ':versionId/aiModeling/detail/:id(\\d+)',
                component: () => import('@/views/om/aiModeling/detail/index.vue'),
                name: 'AiModelingDetail',
                meta: { title: 'AI辅助建模详情', activeMenu: '/om/:versionId/aiModeling' }
            },
            {
                path: ':versionId/projectVersion/diff',
                hidden: true,
                component: () => import('@/views/basic/projectVersion/versionDiff.vue'),
                name: 'projectVersionDiff',
                meta: { title: '版本对比', activeMenu: '/om/:versionId/projectVersion' }
            }
        ]
    },
];

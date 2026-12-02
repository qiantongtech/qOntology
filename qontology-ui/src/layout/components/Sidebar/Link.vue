<!--
This file is part of qOntology.

Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.

Use, reproduction, modification, and distribution of this file are
subject to the terms of the LICENSE file in the project root directory.

For both commercial and non-commercial use, you must comply with the
requirements in LICENSE to retain the qOntology logo, copyright notices,
license notices, and attribution information. Any removal, concealment,
obscuring, replacement, or modification of such marks or notices requires
a separate commercial license obtained in advance from
Jiangsu Qiantong Technology Co., Ltd.

When reproducing, modifying, or distributing this file or derivative
source code, you must retain this file header notice in its entirety.

This notice is a summary of the license terms. The LICENSE file governs
the specific rights and obligations.

Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html
-->

<template>
    <component :is="type" v-bind="linkProps()">
        <slot />
    </component>
</template>

<script setup>
    import { isExternal } from '@/utils/validate';
    import {useRoute} from 'vue-router';

    const route = useRoute();

    const props = defineProps({
        to: {
            type: [String, Object],
            required: true
        }
    });

    const isExt = computed(() => {
        return isExternal(props.to);
    });

    const type = computed(() => {
        if (isExt.value) {
            return 'a';
        }
        return 'router-link';
    });

    function resolveParams(path) {
        return path.replace(/:(\w+)/g, (match, key) => {
            const value = route.params[key];
            return value == null ? match : encodeURIComponent(String(value));
        });
    }

    function linkProps() {
        if (isExt.value) {
            return {
                href: props.to,
                target: '_blank',
                rel: 'noopener'
            };
        }
        return {
            // 菜单地址包含 :versionId 时，链接本身也要使用当前版本，
            // 避免 router-link 与菜单点击处理分别跳到两个地址。
            to: typeof props.to === 'string'
                ? resolveParams(props.to)
                : {...props.to, ...(props.to.path ? {path: resolveParams(props.to.path)} : {})}
        };
    }
</script>

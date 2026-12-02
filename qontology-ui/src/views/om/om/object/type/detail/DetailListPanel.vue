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
    <div>
        <div class="justify-end mb15">
            <right-toolbar :search="false" :columns="visibleColumns" @queryTable="emit('refresh')" />
        </div>
        <el-table :data="rows" row-key="id" stripe height="48vh">
            <el-table-column
                v-for="column in visibleColumns.filter((item) => item.visible)"
                :key="column.prop"
                :prop="column.prop"
                :label="column.label"
                :min-width="column.width"
                :align="column.prop === 'operation' ? 'center' : 'left'"
                :fixed="column.prop === 'operation' ? 'right' : undefined"
                :show-overflow-tooltip="{ effect: 'light' }"
            >
                <template #default="{ row }">{{ row[column.prop] ?? '-' }}</template>
            </el-table-column>
            <template #empty>
                <div class="emptyBg">
                    <img src="@/assets/common/images/empty-state/noData.png" :alt="emptyText" />
                    <p>{{ emptyText }}</p>
                </div>
            </template>
        </el-table>
    </div>
</template>

<script setup>
    import { ref, watch } from 'vue';
    const props = defineProps({
        columns: { type: Array, required: true },
        rows: { type: Array, default: () => [] },
        emptyText: { type: String, default: '暂无记录' }
    });
    const emit = defineEmits(['refresh']);
    const visibleColumns = ref([]);
    watch(
        () => props.columns,
        (columns) => {
            visibleColumns.value = columns.map((column, key) => ({ ...column, key, visible: true }));
        },
        { immediate: true }
    );
</script>

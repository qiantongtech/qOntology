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
    <div v-loading="loading">
        <div class="target-toolbar mb15">
            <guide-tip-panel type="plain" class="target-note">
                <template #title-append>
                    <span>展示当前对象关系关联的建模目标，便于核对该关系的设计是否符合目标要求。</span>
                </template>
            </guide-tip-panel>
            <right-toolbar :search="false" :columns="columns" @queryTable="getList" />
        </div>
        <TargetTable
            :targets="targets"
            :columns="columns"
            :version-id="versionId"
            @sort-change="handleSortChange"
        />
        <pagination
            v-show="total > 0"
            :total="total"
            v-model:page="query.pageNum"
            v-model:limit="query.pageSize"
            :auto-scroll="false"
            @pagination="getList"
        />
    </div>
</template>
<script setup>
    import { onBeforeUnmount, reactive, ref, watch } from 'vue';
    import { InfoFilled } from '@element-plus/icons-vue';
    import { pageRelationTargets } from '@/api/om/object/relation';
    import { useOntologyVersion } from '@/views/om/useOntologyVersion';
    import TargetTable from '@/views/om/om/object/type/TargetTable.vue';
    const props = defineProps({ relationId: { type: [String, Number], required: true } });
    // 关联元素需要按当前版本补充对象类型/关系标签，与建设目标列表页保持一致。
    const { versionId } = useOntologyVersion();
    const targets = ref([]);
    const loading = ref(false);
    const total = ref(0);
    const columns = ref(
        [
            { prop: 'id', label: '编号' },
            { prop: 'question', label: '目标问题' },
            { prop: 'questionSource', label: '问题来源' },
            { prop: 'businessScenarios', label: '业务场景' },
            { prop: 'priority', label: '优先级' },
            { prop: 'relatedElementCount', label: '关联元素' },
            { prop: 'acceptStatus', label: '验证状态' },
            { prop: 'createBy', label: '创建人' },
            { prop: 'createTime', label: '创建时间' }
        ].map((column, key) => ({ ...column, key, visible: true }))
    );
    const query = reactive({ pageNum: 1, pageSize: 10, orderByColumn: 'createTime', isAsc: 'descending' });
    let requestId = 0;
    async function getList() {
        const request = ++requestId;
        loading.value = true;
        try {
            const response = await pageRelationTargets(props.relationId, { ...query });
            if (request !== requestId) return;
            total.value = response.data.total;
            const maxPage = Math.max(1, Math.ceil(total.value / query.pageSize));
            if (query.pageNum > maxPage) {
                query.pageNum = maxPage;
                return await getList();
            }
            targets.value = response.data.rows || [];
        } catch {
            if (request === requestId) {
                targets.value = [];
                total.value = 0;
            }
        } finally {
            if (request === requestId) loading.value = false;
        }
    }
    function handleSortChange({ prop, order }) {
        query.orderByColumn = order ? prop : undefined;
        query.isAsc = order || undefined;
        query.pageNum = 1;
        getList();
    }
    watch(
        () => props.relationId,
        () => {
            query.pageNum = 1;
            targets.value = [];
            total.value = 0;
            getList();
        },
        { immediate: true }
    );
    onBeforeUnmount(() => {
        ++requestId;
    });
</script>

<style scoped lang="scss">
    .target-toolbar {
        display: flex;
        align-items: center;
        justify-content: space-between;
        flex-wrap: wrap;
        gap: 12px;
    }
    .target-note.guide-tip.plain :deep(.tip-header .tip-title) {
        gap: 6px;
    }
    .target-note-icon {
        flex-shrink: 0;
        font-size: 14px;
    }
</style>

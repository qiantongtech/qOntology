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
  <div class="graph-table">
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar
          :items="searchStore.items"
          :params="tableStore.params"
          :table-ref="tableRef"
          :config="{ collapsedCount: 4 }"
        />
      </template>

      <qt-table v-bind="tableStore" ref="tableRef" />
    </qt-wrap>
  </div>
</template>

<script setup name="TableView">
import { getTableGraph } from "@/api/app/graph/index";

const route = useRoute();
const tableRef = ref();

/** 适配图谱表格接口数据结构。 */
async function requestTableData(params) {
  const { createTime, ...query } = params;
  const [beginTime, endTime] = Array.isArray(createTime) ? createTime : [];
  const response = await getTableGraph({
    ...query,
    graphId: route.params.kgId,
    beginTime,
    endTime,
  });
  return {
    data: {
      rows: response.data?.relationships || [],
      total: response.data?.total || 0,
    },
  };
}

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
    },
  },
  columns: [
    {
      label: "编号",
      prop: "id",
      width: 60,
      sortable: "custom",
      sortableKey: "id",
    },
    { label: "主体", prop: "startName", align: "left", minWidth: 200 },
    {
      label: "主体概念",
      prop: "startSchemaName",
      align: "left",
      minWidth: 150,
    },
    { label: "谓词/关系", prop: "relationType", align: "left", minWidth: 150 },
    { label: "客体", prop: "endName", align: "left", minWidth: 200 },
    { label: "客体概念", prop: "endSchemaName", align: "left", minWidth: 150 },
    {
      label: "创建时间",
      prop: "createTime",
      date: "{y}-{m}-{d}",
      width: 180,
      minWidth: 180,
      sortable: "custom",
    },
  ],
  func: requestTableData,
  params: {
    startEntityName: null,
    startSchemaName: null,
    relationName: null,
    endEntityName: null,
    endSchemaName: null,
    createTime: null,
  },
});

const searchStore = reactive({
  items: [
    {
      label: "主体",
      prop: "startEntityName",
      component: { is: "input", placeholder: "请输入主体名称" },
    },
    {
      label: "主体概念",
      prop: "startSchemaName",
      component: { is: "input", placeholder: "请输入主体概念" },
    },
    {
      label: "谓词/关系",
      prop: "relationName",
      component: { is: "input", placeholder: "请输入谓词/关系" },
    },
    {
      label: "客体",
      prop: "endEntityName",
      component: { is: "input", placeholder: "请输入客体名称" },
    },
    {
      label: "客体概念",
      prop: "endSchemaName",
      component: { is: "input", placeholder: "请输入客体概念" },
    },
    {
      label: "创建时间",
      prop: "createTime",
      component: {
        is: "date-picker",
        type: "daterange",
        valueFormat: "YYYY-MM-DD",
        rangeSeparator: "-",
        startPlaceholder: "开始日期",
        endPlaceholder: "结束日期",
      },
    },
  ],
});
</script>

<style scoped lang="scss">
.graph-table {
  min-height: 100%;
}
</style>

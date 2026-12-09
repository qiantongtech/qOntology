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
  <qt-table v-bind="tableStore" ref="tableRef">
    <template #name="{ row }">
      <span>{{ row.name }}</span>
      <el-tag v-if="row.defaultModel" class="ml5" size="small">系统默认</el-tag>
    </template>
    <template #type="{ row }">
      <dict-tag :options="ai_model_tag" :value="row.type" />
    </template>
    <template #status="{ row }">
      <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="changeModel(row.status, row)" />
    </template>
    <template #handle>
      <el-button link type="primary" icon="Edit" :disabled="true">编辑</el-button>
      <el-button link type="danger" icon="Delete" :disabled="true">删除</el-button>
    </template>
  </qt-table>
</template>

<script setup>
import { changeModelEnable, getModelPage } from "@/api/basic/llm/myModel/myModel.js";

const { proxy } = getCurrentInstance();
const { ai_model_tag } = proxy.useDict("ai_model_tag");

const props = defineProps({
  keyId: {
    type: Number,
    default: null,
  },
});

const tableRef = ref();

/**
 * 包装接口函数，将后端返回的 res.data.list 适配为 qt-table 期望的 res.data.rows。
 * qt-table 内部的 getList 只识别 res.data.rows 字段。
 */
function fetchModelList(params) {
  return getModelPage(params).then((res) => ({
    ...res,
    data: {
      rows: res.data.list || [],
      total: res.data.total || 0,
    },
  }));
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
      label: "编号", prop: "id", align: "center", width: 55,
      minWidth: 55, sortable: true
    },
    { label: "模型名称", prop: "name", slot: "name", align: "left"},
    { label: "模型类型", prop: "type", slot: "type", align: "center" },
    { label: "启用/禁用", prop: "status", slot: "status", align: "center" },
    {
      label: "创建人",
      prop: "createBy",
      width: 120,
      minWidth: 120,
      align: "left",
    },
    {
      label: "创建时间",
      prop: "createTime",
      date: true,
      width: 180,
      minWidth: 180,
      align: "center",
      sortable: "custom",
      sortOrders: ["descending", "ascending", null],
    },
    {
      label: "操作",
      slot: "handle",
      width: 240,
      minWidth: 240,
      align: "center",
      fixed: "right",
    },
  ],
  func: fetchModelList,
  params: {
    keyId: null,
    workspaceId: null,
    code: null,
    name: null,
    description: null,
    createTime: null,
  },
});

/**
 * 大模型管理
 * @param isEnable 是否启用
 * @param row 行数据
 */
function changeModel(isEnable, row) {
  let data = {
    keyId: props.keyId,
    name: row.name,
    status: isEnable,
  };

  const text = isEnable === 0 ? "关闭" : "启用";
  proxy.$modal
    .confirm('确认"' + text + '""' + row.name + '"模型吗?')
    .then(function () {
      return changeModelEnable(data);
    })
    .then(() => {
      proxy.$modal.msgSuccess(text + "成功");
      tableRef.value?.getList();
    })
    .catch(function () {
      row.status = row.status === 0 ? 1 : 0;
    });
}

watch(
  () => props.keyId,
  (val) => {
    if (val) {
      tableStore.params.keyId = val;
      tableRef.value?.getList();
    }
  },
  { immediate: true }
);
</script>

<style scoped lang="scss"></style>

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
  <el-form label-width="90px" label-position="right" class="enum-detail-form">
    <el-form-item v-for="item in fields" :key="item.prop" :label="item.label">
      <dict-tag
        v-if="item.prop === 'status'"
        :options="statusOptions"
        :value="row.status || '0'"
      />
      <div v-else class="form-readonly" :class="{ textarea: item.prop === 'remark' }">
        <template v-if="item.prop === 'createBy'">{{ row.createBy || '-' }}</template>
        <template v-else-if="item.prop === 'contact'">{{ (row.creatorId != null && creatorPhones[String(row.creatorId)]) ? creatorPhones[String(row.creatorId)] : '-' }}</template>
        <template v-else>{{ displayValue(item.prop) }}</template>
      </div>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { useCreatorPhones } from "@/utils/useCreatorPhones";

const props = defineProps({
  row: { type: Object, default: () => ({}) },
  fields: { type: Array, default: () => [] },
  statusOptions: { type: Array, default: () => [] },
});
const { proxy } = getCurrentInstance();
const { creatorPhones } = useCreatorPhones();

function displayValue(prop) {
  if (["createTime", "updateTime"].includes(prop)) {
    return proxy.parseTime(props.row[prop], "{y}-{m}-{d} {h}:{i}") || "-";
  }
  return props.row[prop] ?? "-";
}
</script>

<style scoped>
.form-readonly {
  box-sizing: border-box;
  width: 100%;
  min-height: 34px;
  padding: 0 10px;
  display: flex;
  align-items: center;
  border: 1px solid #f1f1f1;
  background: #fcfcfc;
  white-space: pre-wrap;
  word-break: break-all;
}
.form-readonly.textarea {
  min-height: 85px;
  display: block;
  padding-top: 8px;
}
</style>

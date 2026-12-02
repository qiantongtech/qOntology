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
  <div class="qt-table-info">
    <div class="qt-table-info__main">
      <span class="info-title" :title="title">{{ title }}</span>
    </div>
    <div class="info-desc" :title="row.description">{{ row.description || "-" }}</div>
  </div>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({
  row: { type: Object, required: true },
});
const title = computed(() => {
  const { stdName, enName } = props.row;
  return enName ? `${stdName || "-"}（${enName}）` : stdName || "-";
});
</script>

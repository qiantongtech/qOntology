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
  <el-dialog
    v-model="visible"
    title="数据来源"
    width="800px"
    :close-on-click-modal="false"
    draggable
  >
    <el-card
      v-for="item in evidences"
      :key="item.id"
      class="mb15"
      shadow="hover"
    >
      <template #header>
        <span>{{ item.file_name || "来源文件" }}</span>
        <el-tag class="ml10" size="small">{{ location(item) }}</el-tag>
      </template>
      <div class="evidence-content">{{ item.content }}</div>
    </el-card>
    <div v-if="!evidences.length" class="emptyBg">
      <img
        src="@/assets/common/images/empty-state/noData.png"
        alt="暂无记录"
      />
      <p>暂无记录</p>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
const props = defineProps({
  modelValue: Boolean,
  evidences: { type: Array, default: () => [] },
});
const emit = defineEmits(["update:modelValue"]);
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value),
});

/** 格式化候选数据在原始文件中的位置。 */
function location(item) {
  return (
    [
      item.page_no && `第${item.page_no}页`,
      item.chapter_path,
      item.paragraph_no && `第${item.paragraph_no}段`,
      item.row_no && `行${item.row_no}`,
      item.column_no && `列${item.column_no}`,
    ]
      .filter(Boolean)
      .join(" / ") || `证据块${item.block_no || "-"}`
  );
}
</script>

<style scoped>
.evidence-content {
  white-space: pre-wrap;
}
</style>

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

<!-- 我的消息列表和顶部消息入口共用的详情弹窗 -->
<template>
  <teleport to="body">
    <div class="app-container message-detail-host">
      <el-dialog
        v-model="visible"
        title="消息详情"
        width="min(900px, calc(100vw - 32px))"
        draggable
        destroy-on-close
      >
        <template #header>
          <span role="heading" aria-level="2" class="el-dialog__title">消息详情</span>
        </template>

        <el-form label-width="80px" class="column-form">
          <qt-form-item label="消息标题" class="row-full">
            <div class="form-readonly">{{ message.title || '-' }}</div>
          </qt-form-item>
          <qt-form-item label="消息类型"  class="row-full">
            <dict-tag :options="categoryOptions" :value="message.category" />
          </qt-form-item>
          <qt-form-item label="是否已读"  class="row-full">
            <el-tag :type="Number(message.hasRead) ? 'success' : 'danger'">
              {{ Number(message.hasRead) ? '已读' : '未读' }}
            </el-tag>
          </qt-form-item>
          <qt-form-item label="消息内容" class="row-full">
            <div class="form-readonly textarea">{{ message.content || '-' }}</div>
          </qt-form-item>
          <qt-form-item label="创建时间" class="row-full">
            <div class="form-readonly">{{ createTime }}</div>
          </qt-form-item>
        </el-form>

        <template #footer>
          <div class="dialog-footer">
            <el-button @click="visible = false">关 闭</el-button>
            <el-button v-if="taskUrl" type="primary" @click="openTask">查看任务</el-button>
          </div>
        </template>
      </el-dialog>
    </div>
  </teleport>
</template>

<script setup>
import { computed } from 'vue';

import { useRouter } from 'vue-router';

import { parseTime } from '@/utils/anivia';
import { getExtractionTaskUrl } from '@/utils/messageWebSocket';

const visible = defineModel({ type: Boolean, required: true });
const props = defineProps({
  message: { type: Object, required: true },
  categoryOptions: { type: Array, required: true }
});

const router = useRouter();
const taskUrl = computed(() => getExtractionTaskUrl(props.message));
const createTime = computed(() =>
  parseTime(props.message.createTime ?? props.message.updateTime, '{y}-{m}-{d} {h}:{i}') || '-'
);

/** 打开消息关联的抽取任务详情。 */
function openTask() {
  visible.value = false;
  return router.push(taskUrl.value);
}
</script>

<style scoped lang="scss">
/* 弹窗沿用系统页面的样式作用域，挂载容器无需占据页面空间。 */
.message-detail-host {
  display: contents;
}
</style>

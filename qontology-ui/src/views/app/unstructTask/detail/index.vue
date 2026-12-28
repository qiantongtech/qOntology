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
  <div ref="appContainer" class="app-container" v-loading="loading">
    <detail-info
      v-if="task.id"
      :data="task"
      :header="{
        className: 'clearfixs',
        idKey: 'id',
        nameKey: 'name',
        statusKey: 'publishStatus',
        statusOptions: publish_status,
        routerBack: false,
      }"
      :items="detailItems"
      mode="free"
      time-format="{y}-{m}-{d} {h}:{i}"
      @back="goBack"
    >
      <template #taskStatus>
        <dict-tag :options="app_task_status" :value="task.status" />
      </template>
      <template #sourceFiles>
        <qt-tag-group :items="sourceFileTags" type="none" :max-count="3" />
      </template>
    </detail-info>

    <div v-if="task.id" class="pagecont-bottom">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="执行日志" name="logs">
          <qt-wrap
            :key="taskId"
            :columns="logTableStore.columns"
            :table-ref="logTableRef"
            :config="{
              fullContent: false,
              actions: { table: { search: false } },
            }"
          >
            <template #actions-data>
              <guide-tip-panel type="plain" title="仅展示当前任务的执行记录" />
            </template>
            <qt-table v-bind="logTableStore" ref="logTableRef">
              <template #status="{ row }">
                <dict-tag :options="app_log_status" :value="row.status" />
              </template>
              <template #handle="{ row }">
                <el-button
                  v-if="row.errorMsg"
                  link
                  type="primary"
                  icon="View"
                  @click="showError(row)"
                >
                  错误信息
                </el-button>
                <el-button
                  link
                  type="primary"
                  icon="View"
                  @click="showSteps(row)"
                >
                  执行步骤
                </el-button>
              </template>
            </qt-table>
          </qt-wrap>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-result v-if="!loading && !task.id" icon="warning" title="无法加载任务详情">
      <template #extra>
        <el-button type="primary" @click="goBack">返回任务列表</el-button>
      </template>
    </el-result>

    <el-dialog
      v-model="stepsVisible"
      title="执行步骤"
      width="800px"
      :append-to="appContainer"
      draggable
    >
      <qt-table v-bind="stepTableStore" ref="stepTableRef" />
      <template #footer>
        <el-button @click="stepsVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    <el-dialog
      v-model="errorVisible"
      title="错误信息"
      width="800px"
      :append-to="appContainer"
    >
      <div class="error-message">{{ errorMessage }}</div>
      <template #footer>
        <el-button @click="errorVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AppUnstructTaskDetail">
import { getUnstructTask } from "@/api/app/unstructTask";
import { getDetailPage, listTaskLog } from "@/api/app/taskLog";
import { useCreatorPhones } from "@/utils/useCreatorPhones";

const { proxy } = getCurrentInstance();
const route = useRoute();
const taskId = computed(() => {
  const value = route.query.taskId;
  return Array.isArray(value) ? value[0] : value;
});
const { creatorPhones } = useCreatorPhones();
const { app_task_status, publish_status, app_log_status } = proxy.useDict(
  "app_task_status",
  "publish_status",
  "app_log_status"
);

const appContainer = ref();
const logTableRef = ref();
const stepTableRef = ref();
const task = ref({});
const sourceFileTags = computed(() =>
  (task.value.relPageReqVOS || []).map((file) => ({
    label: file.docName,
    value: file.docName,
  }))
);
const loading = ref(false);
const activeTab = ref("logs");
const stepsVisible = ref(false);
const errorVisible = ref(false);
const errorMessage = ref("");
const detailItems = [
  { label: "本体文件", key: "ttlFileName" },
  { label: "任务状态", slot: "taskStatus" },
  {
    label: "负责人",
    key: "responsiblePersonName",
    formatter: (name, record) => {
      const phone = creatorPhones.value[record.responsibleUserId];
      return phone ? `${name || "-"} / ${phone}` : name || "-";
    },
  },
  { label: "描述", key: "remark", span: 24, className: "mt2 mb2" },
  { label: "最近执行时间", key: "lastExecuteTime", type: "time" },
  {
    label: "执行耗时",
    formatter: (_, record) => formatDuration(record.executeDuration),
  },
  { label: "发布人", key: "publishBy" },
  { label: "导入文件", slot: "sourceFiles", span: 24, className: "mt2 mb2" },
  { label: "发布时间", key: "publishTime", type: "time" },
  {
    label: "创建人",
    key: "createBy",
    formatter: (name, record) => {
      const phone = creatorPhones.value[record.creatorId];
      return phone ? `${name || "-"} / ${phone}` : name || "-";
    },
  },
  { label: "创建时间", key: "createTime", type: "time" },
  // { label: "修改人", key: "updateBy", className: "mt2 mb2" },
  // {
  //   label: "修改时间",
  //   key: "updateTime",
  //   type: "time",
  //   span: 16,
  //   className: "mt2 mb2",
  // },
];

const logTableStore = reactive({
  config: {
    initResquest: false,
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: "custom" },
    { label: "执行状态", prop: "status", slot: "status", width: 130 },
    {
      label: "开始时间",
      prop: "startTime",
      date: "{y}-{m}-{d} {h}:{i}",
      width: 190,
      sortable: "custom",
    },
    {
      label: "结束时间",
      prop: "endTime",
      date: "{y}-{m}-{d} {h}:{i}",
      width: 190,
      sortable: "custom",
    },
    { label: "操作", slot: "handle", fixed: "right", width: 210 },
  ],
  func: listTaskLog,
  params: { taskId: undefined, taskType: 1 },
});

const stepTableStore = reactive({
  config: {
    initResquest: false,
    sort: true,
    table: { stripe: true, rowKey: "id" },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: "custom" },
    {
      label: "执行步骤",
      prop: "step",
      minWidth: 380,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "执行时间",
      prop: "createTime",
      date: "{y}-{m}-{d} {h}:{i}",
      width: 190,
      sortable: "custom",
    },
  ],
  func: getDetailPage,
  params: { logId: undefined },
});

function formatDuration(value) {
  if (value === null || value === undefined || value === "") return "-";
  const seconds = Math.max(Math.round(Number(value)), 0);
  return seconds < 60
    ? `${seconds}秒`
    : `${Math.floor(seconds / 60)}分${seconds % 60}秒`;
}

function goBack() {
  proxy.$tab.closeOpenPage({ path: "/app/graph/unstructTask" });
}

async function loadDetail() {
  const currentTaskId = taskId.value;
  task.value = {};
  logTableStore.params.taskId = currentTaskId;
  if (!currentTaskId) {
    loading.value = false;
    return;
  }
  loading.value = true;
  try {
    const response = await getUnstructTask(currentTaskId);
    if (taskId.value !== currentTaskId) return;
    task.value = response?.data || {};
    if (task.value.id) nextTick(() => logTableRef.value?.resetQuery());
  } catch {
    if (taskId.value === currentTaskId) task.value = {};
  } finally {
    if (taskId.value === currentTaskId) loading.value = false;
  }
}

function showSteps(row) {
  stepTableStore.params.logId = row.id;
  stepsVisible.value = true;
  nextTick(() => stepTableRef.value?.resetQuery());
}

function showError(row) {
  errorMessage.value = row.errorMsg || "-";
  errorVisible.value = true;
}

watch(taskId, loadDetail, { immediate: true });
</script>

<style scoped lang="scss">
.error-message {
  white-space: pre-wrap;
  word-break: break-all;
}
</style>

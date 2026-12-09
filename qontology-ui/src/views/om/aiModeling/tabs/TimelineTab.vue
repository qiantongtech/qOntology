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
  <div class="timeline-tab">
    <el-timeline
      v-if="stages.length"
      class="process-timeline"
      v-loading="loading"
    >
      <el-timeline-item
        v-for="stage in stages"
        :key="stage.id"
        :timestamp="formatStageTime(stage)"
        :type="timelineType(stage.status)"
        placement="top"
      >
        <el-card shadow="never" class="stage-card">
          <div class="stage-heading">
            <span>{{ stage.stageName }}</span>
            <dict-tag :options="om_ai_stage_status" :value="stage.status" />
          </div>
          <div class="stage-summary">
            {{ stage.errorMessage || stage.summary || stageDefaultText(stage) }}
          </div>
          <el-collapse
            v-if="stage.reasoningContent"
            v-model="expandedReasoning"
            class="reasoning-collapse"
          >
            <el-collapse-item :name="String(stage.id)">
              <template #title>
                <span class="reasoning-title">
                  <el-icon class="reasoning-icon"><ChatLineSquare /></el-icon>
                  {{
                    stage.reasoningContent ? "查看思考过程" : stage.status === 1 ? "模型正在思考..." : "未返回思考过程"
                  }}
                </span>
              </template>
              <div
                :ref="(element) => bindReasoningContainer(stage.id, element)"
                class="reasoning-content"
              >
                {{ stage.reasoningContent || (stage.status === 1 ? "正在等待首个思考内容分片..." : "当前模型未返回思考过程或分析内容。") }}
              </div>
            </el-collapse-item>
          </el-collapse>
          <div
            v-if="stage.startedTime || stage.modelName || stage.durationMs"
            class="stage-meta"
          >
            <span v-if="stage.modelName">模型：{{ stage.modelName }}</span>
            <span v-if="stage.durationMs">耗时：{{ formatDuration(stage.durationMs) }}</span>
          </div>
        </el-card>
      </el-timeline-item>
    </el-timeline>
    <div v-else-if="!loading" class="emptyBg">
      <img src="@/assets/common/images/empty-state/noData.png" alt="暂无记录" />
      <p>暂无记录</p>
    </div>
  </div>
</template>

<script setup>
import { ChatLineSquare } from "@element-plus/icons-vue";
import { getAiStages, streamAiTaskAnalysis } from "@/api/om/aiModeling";

const props = defineProps({ taskId: { type: Number, required: true } });
const emit = defineEmits(["taskUpdate", "streamState"]);
const { proxy } = getCurrentInstance();
const { om_ai_stage_status } = proxy.useDict("om_ai_stage_status");

const stages = ref([]);
const loading = ref(false);
const expandedReasoning = ref([]);
let streamController = null;
let streamConnected = false;
let streamFailed = false;
let active = true;
const reasoningContainers = new Map();

function bindReasoningContainer(stageId, element) {
  if (element) reasoningContainers.set(stageId, element);
  else reasoningContainers.delete(stageId);
}

function scrollReasoningToBottom(stageId) {
  nextTick(() => {
    const container = reasoningContainers.get(stageId);
    if (container) container.scrollTop = container.scrollHeight;
  });
}

function setStreamConnected(connected) {
  if (streamConnected === connected) return;
  streamConnected = connected;
  emit("streamState", connected);
  if (connected) clearTimeout(refreshTimer);
  else scheduleRefresh();
}

function formatStageTime(stage) {
  const t = stage.startedTime || stage.createTime;
  if (!t) return "-";
  return proxy.parseTime(t, "{y}-{m}-{d} {h}:{i}:{s}");
}

function formatDuration(ms) {
  if (!ms) return "0ms";
  if (ms < 1000) return `${ms}ms`;
  const seconds = Math.floor(ms / 1000);
  if (seconds < 60) return `${seconds}秒`;
  const minutes = Math.floor(seconds / 60);
  const remain = seconds % 60;
  return `${minutes}分${remain ? remain + "秒" : ""}`;
}

function timelineType(status) {
  return { 1: "warning", 2: "success", 3: "danger" }[status] || "info";
}

function stageDefaultText(stage) {
  const mapping = {
    prepare: "准备阶段：初始化解析任务",
    document_parse: "文档结构化解析中...",
    evidence_index: "证据索引构建中...",
    entity_extract: "实体识别与属性抽取中...",
    relation_extract: "关系与约束抽取中...",
    axiom_generate: "模型公理生成中...",
    rule_generate: "数据规则生成中...",
  };
  return mapping[stage.stageCode] || "执行中...";
}

async function load() {
  if (!props.taskId || !active) return;
  loading.value = true;
  try {
    const response = await getAiStages(props.taskId);
    if (!active) return;
    stages.value = (response.data || []).map((stage) => {
      const current = stages.value.find((item) => item.id === stage.id);
      return current?.reasoningContent &&
        current.reasoningContent.length > (stage.reasoningContent?.length || 0)
        ? { ...stage, reasoningContent: current.reasoningContent }
        : stage;
    });
    if (stages.value.some((stage) => stage.status === 1)) startStream();
  } finally {
    loading.value = false;
  }
  scheduleRefresh();
}

/** 详情页接收流式阶段更新，避免轮询只能读到模型调用结束后的思考快照。 */
async function startStream() {
  if (streamController || streamFailed || !active) return;
  const controller = new AbortController();
  streamController = controller;
  try {
    await streamAiTaskAnalysis(
      props.taskId,
      controller,
      (message) => {
        if (!active || controller.signal.aborted || !message.data) return;
        const event = JSON.parse(message.data.replace(/^data:/, ""));
        setStreamConnected(true);
        if (event.eventType === "snapshot") {
          for (const stage of event.stages || []) mergeStage(stage);
          if (event.task) emit("taskUpdate", event.task);
        } else if (event.eventType === "task") {
          if (event.task) emit("taskUpdate", event.task);
        } else if (event.eventType === "stage" && event.stage) {
          mergeStage(event.stage);
        }
        if (event.task && [2, 3].includes(event.task.status)) controller.abort();
      },
      (error) => {
        if (controller.signal.aborted) throw error;
        setStreamConnected(false);
        if (/\b(400|401|403|404)\b/.test(error?.message || "")) {
          streamFailed = true;
          throw error;
        }
        return 3000;
      },
      () => setStreamConnected(false)
    );
  } catch {
    // 连接失败时仍由阶段轮询显示已保存的进度。
  } finally {
    setStreamConnected(false);
    if (streamController === controller) streamController = null;
  }
}

function mergeStage(stage) {
  const index = stages.value.findIndex((item) => item.id === stage.id);
  if (index < 0) {
    stages.value.push(stage);
    stages.value.sort((left, right) => left.sequenceNo - right.sequenceNo);
    return;
  }
  const current = stages.value[index];
  stages.value.splice(index, 1, {
    ...current,
    ...stage,
    reasoningContent: stage.reasoningContent?.length >= (current.reasoningContent?.length || 0)
      ? stage.reasoningContent
      : current.reasoningContent,
  });
  if (stage.reasoningContent && stage.reasoningContent !== current.reasoningContent) {
    scrollReasoningToBottom(stage.id);
  }
}

/** 存在执行中的阶段时轮询刷新，解析结束后自动停止。 */
let refreshTimer = null;
function scheduleRefresh() {
  clearTimeout(refreshTimer);
  if (active && !streamConnected && stages.value.some((stage) => stage.status === 1)) {
    refreshTimer = setTimeout(load, 10000);
  }
}
function stopLiveUpdates() {
  active = false;
  clearTimeout(refreshTimer);
  streamController?.abort();
  streamController = null;
  setStreamConnected(false);
}
onDeactivated(stopLiveUpdates);
onUnmounted(stopLiveUpdates);
onActivated(() => {
  if (active) return;
  active = true;
  load();
});

watch(expandedReasoning, (stageIds) => {
  for (const stageId of stageIds) scrollReasoningToBottom(stageId);
});

watch(
  () => props.taskId,
  () => {
    clearTimeout(refreshTimer);
    streamController?.abort();
    streamController = null;
    streamFailed = false;
    setStreamConnected(false);
    stages.value = [];
    load();
  },
  { immediate: true }
);
</script>

<style scoped lang="scss">
.timeline-tab {
  height: calc(100vh - 280px);
  overflow-y: auto;
  padding: 5px 0;
}
.process-timeline {
  padding-left: 5px;
}
.stage-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
}
.stage-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 8px;
}
.stage-summary {
  color: #606266;
  line-height: 1.6;
  font-size: 14px;
  margin-bottom: 10px;
  white-space: pre-wrap;
}
.reasoning-collapse {
  margin-bottom: 10px;
  background: #f5f7fa;
  border-radius: 6px;
  :deep(.el-collapse-item__header) {
    padding: 0 12px;
    height: 36px;
    line-height: 36px;
    font-size: 13px;
  }
  :deep(.el-collapse-item__content) {
    padding: 8px 12px;
  }
}
.reasoning-title {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}
.reasoning-icon {
  font-size: 15px;
  color: #909399;
}
.reasoning-content {
  color: #606266;
  line-height: 1.6;
  font-size: 13px;
  white-space: pre-wrap;
  max-height: 300px;
  overflow-y: auto;
}
.stage-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  color: #8a8a8a;
  font-size: 13px;
  padding-top: 8px;
  border-top: 1px dashed #ebeef5;
  span {
    white-space: nowrap;
  }
}
</style>

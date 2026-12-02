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
  <div ref="appContainer" class="app-container ai-modeling-page wizard-page">
    <div class="custom-card">
      <div class="steps-inner">
        <ul class="zl-step">
          <li
            v-for="(item, index) in steps"
            :key="item.name"
            :class="{
              statusEnd: activeStep === index,
              prevStep: index < activeStep,
              cur: index > activeStep,
            }"
          >
            <div
              class="step-circle"
              :class="{
                active: activeStep === index,
                prev: index < activeStep,
              }"
            >
              <span>{{ index + 1 }}</span>
            </div>
            <span class="step-name">{{ item.name }}</span>
          </li>
        </ul>
      </div>
    </div>

    <div class="pagecont-top">
      <div class="infotop">
        <div class="main wizard-content">
          <guide-tip-panel
            type="hint"
            class="mb15"
            allow-wrap
            title="上传业务文档并填写任务信息，AI 将自动解析生成术语、枚举、对象等候选结果，供下一步人工审核采纳。"
          />
          <section v-show="activeStep === 0" class="base-step">
            <div class="h2-titles">基础信息</div>
            <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              label-width="170px"
              class="base-form"
            >
              <qt-form-item label="任务名称" prop="taskName" class="row-full">
                <el-input
                  v-model="form.taskName"
                  placeholder="请输入任务名称"
                  maxlength="100"
                />
              </qt-form-item>
              <qt-form-item label="任务描述">
                <el-input
                  v-model="form.description"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入任务描述"
                  maxlength="256个字符"
                  show-word-limit
                />
              </qt-form-item>
              <qt-form-item label="文件来源" prop="fileSource">
                <el-radio-group
                  v-model="form.fileSource"
                  :disabled="submitting || isEditMode"
                  @change="handleFileSourceChange"
                >
                  <el-radio value="UPLOAD">上传文件</el-radio>
                  <el-radio value="SYSTEM">系统文件</el-radio>
                </el-radio-group>
              </qt-form-item>
              <qt-form-item
                v-if="form.fileSource === 'UPLOAD'"
                label="上传文件"
                prop="filePaths"
              >
                <FileUpload2
                  v-model="form.filePaths"
                  v-model:file-name="form.fileNames"
                  :limit="5"
                  :file-size="5"
                  :file-type="aiFileTypes"
                  :disabled="submitting || isEditMode"
                  relative-url
                  @update:file-info-list="(files) => (form.files = files)"
                />
              </qt-form-item>
              <qt-form-item v-else label="系统文件" prop="systemFiles">
                <div class="system-file-picker">
                  <el-button
                    type="primary"
                    plain
                    :disabled="submitting || isEditMode"
                    @click="openSystemFileSelector"
                  >选择系统文件</el-button>
                  <div v-if="form.systemFiles.length" class="selected-file-list">
                    <div
                      v-for="file in form.systemFiles"
                      :key="file.id || file.fileUrl"
                      class="selected-file-item"
                    >
                      <span :title="file.fileName">{{ file.fileName }}</span>
                      <el-button
                        v-if="!isEditMode"
                        link
                        type="danger"
                        title="移除文件"
                        @click="removeSystemFile(file)"
                      >移除</el-button>
                    </div>
                  </div>
                  <!-- <div v-else class="system-file-empty">请选择 1 至 5 个系统文件</div> -->
                </div>
                <SystemFileMultiple
                  ref="systemFileSelectorRef"
                  :append-to="appContainer"
                  @confirm="handleSystemFilesSelected"
                />
              </qt-form-item>
            </el-form>
          </section>

          <section v-if="activeStep === 1" class="analysis-step">
            <div class="analysis-hero">
              <div class="ai-document-icon">
                <svg-icon icon-class="ai-assisted-modeling" />
              </div>
              <div class="analysis-main">
                <div class="analysis-heading">
                  <div class="analysis-title">{{ analysisTitle }}</div>
                  <div
                    class="analysis-percentage"
                    :class="{
                      'is-success': task.status === 2,
                      'is-error': task.status === 3,
                    }"
                  >
                    {{ overallProgress }}%
                  </div>
                </div>
                <el-progress
                  :percentage="overallProgress"
                  :status="progressStatus"
                  :stroke-width="7"
                  :show-text="false"
                />
                <div class="analysis-tip">
                  {{ analysisTip }}
                </div>
              </div>
              <div class="analysis-stats">
                <div class="analysis-stat-list">
                  <div class="analysis-stat-item">
                    <strong>{{ analysisFileCount }}</strong>
                    <span>个文件</span>
                  </div>
                  <div class="analysis-stat-item">
                    <strong>{{ analysisEvidenceCount }}</strong>
                    <span>个证据块</span>
                  </div>
                  <div class="analysis-stat-item">
                    <strong>{{ analysisDuration }}</strong>
                    <span>总耗时</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="process-panel">
              <div class="h2-titles">AI解析过程</div>
              <el-timeline v-if="visibleStages.length" class="process-timeline">
                <el-timeline-item
                  v-for="stage in visibleStages"
                  :key="stage.id"
                  :timestamp="formatStageTime(stage)"
                  :type="timelineType(stage.status)"
                  placement="top"
                >
                  <el-card shadow="never" class="stage-card">
                    <div class="stage-heading">
                      <span>{{ stage.stageName }}</span>
                      <dict-tag
                        :options="om_ai_stage_status"
                        :value="stage.status"
                      />
                    </div>
                    <div class="stage-summary">
                      {{
                        stage.errorMessage ||
                        stage.summary ||
                        stageDefaultText(stage)
                      }}
                    </div>
                    <el-collapse
                      v-if="stage.reasoningContent || stage.modelName"
                      v-model="expandedReasoning"
                      class="reasoning-collapse"
                    >
                      <el-collapse-item :name="String(stage.id)">
                        <template #title>
                          <span class="reasoning-title">
                            <el-icon class="reasoning-icon"
                              ><ChatLineSquare
                            /></el-icon>
                            {{
                              stage.reasoningContent
                                ? "查看思考过程"
                                : "模型正在思考..."
                            }}
                          </span>
                        </template>
                        <div
                          :ref="(el) => bindReasoningContainer(stage.id, el)"
                          class="reasoning-content"
                        >
                          {{
                            stage.reasoningContent ||
                            "正在等待首个思考内容分片..."
                          }}
                        </div>
                      </el-collapse-item>
                    </el-collapse>
                    <div
                      v-if="
                        stage.startedTime || stage.modelName || stage.durationMs
                      "
                      class="stage-meta"
                    >
                      <span v-if="stage.modelName"
                        >模型：{{ stage.modelName }}</span
                      >
                      <span v-if="stage.durationMs"
                        >耗时：{{ formatDuration(stage.durationMs) }}</span
                      >
                    </div>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
              <el-empty
                v-else
                :description="
                  submitting
                    ? '正在上传文件并初始化解析任务，请稍候'
                    : '正在初始化解析阶段，请稍候'
                "
                :image-size="90"
              />
            </div>
          </section>

          <section v-if="activeStep === 2" class="review-step">
            <div class="review-summary">
              <div>
                解析完成，共生成
                <b>{{ task.candidateCount || 0 }}</b> 条待审核候选数据。
              </div>
              <el-button
                v-hasPermi="['om:aiModeling:adopt']"
                type="primary"
                class="adopt-all-button"
                @click="adoptEverything"
              >
                <template #icon>
                  <svg-icon icon-class="adopt" />
                </template>
                一键采纳
              </el-button>
            </div>
            <el-tabs v-model="activeTab">
              <el-tab-pane
                v-for="tab in tabs"
                :key="tab.name"
                :label="tab.label"
                :name="tab.name"
              />
            </el-tabs>
            <div class="review-body">
              <component
                :is="currentTab.component"
                :key="`${currentTab.name}-${reviewRefreshKey}`"
                :task-id="taskId"
              />
            </div>
          </section>
        </div>

        <div class="button-style">
          <template v-if="activeStep === 0">
            <el-button @click="goList">返回列表</el-button>
            <el-button
              type="primary"
              :loading="submitting"
              @click="saveAndContinue"
            >
              下一步
            </el-button>
          </template>
          <template v-else-if="activeStep === 1">
            <el-button
              v-if="task.status === 2 || task.status === 3"
              type="primary"
              @click="goList"
              >返回列表</el-button
            >
            <el-button
              type="primary"
              plain
              :disabled="submitting || !taskId"
              @click="goList"
              >后端运行</el-button
            >
            <el-button
              type="primary"
              :disabled="task.status !== 2"
              @click="activeStep = 2"
              >下一步</el-button
            >
          </template>
          <template v-else>
            <el-button type="primary" @click="goList">返回列表</el-button>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="AiModelingAdd">
import { useRoute, useRouter } from "vue-router";
import useTagsViewStore from "@/store/system/tagsView";
import { useOntologyVersion } from "@/views/om/useOntologyVersion";
import FileUpload2 from "@/components/FileUpload2";
import SystemFileMultiple from "@/views/app/unstructTask/fileMultiple.vue";
import TargetTab from "@/views/om/aiModeling/tabs/TargetTab.vue";
import TermTab from "@/views/om/aiModeling/tabs/TermTab.vue";
import EnumTab from "@/views/om/aiModeling/tabs/EnumTab.vue";
import ObjectTab from "@/views/om/aiModeling/tabs/ObjectTab.vue";
import AttributeTab from "@/views/om/aiModeling/tabs/AttributeTab.vue";
import RelationTab from "@/views/om/aiModeling/tabs/RelationTab.vue";
import AxiomTab from "@/views/om/aiModeling/tabs/AxiomTab.vue";
import DataRuleTab from "@/views/om/aiModeling/tabs/DataRuleTab.vue";
import {
  adoptAll,
  createAiTask,
  getAiFiles,
  getAiStages,
  getAiTask,
  streamAiTaskAnalysis,
  updateAiTask,
} from "@/api/om/aiModeling";

const { proxy } = getCurrentInstance();
const route = useRoute();
const router = useRouter();
const tagsViewStore = useTagsViewStore();
const { versionId, requireVersion } = useOntologyVersion();
const { om_ai_stage_status } = proxy.useDict("om_ai_stage_status");

const steps = [{ name: "基础信息" }, { name: "AI解析" }, { name: "结果审核" }];
const activeStep = ref(0);
const submitting = ref(false);
const taskId = ref(null);
const task = ref({});
const stages = ref([]);
const activeTab = ref("target");
const reviewRefreshKey = ref(0);
const expandedReasoning = ref([]);
const reasoningContainers = new Map();
let streamController = null;
const durationTick = ref(0);
let durationTimer = null;
const failureNotified = ref(false);
const streamReconnecting = ref(false);
const systemFileSelectorRef = ref();
const appContainer = ref();

function startDurationTimer() {
  stopDurationTimer();
  durationTick.value = 0;
  durationTimer = setInterval(() => durationTick.value++, 1000);
}
function stopDurationTimer() {
  if (durationTimer) {
    clearInterval(durationTimer);
    durationTimer = null;
  }
}

const aiFileTypes = [
  "txt",
  "pdf",
  "html",
  "xlsx",
  "xls",
  "docx",
  "csv",
  "md",
  "mdx",
  "htm",
  "markdown",
  "ttl",
];
const form = reactive({
  taskName: "",
  description: "",
  fileSource: "UPLOAD",
  filePaths: "",
  fileNames: [],
  files: [],
  systemFiles: [],
});
const isEditMode = computed(() => Boolean(Number(route.query.id)));
const rules = computed(() => ({
  taskName: [{ required: true, message: "请输入任务名称", trigger: "blur" }],
  filePaths: [
    {
      required: form.fileSource === "UPLOAD",
      message: "请至少上传一个文件",
      trigger: "change",
    },
  ],
  fileSource: [{ required: true, message: "请选择文件来源", trigger: "change" }],
  systemFiles: [
    {
      type: "array",
      required: form.fileSource === "SYSTEM",
      min: 1,
      message: "请至少选择一个系统文件",
      trigger: "change",
    },
  ],
}));

function handleFileSourceChange() {
  proxy.$refs.formRef?.clearValidate(["filePaths", "systemFiles"]);
}

function openSystemFileSelector() {
  systemFileSelectorRef.value?.open(form.systemFiles);
}

function fileExtension(file) {
  const path = file.fileName || file.filePath || "";
  return path.includes(".") ? path.split(".").pop().toLowerCase() : "";
}

function handleSystemFilesSelected(files) {
  if (files.length > 5) {
    proxy.$modal.msgWarning("最多只能选择 5 个系统文件");
    return;
  }
  const unsupported = files.find(
    (file) => !aiFileTypes.includes(fileExtension(file))
  );
  if (unsupported) {
    proxy.$modal.msgWarning(
      `文件“${unsupported.fileName}”的格式不支持，请重新选择`
    );
    return;
  }
  form.systemFiles = files.map((file) => ({
    ...file,
    fileUrl: file.filePath || file.fileUrl,
    fileExt: file.fileExt || fileExtension(file),
  }));
  proxy.$refs.formRef?.validateField("systemFiles").catch(() => {});
}

function removeSystemFile(file) {
  form.systemFiles = form.systemFiles.filter(
    (item) => (item.id || item.fileUrl) !== (file.id || file.fileUrl)
  );
}

function ensureInitialStage() {
  if (stages.value.length) return;
  stages.value = [
    {
      id: "initial-file-parse",
      stageCode: "FILE_PARSE",
      stageName: "文档结构化解析",
      status: 0,
      sequenceNo: 1,
      summary: "任务已创建，正在等待文档解析开始",
    },
  ];
}

async function loadAnalysisSnapshot(id) {
  ensureInitialStage();
  try {
    const [taskResponse, stageResponse] = await Promise.all([
      getAiTask(id),
      getAiStages(id),
    ]);
    task.value = taskResponse.data || task.value;
    if (stageResponse.data?.length) stages.value = stageResponse.data;
    handleTerminalTaskState();
  } catch {
    // SSE 会继续补齐快照；本地首阶段可避免接口抖动时页面空白。
  }
}

const tabs = [
  { name: "target", label: "建模目标", component: TargetTab },
  { name: "term", label: "术语管理", component: TermTab },
  { name: "enum_type", label: "枚举管理", component: EnumTab },
  { name: "object", label: "对象类型", component: ObjectTab },
  { name: "attribute", label: "对象类型属性", component: AttributeTab },
  { name: "relation", label: "对象类型关系", component: RelationTab },
  { name: "axiom", label: "模型公理", component: AxiomTab },
  { name: "rule", label: "数据规则", component: DataRuleTab },
];
const currentTab = computed(
  () => tabs.find((item) => item.name === activeTab.value) || tabs[0]
);
const visibleStages = computed(() => {
  const started = stages.value.filter((item) => item.status !== 0);
  return started.length ? started : stages.value.slice(0, 1);
});
const completedStageCount = computed(
  () => stages.value.filter((item) => item.status === 2).length
);
const fileParseStage = computed(() =>
  stages.value.find((item) => item.stageCode === "FILE_PARSE")
);
const analysisFileCount = computed(() =>
  Number(fileParseStage.value?.inputCount || form.files.length || 0)
);
const analysisEvidenceCount = computed(() =>
  Number(fileParseStage.value?.outputCount || 0)
);
const analysisDuration = computed(() => {
  const startedMs = Date.parse(task.value.startedTime);
  if (!startedMs) return "-";
  if (task.value.status === 2 || task.value.status === 3) {
    // 已结束：用任务起止时间差，或回退到各阶段 durationMs 之和
    const finishedMs = Date.parse(task.value.finishedTime);
    if (finishedMs) return formatDuration(finishedMs - startedMs);
    const fallback = stages.value.reduce(
      (total, stage) => total + Number(stage.durationMs || 0),
      0
    );
    return fallback > 0 ? formatDuration(fallback) : "-";
  }
  // 运行中：实时累加；依赖 durationTick 确保每秒刷新视图
  durationTick.value;
  return formatDuration(Date.now() - startedMs);
});
const overallProgress = computed(() => {
  if (task.value.status === 2) return 100;
  if (!stages.value.length) return taskId.value ? 3 : 0;
  const total = stages.value.length;
  const running = stages.value.find((item) => item.status === 1);
  const runningProgress = Number(running?.progress || 10) / 100;
  return Math.min(
    99,
    Math.round(((completedStageCount.value + runningProgress) / total) * 100)
  );
});
const progressStatus = computed(() =>
  task.value.status === 2
    ? "success"
    : task.value.status === 3
    ? "exception"
    : undefined
);
const analysisTitle = computed(() =>
  task.value.status === 2
    ? task.value.failureReason
      ? "AI解析完成（存在质量警告）"
      : "AI解析完成"
    : task.value.status === 3
    ? "AI解析失败"
    : task.value.currentStage === "QUEUED"
    ? "AI任务等待执行"
    : "AI正在解析文档..."
);
const analysisTip = computed(() => {
  if (task.value.status === 2)
    return task.value.failureReason
      ? `${task.value.failureReason} 请确认后再进入人工审核与采纳。`
      : "解析结果已生成，请点击下一步进入人工审核与采纳。";
  if (task.value.status === 3)
    return task.value.failureReason || "解析失败，请返回列表后重新解析。";
  if (streamReconnecting.value)
    return "进度连接暂时中断，正在重新连接；后台解析任务仍在继续。";
  if (task.value.currentStage === "QUEUED")
    return "任务已进入建模队列，将按提交顺序自动执行；您可以留在当前页面等待，或返回列表让任务在后台排队。";
  return "解析可能耗时较长，您可以留在当前页面查看进度，或点击“后端运行”返回列表。";
});

async function saveAndContinue() {
  if (!requireVersion()) return;
  const valid = await proxy.$refs.formRef.validate().catch(() => false);
  if (!valid) return;
  submitting.value = true;
  try {
    if (isEditMode.value) {
      await updateAiTask({
        id: taskId.value,
        taskName: form.taskName,
        description: form.description || null,
        versionId: versionId.value,
      });
      proxy.$modal.msgSuccess("修改成功");
      activeStep.value = 1;
      submitting.value = false;
      await loadAnalysisSnapshot(taskId.value);
      startAnalysisStream();
      return;
    }
    const response = await createAiTask({
      taskName: form.taskName,
      description: form.description || null,
      versionId: versionId.value,
      fileSource: form.fileSource,
      files: (form.fileSource === "SYSTEM"
        ? form.systemFiles
        : form.files
      ).map((file) => ({
        sourceFileId: form.fileSource === "SYSTEM" ? file.id : null,
        fileName: file.fileName || file.name,
        fileUrl: file.fileUrl || file.filePath || file.url,
        fileExt: file.fileExt || fileExtension(file),
        fileSize: file.fileSize || file.size || 0,
      })),
    });
    taskId.value = Number(response.data);
    router.replace({ path: route.path, query: { taskId: taskId.value } });
    activeStep.value = 1;
    submitting.value = false;
    await loadAnalysisSnapshot(taskId.value);
    startAnalysisStream();
  } finally {
    submitting.value = false;
  }
}

/**
 * 第二步使用独立 POST SSE 接口启动解析并接收进度。
 * 中断页面连接只会停止接收消息，后台任务仍会继续执行。
 */
async function startAnalysisStream() {
  if (!taskId.value) return;
  stopAnalysisStream();
  failureNotified.value = false;
  streamReconnecting.value = false;
  const controller = new AbortController();
  streamController = controller;

  try {
    await streamAiTaskAnalysis(
      taskId.value,
      controller,
      (message) => {
        if (!message.data) return;
        streamReconnecting.value = false;
        const streamEvent = JSON.parse(message.data.replace(/^data:/, ""));
        handleStreamEvent({
          ...streamEvent,
          eventType: streamEvent.eventType || message.event,
        });
      },
      (error) => {
        if (
          controller.signal.aborted ||
          error instanceof SyntaxError ||
          /\b(400|401|403|404)\b/.test(error?.message || "")
        ) {
          throw error;
        }
        streamReconnecting.value = true;
        return 3000;
      },
      () => {
        if (
          !controller.signal.aborted &&
          task.value.status !== 2 &&
          task.value.status !== 3
        ) {
          throw new Error("解析进度连接提前关闭");
        }
      }
    );
  } catch (error) {
    if (error?.name !== "AbortError") {
      proxy.$modal.msgError(
        error?.message || "AI解析连接异常，任务仍会在后台继续执行"
      );
    }
  } finally {
    streamReconnecting.value = false;
    if (streamController === controller) streamController = null;
  }
}

/** 收到一条完整 SSE 消息后立即同步到页面。 */
function handleStreamEvent(streamEvent) {
  if (streamEvent.eventType === "snapshot") {
    task.value = streamEvent.task || {};
    stages.value = streamEvent.stages || [];
    handleTerminalTaskState();
    return;
  }
  if (streamEvent.eventType === "task") {
    task.value = { ...task.value, ...(streamEvent.task || {}) };
    handleTerminalTaskState();
    return;
  }
  if (streamEvent.eventType !== "stage" || !streamEvent.stage) return;

  const index = stages.value.findIndex(
    (item) => item.id === streamEvent.stage.id
  );
  if (index >= 0) {
    stages.value.splice(index, 1, {
      ...stages.value[index],
      ...streamEvent.stage,
    });
  } else {
    stages.value.push(streamEvent.stage);
    stages.value.sort((left, right) => left.sequenceNo - right.sequenceNo);
  }
  if (
    streamEvent.stage.status === 1 &&
    !expandedReasoning.value.includes(String(streamEvent.stage.id))
  ) {
    expandedReasoning.value.push(String(streamEvent.stage.id));
  }
  nextTick(() => scrollReasoningToBottom(streamEvent.stage.id));
}

/** 任务成功或失败后立即停止计时和 SSE；失败只提醒一次。 */
function handleTerminalTaskState() {
  if (task.value.status !== 2 && task.value.status !== 3) return;
  stopDurationTimer();
  stopAnalysisStream();
  if (task.value.status === 3 && !failureNotified.value) {
    failureNotified.value = true;
    proxy.$modal.msgError(task.value.failureReason || "AI解析失败，任务已终止");
  }
}

function stopAnalysisStream() {
  streamController?.abort();
  streamController = null;
}

function runInBackground() {
  // proxy.$modal.msgSuccess("任务将在后台继续解析");
  goList();
}

async function adoptEverything() {
  await proxy.$modal.confirm(
    "AI 抽取结果可能存在字段缺失或内容不完整。请先逐项核对并补全必填数据；任一候选数据不完整都可能导致采纳失败。是否确认采纳全部候选数据？"
  );
  const result = await adoptAll(taskId.value);
  proxy.$modal.msgSuccess(
    `采纳完成：成功 ${result.data.success}，失败 ${result.data.failed}`
  );
  reviewRefreshKey.value++;
}

async function goList() {
  stopAnalysisStream();
  const listPath = `/om/${versionId.value}/aiModeling`;
  // 列表页被 keep-alive 缓存，直接跳回只会复用旧实例；先移除其缓存，
  // 返回时重新挂载列表页，从而触发列表页自身的数据加载逻辑。
  const listView = tagsViewStore.visitedViews.find(
    (view) => view.path === listPath
  );
  if (listView) {
    await tagsViewStore.delCachedView(listView);
    await nextTick();
  }
  proxy.$tab.closeOpenPage({ path: listPath });
}

function timelineType(status) {
  return { 1: "warning", 2: "success", 3: "danger" }[status] || "info";
}

function stageDefaultText(stage) {
  return stage.status === 0
    ? "等待前置阶段完成"
    : stage.status === 1
    ? "正在分析文档内容并整理结构化结果"
    : "暂无阶段摘要";
}

function bindReasoningContainer(stageId, element) {
  if (element) reasoningContainers.set(stageId, element);
  else reasoningContainers.delete(stageId);
}

function scrollReasoningToBottom(stageId) {
  const container = reasoningContainers.get(stageId);
  if (container) container.scrollTop = container.scrollHeight;
}

function formatStageTime(stage) {
  return proxy.parseTime(stage.startedTime || stage.createTime) || "";
}

function formatDuration(duration) {
  const seconds = Math.max(1, Math.round(Number(duration) / 1000));
  return seconds < 60
    ? `${seconds}秒`
    : `${Math.floor(seconds / 60)}分${seconds % 60}秒`;
}

onUnmounted(() => {
  stopAnalysisStream();
  stopDurationTimer();
});

watch(
  () => task.value.status,
  (status) => {
    if (status === 1) startDurationTimer();
    else stopDurationTimer();
  },
  { immediate: true }
);

onMounted(async () => {
  const editTaskId = Number(route.query.id);
  if (editTaskId) {
    taskId.value = editTaskId;
    const [taskResponse, fileResponse] = await Promise.all([
      getAiTask(editTaskId),
      getAiFiles(editTaskId),
    ]);
    task.value = taskResponse.data || {};
    const files = fileResponse.data || [];
    form.fileSource = task.value.fileSource || "UPLOAD";
    form.filePaths = files.map((file) => file.fileUrl).join(",");
    form.fileNames = files.map((file) => file.fileName);
    form.files = files.map((file) => ({
      sourceFileId: file.sourceFileId,
      fileName: file.fileName,
      fileUrl: file.fileUrl,
      fileExt: file.fileExt,
      fileSize: file.fileSize,
    }));
    form.systemFiles =
      form.fileSource === "SYSTEM"
        ? form.files.map((file) => ({
            ...file,
            id: file.sourceFileId,
          }))
        : [];
    form.taskName = task.value.taskName || "";
    form.description = task.value.description || "";
    return;
  }
  const restoredTaskId = Number(route.query.taskId);
  if (!restoredTaskId) return;
  taskId.value = restoredTaskId;
  activeStep.value = 1;
  await loadAnalysisSnapshot(restoredTaskId);
  startAnalysisStream();
});
</script>

<style scoped lang="scss">
.custom-card {
  width: 100%;
  height: 100px;
  padding: 34px 177px 26px 189px;
  background: #fff;
  box-sizing: border-box;
  margin-bottom: 15px;
  .steps-inner {
    padding: 0 10px;
    padding-left: 20px;
    display: flex;
    width: auto;
    transition: 0.3s;
    transform: translateZ(0);
    &::-webkit-scrollbar {
      height: 5px;
    }
    .zl-step {
      list-style: none;
      width: 100%;
      height: 20px;
      padding: 0;
      margin: 20px auto;
      cursor: pointer;
      display: flex;
      align-items: flex-end;
      li {
        position: relative;
        flex: 1;
        height: 40px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: #d7d8da;
        color: #666;
        font-weight: 500;
        transition: background 0.3s;
        &:first-child {
          z-index: 2;
          clip-path: polygon(
            0 0,
            calc(100% - 20px) 0,
            100% 50%,
            calc(100% - 20px) 100%,
            0 100%
          );
        }
        &:not(:first-child):not(:last-child) {
          margin-left: -10px;
          clip-path: polygon(
            0 0,
            calc(100% - 20px) 0,
            100% 50%,
            calc(100% - 20px) 100%,
            0 100%
          );
          z-index: 1;
          &::before {
            content: "";
            position: absolute;
            left: 0;
            top: 0;
            width: 20px;
            height: 100%;
            background: #fff;
            clip-path: polygon(0 0, 100% 50%, 0 100%);
            z-index: 2;
          }
        }
        &:last-child {
          margin-left: -10px;
          z-index: 0;
          clip-path: polygon(
            0 0,
            100% 0,
            100% 100%,
            0 100%,
            20px 50%
          );
        }
        &.statusEnd {
          background: linear-gradient(270deg, #e9effe 0%, #5589fa 100%);
          color: #2666fb !important;
        }
        &.prevStep {
          background: #e9effe !important;
          font-weight: normal;
          font-size: 16px !important;
          color: #2666fb !important;
        }
        &.cur {
          background: #f1f1f5;
          color: #404040;
          font-weight: 500;
        }
      }
    }
    .step-circle {
      width: 26px;
      height: 26px;
      border-radius: 50%;
      background: #f1f1f5;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      font-size: 18px;
      font-weight: bold;
      margin-right: 11px;
      border: 1px solid #b2b2b2;
      flex-shrink: 0;
      transition: all 0.3s;
      &.active {
        background: #2666fb;
        color: #fff;
        border: 1px solid #fff;
      }
      &.prev {
        background: #f1f1f5 !important;
        border: 1px solid #2666fb !important;
        color: #2666fb !important;
      }
    }
    .step-name {
      font-family: PingFang SC, PingFang SC;
      font-weight: 500;
      font-size: 16px;
    }
  }
}
.pagecont-top {
  display: flex;
  flex: 1 1 auto;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
  border-radius: var(--qt-radius-small);
  background: var(--qt-surface-background);
}
.infotop {
  display: flex;
  flex: 1 1 auto;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
}
.main {
  display: flex;
  flex: 1 1 auto;
  flex-direction: column;
  min-height: 0;
  padding: 0 25px;
  background-color: #fff;
  overflow-y: auto;
}
.wizard-content {
  min-height: 0;
}
.h2-titles {
  display: flex;
  align-items: center;
  margin: 8px 0 8px;
  color: rgba(0, 0, 0, 0.85);
  font-size: 16px;
  font-weight: 500;
}
.h2-titles::before {
  display: inline-block;
  width: 6px;
  height: 16px;
  margin-right: 8px;
  border-radius: 3px;
  background: var(--el-color-primary);
  content: "";
}
.base-form {
  width: 100%;
}
.base-form :deep(.el-input),
.base-form :deep(.el-select),
.base-form :deep(.el-textarea),
.base-form :deep(.upload-file) {
  width: 100%;
}
/* 对齐对象类型新增页的间隔：带描述提示的表单项底部留白，避免说明文字贴到下一字段。 */
.base-form :deep(.el-form-item.has-tip) {
  margin-bottom: 25px;
}
.system-file-picker {
  width: 100%;
}
.selected-file-list {
  width: 100%;
  margin-top: 10px;
  border-top: 1px solid #ebeef5;
}
.selected-file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 36px;
  border-bottom: 1px solid #ebeef5;
}
.selected-file-item span {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.system-file-empty {
  margin-top: 8px;
  color: #909399;
  font-size: 13px;
}
.analysis-step {
  display: flex;
  flex: 1 1 auto;
  flex-direction: column;
  /* 解析过程占满可视区域，内容超出时在时间线内部滚动，不撑高页面 */
  min-height: 360px;
}
.analysis-hero {
  display: flex;
  align-items: center;
  flex: 0 0 auto;
  width: 100%;
  min-height: 108px;
  background: #fff;
  box-sizing: border-box;
}
.ai-document-icon {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 58px;
  height: 58px;
  margin-right: 18px;
  border-radius: 10px;
  color: #2666fb;
  background: #eaf1ff;
  font-size: 36px;
}
.analysis-main {
  flex: 1;
  min-width: 0;
}
.analysis-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}
.analysis-title {
  color: #1f2d3d;
  font-size: 17px;
  font-weight: 600;
}
.analysis-percentage {
  margin-left: 18px;
  color: #2666fb;
  font-size: 13px;
  font-weight: 600;
  text-align: right;
}
.analysis-percentage.is-success {
  color: #36b37e;
}
.analysis-percentage.is-error {
  color: #f56c6c;
}
.analysis-tip {
  margin-top: 9px;
  color: #909399;
  font-size: 13px;
  line-height: 1.5;
}
.analysis-stats {
  flex: none;
  width: 245px;
  margin-left: 28px;
  padding-left: 24px;
  border-left: 1px solid #ebeef5;
  box-sizing: border-box;
}
.analysis-stat-list {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.analysis-stat-item {
  display: flex;
  flex: 1;
  min-width: 0;
  flex-direction: column;
  align-items: center;
  position: relative;
}
.analysis-stat-item:not(:last-child)::after {
  position: absolute;
  top: 4px;
  right: 0;
  width: 1px;
  height: 34px;
  background: #ebeef5;
  content: "";
}
.analysis-stat-item strong {
  font-size: 17px;
  font-weight: 600;
  line-height: 24px;
}
.analysis-stat-item span {
  margin-top: 2px;
  color: #909399;
  font-size: 12px;
  white-space: nowrap;
}
.process-panel {
  width: 100%;
  flex: 1 1 auto;
  min-height: 0;
  margin: 0;
  padding-right: 8px;
  background: #fff;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.process-panel .h2-titles {
  flex: 0 0 auto;
}
.process-timeline {
  flex: 1 1 auto;
  min-height: 0;
  overflow-y: auto;
  padding: 4px 8px 10px;
  box-sizing: border-box;
  height: 384px;
}
.stage-card {
  border-color: #e5e9f2;
  border-radius: 2px;
}
.stage-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
  font-weight: 600;
}
.stage-summary {
  color: #606266;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}
.reasoning-collapse {
  margin-top: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #f7f8fa;
}
.reasoning-collapse :deep(.el-collapse-item__header) {
  height: 40px;
  padding: 0 12px;
  border-bottom: 0;
  background: transparent;
  color: #606266;
  font-weight: 500;
}
.reasoning-collapse :deep(.el-collapse-item__wrap) {
  border-bottom: 0;
  background: transparent;
}
.reasoning-collapse :deep(.el-collapse-item__content) {
  padding: 0 12px 12px;
}
.reasoning-title {
  display: inline-flex;
  align-items: center;
  gap: 7px;
}
.reasoning-icon {
  color: #909399;
}
.reasoning-content {
  max-height: 260px;
  padding: 12px 14px;
  overflow: auto;
  border-top: 1px solid #ebeef5;
  color: #606266;
  background: #fff;
  font-family: Consolas, "Microsoft YaHei", monospace;
  font-size: 13px;
  line-height: 1.75;
  white-space: pre-wrap;
  word-break: break-word;
}
.stage-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 10px;
  color: #909399;
  font-size: 13px;
}
.review-step {
  display: flex;
  flex: 1 1 auto;
  flex-direction: column;
  min-height: 320px;
  overflow: hidden;
}
/* 页签在此只渲染标题栏，列表组件单独渲染在下方；
 * 不能让 el-tabs 及空的内容区分摊剩余高度，否则会把列表整体往下推出一段空白。 */
.review-step :deep(.el-tabs) {
  flex: 0 0 auto;
}
.review-step :deep(.el-tabs__content) {
  display: none;
}
/* 审核列表区域固定在可视范围内，表格超出时在内部滚动。 */
.review-body {
  flex: 1 1 auto;
  min-height: 0;
  overflow-y: auto;
}
.review-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  margin-bottom: 15px;
  border: 1px solid #d9e5ff;
  background: #f5f8ff;
}
.button-style {
  flex: 0 0 auto;
  padding: 15px 35px 15px 0;
  border-top: 1px solid var(--qt-border-color-light);
  background: var(--qt-surface-background);
  text-align: right;
}
@media (max-width: 1200px) {
  .analysis-hero {
    width: 100%;
  }
  .analysis-stats {
    width: 220px;
    margin-left: 18px;
    padding-left: 18px;
  }
}

/* 模块内 SVG 使用按钮图标的 1em 尺寸，避免通用 SvgIcon 的 1.2em 放大。
 * 图文间距由 Element Plus icon 插槽处理；同时统一旧返回图标的尺寸与垂直对齐。
 */

.ai-modeling-page {
  display: flex;
  height: calc(100vh - 84px);
  overflow: hidden;
  flex-direction: column;
  background-color: var(--qt-page-background);
}
.ai-modeling-page :deep(.el-button .svg-icon) {
  width: 1em;
  height: 1em;
  margin-top: 0;
  vertical-align: middle;
}

/* 顶部主操作与返回图标匹配视觉尺寸；列表操作继续沿用紧凑图标尺寸。
 * 仅调整图标容器，不改变共用 SVG 画布及按钮文字字号。
 */
.ai-modeling-page :deep(.adopt-all-button > .el-icon) {
  font-size: var(--el-font-size-base);
}
</style>

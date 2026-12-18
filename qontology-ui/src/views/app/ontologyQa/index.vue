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
  <div class="ontology-qa">
    <aside class="session-panel">
      <el-button class="session-new-btn" type="primary" :icon="Plus" @click="resetChat">新建对话</el-button>
      <div class="session-search">
        <Search />
        <input v-model="sessionSearch" placeholder="搜索历史会话" />
      </div>
      <div class="session-list">
        <div v-for="item in filteredSessions" :key="item.id" class="session-item"
          :class="{ active: item.id === activeSession }" @click="selectSession(item.id)">
          <ChatDotRound />
          <span>{{ item.title }}</span>
          <small>{{ formatSessionTime(item.lastMessageTime) }}</small>
          <button class="session-delete" title="删除会话" aria-label="删除会话" @click.stop="removeSession(item)">
            <Delete />
          </button>
        </div>
        <div v-if="!filteredSessions.length" class="empty-sessions">
          暂无匹配会话
        </div>
      </div>
    </aside>

    <main class="chat-panel">
      <header class="chat-header">
        <div class="header-title">
          <img class="assistant-avatar" :src="assistantAvatar" alt="" />
          <div>
            <h1>本体知识助手</h1>
            <p>基于知识图谱的语义检索与关系推理</p>
          </div>
        </div>
        <div class="header-actions">
          <div class="header-project">
            <span class="header-scope-label">当前项目</span>
            <el-select v-model="selectedProjectId" class="scope-select" :disabled="isLoading || !!activeSession"
              @change="handleProjectSelectionChange">
              <el-option v-for="item in projectOptions" :key="item.dictValue" :label="item.dictLabel"
                :value="item.dictValue" />
            </el-select>
          </div>
          <div class="header-version">
            <span class="header-scope-label">项目版本</span>
            <el-select v-model="selectedVersionId" :loading="isVersionLoading"
              :disabled="isLoading || !!activeSession" placeholder="暂无版本" class="scope-select">
              <el-option v-for="item in versionOptions" :key="item.dictValue" :label="item.dictLabel"
                :value="item.dictValue" />
            </el-select>
          </div>
        </div>
      </header>

      <section ref="messageList" class="message-list">
        <div v-if="messages.length === 0" class="welcome-state">
          <div class="welcome-orbit">
            <div class="orbit-dot dot-a"></div>
            <div class="orbit-dot dot-b"></div>
            <img class="assistant-avatar large" :src="assistantAvatar" alt="" />
          </div>
          <h2>你好，我是本体知识助手</h2>
          <p>
            我可以帮你探索实体关系、定位业务规则，或从知识图谱中找到可信答案。
          </p>
          <div class="suggestion-grid">
            <button v-for="question in suggestions" :key="question" @click="ask(question)">
              <span>{{ question }}</span>
              <ArrowRight />
            </button>
          </div>
        </div>
        <template v-else>
          <div v-for="message in messages" :key="message.id" class="message-row" :class="message.role">
            <img v-if="message.role === 'assistant'" class="message-avatar" :src="assistantAvatar" alt="" />
            <div class="message-content">
              <div class="message-meta">
                <!-- <strong>{{
                  message.role === "user" ? "我" : "本体知识助手"
                }}</strong> -->
                <span>{{ message.time }}</span>
                <em v-if="message.status === 1" class="answer-level">已中断</em>
              </div>
              <ExecutionTrace
                v-if="message.role === 'assistant' && (message.loading || message.executionSteps?.length || message.durationMs || message.sources?.length)"
                :steps="message.executionSteps || []" :processing="!!message.loading"
                :started-at="message.startedAt || 0" :duration-ms="message.durationMs || 0"
                :sources="message.sources || []" :entities="message.entities || []" :confidence="message.confidence"
                :answer-level="message.answerLevel" :knowledge-base="knowledgeBaseLabel"
                :legacy-query="!message.executionSteps?.length ? message.cypher : ''" />
              <div v-if="message.text || (message.loading && !message.executionSteps?.length)" class="message-bubble"
                :class="{ loading: message.loading && !message.text }">
                <template v-if="message.loading && !message.text">
                  <span class="loading-dots"><i></i><i></i><i></i></span>
                  {{ message.statusText || "正在检索本体关系…" }}
                </template>
                <template v-else>
                  <div v-if="message.role === 'assistant'" class="answer-markdown" v-html="renderAnswer(message.text)">
                  </div>
                  <p v-else class="answer-text">{{ message.text }}</p>
                </template>
              </div>
              <div v-if="!message.loading && message.text" class="message-actions">
                <button v-if="message.role === 'user'" :disabled="isLoading" title="编辑并重新提问" aria-label="编辑并重新提问"
                  @click="editQuestion(message)">
                  <Edit />
                </button>
                <button :disabled="isLoading || !questionFor(message)" title="重新回答" aria-label="重新回答"
                  @click="regenerateAnswer(message)">
                  <RefreshRight />
                </button>
                <button :disabled="isLoading || !message.persisted"
                  :title="message.role === 'user' ? '删除问题及本轮回答' : '删除回答'" aria-label="删除消息"
                  @click="removeMessage(message)">
                  <Delete />
                </button>
                <button title="复制内容" aria-label="复制内容" @click="copyMessage(message)">
                  <CopyDocument />
                </button>
              </div>
            </div>
            <img v-if="message.role === 'user'" class="user-avatar" :src="userStore.avatar || defaultUserAvatar"
              alt="用户头像" @error="handleAvatarError" />
          </div>
        </template>
      </section>

      <footer class="composer-wrap">
        <div class="composer" :class="{ focused: inputFocused }">
          <el-input v-model="draft" type="textarea" :autosize="{ minRows: 1, maxRows: 4 }" resize="none"
            placeholder="输入问题，探索本体中的知识关系…" @focus="inputFocused = true" @blur="inputFocused = false"
            @keydown.enter.exact.prevent="sendMessage" />
          <div class="composer-tools">
            <span>Enter 发送 · Shift + Enter 换行</span>
            <el-button v-if="isLoading" class="send-button is-stop" type="primary" @click="stopGeneration"><span
                class="send-stop-icon" aria-hidden="true"></span></el-button>
            <el-button v-else class="send-button" type="primary" :icon="Promotion" :disabled="!draft.trim()"
              aria-label="发送" @click="sendMessage" />
          </div>
        </div>
      </footer>
    </main>
  </div>
</template>

<script setup>
import {
  computed,
  nextTick,
  onBeforeUnmount,
  onMounted,
  ref,
} from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  ArrowRight,
  ChatDotRound,
  Delete,
  Edit,
  RefreshRight,
  CopyDocument,
  Plus,
  Promotion,
  Search,
} from "@element-plus/icons-vue";

import ExecutionTrace from "./components/ExecutionTrace.vue";
import assistantAvatar from "@/assets/ai/ontology-assistant.png";
import MarkdownIt from "markdown-it";
import useUserStore from "@/store/system/user";
import defaultUserAvatar from "@/assets/system/images/profile.png";
import { formatMessageTime, formatSessionTime } from "./messageTime";

const userStore = useUserStore();
function handleAvatarError(event) {
  event.target.onerror = null;
  event.target.src = defaultUserAvatar;
}

const answerMarkdown = new MarkdownIt({ html: false, breaks: true });
function renderAnswer(text) {
  return answerMarkdown.render(text || "");
}

import { projectDict } from "@/api/basic/project/project";
import { getProjectVersionDict } from "@/api/basic/project/projectVersion";
import {
  askOntologyQa,
  deleteQaSession,
  deleteQaMessage,
  listQaSessionMessages,
  listQaSessions,
} from "@/api/om/qa";

defineOptions({ name: "OntologyQa" });

const projectOptions = ref([]);
const versionOptions = ref([]);
const selectedProjectId = ref("");
const selectedVersionId = ref("");
const isVersionLoading = ref(false);
const knowledgeBaseLabel = computed(
  () =>
    projectOptions.value.find(
      (item) => String(item.dictValue) === String(selectedProjectId.value)
    )?.dictLabel || "当前项目"
);
/**
 * 加载可选项目并初始化首个项目的版本。
 * @returns {Promise<void>} 项目及版本加载完成后返回。
 */
async function loadProjects() {
  try {
    const response = await projectDict();
    projectOptions.value = Array.isArray(response?.data) ? response.data : [];
  } catch {
    projectOptions.value = [];
  }
  const active = sessions.value.find((item) => item.id === activeSession.value);
  selectedProjectId.value = active?.projectId || projectOptions.value[0]?.dictValue || "";
  await handleProjectChange(selectedProjectId.value, active?.versionId);
}

/**
 * 根据项目重新加载版本，避免展示上一个项目的版本。
 * @param {string | number} projectId 当前项目编号。
 * @returns {Promise<void>} 版本加载完成后返回。
 */
async function handleProjectChange(projectId, preferredVersionId = "") {
  versionOptions.value = [];
  selectedVersionId.value = "";
  if (!projectId) {
    isVersionLoading.value = false;
    return;
  }
  isVersionLoading.value = true;

  try {
    const response = await getProjectVersionDict(projectId);
    if (String(selectedProjectId.value) !== String(projectId)) return;
    const options = Array.isArray(response?.data) ? response.data : [];
    versionOptions.value = options;
    const preferred = options.find(
      (item) => String(item.dictValue) === String(preferredVersionId)
    );
    selectedVersionId.value = preferred?.dictValue || options[0]?.dictValue || "";
  } catch {
    if (String(selectedProjectId.value) !== String(projectId)) return;
    versionOptions.value = [];
    selectedVersionId.value = "";
  } finally {
    if (String(selectedProjectId.value) === String(projectId)) {
      isVersionLoading.value = false;
    }
  }
}

async function handleProjectSelectionChange(projectId) {
  resetChat();
  await handleProjectChange(projectId);
}

const suggestions = [
  "当前本体有哪些实体类型？",
  "查询两个实体之间的关系",
  "解释某个术语的业务定义",
  "列举本体中的业务规则",
];
const sessionSearch = ref("");
const activeSession = ref(null);
const sessions = ref([]);
const filteredSessions = computed(() =>
  sessions.value.filter((item) => item.title.includes(sessionSearch.value))
);
let sessionRequestSequence = 0;
/**
 * 加载当前用户的会话列表，仅允许最新请求更新页面。
 * @returns {Promise<void>} 加载完成后返回。
 */
async function loadSessions() {
  const currentRequest = ++sessionRequestSequence;
  try {
    const response = await listQaSessions();
    if (currentRequest !== sessionRequestSequence) return;
    sessions.value = Array.isArray(response?.data) ? response.data : [];
  } catch {
    if (currentRequest !== sessionRequestSequence) return;
    sessions.value = [];
  }
}
/**
 * 将后端消息回放为聊天区消息结构。
 * @param {Object} item 后端问答消息。
 * @returns {Object} 聊天区消息。
 */
function toChatMessage(item) {
  return {
    id: item.id,
    role: item.role,
    text: item.content || "",
    time: formatMessageTime(item.createTime),
    persisted: true,
    status: item.status,
    cypher: item.cypher || "",
    entities: item.entities || [],
    answerLevel: item.answerLevel || "INSTANCE",
    confidence: item.confidence ?? 0,
    sources: item.sources || [],
    durationMs: item.durationMs || 0,
    executionSteps: (item.executionSteps?.length ? item.executionSteps : (item.reasoningSteps || [])
      .map((title, index) => ({
        id: String(index + 1), title, status: item.status === 1 ? "cancelled" : "completed",
        summary: "历史消息未保存此步骤的详细结果", details: [], durationMs: 0,
      }))),
  };
}
/**
 * 切换会话并加载其历史消息。
 * @param {number} id 会话ID。
 * @returns {Promise<void>} 加载完成后返回。
 */
async function selectSession(id) {
  if (id === activeSession.value) return;
  const wasLoading = isLoading.value;
  requestSequence += 1;
  const currentRequest = requestSequence;
  streamController?.abort();
  streamController = null;
  isLoading.value = false;
  if (wasLoading) refreshSessionsAfterInterruption();
  activeSession.value = id;
  messages.value = [];
  try {
    const session = sessions.value.find((item) => item.id === id);
    if (session?.projectId && session?.versionId) {
      const project = projectOptions.value.find(
        (item) => String(item.dictValue) === String(session.projectId)
      );
      const projectId = project?.dictValue || session.projectId;
      selectedProjectId.value = projectId;
      await handleProjectChange(projectId, session.versionId);
      if (currentRequest !== requestSequence || activeSession.value !== id) return;
    }
    const response = await listQaSessionMessages(id);
    if (currentRequest !== requestSequence || activeSession.value !== id) return;
    messages.value = (Array.isArray(response?.data) ? response.data : []).map(
      toChatMessage
    );
    nextTick(scrollToBottom);
  } catch {
    if (currentRequest !== requestSequence || activeSession.value !== id) return;
    ElMessage.error("历史消息加载失败");
  }
}
/**
 * 删除会话，删除当前会话时重置聊天区。
 * @param {Object} item 会话项。
 * @returns {Promise<void>} 删除完成后返回。
 */
async function removeSession(item) {
  try {
    await ElMessageBox.confirm(`确定删除会话「${item.title}」吗？`, "删除会话", {
      type: "warning",
      confirmButtonText: "删除",
      cancelButtonText: "取消",
    });
  } catch {
    return;
  }
  sessionRequestSequence += 1;
  if (activeSession.value === item.id) {
    requestSequence += 1;
    streamController?.abort();
    streamController = null;
    isLoading.value = false;
    const assistantMessage = [...messages.value]
      .reverse()
      .find((message) => message.role === "assistant");
    if (assistantMessage) {
      finishMessageTrace(assistantMessage, "cancelled");
      assistantMessage.status = 1;
      assistantMessage.statusText = "已中断";
      assistantMessage.text = assistantMessage.text || "回答已中断";
    }
  }
  try {
    await deleteQaSession(item.id);
    sessionRequestSequence += 1;
    sessions.value = sessions.value.filter((session) => session.id !== item.id);
    if (activeSession.value === item.id) {
      resetChat();
    }
    ElMessage.success("会话已删除");
  } catch {
    ElMessage.error("会话删除失败");
  }
}
const messages = ref([]);
const draft = ref("");
const isLoading = ref(false);
let requestSequence = 0;
let streamController = null;
let sessionRefreshTimer = null;
/**
 * 中断落库异步完成时再次刷新会话列表，避免首次刷新早于服务端提交。
 * @returns {void} 无返回值。
 */
function refreshSessionsAfterInterruption() {
  loadSessions();
  window.clearTimeout(sessionRefreshTimer);
  sessionRefreshTimer = window.setTimeout(() => {
    sessionRefreshTimer = null;
    loadSessions();
  }, 500);
}
const inputFocused = ref(false);
const messageList = ref(null);

function now() {
  return formatMessageTime();
}

function questionFor(message) {
  if (message.role === "user") return message;
  const index = messages.value.indexOf(message);
  return messages.value.slice(0, index).reverse().find((item) => item.role === "user");
}

function editQuestion(message) {
  if (isLoading.value) return;
  draft.value = message.text;
  nextTick(() => document.querySelector(".composer textarea")?.focus());
}

async function regenerateAnswer(message) {
  const question = questionFor(message);
  if (!question || isLoading.value) return;
  draft.value = question.text;
  await sendMessage();
}

async function removeMessage(message) {
  if (isLoading.value || !message.persisted || !activeSession.value) return;
  try {
    await ElMessageBox.confirm(
      message.role === "user" ? "确定删除这个问题及其本轮回答吗？" : "确定删除这条回答吗？",
      "删除消息", { type: "warning", confirmButtonText: "删除", cancelButtonText: "取消" }
    );
  } catch { return; }
  const sessionId = activeSession.value;
  try {
    const response = await deleteQaMessage(sessionId, message.id);
    if (activeSession.value !== sessionId) return;
    const removed = new Set((response.data || []).map(String));
    messages.value = messages.value.filter((item) => !removed.has(String(item.id)));
    loadSessions();
    ElMessage.success("消息已删除");
  } catch {
    ElMessage.error("消息删除失败，请稍后重试");
  }
}

async function copyMessage(message) {
  try {
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(message.text);
    } else {
      const field = document.createElement("textarea");
      field.value = message.text;
      field.style.cssText = "position:fixed;opacity:0;pointer-events:none";
      document.body.appendChild(field);
      try {
        field.select();
        if (!document.execCommand("copy")) throw new Error("copy failed");
      } finally { field.remove(); }
    }
    ElMessage.success("已复制");
  } catch {
    ElMessage.error("复制失败，请手动选择内容复制");
  }
}

/**
 * 清空当前对话并使尚未返回的问答请求失效，回到新建对话态。
 * @returns {void} 无返回值。
 */
function resetChat() {
  const wasLoading = isLoading.value;
  requestSequence += 1;
  streamController?.abort();
  streamController = null;
  messages.value = [];
  draft.value = "";
  isLoading.value = false;
  activeSession.value = null;
  if (wasLoading) refreshSessionsAfterInterruption();
}
/**
 * 使用快捷问题发起问答。
 * @param {string} question 快捷问题内容。
 * @returns {void} 无返回值。
 */
function ask(question) {
  draft.value = question;
  nextTick(sendMessage);
}
/**
 * 将后端 SSE 事件合并到当前助手消息。
 * @param {Object} event 已解析的问答事件。
 * @param {Object} message 当前助手消息。
 * @returns {boolean} 是否收到最终完成事件。
 */
function handleQaEvent(event, message) {
  if (event.type === "stage") {
    message.statusText = event.message || message.statusText;
    const step = event.data;
    if (step?.id) {
      const index = message.executionSteps.findIndex((item) => item.id === step.id);
      if (index < 0) message.executionSteps.push(step);
      else message.executionSteps[index] = step;
    }
    nextTick(scrollToBottom);
    return false;
  }
  if (event.type === "trace") {
    message.executionSteps = event.data?.executionSteps || message.executionSteps;
    message.durationMs = event.data?.durationMs || message.durationMs;
    return false;
  }
  if (event.type === "delta") {
    message.text += event.data?.content || "";
    nextTick(scrollToBottom);
    return false;
  }
  if (event.type === "done") {
    message.loading = false;
    message.executionSteps = event.data?.executionSteps || message.executionSteps;
    message.durationMs = event.data?.durationMs ?? Date.now() - message.startedAt;
    message.text = event.data?.answer || message.text || "未获取到回答内容";
    message.answerLevel = event.data?.answerLevel || "INSTANCE";
    message.cypher = message.answerLevel === "ONTOLOGY_SCHEMA"
      ? ""
      : event.data?.cypher || message.cypher || "";
    message.entities = Array.isArray(event.data?.entities) ? event.data.entities : [];
    message.confidence = event.data?.confidence ?? 0;
    message.sources = Array.isArray(event.data?.sources) ? event.data.sources : [];
    return true;
  }
  if (event.type === "error") {
    throw new Error(event.message || "问答服务暂时不可用，请稍后重试");
  }
  return false;
}
/**
 * 调用后端问答接口并更新当前对话。
 * @returns {Promise<void>} 请求完成或失败后返回。
 */
async function sendMessage() {
  const text = draft.value.trim();
  if (!text || isLoading.value) return;
  if (text.length > 512) {
    ElMessage.warning("问题不能超过 512 个字符");
    return;
  }
  if (!selectedProjectId.value || !selectedVersionId.value) {
    ElMessage.warning("请先选择项目和项目版本");
    return;
  }

  const currentRequest = ++requestSequence;
  const messageId = Date.now();
  messages.value.push({ id: messageId, role: "user", text, time: now() });
  draft.value = "";
  isLoading.value = true;
  const loadingId = messageId + 1;
  messages.value.push({
    id: loadingId,
    role: "assistant",
    text: "",
    loading: true,
    startedAt: Date.now(),
    durationMs: 0,
    executionSteps: [],
    statusText: "正在连接问答服务…",
    entities: [],
    answerLevel: "INSTANCE",
    confidence: 0,
    sources: [],
    cypher: "",
    time: now(),
  });
  const assistantMessage = messages.value[messages.value.length - 1];
  streamController = new AbortController();
  let isCompleted = false;
  nextTick(scrollToBottom);

  try {
    await askOntologyQa(
      streamController,
      {
        question: text,
        projectId: selectedProjectId.value,
        versionId: selectedVersionId.value,
        sessionId: activeSession.value ?? undefined,
      },
      (event) => {
        if (currentRequest !== requestSequence) return;
        if (handleQaEvent(event, assistantMessage)) {
          isCompleted = true;
          if (!activeSession.value) {
            activeSession.value = event.data?.sessionId ?? null;
          }
        }
      }
    );
    if (currentRequest !== requestSequence) return;
    if (!isCompleted) {
      throw new Error("问答连接提前关闭，请稍后重试");
    }
  } catch (error) {
    if (currentRequest !== requestSequence) return;
    finishMessageTrace(assistantMessage, "failed");
    assistantMessage.text = assistantMessage.text
      ? `${assistantMessage.text}\n\n${error.message || "问答服务暂时不可用，请稍后重试"}`
      : error.message || "问答服务暂时不可用，请稍后重试";
    assistantMessage.entities = [];
    assistantMessage.answerLevel = "INSTANCE";
    assistantMessage.confidence = 0;
    assistantMessage.sources = [];
  } finally {
    if (currentRequest === requestSequence) {
      isLoading.value = false;
      streamController = null;
      loadSessions();
      if (isCompleted && activeSession.value) {
        try {
          const response = await listQaSessionMessages(activeSession.value);
          if (currentRequest === requestSequence) {
            messages.value = (response.data || []).map(toChatMessage);
          }
        } catch {
          // 保留流式回答，稍后重新打开会话可恢复持久化消息操作。
        }
      }
      nextTick(scrollToBottom);
    }
  }
}
/**
 * 停止当前问答，保留已生成内容并标记为中断。
 * @returns {void} 无返回值。
 */
function finishMessageTrace(message, status) {
  message.loading = false;
  message.durationMs = message.durationMs || Math.max(0, Date.now() - (message.startedAt || Date.now()));
  message.executionSteps = (message.executionSteps || []).map((step) =>
    step.status === "running" || step.status === "warning"
      ? {
        ...step, status, summary: status === "cancelled" ? "处理已中断" : "此步骤未完成",
        durationMs: Math.max(0, Date.now() - step.startedAt)
      }
      : step
  );
}

function stopGeneration() {
  if (!isLoading.value) return;
  requestSequence += 1;
  streamController?.abort();
  streamController = null;
  isLoading.value = false;
  const assistantMessage = [...messages.value]
    .reverse()
    .find((message) => message.role === "assistant");
  if (assistantMessage) {
    finishMessageTrace(assistantMessage, "cancelled");
    assistantMessage.status = 1;
    assistantMessage.statusText = "已中断";
    assistantMessage.text = assistantMessage.text || "回答已中断";
  }
  refreshSessionsAfterInterruption();
  nextTick(scrollToBottom);
}
function scrollToBottom() {
  if (messageList.value)
    messageList.value.scrollTop = messageList.value.scrollHeight;
}

onMounted(async () => {
  await loadSessions();
  await loadProjects();
});

onBeforeUnmount(() => {
  requestSequence += 1;
  streamController?.abort();
  streamController = null;
  window.clearTimeout(sessionRefreshTimer);
  sessionRefreshTimer = null;
});
</script>

<style lang="scss" scoped>
/*
 * 设计 Token 对齐首页 (system/index.vue)
 * 字号体系：21px(欢迎大标题) → 16px(板块标题/500~700) → 14px(正文/辅助/标签)
 * 颜色：重点 rgba(0,0,0,0.85) | 正文 rgba(0,0,0,0.65) | 辅助 var(--qt-text-secondary)
 * 分隔线：板块 #e8e8e8 | 卡片内 #e2e2e2
 * 圆角：统一 2px（头像 8px、气泡 12px 例外）
 * 主色：var(--el-color-primary)
 */
.ontology-qa {
  display: flex;
  height: calc(100vh - 94px);
  min-height: 620px;
  overflow: hidden;
  background: #f0f2f5;
  color: rgba(0, 0, 0, 0.85);
  font-family: PingFang SC;
  padding: 15px;
  box-sizing: border-box;
}

/* ---- 左侧会话面板 ---- */
.session-panel {
  width: 260px;
  height: 100%;
  min-height: 0;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid #e8e8e8;
  border-radius: 2px 0 0 2px;
  padding: 16px 14px 15px;
  box-sizing: border-box;
}

.session-new-btn {
  width: 100%;
  height: 36px;
  margin-bottom: 12px;
  border-radius: 2px;
  font-size: 14px;
  font-weight: 500;
  line-height: 22px;
}

.session-search {
  display: flex;
  align-items: center;
  gap: 7px;
  margin: 0 0 12px;
  height: 34px;
  padding: 0 10px;
  border: 1px solid #e8e8e8;
  border-radius: 2px;
  color: var(--qt-text-secondary);
  background: #fff;
}

.session-search svg {
  width: 14px;
}

.session-search input {
  width: 100%;
  border: 0;
  outline: 0;
  background: transparent;
  color: rgba(0, 0, 0, 0.85);
  font-size: 14px;
  line-height: 22px;
}

.session-list {
  flex: 1;
  overflow: auto;
}

.session-item {
  display: grid;
  grid-template-columns: 16px minmax(0, 1fr) auto 22px;
  align-items: center;
  gap: 8px;
  min-height: 43px;
  margin: 3px 0;
  padding: 0 10px;
  border-radius: 2px;
  color: var(--qt-text-regular);
  cursor: pointer;
  font-size: 14px;
  line-height: 22px;
  transition: 0.15s;
}

.session-item>span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-item svg {
  width: 14px;
}

.session-item small {
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}

.session-delete {
  display: grid;
  visibility: hidden;
  place-items: center;
  padding: 2px;
  border: 0;
  border-radius: 2px;
  color: var(--qt-text-secondary);
  background: transparent;
  cursor: pointer;
}

.session-delete svg {
  width: 14px;
  height: 14px;
}

.session-delete:hover {
  color: var(--el-color-danger);
}

.session-item:hover .session-delete,
.session-item.active .session-delete,
.session-item:focus-within .session-delete {
  visibility: visible;
}

.session-item:hover {
  background: #f0f5ff;
  color: var(--el-color-primary);
}

.session-item.active {
  color: var(--el-color-primary);
  background: #eef3ff;
  font-weight: 500;
}

.empty-sessions {
  padding: 30px 10px;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
  text-align: center;
}

/* ---- 中间聊天主面板 ---- */
.chat-panel {
  display: flex;
  flex: 1;
  min-height: 0;
  min-width: 450px;
  flex-direction: column;
  background: #fff;
  padding-bottom: 0;
  border-radius: 0;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 80px;
  padding: 0 20px;
  border-bottom: 1px solid #e8e8e8;
  background: #fff;
  box-sizing: border-box;
}

.header-title {
  display: flex;
  gap: 12px;
  align-items: center;
}

.assistant-avatar {
  display: block;
  width: 40px;
  height: 40px;
  flex: 0 0 auto;
  border-radius: 50%;
  object-fit: contain;
}

.assistant-avatar.large {
  width: 64px;
  height: 64px;
}

.header-title h1 {
  margin: 0;
  color: rgba(0, 0, 0, 0.85);
  font-size: 16px;
  font-weight: 600;
  line-height: 22px;
}

.header-title p {
  margin: 4px 0 0;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 13px;
}

.header-project,
.header-version {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-scope-label {
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}

.header-actions .scope-select {
  width: 220px;
}

.header-version .scope-select {
  width: 160px;
}

.header-actions .scope-select :deep(.el-select__wrapper) {
  min-height: 30px;
  border-radius: 2px;
  background: #fff;
  font-size: 14px;
  box-shadow: 0 0 0 1px var(--qt-border-color) inset;
}

/* message list */
.message-list {
  flex: 1;
  overflow: auto;
  padding: 20px 28px;
}

.welcome-state {
  display: flex;
  height: 100%;
  min-height: 380px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.welcome-orbit {
  position: relative;
  margin-bottom: 18px;
}

.welcome-orbit::before,
.welcome-orbit::after {
  position: absolute;
  content: "";
  border: 1px solid #dbe5fd;
  border-radius: 50%;
}

.welcome-orbit::before {
  inset: -17px;
  transform: rotate(25deg) scaleX(1.45);
}

.welcome-orbit::after {
  inset: -27px;
  transform: rotate(-35deg) scaleX(1.7);
  opacity: 0.6;
}

.orbit-dot {
  position: absolute;
  z-index: 2;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #24c9f5;
}

.dot-a {
  top: -17px;
  left: -11px;
}

.dot-b {
  right: -20px;
  bottom: -7px;
  background: #176ff2;
}

.welcome-state h2 {
  margin: 8px 0 7px;
  color: rgba(0, 0, 0, 0.85);
  font-size: 21px;
  font-weight: 600;
  line-height: 29px;
}

.welcome-state>p {
  max-width: 420px;
  margin: 0;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}

.suggestion-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 9px;
  width: min(100%, 500px);
  margin-top: 27px;
}

.suggestion-grid button {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 45px;
  padding: 0 13px;
  text-align: left;
  color: var(--qt-text-regular);
  border: 1px solid #e8e8e8;
  border-radius: 2px;
  background: #fff;
  cursor: pointer;
  font-size: 14px;
  line-height: 22px;
  transition: 0.15s;
}

.suggestion-grid button:hover {
  border-color: var(--el-color-primary);
  color: var(--el-color-primary);
}

.suggestion-grid svg {
  width: 14px;
  color: var(--qt-text-secondary);
}

/* messages */
.message-row {
  display: flex;
  gap: 10px;
  margin: 0 auto 21px;
  max-width: 82%;
}

.message-row.user {
  justify-content: flex-end;
}

.message-row.user .message-content {
  align-items: flex-end;
}

.message-avatar {
  display: block;
  width: 35px;
  height: 35px;
  flex: 0 0 auto;
  border-radius: 50%;
  object-fit: contain;
}

.user-avatar {
  display: block;
  width: 35px;
  height: 35px;
  flex: 0 0 auto;
  border: 1px solid #e8e8e8;
  border-radius: 50%;
  background: #fff;
  object-fit: cover;
}

.message-content {
  display: flex;
  max-width: 78%;
  flex-direction: column;
}

.message-row.assistant .message-content {
  align-items: stretch;
  width: calc(100% - 40px);
  max-width: calc(100% - 40px);
  min-width: 0;
}

.message-row.assistant .message-bubble {
  padding: 22px 26px;
  border: 1px solid #e8edf5;
  border-radius: 4px;
  background: #fff;
  box-shadow: 0 4px 18px rgba(31, 52, 90, 0.035);
  color: #303d50;
  line-height: 1.9;
}

.message-meta {
  display: flex;
  gap: 8px;
  align-items: baseline;
  margin: 0 2px 5px;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}

.message-meta>span {
  font-size: 12px;
  font-variant-numeric: tabular-nums;
}

.message-actions {
  display: flex;
  align-items: center;
  gap: 0;
  margin: 9px 2px 0;
  color: #8b97ad;
}

.message-actions button {
  display: grid;
  place-items: center;
  width: 30px;
  height: 26px;
  padding: 5px 7px;
  background: transparent;
  border: 0;
  border-radius: 4px;
  color: inherit;
  cursor: pointer;
}

.message-actions button+button {
  margin-left: 9px;
  position: relative;
}

.message-actions button+button::before {
  content: "";
  position: absolute;
  left: -5px;
  height: 12px;
  width: 1px;
  background: #e0e5ef;
}

.message-actions button:hover {
  color: var(--el-color-primary);
  background: #eaf0fc;
}

.message-actions button:disabled {
  opacity: .4;
  cursor: not-allowed;
}

.message-actions button svg {
  width: 15px;
  height: 15px;
}

.message-meta strong {
  color: rgba(0, 0, 0, 0.85);
  font-size: 14px;
  font-weight: 500;
  line-height: 22px;
}

.message-bubble {
  box-sizing: border-box;
  width: 100%;
  min-height: 46px;
  padding: 12px 14px;
  border: 1px solid #e8e8e8;
  border-radius: 2px 12px 12px 12px;
  color: var(--qt-text-regular);
  background: #fff;
  font-size: 14px;
  line-height: 22px;
}

.message-bubble p {
  margin: 0;
}

.answer-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.answer-markdown {
  overflow-wrap: anywhere;
}

.answer-markdown :deep(> :first-child) {
  margin-top: 0;
}

.answer-markdown :deep(> :last-child) {
  margin-bottom: 0;
}

.answer-markdown :deep(p) {
  margin: 0 0 12px;
}

.answer-markdown :deep(strong) {
  color: #1f2d43;
  font-weight: 600;
}

.answer-markdown :deep(ul),
.answer-markdown :deep(ol) {
  margin: 12px 0;
  padding-left: 22px;
}

.answer-markdown :deep(li) {
  margin: 6px 0;
  padding-left: 3px;
}

.answer-markdown :deep(li p) {
  margin: 0;
}

.answer-markdown :deep(h1),
.answer-markdown :deep(h2),
.answer-markdown :deep(h3) {
  margin: 20px 0 10px;
  color: #22324b;
  font-size: 16px;
  line-height: 1.6;
}

.answer-markdown :deep(blockquote) {
  margin: 14px 0;
  padding: 10px 14px;
  border-left: 3px solid #bdcef5;
  background: #f6f8fc;
  color: #65748b;
}

.answer-markdown :deep(code) {
  padding: 2px 5px;
  border-radius: 4px;
  background: #f0f3f9;
  font-size: .92em;
}

.answer-markdown :deep(pre) {
  max-width: 100%;
  overflow-x: auto;
  padding: 14px;
  border-radius: 8px;
  background: #f5f7fb;
}

.answer-markdown :deep(pre code) {
  padding: 0;
  background: transparent;
}

.answer-markdown :deep(table) {
  display: block;
  max-width: 100%;
  overflow-x: auto;
  border-collapse: collapse;
  margin: 14px 0;
}

.answer-markdown :deep(th),
.answer-markdown :deep(td) {
  padding: 8px 12px;
  border: 1px solid #e5eaf2;
  text-align: left;
}

.answer-markdown :deep(th) {
  background: #f6f8fc;
}

.answer-markdown :deep(a) {
  color: var(--el-color-primary);
  text-decoration: underline;
}

.user .message-bubble {
  width: auto;
  min-height: 0;
  border: 0;
  border-radius: 12px 2px 12px 12px;
  color: #fff;
  background: var(--el-color-primary);
}

.message-bubble.loading {
  color: var(--qt-text-secondary);
}

.loading-dots i {
  display: inline-block;
  width: 5px;
  height: 5px;
  margin: 0 2px;
  border-radius: 50%;
  background: #8a63e8;
  animation: blink 1.1s infinite;
}

.loading-dots i:nth-child(2) {
  animation-delay: 0.15s;
}

.loading-dots i:nth-child(3) {
  animation-delay: 0.3s;
}

.answer-level {
  margin-left: 6px;
  padding: 1px 5px;
  border-radius: 4px;
  color: var(--el-color-warning);
  background: var(--el-color-warning-light-9);
  font-size: 12px;
  font-style: normal;
}

/* composer */
.composer-wrap {
  padding: 15px;
  background: #fff;
  border-top: 1px solid #e8e8e8;
}

.composer {
  padding: 10px 11px 7px 14px;
  border: 1px solid #e8e8e8;
  border-radius: 2px;
  background: #fff;
}

.composer.focused {
  border-color: var(--el-color-primary);
  box-shadow: 0 0 0 2px rgba(38, 102, 251, 0.1);
}

.composer :deep(.el-textarea__inner) {
  padding: 0;
  border: 0;
  box-shadow: none;
  color: rgba(0, 0, 0, 0.85);
  font-size: 14px;
  line-height: 22px;
}

.composer-tools {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 5px;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}

.send-stop-icon {
  display: block;
  width: 9px;
  height: 9px;
  background: var(--el-color-primary);
  border-radius: 2px;
}

.send-button {
  width: 30px;
  height: 30px;
  border: 0;
  border-radius: 2px;
  padding: 0;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  // box-shadow: 0 5px 11px rgba(38, 102, 251, 0.17);
}

.send-button :deep(svg) {
  width: 15px;
}

.send-button.is-stop,
.send-button.is-stop:focus-visible {
  background: #fff;
  border: 1px solid #dcdfe6;
  color: var(--el-color-primary);
}

.send-button.is-stop:hover {
  background: #f5f7fa;
  border-color: var(--el-color-primary);
  color: var(--el-color-primary);
}

@keyframes blink {

  0%,
  80%,
  100% {
    opacity: 0.25;
    transform: translateY(0);
  }

  40% {
    opacity: 1;
    transform: translateY(-2px);
  }
}

/* responsive */
@media (max-width: 1440px) {

  .header-title p,
  .header-scope-label {
    display: none;
  }

  .header-actions {
    gap: 8px;
  }

  .header-actions .scope-select {
    width: 180px;
  }
}

@media (max-width: 1200px) {
  .session-panel {
    width: 205px;
  }

  .header-actions .scope-select {
    width: 120px;
  }
}

@media (max-width: 1000px) {
  .header-title {
    display: none;
  }
}

@media (max-width: 900px) {
  .session-panel {
    width: 200px;
  }

  .header-title {
    display: flex;
  }

  .message-list {
    padding-left: 5%;
    padding-right: 5%;
  }

  .composer-wrap {
    padding-left: 5%;
    padding-right: 5%;
  }
}

@media (max-width: 650px) {
  .session-panel {
    display: none;
  }

  .chat-panel {
    min-width: 0;
  }

  .chat-header {
    padding-left: 16px;
    padding-right: 16px;
  }

  .header-title p {
    display: none;
  }

  .header-actions {
    gap: 8px;
  }

  .header-actions .scope-select {
    width: 120px;
  }

  .message-list {
    padding: 18px 16px;
  }

  .composer-wrap {
    padding: 0 16px 13px;
  }

  .suggestion-grid {
    grid-template-columns: 1fr;
  }

  .welcome-state h2 {
    font-size: 18px;
  }

  .message-content {
    max-width: 88%;
  }
}
</style>
<style scoped lang="scss">
:global(.el-popper.is-light.overview-text-tooltip) {
  max-width: 426px;
  padding: 10px 16px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 4px;
  background: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  color: var(--el-text-color-primary);
  font-size: 14px;
  line-height: 22px;
  overflow-wrap: anywhere;
  white-space: normal;
}
</style>

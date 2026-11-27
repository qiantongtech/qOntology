<template>
  <div class="ontology-qa">
    <aside class="session-panel">
      <el-button
        class="session-new-btn"
        type="primary"
        :icon="Plus"
        @click="resetChat"
        >新建对话</el-button>
      <div class="session-search">
        <Search />
        <input v-model="sessionSearch" placeholder="搜索历史会话" />
      </div>
      <div class="session-list">
        <div
          v-for="item in filteredSessions"
          :key="item.id"
          class="session-item"
          :class="{ active: item.id === activeSession }"
          @click="selectSession(item.id)"
        >
          <ChatDotRound />
          <span>{{ item.title }}</span>
          <small>{{ formatSessionTime(item.lastMessageTime) }}</small>
          <button
            class="session-delete"
            title="删除会话"
            @click.stop="removeSession(item)"
          >
            <Close />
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
          <div class="assistant-avatar"><Cpu /></div>
          <div>
            <h1>本体知识助手</h1>
            <p>基于知识图谱的语义检索与关系推理</p>
          </div>
        </div>
        <div class="header-actions">
          <div class="header-project">
            <span class="header-scope-label">当前项目</span>
            <el-select
              v-model="selectedProjectId"
              class="scope-select"
              :disabled="isLoading"
              @change="handleProjectChange"
            >
              <el-option
                v-for="item in projectOptions"
                :key="item.dictValue"
                :label="item.dictLabel"
                :value="item.dictValue"
              />
            </el-select>
          </div>
          <div class="header-version">
            <span class="header-scope-label">项目版本</span>
            <el-select
              v-model="selectedVersionId"
              :loading="isVersionLoading"
              :disabled="isLoading"
              placeholder="暂无版本"
              class="scope-select"
            >
              <el-option
                v-for="item in versionOptions"
                :key="item.dictValue"
                :label="item.dictLabel"
                :value="item.dictValue"
              />
            </el-select>
          </div>
        </div>
      </header>

      <div v-if="showScope" class="scope-detail">
        <span v-for="tag in scopeTags" :key="tag"><i></i>{{ tag }}</span>
      </div>

      <section ref="messageList" class="message-list">
        <div v-if="messages.length === 0" class="welcome-state">
          <div class="welcome-orbit">
            <div class="orbit-dot dot-a"></div>
            <div class="orbit-dot dot-b"></div>
            <div class="assistant-avatar large"><Cpu /></div>
          </div>
          <h2>你好，我是本体知识助手</h2>
          <p>
            我可以帮你探索实体关系、定位业务规则，或从知识图谱中找到可信答案。
          </p>
          <div class="suggestion-grid">
            <button
              v-for="question in suggestions"
              :key="question"
              @click="ask(question)"
            >
              <span>{{ question }}</span><ArrowRight />
            </button>
          </div>
        </div>
        <template v-else>
          <div
            v-for="message in messages"
            :key="message.id"
            class="message-row"
            :class="message.role"
          >
            <div v-if="message.role === 'assistant'" class="message-avatar">
              <Cpu />
            </div>
            <div class="message-content">
              <div class="message-meta">
                <strong>{{
                  message.role === "user" ? "我" : "本体知识助手"
                }}</strong><span>{{ message.time }}</span>
                <em v-if="message.status === 1" class="answer-level">已中断</em>
              </div>
              <div class="message-bubble" :class="{ loading: message.loading }">
                <template v-if="message.loading && !message.text">
                  <span class="loading-dots"><i></i><i></i><i></i></span>
                  {{ message.statusText || "正在检索本体关系…" }}
                </template>
                <template v-else>
                  <p class="answer-text">{{ message.text }}</p>
                  <div v-if="message.loading" class="stream-status">
                    <span class="loading-dots"><i></i><i></i><i></i></span>
                    {{ message.statusText }}
                  </div>
                  <div
                    v-if="message.role === 'assistant' && message.cypher"
                    class="query-block"
                  >
                    <div class="answer-label"><Cpu /> Neo4j 查询</div>
                    <pre>{{ message.cypher }}</pre>
                  </div>
                  <div
                    v-if="
                      message.role === 'assistant' &&
                      ((message.entities && message.entities.length) ||
                        (message.sources && message.sources.length))
                    "
                    class="answer-extra"
                  >
                    <template v-if="message.entities && message.entities.length">
                      <div class="answer-label"><Share /> 关联实体</div>
                      <div class="entity-links">
                        <span v-for="entity in message.entities" :key="entity">{{
                          entity
                        }}</span>
                      </div>
                    </template>
                    <div v-if="message.sources && message.sources.length" class="source-block">
                      <div class="answer-label">
                        <CollectionTag /> 回答依据
                        <small>已引用 {{ message.sources.length }} 条本体来源</small>
                      </div>
                      <div
                        v-for="source in message.sources"
                        :key="source.title"
                        class="source-item"
                      >
                        <span class="source-type">{{ source.type }}</span>
                        <div>
                          <strong>{{ source.title }}</strong>
                          <p>{{ source.detail }}</p>
                        </div>
                        <ArrowRight />
                      </div>
                    </div>
                    <div class="answer-foot">
                      <span>
                        <CircleCheck /> 置信度 {{ message.confidence }}%
                        <em v-if="message.answerLevel === 'ONTOLOGY_SCHEMA'" class="answer-level">本体模式推理</em>
                      </span>
                      <span>来源：{{ knowledgeBaseLabel }}</span>
                    </div>
                  </div>
                </template>
              </div>
            </div>
            <div v-if="message.role === 'user'" class="user-avatar">
              <UserFilled />
            </div>
          </div>
        </template>
      </section>

      <footer class="composer-wrap">
        <div class="quick-prompts">
          <span>试试这样问</span><button
            v-for="question in quickPrompts"
            :key="question"
            @click="ask(question)"
          >
            {{ question }}
          </button>
        </div>
        <div class="composer" :class="{ focused: inputFocused }">
          <el-input
            v-model="draft"
            type="textarea"
            :autosize="{ minRows: 1, maxRows: 4 }"
            resize="none"
            placeholder="输入问题，探索本体中的知识关系…"
            @focus="inputFocused = true"
            @blur="inputFocused = false"
            @keydown.enter.exact.prevent="sendMessage"
          />
          <div class="composer-tools">
            <span>Enter 发送 · Shift + Enter 换行</span>
            <el-button
              v-if="isLoading"
              type="danger"
              :icon="Close"
              @click="stopGeneration"
            >停止生成</el-button>
            <el-button
              v-else
              class="send-button"
              type="primary"
              :icon="Promotion"
              :disabled="!draft.trim()"
              aria-label="发送"
              @click="sendMessage"
            />
          </div>
        </div>
      </footer>
    </main>

    <aside class="insight-panel">
      <div class="insight-scroll">
        <div class="insight-body">
          <div class="insight-card health-card">
            <div class="card-top">
              <span class="card-title"><i></i>知识健康度</span>
            </div>
            <div class="health-score">
              <strong>94</strong><span>/ 100</span>
              <div class="health-ring"><i></i></div>
            </div>
            <div class="health-note"><CircleCheck /> 最近同步于 10 分钟前</div>
          </div>
          <div class="insight-card">
            <div class="card-top">
              <span class="card-title"><i></i>当前本体概览</span>
              <button class="icon-action" @click="showEntities = !showEntities">
                <ArrowDown :class="{ rotate: showEntities }" />
              </button>
            </div>
            <div class="stat-grid">
              <div><strong>128</strong><span>实体类型</span></div>
              <div><strong>46</strong><span>关系类型</span></div>
              <div><strong>2.4k</strong><span>实例数量</span></div>
              <div><strong>12</strong><span>业务规则</span></div>
            </div>
            <div v-if="showEntities" class="entity-list">
              <span v-for="entity in ontologyEntities" :key="entity.name"><i :class="entity.colorClass"></i>{{ entity.name
                }}<b>{{ entity.count }}</b></span>
            </div>
          </div>
          <div class="insight-card relation-card">
            <div class="card-top">
              <span class="card-title"><i></i>关系路径预览</span>
              <el-button text>展开 <ArrowRight /></el-button>
            </div>
            <div ref="relationGraphRef" class="relation-graph"></div>
          </div>
          <div class="insight-card coverage-card">
            <div class="card-top">
              <span class="card-title"><i></i>本体覆盖概况</span>
            </div>
            <div class="coverage-row"><span>结构化实体</span><b>82%</b></div>
            <div class="coverage-track coverage-track--entities"><i></i></div>
            <div class="coverage-row"><span>业务规则</span><b>68%</b></div>
            <div class="coverage-track purple-track coverage-track--rules">
              <i></i>
            </div>
            <div class="coverage-row"><span>来源可追溯</span><b>96%</b></div>
            <div class="coverage-track green-track coverage-track--sources">
              <i></i>
            </div>
          </div>
          <div class="insight-card activity-card">
            <div class="card-top">
              <span class="card-title"><i></i>最近更新</span>
              <el-button text>查看全部 <ArrowRight /></el-button>
            </div>
            <div class="activity-item">
              <span class="activity-icon blue"><Refresh /></span>
              <div>
                <strong>知识库同步完成</strong>
                <p>新增 18 个实体，更新 42 条关系</p>
              </div>
              <time>10分钟前</time>
            </div>
            <div class="activity-item">
              <span class="activity-icon purple"><Document /></span>
              <div>
                <strong>规则文档已解析</strong>
                <p>《车辆检修规程 V3.2》</p>
              </div>
              <time>昨天</time>
            </div>
          </div>
          <!-- <div class="insight-tip">
            <InfoFilled />
            <div>
              <strong>让答案更可靠</strong>
              <p>选择合适的知识范围，助手会沿着本体关系进行多跳推理。</p>
            </div>
          </div> -->
        </div>
      </div>
    </aside>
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
import * as echarts from "echarts";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  ArrowDown,
  ArrowRight,
  ChatDotRound,
  CircleCheck,
  Close,
  CollectionTag,
  Cpu,
  Document,
  Plus,
  Promotion,
  Refresh,
  Search,
  Share,
  UserFilled,
} from "@element-plus/icons-vue";

import { projectDict } from "@/api/basic/project/project";
import { getProjectVersionDict } from "@/api/basic/project/projectVersion";
import {
  askOntologyQa,
  deleteQaSession,
  listQaSessionMessages,
  listQaSessions,
} from "@/api/om/qa";

const fallbackProjects = [
  { dictValue: "demo-rail", dictLabel: "轨道交通设备项目" },
  { dictValue: "demo-energy", dictLabel: "能源运维知识项目" },
  { dictValue: "demo-general", dictLabel: "通用业务本体项目" },
];
const FALLBACK_PROJECT_VERSIONS = {
  "demo-rail": [{ dictValue: "demo-rail-v1", dictLabel: "设备本体 V1.0.0" }],
  "demo-energy": [
    { dictValue: "demo-energy-v1", dictLabel: "能源运维本体 V1.0.0" },
  ],
  "demo-general": [
    { dictValue: "demo-general-v1", dictLabel: "通用业务本体 V1.0.0" },
  ],
};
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
    projectOptions.value =
      Array.isArray(response?.data) && response.data.length
        ? response.data
        : fallbackProjects;
  } catch {
    projectOptions.value = fallbackProjects;
  }
  selectedProjectId.value = projectOptions.value[0]?.dictValue || "";
  await handleProjectChange(selectedProjectId.value);
}

/**
 * 根据项目重新加载版本，避免展示上一个项目的版本。
 * @param {string | number} projectId 当前项目编号。
 * @returns {Promise<void>} 版本加载完成后返回。
 */
async function handleProjectChange(projectId) {
  versionOptions.value = [];
  selectedVersionId.value = "";
  isVersionLoading.value = true;

  const fallbackVersions = FALLBACK_PROJECT_VERSIONS[String(projectId)];
  if (fallbackVersions) {
    versionOptions.value = fallbackVersions;
    selectedVersionId.value = fallbackVersions[0]?.dictValue || "";
    isVersionLoading.value = false;
    return;
  }
  if (!projectId) {
    isVersionLoading.value = false;
    return;
  }

  try {
    const response = await getProjectVersionDict(projectId);
    if (String(selectedProjectId.value) !== String(projectId)) return;
    const options = Array.isArray(response?.data) ? response.data : [];
    versionOptions.value = options;
    selectedVersionId.value = options[0]?.dictValue || "";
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
const scopeTags = ["设备资产", "故障诊断", "维保工单", "零部件", "安全规范"];
const suggestions = [
  "设备A的常见故障有哪些？",
  "查询车门系统的上下游关系",
  "哪些设备需要季度检修？",
  "解释“牵引变流器”的业务定义",
];
const quickPrompts = ["查找设备关系", "分析故障原因", "查看检修规则"];
const ontologyEntities = [
  { name: "设备资产", count: "846", colorClass: "entity-primary" },
  { name: "故障类型", count: "328", colorClass: "entity-danger" },
  { name: "维保工单", count: "612", colorClass: "entity-success" },
  { name: "零部件", count: "700", colorClass: "entity-warning" },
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
    time: (item.createTime || "").slice(11, 16),
    status: item.status,
    cypher: item.cypher || "",
    entities: item.entities || [],
    answerLevel: item.answerLevel || "INSTANCE",
    confidence: item.confidence ?? 0,
    sources: item.sources || [],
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
      assistantMessage.loading = false;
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
const showEntities = ref(true);
const showScope = ref(false);
const messageList = ref(null);

function now() {
  return new Intl.DateTimeFormat("zh-CN", {
    hour: "2-digit",
    minute: "2-digit",
  }).format(new Date());
}
/**
 * 会话列表的相对时间展示。
 * @param {string} value 后端时间字符串（yyyy-MM-dd HH:mm:ss）。
 * @returns {string} 展示文案。
 */
function formatSessionTime(value) {
  if (!value) return "";
  const date = new Date(String(value).replace(/-/g, "/"));
  if (Number.isNaN(date.getTime())) return "";
  const diff = Date.now() - date.getTime();
  if (diff < 60 * 1000) return "刚刚";
  if (diff < 24 * 60 * 60 * 1000) return `${Math.floor(diff / (60 * 1000))}分钟前`;
  const today = new Date();
  const dayDiff = Math.round(
    (new Date(today.getFullYear(), today.getMonth(), today.getDate()) -
      new Date(date.getFullYear(), date.getMonth(), date.getDate())) /
      (24 * 60 * 60 * 1000)
  );
  if (dayDiff === 1) return "昨天";
  return `${date.getMonth() + 1}月${date.getDate()}日`;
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
    return false;
  }
  if (event.type === "delta") {
    message.loading = false;
    message.text += event.data?.content || "";
    nextTick(scrollToBottom);
    return false;
  }
  if (event.type === "done") {
    message.loading = false;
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
    assistantMessage.loading = false;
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
      nextTick(scrollToBottom);
    }
  }
}
/**
 * 停止当前问答，保留已生成内容并标记为中断。
 * @returns {void} 无返回值。
 */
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
    assistantMessage.loading = false;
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

/* ------------------------------ 关系路径预览图谱 ------------------------------ */
// 样式与「本体结构预览」保持一致，仅图谱内容替换为装备本体的关系路径。
const relationGraphRef = ref(null);
let relationChart = null;
let relationResizeObserver = null;

/**
 * 在容器具备有效尺寸后初始化关系路径图谱。
 * @returns {void} 无返回值。
 */
function initRelationGraph() {
  const element = relationGraphRef.value;
  if (!element || (relationChart && !relationChart.isDisposed())) return;
  if (element.clientWidth <= 0 || element.clientHeight <= 0) return;
  relationChart = echarts.init(element);
  relationChart.setOption({
    animationDuration: 900,
    animationEasing: "cubicOut",
    tooltip: { show: false },
    series: [
      {
        type: "graph",
        layout: "none",
        roam: false,
        symbol: "circle",
        symbolSize: 56,
        label: { show: true, position: "inside", fontSize: 12 },
        edgeSymbol: ["none", "arrow"],
        edgeSymbolSize: 8,
        edgeLabel: {
          show: true,
          fontSize: 12,
          color: "#606266",
          backgroundColor: "#fff",
          padding: [1, 3],
          borderRadius: 2,
          formatter: "{c}",
        },
        lineStyle: { color: "#606266", width: 1.4, curveness: 0.14 },
        data: [
          {
            name: "型号",
            x: 52,
            y: 46,
            itemStyle: {
              color: "#eef1ff",
              borderColor: "#7b6cf0",
              borderWidth: 1.6,
            },
            label: { color: "#4a3fb8" },
          },
          {
            name: "设备",
            x: 144,
            y: 104,
            itemStyle: {
              color: "#2f73f5",
              shadowColor: "rgba(47,115,245,.35)",
              shadowBlur: 14,
            },
            label: { color: "#fff", fontWeight: 600 },
          },
          {
            name: "故障",
            x: 236,
            y: 46,
            itemStyle: {
              color: "#fff3e6",
              borderColor: "#f29a45",
              borderWidth: 1.6,
            },
            label: { color: "#b26112" },
          },
          {
            name: "维保工单",
            x: 144,
            y: 174,
            itemStyle: {
              color: "#e6f8f6",
              borderColor: "#37bec2",
              borderWidth: 1.6,
            },
            label: { color: "#0f8a86" },
          },
        ],
        links: [
          { source: "设备", target: "型号", value: "生产" },
          { source: "设备", target: "故障", value: "维护" },
          { source: "设备", target: "维保工单", value: "" },
        ],
      },
    ],
  });
}

function resizeRelationGraph() {
  const element = relationGraphRef.value;
  if (!element || element.clientWidth <= 0 || element.clientHeight <= 0) return;
  if (relationChart && !relationChart.isDisposed()) relationChart.resize();
}

/**
 * 容器尺寸变化时补初始化或调整图谱尺寸。
 * @returns {void} 无返回值。
 */
function handleRelationGraphResize() {
  initRelationGraph();
  resizeRelationGraph();
}

onMounted(async () => {
  loadSessions();
  await loadProjects();
  nextTick(() => {
    initRelationGraph();
    relationResizeObserver = new ResizeObserver(handleRelationGraphResize);
    if (relationGraphRef.value)
      relationResizeObserver.observe(relationGraphRef.value);
  });
});

onBeforeUnmount(() => {
  requestSequence += 1;
  streamController?.abort();
  streamController = null;
  window.clearTimeout(sessionRefreshTimer);
  sessionRefreshTimer = null;
  relationResizeObserver?.disconnect();
  relationResizeObserver = null;
  relationChart?.dispose();
  relationChart = null;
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
  grid-template-columns: 16px minmax(0, 1fr) auto 16px;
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
.session-item > span {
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
  display: none;
  place-items: center;
  padding: 2px;
  border: 0;
  border-radius: 2px;
  color: var(--qt-text-secondary);
  background: transparent;
  cursor: pointer;
}
.session-delete svg {
  width: 12px;
}
.session-delete:hover {
  color: var(--el-color-danger);
}
.session-item:hover .session-delete,
.session-item.active .session-delete {
  display: grid;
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
  display: grid;
  place-items: center;
  width: 41px;
  height: 41px;
  flex: 0 0 auto;
  border-radius: 8px;
  color: #fff;
  background: linear-gradient(145deg, #2b7de9 0%, #1687ff 26%, #2666fb 100%);
}
.assistant-avatar svg {
  width: 20px;
}
.assistant-avatar.large {
  width: 59px;
  height: 59px;
  border-radius: 18px;
  color: #fff;
  background: linear-gradient(145deg, #2b7de9 0%, #1687ff 26%, #2666fb 100%);
  box-shadow: 0 10px 24px rgba(24, 112, 238, 0.3);
}
.assistant-avatar.large svg {
  width: 31px;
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
/* scope-bar */
.scope-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 20px;
  border-bottom: 1px solid #e8e8e8;
  background: #fff;
}
.scope-meta {
  display: flex;
  gap: 6px;
  align-items: center;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}
.scope-meta svg {
  width: 13px;
  color: var(--el-color-primary);
}
.scope-meta b {
  color: rgba(0, 0, 0, 0.85);
  font-weight: 400;
}
.scope-more {
  margin-left: auto;
  color: var(--qt-text-regular);
  font-size: 14px;
  line-height: 22px;
}
.scope-more svg {
  width: 13px;
  margin-left: 3px;
}
.scope-detail {
  display: flex;
  gap: 7px;
  align-items: center;
  padding: 10px 28px;
  border-bottom: 1px solid #e8e8e8;
  background: #fff;
}
.scope-detail span {
  padding: 3px 8px;
  border-radius: 2px;
  color: var(--qt-text-regular);
  background: #f5f7fa;
  font-size: 14px;
  line-height: 22px;
}
/* message list */
.message-list {
  flex: 1;
  overflow: auto;
  padding: 20px 28px;
  background: #f8fafe;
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
.welcome-state > p {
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
  max-width: 780px;
}
.message-row.user {
  justify-content: flex-end;
}
.message-row.user .message-content {
  align-items: flex-end;
}
.message-avatar {
  display: grid;
  width: 30px;
  height: 30px;
  flex: 0 0 auto;
  place-items: center;
  border-radius: 8px;
  color: #fff;
  background: linear-gradient(145deg, #2b7de9 0%, #1687ff 26%, #2666fb 100%);
}
.message-avatar svg {
  width: 17px;
}
.user-avatar {
  display: grid;
  width: 30px;
  height: 30px;
  flex: 0 0 auto;
  place-items: center;
  border: 1px solid #e8e8e8;
  border-radius: 50%;
  color: var(--el-color-primary);
  background: #fff;
}
.user-avatar svg {
  width: 16px;
}
.message-content {
  display: flex;
  max-width: 78%;
  flex-direction: column;
}
.message-row.assistant .message-content {
  width: min(680px, calc(100% - 40px));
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
.stream-status {
  display: flex;
  gap: 4px;
  align-items: center;
  margin-top: 8px;
  color: var(--qt-text-secondary);
}
.query-block {
  margin-top: 12px;
}
.query-block pre {
  max-height: 240px;
  margin: 0;
  padding: 10px;
  overflow: auto;
  border-radius: 2px;
  color: var(--qt-text-regular);
  background: var(--el-fill-color-light);
  font-size: 12px;
  line-height: 20px;
  white-space: pre-wrap;
  word-break: break-word;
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
/* answer extra */
.answer-extra {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid #e8e8e8;
}
.answer-label {
  display: flex;
  gap: 5px;
  align-items: center;
  margin-bottom: 7px;
  color: var(--qt-text-regular);
  font-size: 14px;
  font-weight: 500;
  line-height: 22px;
}
.answer-label svg {
  width: 13px;
  color: var(--el-color-primary);
}
.entity-links {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.entity-links span {
  padding: 3px 7px;
  border: 1px solid #e8e8e8;
  border-radius: 2px;
  color: var(--qt-text-regular);
  background: #fff;
  font-size: 14px;
  line-height: 22px;
}
.answer-foot {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}
.answer-foot svg {
  width: 12px;
  margin-right: 3px;
  vertical-align: -2px;
  color: #1caf85;
}
.answer-level {
  margin-left: 6px;
  padding: 1px 5px;
  border-radius: 2px;
  color: var(--el-color-warning);
  background: var(--el-color-warning-light-9);
  font-size: 12px;
  font-style: normal;
}
/* source block */
.source-block {
  margin-top: 11px;
}
.source-block .answer-label small {
  margin-left: auto;
  color: var(--qt-text-secondary);
  font-size: 14px;
  font-weight: 400;
  line-height: 22px;
}
.source-item {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  padding: 7px 0;
  border-top: 1px solid #e8e8e8;
}
.source-item .source-type {
  flex: 0 0 auto;
  padding: 2px 4px;
  border-radius: 2px;
  color: var(--el-color-primary);
  background: #eff3ff;
  font-size: 14px;
  line-height: 22px;
}
.source-item > div {
  min-width: 0;
  flex: 1;
}
.source-item strong {
  display: block;
  overflow: hidden;
  color: rgba(0, 0, 0, 0.85);
  font-size: 14px;
  font-weight: 500;
  line-height: 22px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.source-item p {
  margin: 2px 0 0;
  overflow: hidden;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.source-item > svg {
  width: 12px;
  margin-top: 4px;
  color: var(--qt-text-secondary);
}
/* composer */
.composer-wrap {
  padding: 12px 20px;
  background: #fff;
  border-top: 1px solid #e8e8e8;
}
.quick-prompts {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 9px;
  overflow: auto;
  white-space: nowrap;
}
.quick-prompts > span {
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}
.quick-prompts button {
  padding: 4px 10px;
  border: 1px solid #e8e8e8;
  border-radius: 2px;
  color: var(--qt-text-regular);
  background: #fff;
  cursor: pointer;
  font-size: 12px;
  line-height: 22px;
  transition: 0.15s;
}
.quick-prompts button:hover {
  color: var(--el-color-primary);
  border-color: var(--el-color-primary);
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
.send-button {
  width: 30px;
  height: 30px;
  border: 0;
  border-radius: 2px;
  padding: 0;
  box-shadow: 0 5px 11px rgba(38, 102, 251, 0.17);
}
.send-button :deep(svg) {
  width: 15px;
}
/* ---- 右侧 insight ---- */
.insight-panel {
  display: flex;
  width: 320px;
  height: 100%;
  min-height: 0;
  flex-shrink: 0;
  flex-direction: column;
  overflow: hidden;
  padding: 0;
  border-left: 1px solid #e8e8e8;
  background: #f0f2f5;
  border-radius: 0 2px 2px 0;
  box-sizing: border-box;
}
.insight-scroll {
  flex: 1;
  min-height: 0;
  overflow: auto;
}
.insight-body {
  overflow: hidden;
  margin: 0;
  border-radius: 0;
  background: #fff;
}
.insight-card {
  padding: 14px 15px;
  border-bottom: 1px solid #e8e8e8;
  background: #fff;
}
.insight-card:last-child {
  border-bottom: 0;
}
.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 46px;
  margin: -14px -15px 12px;
  padding: 0 15px;
  border-bottom: 1px solid #e8e8e8;
  background: #fff;
}
.card-top .card-title {
  display: flex;
  align-items: center;
  min-width: 0;
  color: rgba(0, 0, 0, 0.85);
  font-size: 16px;
  font-weight: 500;
  line-height: 22px;
}
.card-top .card-title i {
  flex-shrink: 0;
  width: 6px;
  height: 16px;
  margin-right: 8px;
  border-radius: 3px;
  background: var(--el-color-primary);
}

.health-score {
  display: flex;
  align-items: baseline;
  margin: 12px 0 6px;
}
.health-score strong {
  color: var(--el-color-primary);
  font-family: Sharp;
  font-size: 30px;
  line-height: 1;
}
.health-score > span {
  margin-left: 4px;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}
.health-ring {
  width: 44px;
  height: 44px;
  margin-left: auto;
  padding: 4px;
  border-radius: 50%;
  background: conic-gradient(var(--el-color-primary) 0 94%, #e8e8e8 94% 100%);
}
.health-ring i {
  display: block;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: #fff;
}
.health-note {
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}
.health-note svg {
  width: 12px;
  margin-right: 3px;
  color: #1caf85;
  vertical-align: -2px;
}
/* stat grid */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 5px;
  margin-top: 12px;
}
.stat-grid div {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 7px 2px;
  border-radius: 2px;
  text-align: center;
  background: #f5f7fa;
}
.stat-grid strong {
  color: rgba(0, 0, 0, 0.85);
  font-family: Sharp;
  font-size: 16px;
  line-height: 22px;
}
.stat-grid span {
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
}
.icon-action {
  padding: 3px;
  border: 0;
  color: var(--qt-text-secondary);
  background: transparent;
  cursor: pointer;
}
.icon-action svg {
  width: 13px;
  transition: 0.15s;
}
.icon-action svg.rotate {
  transform: rotate(180deg);
}
.entity-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 9px;
  margin-top: 11px;
  padding-top: 11px;
  border-top: 1px solid #e8e8e8;
}
.entity-list span {
  display: flex;
  align-items: center;
  color: var(--qt-text-regular);
  font-size: 14px;
  line-height: 22px;
}
.entity-list i {
  width: 7px;
  height: 7px;
  margin-right: 7px;
  border-radius: 2px;
}
.entity-list i.entity-primary {
  background: var(--el-color-primary);
}
.entity-list i.entity-danger {
  background: var(--el-color-danger-light-3);
}
.entity-list i.entity-success {
  background: var(--el-color-success);
}
.entity-list i.entity-warning {
  background: var(--el-color-warning);
}
.entity-list b {
  margin-left: auto;
  color: rgba(0, 0, 0, 0.85);
  font-weight: 500;
}
/* relation / insight buttons */
.relation-card .card-top .el-button,
.activity-card .card-top .el-button {
  padding: 0;
  color: var(--el-color-primary);
  font-size: 14px;
  line-height: 22px;
}
.relation-card .card-top .el-button svg,
.activity-card .card-top .el-button svg {
  width: 12px;
  margin-left: 2px;
  vertical-align: -2px;
}
.relation-graph {
  height: 220px;
  margin-top: 4px;
}
/* coverage */
.coverage-card {
  padding-bottom: 14px;
}
.coverage-row {
  display: flex;
  justify-content: space-between;
  margin-top: 13px;
  color: var(--qt-text-regular);
  font-size: 14px;
  line-height: 22px;
}
.coverage-row b {
  color: rgba(0, 0, 0, 0.85);
  font-size: 14px;
  font-weight: 500;
  line-height: 22px;
}

.coverage-track {
  height: 4px;
  margin-top: 6px;
  overflow: hidden;
  border-radius: 2px;
  background: #e8e8e8;
}
.coverage-track i {
  display: block;
  height: 100%;
  border-radius: 2px;
  background: var(--el-color-primary);
}
.coverage-track--entities i {
  width: 82%;
}
.coverage-track--rules i {
  width: 68%;
}
.coverage-track--sources i {
  width: 96%;
}
.coverage-track.purple-track i {
  background: #8b63dd;
}
.coverage-track.green-track i {
  background: #1cac84;
}
/* activity */
.activity-item {
  display: flex;
  gap: 7px;
  align-items: center;
  margin-top: 14px;
}
.activity-icon {
  display: grid;
  place-items: center;
  width: 35px;
  height: 35px;
  flex: 0 0 auto;
  border-radius: 8px;
}
.activity-icon svg {
  width: 12px;
}
.activity-icon.blue {
  color: var(--el-color-primary);
  background: #eff3ff;
}
.activity-icon.purple {
  color: #8b63dd;
  background: #f4efff;
}
.activity-item > div {
  min-width: 0;
  flex: 1;
}
.activity-item strong {
  display: block;
  color: rgba(0, 0, 0, 0.85);
  font-size: 14px;
  font-weight: 500;
  line-height: 22px;
}
.activity-item p {
  margin: 2px 0 0;
  overflow: hidden;
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.activity-item time {
  color: var(--qt-text-secondary);
  font-size: 14px;
  line-height: 22px;
  white-space: nowrap;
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
  .insight-panel {
    width: 280px;
  }
  .session-panel {
    width: 205px;
  }
  .scope-meta {
    display: none;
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
  .insight-panel {
    display: none;
  }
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
  .chat-header,
  .scope-bar {
    padding-left: 16px;
    padding-right: 16px;
  }
  .header-title p,
  .scope-more {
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

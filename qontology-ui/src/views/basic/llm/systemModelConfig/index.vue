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
  <div v-loading="loading" class="app-container system-model-config">
    <div class="settings-panel">
      <el-alert
        v-if="loadFailed"
        title="模型配置加载失败，请检查服务和数据库配置后刷新页面。"
        type="error"
        :closable="false"
        show-icon
        class="load-error"
      />

      <section class="settings-section">
        <div class="section-heading">
          <span class="section-heading__mark" />
          <div>
            <h3>系统默认模型</h3>
            <p>选择系统功能使用的对话模型和向量模型。</p>
          </div>
        </div>
        <el-form
          ref="modelFormRef"
          :model="modelForm"
          :rules="modelRules"
          label-width="150px"
          class="settings-fields"
        >
          <div class="model-grid">
            <div class="model-field">
              <qt-form-item
                label="对话模型"
                prop="chatModelId"
                tip="用于 AI 辅助建模、知识抽取、问答识别、语义抽取、查询生成和回答。"
                class="settings-form-item"
              >
                <el-tree-select
                  v-model="modelForm.chatModelId"
                  :data="chatModelTree"
                  :props="modelTreeProps"
                  node-key="value"
                  filterable
                  default-expand-all
                  placeholder="请选择对话模型"
                  class="model-select"
                />
              </qt-form-item>
            </div>

            <div class="model-field">
              <qt-form-item
                label="向量模型"
                prop="embeddingModelId"
                tip="用于本体知识问答的相似内容检索。注：向量模型改变后会进行向量索引的更新，请谨慎修改。"
                class="settings-form-item"
              >
                <el-tree-select
                  v-model="modelForm.embeddingModelId"
                  :data="embeddingModelTree"
                  :props="modelTreeProps"
                  node-key="value"
                  filterable
                  default-expand-all
                  placeholder="请选择向量模型"
                  class="model-select"
                />
              </qt-form-item>
            </div>
          </div>
          <el-alert
            v-if="settingsForm.embeddingIndexReady === false"
            title="向量数据更新未完成，点击保存重试。"
            type="error"
            :closable="false"
            show-icon
            class="index-notice"
          />
        </el-form>
      </section>

      <template v-for="(group, index) in settingGroups" :key="group.title">
        <section v-if="index === 1" class="settings-section advanced-toggle-section">
          <button
            type="button"
            class="advanced-toggle"
            :aria-expanded="advancedOpen"
            aria-controls="advanced-settings"
            @click="advancedOpen = !advancedOpen"
          >
            <span class="section-heading__mark" />
            <span class="advanced-toggle__content">
              <span class="advanced-toggle__title">高级设置</span>
              <span class="advanced-toggle__description">用于排障、性能调优及适配不同模型。通常保持默认值即可；修改后点击页面底部的保存按钮生效。</span>
            </span>
            <el-icon class="advanced-toggle__icon" :class="{ 'is-open': advancedOpen }"><ArrowDown /></el-icon>
          </button>
        </section>
        <section
          v-show="index === 0 || advancedOpen"
          :id="index === 1 ? 'advanced-settings' : undefined"
          class="settings-section"
          :class="{ 'settings-section--advanced-first': index === 1 }"
        >
          <div class="section-heading">
            <span class="section-heading__mark" />
            <div>
              <h3>{{ group.title }}</h3>
              <p>{{ group.description }}</p>
            </div>
          </div>
          <el-form :model="settingsForm" label-width="150px" class="settings-fields">
            <div class="settings-grid">
              <qt-form-item
                v-for="field in group.fields"
                :key="field.key"
                :label="field.unit ? `${field.label}(${field.unit})` : field.label"
                :for="field.key"
                :tip="field.description"
                class="setting-form-item"
              >
                <el-switch
                  v-if="field.type === 'boolean'"
                  :id="field.key"
                  v-model="settingsForm[field.key]"
                  :disabled="saving || loading || (field.key === 'enableThinking' && chatModelThinkingUnavailable)"
                />
                <el-input-number
                  v-else
                  :id="field.key"
                  v-model="settingsForm[field.key]"
                  :min="field.min"
                  :max="field.max"
                  :step="field.step || 1"
                  :precision="field.type === 'decimal' ? 2 : 0"
                  :disabled="saving || loading"
                  controls-position="right"
                  class="setting-input"
                />
              </qt-form-item>
            </div>
          </el-form>
        </section>
      </template>

      <footer class="settings-footer">
        <el-button
          v-hasPermi="['ai:modelMarket:key:edit']"
          type="primary"
          :loading="saving"
          @click="saveDefaults"
        >保存</el-button>
      </footer>
    </div>
  </div>
</template>

<script setup name="SystemModelConfig">
import { computed, getCurrentInstance, onMounted, reactive, ref, watch } from "vue";
import { ArrowDown } from "@element-plus/icons-vue";
import {
  getSystemModelOptions,
  getSystemModelConfig,
  updateSystemModelConfig,
} from "@/api/basic/llm/myModel/myModel.js";

const { proxy } = getCurrentInstance();
const chatGroups = ref([]);
const embeddingGroups = ref([]);
const modelFormRef = ref();
const modelForm = reactive({ chatModelId: "", embeddingModelId: "" });
const modelRules = {
  chatModelId: [{ required: true, message: "请选择对话模型", trigger: "change" }],
  embeddingModelId: [{ required: true, message: "请选择向量模型", trigger: "change" }],
};
const modelTreeProps = { label: "label", children: "children", disabled: "disabled" };
const loading = ref(false);
const loadFailed = ref(false);
const saving = ref(false);
const advancedOpen = ref(true);
const settingsForm = ref({});
const chatModelTree = computed(() => buildModelTree(chatGroups.value));
const embeddingModelTree = computed(() => buildModelTree(embeddingGroups.value));
const chatModelThinkingUnavailable = computed(() => chatGroups.value.some((group) =>
  (group.models || []).some((model) => String(model.modelId) === modelForm.chatModelId && model.thinkingUnavailable === true)
));

watch(chatModelThinkingUnavailable, (unavailable) => {
  if (unavailable) settingsForm.value.enableThinking = false;
});

function buildModelTree(groups) {
  return groups.map((group) => ({
    value: `provider:${group.provider}`,
    label: group.label?.zh_Hans || group.provider,
    disabled: true,
    children: (group.models || []).map((model) => ({
      value: String(model.modelId),
      label: model.model,
    })),
  }));
}
const settingGroups = [
  {
    title: "常用设置",
    description: "控制模型请求的等待时间、建模并发和问答思考模式。其他参数可在高级设置中调整。",
    fields: [
      { key: "streamTimeoutSeconds", label: "建模调用超时", description: "一次 AI 建模流式请求最多等待的时间；超时后本次调用会结束。", min: 1, max: 600, unit: "秒" },
      { key: "streamMaxConcurrency", label: "建模并发上限", description: "AI 建模最多同时运行的模型流请求数；调高会增加模型服务负载。", min: 4, max: 64 },
      { key: "modelTimeoutSeconds", label: "问答调用超时", description: "一次问答模型调用最多等待的时间；超时后本次调用会结束。", min: 1, max: 600, unit: "秒" },
      { key: "enableThinking", label: "问答思考模式", description: "知识问答的意图识别、语义抽取、查询生成和回答汇总阶段共用。", type: "boolean" },
    ],
  },
  {
    title: "AI 辅助建模运行设置",
    description: "限制建模请求的输入规模以及思考内容的生成和保留量。",
    fields: [
      { key: "modelingInputMaxChars", label: "输入字符上限", description: "一次 AI 建模请求最多发送给模型的字符数；过小可能截断证据。", min: 1000, max: 1000000, unit: "字符" },
      { key: "evidenceWindowMaxChars", label: "证据窗口上限", description: "每段证据最多保留的字符数；长文档会按此长度分段。", min: 1000, max: 100000, unit: "字符" },
      { key: "thinkingTokenBudget", label: "思考上限", description: "限制一次 AI 建模请求允许模型生成的思考 token 数；影响模型生成阶段。", min: 0, max: 32000, unit: "tokens" },
      { key: "reasoningMaxChars", label: "思考内容上限", description: "限制每个建模阶段在系统中保留的思考文字长度；不控制模型生成量。", min: 1000, max: 500000, unit: "字符" },
    ],
  },
  {
    title: "问答基础设置",
    description: "限制问答汇总阶段的证据长度和意图识别时提供的对象类型数量。",
    fields: [
      { key: "inputMaxChars", label: "汇总证据长度", description: "传入最终回答阶段的证据字符上限；过小可能遗漏相关内容。", min: 1, max: 100000, unit: "字符" },
      { key: "intentObjectTypeLimit", label: "意图对象类型数量", description: "意图识别时最多提供的对象类型数；过大会增加请求长度。", min: 1, max: 1000 },
    ],
  },
  {
    title: "模型生成参数",
    description: "分别控制意图识别、语义抽取、Cypher 生成与回答汇总。温度越高，输出越灵活。",
    fields: [
      { key: "intentTemperature", label: "意图识别温度", description: "意图分类的采样温度", type: "decimal", min: 0, max: 2, step: 0.1 },
      { key: "intentMaxTokens", label: "意图识别输出", description: "意图分类和简短回应的最大输出", min: 1, max: 8192, unit: "tokens" },
      { key: "semanticTemperature", label: "语义抽取温度", description: "本体问题语义抽取的采样温度", type: "decimal", min: 0, max: 2, step: 0.1 },
      { key: "semanticMaxTokens", label: "语义抽取输出", description: "语义抽取的最大输出", min: 1, max: 8192, unit: "tokens" },
      { key: "cypherTemperature", label: "Cypher 生成温度", description: "图查询生成的采样温度", type: "decimal", min: 0, max: 2, step: 0.1 },
      { key: "cypherMaxTokens", label: "Cypher 输出", description: "图查询生成的最大输出", min: 1, max: 8192, unit: "tokens" },
      { key: "summaryTemperature", label: "回答汇总温度", description: "图谱结果汇总的采样温度", type: "decimal", min: 0, max: 2, step: 0.1 },
      { key: "summaryMaxTokens", label: "回答汇总输出", description: "图谱结果汇总的最大输出", min: 1, max: 8192, unit: "tokens" },
    ],
  },
  {
    title: "检索规则",
    description: "向量召回、上下文数量以及图查询结果上限。当前问答使用向量检索。",
    fields: [
      { key: "directTopK", label: "本体元素 Top K", description: "本体元素直接向量检索的最大召回条数", min: 1, max: 1000 },
      { key: "targetTopK", label: "建模目标 Top K", description: "建模目标向量检索的最大召回条数", min: 1, max: 1000 },
      { key: "searchMinScore", label: "相似度阈值", description: "两路向量检索共同使用的最低分数", type: "decimal", min: 0, max: 1, step: 0.05 },
      { key: "maxTypes", label: "对象类型上限", description: "提供给查询生成模型的对象类型数量", min: 1, max: 1000 },
      { key: "maxAttributes", label: "属性上限", description: "提供给查询生成模型的属性数量", min: 1, max: 1000 },
      { key: "maxRelations", label: "关系上限", description: "提供给查询生成模型的关系数量", min: 1, max: 1000 },
      { key: "rowLimit", label: "图查询结果行数", description: "Neo4j 查询最多返回的行数", min: 1, max: 1000 },
    ],
  },
];
/** 读取各模型平台的可用模型及系统默认配置。 */
async function loadModels() {
  loading.value = true;
  loadFailed.value = false;
  try {
    const [chat, embedding, settings] = await Promise.all([
      getSystemModelOptions(1), getSystemModelOptions(5), getSystemModelConfig(),
    ]);
    chatGroups.value = chat.data || [];
    embeddingGroups.value = embedding.data || [];
    modelForm.chatModelId = settings.data?.chatModelId == null ? "" : String(settings.data.chatModelId);
    modelForm.embeddingModelId = settings.data?.embeddingModelId == null ? "" : String(settings.data.embeddingModelId);
    modelFormRef.value?.clearValidate();
    const parameters = { ...settings.data };
    delete parameters.chatModelId;
    delete parameters.embeddingModelId;
    settingsForm.value = { ...parameters };
    if (chatModelThinkingUnavailable.value) settingsForm.value.enableThinking = false;
  } catch {
    loadFailed.value = true;
  } finally {
    loading.value = false;
  }
}

/** 一次保存系统模型及全部参数；向量模型变化或索引未就绪时自动重建。 */
async function saveDefaults() {
  if (!await modelFormRef.value.validate().catch(() => false)) return;
  saving.value = true;
  try {
    await updateSystemModelConfig({
      ...settingsForm.value,
      chatModelId: Number(modelForm.chatModelId),
      embeddingModelId: Number(modelForm.embeddingModelId),
    });
    proxy.$modal.msgSuccess("系统模型配置已保存");
  } finally {
    saving.value = false;
    await loadModels();
  }
}

onMounted(loadModels);
</script>

<style scoped lang="scss">
.system-model-config {
  display: block;
  width: calc(100% - 30px);
  height: auto;
  min-height: calc(100% - 30px);
  margin: 15px;
  padding: 0;
  overflow: visible;
  background: var(--el-bg-color-page);
}

.settings-panel {
  min-height: calc(100vh - 250px);
  padding: 22px 24px 24px;
  border-radius: 2px;
  background: var(--el-bg-color);
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
}

.settings-section {
  padding: 20px 0 22px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.settings-section:first-of-type {
  padding-top: 0;
  border-top: 0;
}

.advanced-toggle-section {
  padding-bottom: 20px;
}

.settings-section--advanced-first {
  padding-top: 0;
  border-top: 0;
}

.advanced-toggle {
  display: flex;
  align-items: flex-start;
  width: 100%;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--el-text-color-primary);
  text-align: left;
  cursor: pointer;
}

.advanced-toggle__content {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.advanced-toggle__title {
  font-size: 16px;
  font-weight: 500;
  line-height: 22px;
}

.advanced-toggle__description {
  margin-top: 4px;
  color: var(--el-text-color-placeholder);
  font-size: 12px;
  line-height: 20px;
}

.advanced-toggle__icon {
  margin: 4px 0 0 12px;
  color: var(--el-text-color-secondary);
  transition: transform 0.2s;
}

.advanced-toggle__icon.is-open {
  transform: rotate(180deg);
}

.section-heading {
  display: flex;
  align-items: flex-start;
}

.section-heading__mark {
  flex: 0 0 var(--qt-title-marker-width, 6px);
  width: var(--qt-title-marker-width, 6px);
  height: var(--qt-title-marker-height, 16px);
  margin: 3px var(--qt-title-marker-gap, 8px) 0 0;
  border-radius: var(--qt-title-marker-radius, 2px);
  background: var(--qt-title-marker-color, var(--el-color-primary));
}

.section-heading h3,
.section-heading p {
  margin: 0;
}

.section-heading h3 {
  color: var(--el-text-color-primary);
  font-size: 16px;
  font-weight: 500;
  line-height: 22px;
}

.section-heading p {
  margin-top: 4px;
  color: var(--el-text-color-placeholder);
  font-size: 12px;
  line-height: 20px;
}

.settings-fields {
  margin-top: 18px;
}

.model-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 24px;
  padding-bottom: 16px;
}

.model-field {
  min-width: 0;
}

.settings-form-item {
  margin-bottom: 0;
}

.model-select {
  width: 100%;
}

.index-notice {
  max-width: 720px;
  margin: 16px 0 0 110px;
}

.load-error {
  margin-bottom: 18px;
}

.settings-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 24px;
  row-gap: 26px;
}

.setting-form-item {
  min-width: 0;
  margin-bottom: 0;
}

.setting-input {
  width: 100%;
}

.settings-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 12px;
  border-top: 1px solid var(--el-border-color-lighter);
}

@media (max-width: 1100px) {
  .settings-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .settings-panel {
    padding: 18px 16px;
  }

  .model-grid {
    grid-template-columns: 1fr;
  }

  .settings-fields :deep(.setting-form-item) {
    display: block;
  }

  .settings-fields :deep(.setting-form-item .el-form-item__label) {
    display: block;
    width: 100% !important;
    text-align: left;
  }

  .settings-fields :deep(.setting-form-item .el-form-item__content) {
    margin-left: 0 !important;
  }

  .index-notice {
    margin-left: 0;
  }

  .settings-footer .el-button {
    width: 100%;
  }
}
</style>

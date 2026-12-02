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
  <div class="execution-trace">
    <button class="trace-toggle" :aria-expanded="expanded" @click="expanded = !expanded">
      <span class="trace-icon">
        <Loading v-if="processing" class="spinning" />
        <Timer v-else />
      </span>
      <span class="trace-heading">{{ processing ? '正在处理' : '处理过程' }}</span>
      <span class="trace-duration">用时 {{ formatDuration(totalDuration) }}</span>
      <span v-if="steps.length" class="trace-count">{{ steps.length }} 个步骤</span>
      <ArrowRight class="trace-chevron" :class="{ expanded }" />
    </button>
    <div v-if="expanded" class="trace-steps">
      <details v-for="step in steps" :key="step.id" class="trace-step">
        <summary>
          <span class="step-indicator" :class="step.status">
            <Loading v-if="step.status === 'running'" class="spinning" />
            <CircleCheck v-else-if="step.status === 'completed'" />
            <Warning v-else-if="step.status === 'warning' || step.status === 'failed'" />
            <Close v-else />
          </span>
          <span class="step-title">{{ step.title }}</span>
          <span class="step-time">{{ formatDuration(stepDuration(step)) }}</span>
          <ArrowRight class="step-chevron" />
        </summary>
        <div class="step-result">
          <p>{{ step.summary }}</p>
          <template v-for="(detail, index) in step.details || []" :key="index">
            <div v-if="detail.startsWith('查询语句：')" class="query-detail">
              <span>查询语句</span>
              <pre>{{ detail.slice(5) }}</pre>
            </div>
            <p v-else>{{ detail }}</p>
          </template>
        </div>
      </details>
      <p v-if="processing && !steps.length" class="trace-waiting">正在连接问答服务…</p>
      <details v-if="sources.length || entities.length || legacyQuery" class="trace-step evidence-step">
        <summary>
          <span class="step-indicator evidence">
            <CollectionTag />
          </span>
          <span class="step-title">回答依据</span>
          <span class="step-time">{{ sources.length }} 条来源</span>
          <ArrowRight class="step-chevron" />
        </summary>
        <div class="step-result evidence-result">
          <div v-if="sources.length" class="evidence-list">
            <article v-for="(source, index) in sources" :key="index" class="evidence-item">
              <div class="evidence-heading">
                <strong>{{ source.title }}</strong><span>{{ sourceLabel(source.type) }}</span>
              </div>
              <p>{{ source.detail }}</p>
            </article>
          </div>
          <div v-if="entities.length" class="evidence-entities">
            <span>关联实体</span><span v-for="entity in entities" :key="entity" class="entity-chip">{{ entity }}</span>
          </div>
          <div v-if="legacyQuery" class="query-detail"><span>查询语句</span>
            <pre>{{ legacyQuery }}</pre>
          </div>
          <div class="evidence-meta">
            <span>{{ knowledgeBase }}</span>
            <span v-if="confidence != null">置信度 {{ confidence }}%</span>
            <span v-if="answerLevel === 'ONTOLOGY_SCHEMA'" class="schema-badge">本体模式推理</span>
          </div>
        </div>
      </details>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue';
import { ArrowRight, CircleCheck, Close, CollectionTag, Loading, Timer, Warning } from '@element-plus/icons-vue';

const props = defineProps({
  steps: { type: Array, default: () => [] },
  processing: Boolean,
  sources: { type: Array, default: () => [] },
  entities: { type: Array, default: () => [] },
  confidence: { type: Number, default: null },
  answerLevel: { type: String, default: '' },
  knowledgeBase: { type: String, default: '' },
  legacyQuery: { type: String, default: '' },
  startedAt: { type: Number, default: 0 },
  durationMs: { type: Number, default: 0 },
});
const expanded = ref(props.processing);
const clock = ref(Date.now());
let timer;
watch(() => props.processing, (processing) => {
  window.clearInterval(timer);
  if (processing) {
    clock.value = Date.now();
    timer = window.setInterval(() => { clock.value = Date.now(); }, 1000);
  } else {
    expanded.value = false;
  }
}, { immediate: true });
onBeforeUnmount(() => window.clearInterval(timer));

const totalDuration = computed(() => props.processing && props.startedAt
  ? Math.max(0, clock.value - props.startedAt)
  : props.durationMs);

function sourceLabel(type) {
  return { DIRECT: '语义检索', HIERARCHY: '层级扩展', TARGET_BRIDGE: '目标关联', BOTH: '多路召回' }[type] || '本体来源';
}
function stepDuration(step) {
  return step.status === 'running' && props.processing && step.startedAt
    ? Math.max(0, clock.value - step.startedAt)
    : step.durationMs || 0;
}
function formatDuration(value) {
  const seconds = Math.floor(Math.max(0, value || 0) / 1000);
  if (seconds >= 60) return `${Math.floor(seconds / 60)}分${seconds % 60}秒`;
  return `${seconds}秒`;
}
</script>

<style scoped>
.execution-trace {
  margin: 6px 0 12px;
  border: 1px solid #e3e9f3;
  border-radius: 4px;
  background: #f9fbfe;
  color: #8290a4;
  font-size: 14px;
  overflow: hidden;
}

.trace-toggle {
  display: flex;
  align-items: center;
  gap: 9px;
  width: 100%;
  min-height: 48px;
  border: 0;
  padding: 10px 16px;
  background: transparent;
  color: inherit;
  font: inherit;
  text-align: left;
  cursor: pointer;
}

.trace-toggle:hover {
  background: #f1f5fc;
}

.trace-toggle:focus-visible,
.trace-step summary:focus-visible {
  outline: 2px solid #779ef5;
  outline-offset: -2px;
  border-radius: 4px;
}

.trace-icon {
  display: grid;
  place-items: center;
  width: 25px;
  height: 25px;
  border-radius: 4px;
  background: #edf2fc;
  color: #6684bc;
  flex-shrink: 0;
}

.trace-icon svg {
  width: 16px;
  height: 16px;
}

.trace-heading {
  color: #596b85;
  font-weight: 500;
}

.trace-duration {
  font-size: 12px;
}

.trace-count {
  margin-left: auto;
  font-size: 12px;
}

.trace-chevron {
  width: 14px;
  height: 14px;
  flex-shrink: 0;
  transition: transform .15s;
}

.trace-chevron.expanded {
  transform: rotate(90deg);
}

.trace-steps {
  border-top: 1px solid #e8edf5;
  padding: 8px 12px 12px;
}

.trace-step {
  margin-top: 3px;
  border-radius: 4px;
}

.trace-step summary {
  display: flex;
  align-items: center;
  gap: 9px;
  min-height: 38px;
  padding: 7px 10px;
  box-sizing: border-box;
  list-style: none;
  cursor: pointer;
  border-radius: 4px;
}

.trace-step summary:hover {
  background: #eef3fa;
}

.trace-step summary::-webkit-details-marker {
  display: none;
}

.step-indicator {
  display: flex;
  flex-shrink: 0;
  color: #97a4b6;
}

.step-indicator.completed {
  color: #5f9f89;
}

.step-indicator.running,
.step-indicator.evidence {
  color: #6b8ac0;
}

.step-indicator.warning {
  color: #ca9b41;
}

.step-indicator.failed {
  color: #dc7373;
}

.step-indicator svg,
.step-chevron {
  width: 14px;
  height: 14px;
  flex-shrink: 0;
}

.step-title {
  color: #56677e;
  font-size: 14px;
}

.step-time {
  margin-left: auto;
  font-size: 12px;
  white-space: nowrap;
  color: #8c99ab;
}

.step-chevron {
  transition: transform .15s;
}

.trace-step[open] .step-chevron {
  transform: rotate(90deg);
}

.trace-step[open]>summary {
  background: #eef3fa;
}

.step-result {
  margin: 7px 10px 12px 32px;
  padding: 12px 16px;
  border: 1px solid #e7ecf4;
  border-radius: 4px;
  background: #fff;
  color: #67768b;
  line-height: 1.85;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  max-height: 380px;
  overflow-y: auto;
}

.step-result p {
  margin: 0 0 8px;
}

.step-result p:last-child {
  margin-bottom: 0;
}

.query-detail {
  margin-top: 10px;
  color: #8794a7;
  font-size: 12px;
}

.query-detail pre {
  margin: 6px 0 0;
  padding: 12px;
  background: #f5f7fb;
  border-radius: 4px;
  color: #65748a;
  font: 12px/1.8 Consolas, monospace;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.trace-waiting {
  margin: 8px 10px;
}

.evidence-step {
  margin-top: 7px;
  padding-top: 7px;
  border-top: 1px dashed #dfe6f1;
}

.evidence-result {
  white-space: normal;
}

.evidence-list {
  display: grid;
  gap: 12px;
}

.evidence-item+.evidence-item {
  padding-top: 12px;
  border-top: 1px solid #f0f3f8;
}

.evidence-heading {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 4px;
}

.evidence-heading strong {
  color: #4e617c;
  font-weight: 500;
}

.evidence-heading>span {
  border-radius: 4px;
  padding: 1px 6px;
  background: #f0f4fc;
  color: #8297b8;
  font-size: 12px;
}

.evidence-item p {
  color: #8794a7;
  font-size: 12px;
}

.evidence-entities {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
  margin-top: 12px;
  color: #8a98ac;
  font-size: 12px;
}

.entity-chip {
  padding: 2px 7px;
  border-radius: 4px;
  background: #f1f5fb;
  color: #6b7f9e;
}

.evidence-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 12px;
  margin-top: 14px;
  color: #98a3b4;
  font-size: 12px;
}

.schema-badge {
  color: #bd965c;
}

.spinning {
  animation: spin 1.5s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 650px) {
  .trace-toggle {
    gap: 6px;
    padding: 8px 12px;
  }

  .trace-count {
    display: none;
  }

  .trace-chevron {
    margin-left: auto;
  }

  .step-result {
    margin-left: 10px;
  }
}
</style>

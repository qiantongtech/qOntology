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
  <!-- 新增和修改共用本地表单草稿，取消编辑不会直接修改父页面的数据。 -->
  <el-dialog
    v-model="dialogVisible"
    :title="title"
    width="900px"
    :append-to="appendTo"
    :close-on-click-modal="false"
    :close-on-press-escape="!saving"
    :show-close="!saving"
    :before-close="handleBeforeClose"
    draggable
  >
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">{{
        title
      }}</span>
    </template>
    <guide-tip-panel
      title="维护业务事件的基本信息及其参与的图谱实体，用于在时序视图与图谱探索中还原事件的发生过程。"
      type="hint"
      class="mb15"
      allow-wrap
    />
    <el-form
      ref="formRef"
      :model="localForm"
      :rules="rules"
      :disabled="saving"
      label-width="90px"
      class="column-form"
      @submit.prevent="submitForm"
    >
      <qt-form-item
        label="事件名称"
        prop="name"
        class="row-full"
        tip="用于在图谱与时序视图中标识该业务事件。"
      >
        <el-input v-model="localForm.name" placeholder="请输入事件名称" />
      </qt-form-item>
      <qt-form-item label="事件类型" prop="type" class="row-full">
        <el-select
          v-model="localForm.type"
          placeholder="请选择事件类型"
          clearable
        >
          <el-option
            v-for="dict in eventTypeOptions"
            :key="dict.value"
            :label="dict.label"
            :value="parseInt(dict.value)"
          />
        </el-select>
      </qt-form-item>
      <!-- 参与实体通过图谱数据选择，输入框仅作只读回显。 -->
      <qt-form-item label="参与实体" prop="entityNameList" class="row-full">
        <div class="entity-select">
          <el-input
            v-model="localForm.entityNameList"
            placeholder="请选择参与实体"
            readonly
          />
          <el-button type="primary" :disabled="saving" @click="openGraphData"
            >选择实体</el-button
          >
        </div>
      </qt-form-item>
      <qt-form-item label="发生时间" prop="occurTime" class="row-full">
        <el-date-picker
          class="occur-time-picker"
          clearable
          v-model="localForm.occurTime"
          type="datetime"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="请选择发生时间"
        />
      </qt-form-item>
      <qt-form-item label="发生地点" prop="occurPlace" class="row-full">
        <el-input v-model="localForm.occurPlace" placeholder="请输入发生地点" />
      </qt-form-item>

      <qt-form-item label="事件描述" prop="description" class="row-full">
        <el-input
          v-model="localForm.description"
          type="textarea"
          :rows="3"
          placeholder="请输入事件描述"
          maxlength="256个字符"
          show-word-limit
        />
      </qt-form-item>
      <qt-form-item label="备注" prop="remark" class="row-full">
        <el-input
          v-model="localForm.remark"
          type="textarea"
          :rows="3"
          placeholder="请输入备注"
          maxlength="256个字符"
          show-word-limit
        />
      </qt-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button :disabled="saving" @click="handleCancel">取 消</el-button>
        <el-button
          type="primary"
          :loading="saving"
          :disabled="validating"
          @click="submitForm"
          >确 定</el-button
        >
      </div>
    </template>
  </el-dialog>

  <!-- 实体配置对话框：选择参与当前事件的图谱实体，沿用分页与跨页记忆选中逻辑。 -->
  <el-dialog
    :title="entityTitle"
    v-model="entityOpen"
    width="1000px"
    :append-to="appendTo"
    draggable
  >
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">{{
        entityTitle
      }}</span>
    </template>
    <qt-search-bar
      :items="entitySearchItems"
      :params="queryParamsEntity"
      :table-ref="entityTableRef"
    />
    <qt-table v-bind="entityTableStore" ref="entityTableRef">
      <template #entityType="{ row }">
        <dict-tag :options="entityOptions" :value="row.entityType" />
      </template>
    </qt-table>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="entityOpen = false">取 消</el-button>
        <el-button type="primary" @click="submitEntityForm">确 定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="EventFormDialog">
import { computed, nextTick, ref, watch } from "vue";
import { getGraphPage } from "@/api/app/graph";

/**
 * 事件新增/修改表单：维护本地草稿与参与实体选择，校验后通过 submit 提交快照。
 * 父页面负责接口保存，通过 saving 控制保存期间的交互；cancel 用于通知父页面重置状态。
 */
const props = defineProps({
  open: { type: Boolean, required: true },
  title: { type: String, required: true },
  form: { type: Object, required: true },
  rules: { type: Object, required: true },
  eventTypeOptions: { type: Array, default: () => [] },
  entityOptions: { type: Array, default: () => [] },
  graphId: { type: [String, Number], default: undefined },
  saving: { type: Boolean, default: false },
  appendTo: { type: [String, Object], default: undefined },
});
const emit = defineEmits(["update:open", "cancel", "submit"]);
const formRef = ref();
const validating = ref(false);

/** 创建完整初值，确保重新打开新增弹窗时不保留上一次的实体、时间及备注信息。 */
function createEmptyForm() {
  return {
    id: null,
    entityList: [],
    entityNameList: [],
    entityIdList: [],
    workspaceId: null,
    modelId: null,
    name: null,
    description: null,
    type: null,
    occurTime: null,
    occurPlace: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
  };
}

const localForm = ref(createEmptyForm());

// 代理 v-model:open；保存期间不允许标题栏或键盘操作意外关闭弹窗。
const dialogVisible = computed({
  get: () => props.open,
  set: (value) => {
    if (!props.saving) emit("update:open", value);
  },
});

/** 同步父页面传入的初始数据，使用独立对象编辑，避免取消时污染父级表单。 */
watch(
  () => props.form,
  (value) => {
    const source = value || {};
    localForm.value = { ...createEmptyForm(), ...source };
    // 参与实体输入框以名称数组回显，兼容详情接口的对象数组与新增时的字符串数组。
    localForm.value.entityNameList =
      source.entityNameList != null && source.entityNameList.length > 0
        ? source.entityNameList.map((item) =>
            typeof item === "string" ? item : item.name
          )
        : source.entityList != null && source.entityList.length > 0
        ? source.entityList.map((item) => item.entityName)
        : [];
    nextTick(() => formRef.value?.clearValidate());
  },
  { immediate: true, deep: true }
);

/** 保存期间阻止弹窗关闭，其余情况交由弹窗组件同步 v-model。 */
function handleBeforeClose(done) {
  if (!props.saving) done();
}

/** 取消只通知父页面，由父页面关闭弹窗并统一重置表单。 */
function handleCancel() {
  if (!props.saving) emit("cancel");
}

/** 校验本地草稿并提交快照；等待期间禁止重复校验，关闭或保存中的弹窗不再提交。 */
async function submitForm() {
  if (validating.value || props.saving || !props.open) return;
  const draft = localForm.value;
  validating.value = true;
  try {
    const valid = await formRef.value.validate().catch(() => false);
    if (!valid || !props.open || props.saving || draft !== localForm.value)
      return;
    emit("submit", {
      ...draft,
      graphId: props.graphId,
      entityNameList: draft.entityNameList || [],
      entityList: draft.entityList || [],
    });
  } finally {
    validating.value = false;
  }
}

/* ------------------------------ 参与实体选择 ------------------------------ */
const entityTitle = ref("");
const entityOpen = ref(false);
const entityList = ref([]);
// 当前已勾选的实体（跨分页记忆）
const entity = ref([]);
// 是否分页切换导致的选中变化
const isAuto = ref(false);
const entityTableRef = ref();
const queryParamsEntity = reactive({
  name: null,
  graphId: null,
  entityType: "0",
  schema: null,
  orderByColumn: "createTime",
  isAsc: "descending",
});
const entitySearchItems = [
  { label: "实体名称", prop: "name", component: { is: "input" } },
  { label: "概念名称", prop: "schema", component: { is: "input" } },
];
const entityTableStore = reactive({
  config: {
    initResquest: false,
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleEntitySelectionChange,
      onRowClick: handleRowClick,
    },
    pagination: { notAutoScroll: true },
  },
  columns: [
    { type: "selection", width: 55, minWidth: 55 },
    {
      label: "实体名称",
      prop: "name",
      align: "left",
      headerAlign: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "概念名称",
      prop: "schemaName",
      showOverflowTooltip: { effect: "light" },
    },
    { label: "来源", prop: "entityType", slot: "entityType" },
    { label: "创建时间", prop: "createTime", sortable: "custom", date: true },
  ],
  func: (params) =>
    getGraphPage(params).then((response) => ({
      ...response,
      data: {
        rows: response.data.list || response.data.rows || [],
        total: response.data.total || 0,
      },
    })),
  params: queryParamsEntity,
  events: {
    formatData: (rows) => {
      isAuto.value = true;
      return rows;
    },
    onDataLoaded: restoreEntitySelection,
  },
});

async function openGraphData() {
  entityOpen.value = true;
  entityTitle.value = "选择实体";
  queryParamsEntity.graphId = props.graphId;
  entity.value = [...(localForm.value.entityList || [])];
  nextTick(() => entityTableRef.value?.resetQuery());
}

// 表格加载完成后恢复跨页选择。
function restoreEntitySelection(rows) {
  entityList.value = rows;
  nextTick(() => {
    setSelectionRow(entity.value);
    isAuto.value = false;
  });
}

/**
 * 选中 table 的复选框
 * @param {Array} rows 选中的对象数组
 * @param {Boolean} ignoreSelectable 是否忽略可选
 */
function setSelectionRow(rows, ignoreSelectable) {
  if (rows && rows.length > 0) {
    rows.forEach((row) => {
      const matched = entityList.value.filter(
        (item) => item.id == row.entityId
      );
      if (matched.length > 0) {
        entityTableRef.value?.elTableRef?.toggleRowSelection(
          matched[0],
          true,
          ignoreSelectable
        );
      }
    });
  }
}

// 多选框选中数据（含跨分页记忆与取消对比）
function handleEntitySelectionChange(selection) {
  if (isAuto.value) return;
  const selectedIds = new Set((selection || []).map((item) => String(item.id)));
  const pageIds = new Set(entityList.value.map((item) => String(item.id)));
  entity.value = entity.value.filter(
    (item) =>
      !pageIds.has(String(item.entityId)) ||
      selectedIds.has(String(item.entityId))
  );
  entityList.value.forEach((row) => {
    if (
      selectedIds.has(String(row.id)) &&
      !entity.value.some((item) => String(item.entityId) === String(row.id))
    ) {
      entity.value.push({
        id: row.id,
        name: row.name,
        entityId: row.id,
        entityName: row.name,
      });
    }
  });
}

/** 行点击切换选中状态 */
function handleRowClick(row) {
  entityTableRef.value?.elTableRef?.toggleRowSelection(row);
}

function submitEntityForm() {
  entityOpen.value = false;
  localForm.value.entityList = entity.value;
  localForm.value.entityNameList = entity.value.map((item) => item.entityName);
}
</script>

<style scoped lang="scss">
// 参与实体输入框占据剩余宽度，选择按钮固定在右侧。
.entity-select {
  display: flex;
  align-items: center;
  width: 100%;

  .el-input {
    flex: 1;
  }
}

.occur-time-picker {
  width: 100%;
}
:deep(.el-input) {
  width: 100%;
}
</style>

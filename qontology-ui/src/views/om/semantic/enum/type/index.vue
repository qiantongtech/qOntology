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
  <div ref="pageRef" class="app-container enum-page">
    <GuideTip tip-id="om/semantic/enum.list" />
    <!-- 与项目列表统一：搜索、操作区和分页表格均交由公共列表组件管理。 -->
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar
          :items="searchStore.items"
          :params="tableStore.params"
          :table-ref="tableRef"
          :config="{ collapsedCount: 4 }"
          @query="applyFilters"
          @reset="applyFilters"
        />
      </template>
      <template #actions-data>
        <el-button
          v-hasPermi="['om:enumeration:type:add']"
          type="primary"
          plain
          @click="handleAdd"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
          v-hasPermi="['om:enumeration:type:remove']"
          type="danger"
          plain
          :disabled="multiple || deleting"
          @click="handleDelete()"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
        </el-button>
      </template>
      <qt-table :key="versionId" v-bind="tableStore" ref="tableRef">
        <template #text="{ row, column_data }">
          {{ row[column_data.prop] || "-" }}
        </template>
        <!-- 名称与操作列共用详情入口，未获得查询权限时保留普通文本。 -->
        <template #enumName="{ row }">
          <el-link
            v-if="auth.hasPermi('om:enumeration:type:query')"
            type="primary"
            :underline="false"
            @click="handleDetail(row)"
          >
            {{ row.enumName }}
          </el-link>
          <span v-else>{{ row.enumName }}</span>
        </template>
        <!-- 枚举类型进入详情的枚举数据页签，名称与操作列继续沿用默认详情入口。 -->
        <template #enumType="{ row }">
          <router-link
            v-if="
              auth.hasPermi('om:enumeration:type:query') &&
              auth.hasPermi('om:enumeration:data:list')
            "
            :to="{
              name: 'OmEnumDetail',
              params: { enumId: row.enumId, versionId },
              query: { tab: 'data' },
            }"
            class="link-type"
            >{{ row.enumType }}
          </router-link>
          <span v-else>{{ row.enumType }}</span>
        </template>
        <template #status="{ row }">
          <el-switch
            v-if="row.status === '0' || row.status === '1'"
            v-model="row.status"
            active-value="0"
            inactive-value="1"
            :loading="statusSaving[row.enumId] === true"
            :disabled="
              !auth.hasPermi('om:enumeration:type:edit') ||
              !auth.hasPermi('om:enumeration:type:query') ||
              statusSaving[row.enumId] === true
            "
            @change="(value) => handleStatusChange(row, value)"
          />
          <span v-else>-</span>
        </template>
        <!-- 沿用项目责任人的双行样式，联系电话未维护时只显示创建人姓名。 -->
        <template #creator="{ row }">
          <div class="flex-column overflow-hidden">
            <span class="text-ellipsis" :title="row.createBy || ''">{{
              row.createBy || "-"
            }}</span>
            <span v-if="creatorPhones[row.creatorId]" class="desc-text">{{
              creatorPhones[row.creatorId]
            }}</span>
          </div>
        </template>
        <template #createTime="{ row }">
          {{
            row.createTime === "-"
              ? "-"
              : parseTime(row.createTime, "{y}-{m}-{d} {h}:{i}") || "-"
          }}
        </template>
        <!-- 操作区与业务数据类型、术语管理保持一致：三按钮平铺、权限指令控制显隐。 -->
        <template #action="{ row }">
          <el-button
            link
            type="primary"
            icon="View"
            @click="handleDetail(row)"
            v-hasPermi="['om:enumeration:type:query']"
            >详情
          </el-button>
          <el-button
            link
            type="primary"
            icon="Edit"
            :disabled="String(row.status) === '0'"
            @click="handleUpdate(row)"
            v-hasPermi="['om:enumeration:type:edit']"
            >修改
          </el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            :disabled="String(row.status) === '0'"
            @click="handleDelete(row)"
            v-hasPermi="['om:enumeration:type:remove']"
            >删除
          </el-button>
        </template>
      </qt-table>
    </qt-wrap>
    <!-- 新增和修改沿用项目页的列式表单，保存期间保留防重复提交及关闭保护。 -->
    <el-dialog
      v-model="open"
      :title="title"
      width="800px"
      :append-to="pageRef"
      :close-on-click-modal="!saving"
      :close-on-press-escape="!saving"
      :before-close="handleBeforeClose"
      draggable
      @closed="clearValidation"
    >
      <guide-tip-panel
        type="hint"
        class="mb15"
        allow-wrap
        title="定义业务字段的可选值范围，填写枚举名称、唯一编码和使用说明，为业务数据类型提供统一的取值依据。"
      />
      <el-form
        ref="typeRef"
        :model="form"
        :rules="rules"
        label-width="90px"
        class="column-form"
        @submit.prevent="submitForm"
      >
        <qt-form-item label="枚举名称" prop="enumName" class="row-full">
          <el-input
            v-model="form.enumName"
            placeholder="请输入枚举名称"
            :maxlength="128"
          />
        </qt-form-item>
        <qt-form-item label="枚举类型" prop="enumType" class="row-full">
          <el-input
            v-model="form.enumType"
            placeholder="请输入枚举类型"
            :maxlength="128"
          />
        </qt-form-item>
        <qt-form-item label="状态" prop="status" class="row-full">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in enumStatusOptions"
              :key="dict.value"
              :label="dict.value"
              >{{ dict.label }}
            </el-radio>
          </el-radio-group>
        </qt-form-item>
        <qt-form-item label="描述" prop="description" class="row-full">
          <el-input
            v-model="form.description"
            class="character-count"
            type="textarea"
            :rows="3"
            maxlength="256个字符"
            show-word-limit
            placeholder="请输入描述"
          />
        </qt-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="OmEnumType">
import { toEnumStatusOptions } from "@/utils/enumStatus";
import {
  computed,
  onBeforeUnmount,
  ref,
  reactive,
  toRefs,
  watch,
  nextTick,
  getCurrentInstance,
} from "vue";
import {
  listType,
  getType,
  addType,
  updateType,
  delType,
  checkEnumDeletable,
} from "@/api/om/enumeration/type.js";
import { useOntologyVersion } from "@/views/om/useOntologyVersion";
import { loadProjectEnumReferences } from "@/utils/projectEnumDataTypes";
import auth from "@/plugins/auth.js";
import { useCreatorPhones } from "@/utils/useCreatorPhones";
import { useRouter } from "vue-router";

const { proxy } = getCurrentInstance();
const router = useRouter();
const { project_status } = proxy.useDict("project_status");
const enumStatusOptions = computed(() =>
  toEnumStatusOptions(project_status.value)
);
const { versionId, requireVersion } = useOntologyVersion();
const pageRef = ref();
const tableRef = ref();
const typeRef = ref();
const { creatorPhones } = useCreatorPhones();

const open = ref(false);
const saving = ref(false);
const deleting = ref(false);
const statusSaving = reactive({});
const ids = ref([]);
const multiple = ref(true);
const title = ref("");
const defaultSort = { prop: "createTime", order: "descending" };
// 搜索表单保存待提交输入，实际请求始终使用已提交条件，避免分页或刷新意外应用草稿。
const appliedFilters = reactive({ enumName: "", enumType: "", status: "" });

// 统一表格配置：公共组件管理分页、排序和列显隐，业务页保留权限及枚举专属展示。
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "enumId",
      defaultSort,
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    { type: "selection", width: 55 },
    { label: "编号", prop: "enumId", slot: "text", width: 60, sortable: true },
    {
      label: "枚举名称",
      prop: "enumName",
      slot: "enumName",
      minWidth: 150,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "描述",
      prop: "description",
      slot: "text",
      minWidth: 200,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "枚举类型",
      prop: "enumType",
      slot: "enumType",
      minWidth: 150,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    // 引用数由后端按业务数据类型关联键聚合返回，不随当前页的枚举行数变化。
    { label: "引用数", prop: "referenceCount", slot: "text", width: 100 },
    {
      label: "状态",
      prop: "status",
      slot: "status",
      width: 100,
      align: "center",
    },
    {
      label: "创建人",
      prop: "createBy",
      slot: "creator",
      width: 130,
      align: "left",
      headerAlign: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建时间",
      prop: "createTime",
      slot: "createTime",
      width: 160,
      sortable: true,
    },
    {
      label: "操作",
      slot: "action",
      width: 240,
      align: "center",
      fixed: "right",
      className: "small-padding fixed-width",
    },
  ],
  func: loadEnumTypes,
  params: { enumName: "", enumType: "", status: "" },
  events: {
    formatParams: formatListParams,
    formatData: formatListData,
    onDataLoaded: clearSelection,
  },
});

// 与项目页使用相同的配置式搜索栏，状态选项沿用枚举类型的正常/停用字典。
const searchStore = reactive({
  items: [
    { label: "枚举名称", prop: "enumName", component: { is: "input" } },
    { label: "枚举类型", prop: "enumType", component: { is: "input" } },
    {
      label: "状态",
      prop: "status",
      component: { is: "select", options: enumStatusOptions },
    },
  ],
});

const data = reactive({
  form: {},
  rules: {
    enumName: [
      {
        required: true,
        whitespace: true,
        message: "枚举名称不能为空",
        trigger: "blur",
      },
      { max: 128, message: "枚举名称不能超过128个字符", trigger: "blur" },
    ],
    enumType: [
      {
        required: true,
        whitespace: true,
        message: "枚举类型不能为空",
        trigger: "blur",
      },
      { max: 128, message: "枚举类型不能超过128个字符", trigger: "blur" },
      {
        pattern: /^[A-Za-z][A-Za-z0-9_]*$/,
        message: "须以字母开头，仅允许字母、数字和下划线",
        trigger: "blur",
      },
    ],
    status: [{ required: true, message: "请选择状态", trigger: "change" }],
    description: [
      { max: 256, message: "描述不能超过256个字符", trigger: "blur" },
    ],
    remark: [{ max: 256, message: "备注不能超过256个字符", trigger: "blur" }],
  },
});
const { form, rules } = toRefs(data);
let contextRequest = 0;
let detailRequest = 0;

async function loadEnumTypes(params) {
  if (!params.versionId) return { data: { rows: [], total: 0 } };
  const response = await listType(params);
  if (auth.hasPermi("om:dataType:datatype:list")) {
    const references = await loadProjectEnumReferences({
      versionId: params.versionId,
    }).catch(() => null);
    if (references)
      response.data.rows = response.data.rows.map((row) => ({
        ...row,
        referenceCount: references.filter(
          (item) => item.enumType === row.enumType
        ).length,
      }));
  }
  return response;
}

/** 提交搜索草稿；QtSearchBar 随后统一重置页码并发起请求。 */
function applyFilters() {
  appliedFilters.enumName = (tableStore.params.enumName || "").trim();
  appliedFilters.enumType = (tableStore.params.enumType || "").trim();
  appliedFilters.status = tableStore.params.status ?? "";
}

/** 沿用已提交筛选，并在取消排序时恢复默认的创建时间倒序。 */
function formatListParams(params) {
  return {
    ...params,
    ...appliedFilters,
    versionId: versionId.value,
    orderByColumn: params.isAsc ? params.orderByColumn : defaultSort.prop,
    isAsc: params.isAsc || defaultSort.order,
  };
}

/** 统一文本占位符，保证公共表格与自定义插槽使用相同的非空展示值，同时保留数值零。 */
function formatListData(rows) {
  const fields = tableStore.columns
    .map((column) => column.prop)
    .filter(Boolean);
  return rows.map((row) => {
    const record = { ...row };
    fields.forEach((field) => {
      if (record[field] == null || record[field] === "") record[field] = "-";
    });
    if (row.status != null) record.status = String(row.status);
    record.description = row.description?.trim() || "-";
    return record;
  });
}

/** 刷新后清理旧行选中状态，避免批量删除使用上一次查询的编号。 */
function clearSelection() {
  handleSelectionChange([]);
  tableRef.value?.elTableRef?.clearSelection();
}

/** 重置新增或修改表单，并清除旧的校验结果。 */
function reset() {
  form.value = {
    enumId: undefined,
    enumName: "",
    enumType: "",
    status: "0",
    description: "",
    remark: "",
  };
  clearValidation();
}

/** 清除表单校验提示，供弹窗关闭和重新打开时使用。 */
function clearValidation() {
  typeRef.value?.clearValidate();
}

/** 保存期间阻止关闭弹窗，避免重复操作或丢失提交状态。 */
function handleBeforeClose(done) {
  if (!saving.value) done();
}

/** 未保存时关闭弹窗并还原表单。 */
function cancel() {
  if (saving.value) return;
  open.value = false;
  reset();
}

/** 同步当前勾选的枚举编号，并控制批量删除按钮是否可用。 */
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.enumId);
  multiple.value = !selection.length;
}

/** 打开新增弹窗，同时使先前尚未完成的修改详情请求失效。 */
async function handleAdd() {
  if (!requireVersion()) return;
  ++detailRequest;
  reset();
  title.value = "新增枚举类型";
  open.value = true;
  await nextTick();
  clearValidation();
}

/** 加载选中枚举后打开修改弹窗，忽略较早操作的迟到响应。 */
async function handleUpdate(row) {
  const request = ++detailRequest;
  const response = await getType(row?.enumId ?? ids.value[0]);
  if (request !== detailRequest) return;
  if (
    !response.data ||
    String(response.data.versionId) !== String(versionId.value)
  ) {
    proxy.$modal.msgWarning("记录已不存在，请刷新");
    return;
  }
  reset();
  form.value = { ...form.value, ...response.data };
  title.value = "修改枚举类型";
  open.value = true;
  await nextTick();
  clearValidation();
}

/** 沿用枚举状态编码，确认后保存；取消、失败或版本切换时恢复原状态。 */
async function handleStatusChange(row, value) {
  const previous = value === "0" ? "1" : "0";
  const context = contextRequest;
  const submittingVersion = versionId.value;
  const action = value === "0" ? "启用" : "停用";
  statusSaving[row.enumId] = true;
  try {
    await proxy.$modal.confirm(`确认要${action}枚举“${row.enumName}”吗？`);
    if (context !== contextRequest) {
      row.status = previous;
      return;
    }
    // 使用原始详情保存，避免列表中的占位符覆盖名称、编码或备注。
    const { data: detail } = await getType(row.enumId);
    if (context !== contextRequest) {
      row.status = previous;
      return;
    }
    if (!detail || String(detail.versionId) !== String(submittingVersion)) {
      throw new Error("枚举已不存在或不属于当前项目版本");
    }
    await updateType({ ...detail, status: value });
    if (context !== contextRequest) return;
    proxy.$modal.msgSuccess("操作成功");
    tableRef.value?.getList();
  } catch {
    row.status = previous;
  } finally {
    delete statusSaving[row.enumId];
  }
}

/** 携带枚举编号打开独立详情页，由详情页统一加载概要及关联列表。 */
function handleDetail(row) {
  router.push({
    name: "OmEnumDetail",
    params: { enumId: row.enumId, versionId: versionId.value },
  });
}

/** 校验并保存枚举类型，成功后通过公共表格刷新当前列表。 */
async function submitForm() {
  if (!requireVersion() || saving.value) return;
  const submittingVersion = versionId.value;
  const valid = await typeRef.value.validate().catch(() => false);
  if (
    !valid ||
    saving.value ||
    !open.value ||
    submittingVersion !== versionId.value
  )
    return;
  saving.value = true;
  try {
    const payload = {
      versionId: submittingVersion,
      enumName: form.value.enumName.trim(),
      enumType: form.value.enumType.trim(),
      status: form.value.status,
      description: (form.value.description || "").trim(),
      remark: (form.value.remark || "").trim(),
    };
    if (form.value.enumId != null) {
      payload.enumId = form.value.enumId;
      await updateType(payload);
    } else {
      await addType(payload);
    }
    if (submittingVersion !== versionId.value) return;
    proxy.$modal.msgSuccess(
      form.value.enumId != null ? "修改成功" : "新增成功"
    );
    open.value = false;
    tableRef.value?.getList();
  } finally {
    saving.value = false;
  }
}

/** 删除单行或勾选记录；单条先弹确认框、点击确定后再校验，批量先校验再弹“可删除X/不可删除Y”只删可删部分。 */
async function handleDelete(row) {
  const context = contextRequest;
  const recordIds = row ? [row.enumId] : [...ids.value];
  if (!recordIds.length || deleting.value) return;
  // 单条删除：先弹“是否确认删除编号为X 的数据项？”，点击确定后再调后端校验取回不可删原因。
  if (row) {
    try {
      await proxy.$modal.confirm(`是否确认删除编号为${row.enumId} 的数据项？`);
    } catch {
      return;
    }
    let blockedMap = {};
    try {
      const { data } = await checkEnumDeletable(recordIds);
      blockedMap = data || {};
    } catch {
      return;
    }
    if (context !== contextRequest) return;
    // 确认后才校验：启用中、有枚举数据或被引用时提示原因并终止。
    const reason = blockedMap[String(row.enumId)];
    if (reason) {
      proxy.$modal.msgWarning(reason);
      return;
    }
    deleting.value = true;
    try {
      await delType(recordIds.join(","));
      if (context !== contextRequest) return;
      tableRef.value?.resetQuery();
      proxy.$modal.msgSuccess("删除成功");
    } finally {
      deleting.value = false;
    }
    return;
  }
  // 批量删除：先向后端校验可删性，再弹“可删除X/不可删除Y”确认，确认后只删可删部分。
  let blockedMap = {};
  try {
    const { data } = await checkEnumDeletable(recordIds);
    blockedMap = data || {};
  } catch {
    return;
  }
  if (context !== contextRequest) return;
  const reasonOf = (id) => blockedMap[String(id)];
  const deletableIds = recordIds.filter((id) => !reasonOf(id));
  const cannotDeleteCount = recordIds.length - deletableIds.length;
  if (!deletableIds.length) {
    try {
      await proxy.$modal.confirm(
        `可删除0个，不可删除${cannotDeleteCount}个，是否删除可删除部分？`
      );
    } catch {
      return;
    }
    return;
  }
  const confirmText = cannotDeleteCount
    ? `可删除${deletableIds.length}个，不可删除${cannotDeleteCount}个，是否删除可删除部分？`
    : `是否确认删除选中的${deletableIds.length}个枚举？`;
  try {
    await proxy.$modal.confirm(confirmText);
  } catch {
    return;
  }
  if (deleting.value || context !== contextRequest) return;
  deleting.value = true;
  try {
    await delType(deletableIds.join(","));
    if (context !== contextRequest) return;
    tableRef.value?.resetQuery();
    proxy.$modal.msgSuccess("删除成功");
  } finally {
    deleting.value = false;
  }
}

// 版本切换时使旧弹窗和删除确认失效，并重建表格隔离在途请求。
watch(versionId, () => {
  ++contextRequest;
  ++detailRequest;
  open.value = false;
  handleSelectionChange([]);
  Object.assign(tableStore.params, { enumName: "", enumType: "", status: "" });
  applyFilters();
});

// 公共表格自行加载首屏；离开页面后，使删除确认上下文及修改详情请求失效。
onBeforeUnmount(() => {
  ++contextRequest;
  ++detailRequest;
});
</script>

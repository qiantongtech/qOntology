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

<!--
  @file 枚举数据维护页面
  @description 维护枚举类型下的候选项，定义展示标签与存储键值；支持独立页面和内嵌到枚举详情页两种入口。
-->

<template>
  <div
      ref="pageRef"
      v-loading="!contextReady"
      class="enum-page"
      :class="embedded ? 'enum-data-embedded' : 'app-container'"
  >
    <!-- 两种入口共用标准列表组件，详情内嵌时不重复显示整页卡片和搜索阴影。 -->
    <qt-wrap
        :columns="tableStore.columns"
        :table-ref="tableRef"
        :config="{ fullContent: !embedded, searchShadow: !embedded }"
    >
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
            v-hasPermi="['om:enumeration:data:add']"
            type="primary"
            plain
            :disabled="!defaultEnumType || !contextReady"
            @click="handleAdd"
        ><i class="iconfont-mini icon-xinzeng mr5"></i>新增</el-button>
        <el-button
            v-hasPermi="['om:enumeration:data:remove']"
            type="danger"
            plain
            :disabled="multiple || deleting"
            @click="handleDelete()"
        ><i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除</el-button>
        <el-button
            v-if="!embedded && route.params.enumId"
            type="warning"
            plain
            icon="Close"
            @click="handleClose"
        >关闭</el-button>
      </template>
      <!-- 路由入口先解析枚举编码，再挂载表格；切换上下文时重建实例，隔离旧列表响应。 -->
      <qt-table
          v-if="contextReady"
          :key="defaultEnumType"
          v-bind="tableStore"
          ref="tableRef"
      >
        <template #text="{ row, column_data }">{{
            row[column_data.prop] || "-"
          }}</template>
        <!-- 与枚举类型列表一致：创建人下方展示联系电话，未维护电话时只显示姓名。 -->
        <template #creator="{ row }">
          <div class="flex-column overflow-hidden">
            <span class="text-ellipsis" :title="row.createBy || ''">{{
                row.createBy || "—"
              }}</span>
            <span v-if="creatorPhones[row.creatorId]" class="desc-text">{{
                creatorPhones[row.creatorId]
              }}</span>
          </div>
        </template>
        <!-- 与枚举类型列表一致：正常/停用用开关表示，未取得的空状态仍显示占位符。 -->
        <template #status="{ row }">
          <el-switch
              v-if="row.status === '0' || row.status === '1'"
              v-model="row.status"
              active-color="#13ce66"
              inactive-color="#ff4949"
              active-value="0"
              inactive-value="1"
              @change="(e) => handleStatusChange(row, e)"
          />
          <span v-else>—</span>
        </template>
        <template #createTime="{ row }">
          {{
            row.createTime === "-"
                ? "-"
                : parseTime(row.createTime, "{y}-{m}-{d} {h}:{i}") || "-"
          }}
        </template>
        <template #handle="{ row }">
          <el-button
              v-hasPermi="['om:enumeration:data:query']"
              link
              type="primary"
              icon="View"
              @click="handleDetail(row)"
          >详情</el-button>
          <el-button
              v-if="auth.hasPermi('om:enumeration:data:edit')"
              link
              type="primary"
              icon="Edit"
              :disabled="row.status === '0'"
              @click="handleUpdate(row)"
          >修改</el-button>
          <el-button
              v-if="auth.hasPermi('om:enumeration:data:remove')"
              link
              type="danger"
              icon="Delete"
              :disabled="deleting || row.status === '0'"
              @click="handleDelete(row)"
          >删除</el-button>
        </template>
      </qt-table>
    </qt-wrap>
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
          title="维护当前枚举类型下的候选项，定义展示标签与存储键值，为业务数据类型和属性提供可选取值。"
      />
      <el-form
          ref="dataRef"
          :model="form"
          :rules="rules"
          label-width="90px"
          class="column-form"
          @submit.prevent="submitForm"
      >
        <qt-form-item label="枚举类型" class="row-full">
          <el-input v-model="form.enumType" disabled />
        </qt-form-item>
        <qt-form-item label="枚举标签" prop="enumLabel" class="row-full">
          <el-input
              v-model="form.enumLabel"
              placeholder="请输入枚举标签"
              :maxlength="128"
          />
        </qt-form-item>
        <qt-form-item label="枚举键值" prop="enumValue" class="row-full">
          <el-input
              v-model="form.enumValue"
              placeholder="请输入枚举键值"
              :maxlength="128"
          />
        </qt-form-item>
        <qt-form-item label="排序" prop="enumSort" class="row-full">
          <el-input-number
              v-model="form.enumSort"
              :min="0"
              :max="2147483647"
              :precision="0"
              controls-position="right"
          />
        </qt-form-item>
        <qt-form-item label="状态" prop="status" class="row-full">
          <el-radio-group v-model="form.status">
            <el-radio
                v-for="dict in sys_normal_disable"
                :key="dict.value"
                :label="dict.value"
            >{{ dict.label }}
            </el-radio>
          </el-radio-group>
        </qt-form-item>
        <qt-form-item label="描述" prop="description" class="row-full">
          <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入描述"
          />
        </qt-form-item>
        <qt-form-item label="备注" prop="remark" class="row-full">
          <el-input
              v-model="form.remark"
              type="textarea"
              :rows="3"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入备注"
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
    <el-dialog
        v-model="openDetail"
        title="枚举数据详情"
        width="800px"
        :append-to="pageRef"
        draggable
        class="enum-detail-dialog"
    >
      <el-form
          :model="detail"
          label-width="90px"
          label-position="right"
          class="enum-detail-form column-form"
      >
        <el-form-item label="枚举类型" class="row-full">
          <div class="form-readonly">{{ detail.enumType }}</div>
        </el-form-item>
        <el-form-item label="枚举标签" class="row-full">
          <div class="form-readonly">{{ detail.enumLabel ?? "-" }}</div>
        </el-form-item>
        <el-form-item label="枚举键值" class="row-full">
          <div class="form-readonly">{{ detail.enumValue ?? "-" }}</div>
        </el-form-item>
        <el-form-item label="排序" class="row-full">
          <div class="form-readonly">{{ detail.enumSort ?? "-" }}</div>
        </el-form-item>
        <el-form-item label="状态" class="row-full">
          <dict-tag :options="sys_normal_disable" :value="detail.status" />
        </el-form-item>
        <el-form-item label="描述" class="row-full">
          <div class="form-readonly textarea">{{ detail.description || "-" }}</div>
        </el-form-item>
        <el-form-item label="备注" class="row-full">
          <div class="form-readonly textarea">{{ detail.remark || "-" }}</div>
        </el-form-item>
        <!-- 与列表一致：创建人姓名后拼接联系电话，未维护电话时只显示姓名。 -->
        <el-form-item label="创建人" class="row-full">
          <div class="form-readonly">{{ detail.createBy || "-" }}</div>
        </el-form-item>
        <el-form-item label="联系电话" class="row-full">
          <div class="form-readonly">{{ getPhoneNum(detail.creatorId) }}</div>
        </el-form-item>
        <el-form-item label="创建时间" class="row-full">
          <div class="form-readonly">
            {{parseTime(detail.createTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="openDetail = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="OmEnumData">
import {
  computed,
  onBeforeUnmount,
  ref,
  reactive,
  toRefs,
  nextTick,
  watch,
  getCurrentInstance,
} from "vue";

import { useRoute } from "vue-router";

import {
  listData,
  getData,
  addData,
  updateData,
  delData,
} from "@/api/basic/enumeration/data";
import { getType } from "@/api/basic/enumeration/type";
import auth from "@/plugins/auth";
import { useCreatorPhones } from "@/utils/useCreatorPhones";
import { parseTime } from "@/utils/anivia.js";

// 传入 enumType 时作为详情页内嵌列表使用；未传入时沿用独立页面的路由加载逻辑。
const props = defineProps({
  enumType: { type: String, default: undefined },
});
// 增删改成功后通知详情页重新查询未筛选总数，不将表格的筛选总数当作概要计数。
const emit = defineEmits(["dataChange"]);
const embedded = computed(() => props.enumType !== undefined);
const { proxy } = getCurrentInstance();
const { sys_normal_disable } = proxy.useDict("sys_normal_disable");
const { creatorPhones, getPhoneNum } = useCreatorPhones();
const route = useRoute();
const pageRef = ref();
const tableRef = ref();
const dataRef = ref();
const open = ref(false);
const openDetail = ref(false);
const saving = ref(false);
const deleting = ref(false);
const ids = ref([]);
const multiple = ref(true);
const selectedRows = ref([]);
const title = ref("");
const detail = ref({});
const defaultEnumType = ref("");
const contextReady = ref(false);
const defaultSort = { prop: "enumSort", order: "ascending" };
// 查询条件仅在点击查询或重置时提交，分页、排序与刷新不使用输入草稿。
const appliedFilters = reactive({ enumLabel: "", status: "" });
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "enumCode",
      defaultSort,
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    { type: "selection", width: 55 },
    {
      label: "编号",
      prop: "enumCode",
      slot: "text",
      width: 80,
      sortable: true,
    },
    {
      label: "枚举标签",
      prop: "enumLabel",
      slot: "text",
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
      label: "枚举键值",
      prop: "enumValue",
      slot: "text",
      minWidth: 150,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "排序",
      prop: "enumSort",
      slot: "text",
      width: 100,
      sortable: true,
    },
    { label: "状态", prop: "status", slot: "status", width: 100 },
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
    { label: "操作", slot: "handle", width: 240, fixed: "right" },
  ],
  func: loadEnumData,
  params: { enumLabel: "", status: "" },
  events: {
    formatParams: formatListParams,
    formatData: formatListData,
    onDataLoaded: clearSelection,
  },
});

// 与枚举列表相同的配置式搜索栏，状态筛选沿用正常/停用字典。
const searchStore = reactive({
  items: [
    { label: "枚举标签", prop: "enumLabel", component: { is: "input" } },
    {
      label: "状态",
      prop: "status",
      component: { is: "select", options: sys_normal_disable },
    },
  ],
});

const data = reactive({
  form: {},
  rules: {
    enumLabel: [
      {
        required: true,
        whitespace: true,
        message: "枚举标签不能为空",
        trigger: "blur",
      },
      { max: 128, message: "枚举标签不能超过128个字符", trigger: "blur" },
    ],
    enumValue: [
      {
        required: true,
        whitespace: true,
        message: "枚举键值不能为空",
        trigger: "blur",
      },
      { max: 128, message: "枚举键值不能超过128个字符", trigger: "blur" },
    ],
    enumSort: [
      {
        required: true,
        type: "number",
        min: 0,
        message: "请输入非负整数排序值",
        trigger: "change",
      },
    ],
    status: [{ required: true, message: "请选择状态", trigger: "change" }],
    description: [{ max: 256, message: "描述不能超过256个字符", trigger: "blur" }],
    remark: [{ max: 256, message: "备注不能超过256个字符", trigger: "blur" }],
  },
});
const { form, rules } = toRefs(data);
let contextRequest = 0;
let detailRequest = 0;

/**
 * 提交搜索条件：将当前草稿写入 appliedFilters，公共搜索栏随后重置页码并加载表格。
 * @returns {void}
 */
function applyFilters() {
  appliedFilters.enumLabel = (tableStore.params.enumLabel || "").trim();
  appliedFilters.status = tableStore.params.status ?? "";
}

/**
 * 格式化表格请求参数：固定当前枚举编码，取消排序时恢复默认的枚举排序值升序。
 * @param {Object} params 表格组件传入的分页/排序/筛选参数
 * @returns {Object} 实际发送给后端的请求参数
 */
function formatListParams(params) {
  return {
    ...params,
    ...appliedFilters,
    enumType: defaultEnumType.value,
    orderByColumn: params.isAsc ? params.orderByColumn : defaultSort.prop,
    isAsc: params.isAsc || defaultSort.order,
  };
}

/**
 * 加载枚举数据：无枚举编码时返回空页，禁止接口因忽略空条件而查询其他枚举的数据。
 * @param {Object} params 已格式化的请求参数
 * @returns {Promise<Object>} 接口响应，结构为 { data: { rows, total } }
 */
function loadEnumData(params) {
  if (!params.enumType)
    return Promise.resolve({ data: { rows: [], total: 0 } });
  return listData(params);
}

/**
 * 格式化表格行数据：统一公共表格和插槽的空值占位符，保留枚举键值与排序值中的数值零。
 * @param {Array<Object>} rows 接口返回的原始行数据
 * @returns {Array<Object>} 替换空值后的行数据副本
 */
function formatListData(rows) {
  const fields = tableStore.columns
      .map((column) => column.prop)
      .filter(Boolean);
  return rows.map((row) => {
    const record = { ...row };
    fields.forEach((field) => {
      if (record[field] == null || record[field] === "") record[field] = "-";
    });
    return record;
  });
}

/**
 * 列表刷新后清空选中项，避免批量删除使用上一次查询的数据。
 * @returns {void}
 */
function clearSelection() {
  handleSelectionChange([]);
  tableRef.value?.elTableRef?.clearSelection();
}

/**
 * 保存后通过公共表格刷新当前页，保留已提交的筛选条件。
 * @returns {void}
 */
function getList() {
  tableRef.value?.getList();
}

/**
 * 重置新增或修改表单，枚举编码始终取自当前页面上下文。
 * @returns {void}
 */
function reset() {
  form.value = {
    enumCode: undefined,
    enumLabel: "",
    enumValue: "",
    enumSort: 0,
    enumType: defaultEnumType.value,
    status: "0",
    description: "",
    remark: "",
  };
  clearValidation();
}

/**
 * 清除表单旧的校验结果。
 * @returns {void}
 */
function clearValidation() {
  dataRef.value?.clearValidate();
}

/**
 * 保存期间阻止关闭弹窗，避免重复操作。
 * @param {Function} done Element Plus 弹窗关闭回调，调用后真正关闭
 * @returns {void}
 */
function handleBeforeClose(done) {
  if (!saving.value) done();
}

/**
 * 未保存时关闭弹窗并重置表单。
 * @returns {void}
 */
function cancel() {
  if (saving.value) return;
  open.value = false;
  reset();
}

/**
 * 状态开关：确认后只切换当前行状态，取消或失败时还原原值。
 * @param {Object} row 当前行数据
 * @param {string} status 新状态值（'0'=正常 / '1'=停用）
 * @returns {void}
 */
function handleStatusChange(row, status) {
  const text = status === "0" ? "启用" : "停用";
  const previous = status === "0" ? "1" : "0";
  proxy.$modal
      .confirm('确认要"' + text + '","' + row.enumLabel + '"枚举数据吗？')
      .then(() => getData(row.enumCode))
      .then(function (response) {
        if (!response.data) throw new Error("记录已不存在，请刷新");
        // 修改接口要求标签、键值、排序、类型及状态必填，故基于最新记录仅替换状态；
        // 排序为空时回退为默认值 0，避免历史空值让开关无法切换。
        return updateData({
          enumCode: response.data.enumCode,
          enumLabel: response.data.enumLabel,
          enumValue: response.data.enumValue,
          enumSort: response.data.enumSort ?? 0,
          enumType: defaultEnumType.value || response.data.enumType,
          status: status,
          description: response.data.description || "",
          remark: response.data.remark || "",
        });
      })
      .then(() => {
        proxy.$modal.msgSuccess("操作成功");
      })
      .catch(function () {
        row.status = previous;
      });
}

/**
 * 同步当前选中的枚举数据编码，并控制批量删除按钮状态。
 * @param {Array<Object>} selection 表格当前选中的行集合
 * @returns {void}
 */
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.enumCode);
  selectedRows.value = selection;
  multiple.value = !selection.length;
}

/**
 * 新增前使旧的弹窗请求失效，避免迟到响应覆盖新增表单。
 * @returns {Promise<void>}
 */
async function handleAdd() {
  if (!defaultEnumType.value || !contextReady.value) return;
  ++detailRequest;
  reset();
  title.value = "新增枚举数据";
  open.value = true;
  await nextTick();
  clearValidation();
}

/**
 * 加载修改表单，仅采纳当前操作的最新响应。
 * @param {Object} row 当前行数据，至少包含 enumCode
 * @returns {Promise<void>}
 */
async function handleUpdate(row) {
  const request = ++detailRequest;
  const response = await getData(row?.enumCode ?? ids.value[0]);
  if (request !== detailRequest) return;
  if (!response.data) {
    proxy.$modal.msgWarning("记录已不存在，请刷新");
    return;
  }
  reset();
  form.value = { ...form.value, ...response.data };
  title.value = "修改枚举数据";
  open.value = true;
  await nextTick();
  clearValidation();
}

/**
 * 加载选中数据的只读详情，忽略已切换上下文的旧响应。
 * @param {Object} row 当前行数据，至少包含 enumCode
 * @returns {Promise<void>}
 */
async function handleDetail(row) {
  const request = ++detailRequest;
  const response = await getData(row.enumCode);
  if (request !== detailRequest) return;
  if (!response.data) {
    proxy.$modal.msgWarning("记录已不存在，请刷新");
    return;
  }
  detail.value = response.data;
  openDetail.value = true;
}

/**
 * 校验并保存枚举数据，成功后通知父级同步总数并刷新当前列表。
 * @returns {Promise<void>}
 */
async function submitForm() {
  if (saving.value) return;
  const valid = await dataRef.value.validate().catch(() => false);
  if (!valid || saving.value || !open.value) return;
  saving.value = true;
  try {
    const payload = {
      enumLabel: form.value.enumLabel.trim(),
      enumValue: form.value.enumValue.trim(),
      enumSort: form.value.enumSort,
      enumType: form.value.enumType,
      status: form.value.status,
      description: (form.value.description || "").trim(),
      remark: (form.value.remark || "").trim(),
    };
    if (form.value.enumCode != null) {
      payload.enumCode = form.value.enumCode;
      await updateData(payload);
    } else {
      await addData(payload);
    }
    emit("dataChange");
    proxy.$modal.msgSuccess(
        form.value.enumCode != null ? "修改成功" : "新增成功"
    );
    open.value = false;
    getList();
  } finally {
    saving.value = false;
  }
}

/**
 * 确认并删除选中数据，仅在枚举上下文未改变时刷新列表和父级计数。
 * 传入行对象时为单条删除；批量按钮点击传入 MouseEvent 时按状态筛选可删除行。
 * @param {Object|MouseEvent} [row] 当前行数据或按钮点击事件
 * @returns {Promise<void>}
 */
async function handleDelete(row) {
  const context = contextRequest;
  // 单个删除：保持原逻辑不变（批量按钮点击会传 MouseEvent，用 row?.enumCode 区分）
  if (row?.enumCode != null) {
    const recordIds = [row.enumCode];
    if (!recordIds.length || deleting.value) return;
    try {
      await proxy.$modal.confirm(
          '是否确认删除枚举编码为"' + recordIds.join(",") + '"的数据项？'
      );
    } catch {
      return;
    }
    if (deleting.value || context !== contextRequest) return;
    deleting.value = true;
    try {
      await delData(recordIds.join(","));
      if (context !== contextRequest) return;
      emit("dataChange");
      // 删除后回到第一页，避免删除末页全部数据后保留空页。
      tableRef.value?.resetQuery();
      proxy.$modal.msgSuccess("删除成功");
    } finally {
      deleting.value = false;
    }
    return;
  }

  // 批量删除：根据状态（'0'=正常/启用不可删除，'1'=停用可删除）判断
  const rows = selectedRows.value;
  if (!rows.length || deleting.value) return;
  const deletableRows = rows.filter((item) => item.status === "1");
  const undeletableCount = rows.length - deletableRows.length;
  const recordIds = deletableRows.map((item) => item.enumCode);
  try {
    await proxy.$modal.confirm(
        `可删除${deletableRows.length}个，不可删除${undeletableCount}个，是否删除可删除部分？`
    );
  } catch {
    return;
  }
  if (deleting.value || context !== contextRequest) return;
  if (!recordIds.length) {
    proxy.$modal.msgWarning("无可删除的数据");
    return;
  }
  deleting.value = true;
  try {
    await delData(recordIds.join(","));
    if (context !== contextRequest) return;
    emit("dataChange");
    tableRef.value?.resetQuery();
    proxy.$modal.msgSuccess("删除成功");
  } finally {
    deleting.value = false;
  }
}

/**
 * 关闭独立数据页签并返回枚举列表。
 * @returns {void}
 */
function handleClose() {
  proxy.$tab.closeOpenPage({ path: "/basic/basicEnum" });
}

let typeRequest = 0;
/** 解析内嵌参数或独立页面路由的枚举编码，切换时重置列表、筛选和弹窗上下文。 */
watch(
    () => [props.enumType, embedded.value ? undefined : route.params.enumId],
    async ([enumType, enumId]) => {
      ++contextRequest;
      const request = ++typeRequest;
      ++detailRequest;
      contextReady.value = false;
      defaultEnumType.value = "";
      open.value = false;
      openDetail.value = false;
      handleSelectionChange([]);
      tableStore.params.enumLabel = "";
      tableStore.params.status = "";
      appliedFilters.enumLabel = "";
      appliedFilters.status = "";
      // 等待旧表格卸载，即使新旧入口解析出相同编码，也重新建立分页和请求上下文。
      await nextTick();
      if (request !== typeRequest) return;
      try {
        if (enumType !== undefined) {
          // 详情页已取得枚举编码，直接复用，避免重复加载类型详情及全量选项。
          defaultEnumType.value = enumType;
        } else if (enumId) {
          const response = await getType(enumId);
          if (request !== typeRequest) return;
          if (!response.data) {
            proxy.$modal.msgWarning("枚举类型已不存在");
            return;
          }
          defaultEnumType.value = response.data.enumType;
        }
      } catch {
        // 错误由全局请求层提示；保持空编码，避免失败后继续展示上一个枚举的数据。
      } finally {
        if (request === typeRequest) contextReady.value = true;
      }
    },
    { immediate: true }
);

// 页面离开后使类型加载、删除确认及弹窗详情请求失效。
onBeforeUnmount(() => {
  ++contextRequest;
  ++typeRequest;
  ++detailRequest;
});
</script>

<style scoped lang="scss">
.enum-detail-form {
  padding: 0;
}

.form-readonly {
  display: flex;
  align-items: center;
  box-sizing: border-box;
  width: 100%;
  min-height: 34px;
  padding: 0 10px;
  border: 1px solid var(--qt-border-color);
  border-radius: var(--qt-radius-small);
  background-color: var(--qt-surface-background);
  color: var(--qt-text-primary);
  white-space: pre-wrap;
  word-wrap: break-word;
  word-break: break-all;
}

.form-readonly.textarea {
  display: block;
  min-height: 85px;
}

/* 内嵌到枚举详情页时，搜索区沿用外层卡片，不再保留独立的宫格间距。 */
.enum-data-embedded :deep(.qt-wrap--search) {
  padding: 0;
}

.enum-page :deep(.enum-detail-dialog .el-form-item) {
  margin-bottom: 16px;
}

.enum-page :deep(.el-dialog) {
  max-width: calc(100vw - 32px);
}

.character-count :deep(.el-input__count)::after {
  content: " 个字符";
}

.character-count :deep(.el-textarea__inner) {
  padding-bottom: 24px;
}

.enum-page :deep(.el-input-number) {
  width: 100%;
}
</style>

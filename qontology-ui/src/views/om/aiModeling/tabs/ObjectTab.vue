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
  <div ref="pageRef" class="candidate-tab-page">
    <qt-wrap
      :columns="tableStore.columns"
      :table-ref="tableRef"
      :config="wrapConfig"
    >
      <template #search>
        <qt-search-bar
          :items="searchStore.items"
          :params="tableStore.params"
          :table-ref="tableRef"
        />
      </template>

      <template #actions-data>
        <el-button
          type="primary"
          plain
          :disabled="!selectedIds.length"
          @click="adoptBatch"
          @mousedown="(e) => e.preventDefault()"
        >
          <template #icon>
            <svg-icon icon-class="adopt" />
          </template>
          批量采纳
        </el-button>
        <el-button
          type="danger"
          icon="Delete"
          plain
          :loading="batchDeleteLoading"
          :disabled="!selectedIds.length || deleting"
          @click="remove()"
          @mousedown="(e) => e.preventDefault()"
        >
          批量删除
        </el-button>
        <el-button
          type="primary"
          plain
          @click="toggleExpandAll"
          class="toggle-expand-all"
        >
          <svg-icon :icon-class="isExpandAll ? 'toggle' : 'expand'" />
          <span>{{ isExpandAll ? "折叠" : "展开" }}</span>
        </el-button>
      </template>

      <qt-table v-if="refreshTable" v-bind="tableStore" ref="tableRef">
        <!-- 纯文本列沿用统一 text 插槽渲染；null 占位符由 QtTable 统一输出，这里只补空字符串场景，避免叠成两个短横线。 -->
        <template #text="{ row, column_data }">{{ row[column_data.prop] === "" ? "-" : row[column_data.prop] }}
        </template>
        <!-- 描述与外部对象类型一致，空值统一展示为短横线；null 占位符由 QtTable 统一输出，避免叠成两个短横线。 -->
        <template #description="{ row }">{{ row.description?.trim() === "" ? "-" : row.description?.trim() }}
        </template>
        <template #color="{ row }">
          <div
            class="color-box"
            :style="{ backgroundColor: row.color || '#3B68C2' }"
            :title="row.color || '#3B68C2'"
          ></div>
        </template>
        <!-- 创建时间与外部对象类型一致，格式到分钟。 -->
        <template #createTime="{ row }">{{ proxy.parseTime(row.createTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
        </template>
        <!-- 创建人与项目管理一致，双行展示姓名和联系电话。 -->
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
        <template #adoptStatus="{ row }">
          <dict-tag :options="om_ai_adopt_status" :value="row.adoptStatus" />
        </template>
        <template #handle="{ row }">
          <el-button
            link
            type="primary"
            :disabled="row.adoptStatus === 1"
            @click="adoptOne(row)"
          >
            <template #icon>
              <svg-icon icon-class="adopt" />
            </template>
            采纳
          </el-button>
          <el-button
            link
            type="primary"
            icon="Document"
            @click="showEvidence(row)"
            >来源
          </el-button>
          <el-popover
            placement="bottom"
            :width="100"
            popper-class="handle-popover"
            trigger="click"
          >
            <template #reference>
              <el-button link type="primary" icon="ArrowDown">更多</el-button>
            </template>
            <div class="task-action-list">
              <el-button
                link
                type="primary"
                icon="View"
                @click="showDetail(row)"
                >详情
              </el-button>
              <el-button
                link
                type="primary"
                icon="Edit"
                :disabled="row.adoptStatus === 1"
                @click="edit(row)"
                >修改
              </el-button>
              <el-button
                link
                type="danger"
                icon="Delete"
                :loading="deleteLoading[row.id]"
                :disabled="deleting"
                @click="remove(row)"
                >删除
              </el-button>
            </div>
          </el-popover>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog
      v-model="open"
      title="修改对象类型"
      width="1100px"
      :append-to="pageRef"
      :close-on-click-modal="false"
      draggable
      destroy-on-close
    >
      <guide-tip-panel
        type="hint"
        class="mb15"
        allow-wrap
        title="定义业务对象及其层级结构，维护对象类型名称、描述和关联建模目标，为后续属性与关系建模提供基础。"
      />
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="column-form"
        @submit.prevent="save"
      >
        <div class="h2-titles row-full">基础信息</div>
        <qt-form-item
          v-if="!editingRoot"
          class="row-full"
          label="上级对象类型"
          prop="parentCandidateId"
        >
          <el-tree-select
            v-model="form.parentCandidateId"
            :data="parentOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            value-key="id"
            placeholder="请选择上级对象类型，留空则为顶级对象类型"
            check-strictly
            clearable
            style="width: 100%"
          />
        </qt-form-item>
        <qt-form-item class="row-full" label="对象类型名称" prop="name">
          <div class="name-input">
            <el-input
              v-model="form.name"
              :maxlength="128"
              placeholder="请输入对象类型名称"
            />
            <el-button type="primary" @click="termPickerOpen = true">从术语表中选择
            </el-button>
          </div>
        </qt-form-item>
        <qt-form-item class="row-full" label="颜色" prop="color">
          <el-color-picker v-model="form.color" class="color-picker-circle" />
        </qt-form-item>
        <qt-form-item class="row-full" label="显示顺序" prop="orderNum">
          <el-input-number
            v-model="form.orderNum"
            :min="0"
            :max="2147483647"
            :precision="0"
            controls-position="right"
            style="width: 100%"
          />
        </qt-form-item>
        <qt-form-item class="row-full" label="描述" prop="description">
          <el-input
            v-model="form.description"
            class="character-count"
            type="textarea"
            :rows="4"
            maxlength="256个字符"
            show-word-limit
            placeholder="请输入对象类型描述，说明业务含义、职责和适用范围"
          />
        </qt-form-item>
        <div class="row-full">
          <div class="h2-titles mb15">关联建模目标</div>
          <div class="mb15">
            <el-form-item prop="targetIds" label-width="0">
              <div class="toolbar-with-tip">
                <el-button
                  type="primary"
                  plain
                  @click="targetPickerOpen = true"
                >
                  <i class="iconfont icon-upload-cloud-line mr5" />导入建模目标
                </el-button>
                <guide-tip-panel
                  type="plain"
                  title="点击导入建模目标，选中结果将在下方列表中回显。"
                />
              </div>
            </el-form-item>
          </div>
          <TargetTable
            :targets="selectedTargets"
            editable
            @remove="removeTarget"
          />
        </div>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="open = false">取 消 </el-button>
          <el-button type="primary" @click="save">确 定</el-button>
        </div>
      </template>
    </el-dialog>
    <CandidateTargetPicker
      v-model="targetPickerOpen"
      :task-id="taskId"
      :selected-targets="selectedTargets"
      :append-to="pageRef"
      @confirm="addTargets"
    />
    <CandidateTermPicker
      v-model="termPickerOpen"
      :task-id="taskId"
      :append-to="pageRef"
      @confirm="applyTerm"
    />
    <el-dialog
      v-model="detailOpen"
      title="对象类型详情"
      width="800px"
      :append-to="pageRef"
      draggable
    >
      <el-form label-width="110px">
        <el-form-item label="对象类型名称">
          <div class="form-readonly">
            {{ detail.name || "-" }}
          </div>
        </el-form-item>
        <el-form-item v-if="hasParent(detail)" label="上级对象类型">
          <div class="form-readonly">
            {{ objectName(detail.parentCandidateId) }}
          </div>
        </el-form-item>
        <el-form-item label="显示顺序">
          <div class="form-readonly">
            {{ detail.orderNum ?? "-" }}
          </div>
        </el-form-item>
        <el-form-item label="颜色">
          <div class="color-box" :style="{ backgroundColor: detail.color || '#3B68C2' }" :title="detail.color || '#3B68C2'"></div>
        </el-form-item>
        <el-form-item label="描述">
          <div class="form-readonly textarea">
            {{ detail.description || "-" }}
          </div>
        </el-form-item>
        <el-form-item label="创建人">
          <div class="form-readonly">
            {{ detail.createBy || "-" }}
          </div>
        </el-form-item>
        <el-form-item label="联系方式">
          <div class="form-readonly">
            {{
              detail.creatorId != null &&
              creatorPhones[String(detail.creatorId)]
                ? creatorPhones[String(detail.creatorId)]
                : "-"
            }}
          </div>
        </el-form-item>
        <el-form-item label="创建时间">
          <div class="form-readonly">
            {{
              proxy.parseTime(detail.createTime, "{y}-{m}-{d} {h}:{i}") || "-"
            }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="detailOpen = false">关 闭</el-button>
      </template>
    </el-dialog>
    <CandidateEvidenceDrawer v-model="evidenceVisible" :evidences="evidences" />
  </div>
</template>
<script setup>
import { computed, getCurrentInstance, nextTick, ref } from "vue";
import {
  getCandidateTargets,
  listCandidates,
  saveCandidateTargets,
  updateCandidate,
} from "@/api/om/aiModeling";
import { useCreatorPhones } from "@/utils/useCreatorPhones";
import TargetTable from "@/views/om/om/object/type/TargetTable.vue";
import CandidateTargetPicker from "@/views/om/aiModeling/components/CandidateTargetPicker.vue";
import CandidateTermPicker from "@/views/om/aiModeling/components/CandidateTermPicker.vue";
import CandidateEvidenceDrawer from "@/views/om/aiModeling/components/CandidateEvidenceDrawer.vue";
import { useCandidateTab } from "@/views/om/aiModeling/tabs/useCandidateTab";

const props = defineProps({ taskId: { type: Number, required: true } });
const { proxy } = getCurrentInstance();
const { om_ai_adopt_status } = proxy.useDict("om_ai_adopt_status");
const pageRef = ref();
const formRef = ref();
const { creatorPhones } = useCreatorPhones();
const open = ref(false);
const detailOpen = ref(false);
const targetPickerOpen = ref(false);
const termPickerOpen = ref(false);
const form = ref({});
const detail = ref({});
const selectedTargets = ref([]);
const isExpandAll = ref(true);
const refreshTable = ref(true);
const editingRoot = ref(false);
// 平铺的对象候选：既用于弹窗内上级/名称回显查询，也用于构建表格树。
const objectRows = ref([]);
const required = (row) => (!row.name?.trim() ? ["对象类型名称"] : []);
const tab = useCandidateTab("object", props.taskId, required);
const {
  tableRef,
  selectedIds,
  evidenceVisible,
  evidences,
  refresh,
  select: handleSelectionChange,
  adoptOne,
  adoptBatch,
  deleting,
  deleteLoading,
  batchDeleteLoading,
  remove,
  showEvidence,
} = tab;

/**
 * 页签嵌在宿主容器内：详情页的外层卡片已带白底与内边距，开启 full 会重复一层间距和阴影并把内容强撑高；
 * 搜索区由 QtWrap 管理，复用操作栏的搜索显隐按钮。
 */
// 候选列表搜索：字段与接口契约一致，查询和重置由 QtSearchBar 回到第一页。
const searchStore = reactive({
  items: [
    { label: "对象类型名称", prop: "name", component: { is: "input" } },
    {
      label: "采纳状态",
      prop: "adoptStatus",
      component: { is: "select", options: om_ai_adopt_status },
    },
  ],
});

const wrapConfig = {
  fullContent: false,
  searchShadow: false,
};

/**
 * 取全部对象候选（不分页），交由 formatData 组装成树。
 * @param {Object} params QtTable 合并排序后的查询参数
 * @returns {Promise<Object>} 候选列表接口返回体
 */
function fetchRows(params) {
  return listCandidates("object", {
    ...params,
    taskId: props.taskId,
    pageSize: -1,
  });
}

/**
 * 将平铺候选按上级编号组装为树，并缓存平铺数据供弹窗回显使用。
 * @param {Array<Object>} data 接口返回的平铺候选
 * @returns {Array<Object>} 树形数据
 */
function formatData(data) {
  objectRows.value = data || [];
  return buildTree(objectRows.value);
}

/**
 * 依据上级候选编号构建父子树，找不到父节点的记录作为根节点。
 * @param {Array<Object>} items 平铺候选
 * @returns {Array<Object>} 根节点集合
 */
function buildTree(items) {
  const nodes = new Map(
    [...items]
      .sort((a, b) => (Number(a.orderNum) || 0) - (Number(b.orderNum) || 0) || Number(a.id) - Number(b.id))
      .map((item) => [String(item.id), { ...item, children: [] }])
  );
  const roots = [];
  for (const node of nodes.values()) {
    const parent = nodes.get(String(node.parentCandidateId));
    if (parent && parent !== node) parent.children.push(node);
    else roots.push(node);
  }
  return roots;
}

// 表格配置：对象类型为树形结构，关闭分页并一次性取全量后本地组树。
const tableStore = reactive({
  params: { name: null, adoptStatus: null },
  config: {
    sort: true,
    notPagination: true,
    table: {
      rowKey: "id",
      stripe: true,
      defaultExpandAll: true,
      treeProps: { children: "children" },
      defaultSort: { prop: "orderNum", order: "ascending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  events: { formatData },
  columns: [
    {
      type: "selection",
      width: 55,
      minWidth: 55,
      align: "center",
      selectable: () => true,
    },

    {
      label: "对象类型名称",
      prop: "name",
      slot: "text",
      width: 250,
      minWidth: 250,
      align: "left",
      fixed: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "描述",
      prop: "description",
      slot: "description",
      minWidth: 260,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "显示顺序",
      prop: "orderNum",
      slot: "text",
      width: 100,
      minWidth: 100,
      align: "center",
      sortable: "custom",
    },
    { label: "对象类型颜色", slot: "color", width: 120, minWidth: 120, align: "center" },
    {
      label: "采纳状态",
      prop: "adoptStatus",
      slot: "adoptStatus",
      width: 110,
      minWidth: 110,
      align: "center",
    },
    {
      label: "采纳失败原因",
      prop: "adoptMessage",
      minWidth: 220,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建人",
      prop: "createBy",
      slot: "creator",
      width: 130,
      minWidth: 130,
      align: "left",
      headerAlign: "left",
    },
    {
      label: "创建时间",
      prop: "createTime",
      slot: "createTime",
      width: 160,
      minWidth: 160,
      align: "center",
      sortable: "custom",
      sortOrders: ["descending", "ascending", null],
    },

    {
      label: "操作",
      slot: "handle",
      width: 240,
      minWidth: 240,
      align: "center",
      fixed: "right",
    },
  ],
  func: fetchRows,
});

const parentOptions = computed(() =>
  buildTree(objectRows.value.filter((item) => item.id !== form.value.id))
);
const rules = {
  name: [
    {
      required: true,
      whitespace: true,
      message: "对象类型名称不能为空",
      trigger: "blur",
    },
    { max: 128, message: "名称不能超过128个字符", trigger: "blur" },
  ],
  orderNum: [{ required: true, message: "显示顺序不能为空", trigger: "blur" }],
  color: [
    { required: true, message: "请选择颜色", trigger: "change" },
    { pattern: /^#[0-9a-fA-F]{6}$/, message: "颜色必须为 #RRGGBB 格式", trigger: "change" },
  ],
  description: [
    { max: 256, message: "描述不能超过256个字符", trigger: "blur" },
  ],
  targetIds: [
    {
      type: "array",
      required: true,
      min: 1,
      message: "请至少关联一个建模目标",
      trigger: "change",
    },
  ],
};
const objectName = (id) =>
  objectRows.value.find((item) => item.id === id)?.name || "-";
const hasParent = (row) =>
  row.parentCandidateId != null && String(row.parentCandidateId) !== "0";

/** 展开或折叠全部树节点：切换 defaultExpandAll 后重建表格使状态生效（与对象类型管理页一致）。 */
async function toggleExpandAll() {
  if (!refreshTable.value) return;
  refreshTable.value = false;
  isExpandAll.value = !isExpandAll.value;
  tableStore.config.table.defaultExpandAll = isExpandAll.value;
  await nextTick();
  refreshTable.value = true;
}

function addTargets(targets) {
  selectedTargets.value = [...selectedTargets.value, ...targets];
  form.value.targetIds = selectedTargets.value.map((item) => item.id);
}

function removeTarget(row) {
  selectedTargets.value = selectedTargets.value.filter(
    (item) => String(item.id) !== String(row.id)
  );
  form.value.targetIds = selectedTargets.value.map((item) => item.id);
}

function applyTerm(term) {
  form.value.name = term.stdName || term.name || "";
  if (!form.value.description) form.value.description = term.description || "";
}

async function edit(row) {
  form.value = { ...row, color: row.color || "#3B68C2", orderNum: row.orderNum ?? 0, targetIds: [] };
  editingRoot.value =
    row.parentCandidateId == null || String(row.parentCandidateId) === "0";
  const response = await getCandidateTargets("object", row.id);
  selectedTargets.value = response.data || [];
  form.value.targetIds = selectedTargets.value.map((item) => item.id);
  open.value = true;
}

async function showDetail(row) {
  detail.value = row;
  detailOpen.value = true;
}

async function save() {
  if (!(await formRef.value.validate().catch(() => false))) return;
  await updateCandidate("object", {
    id: form.value.id,
    taskId: props.taskId,
    name: form.value.name.trim(),
    color: form.value.color,
    description: (form.value.description ?? "").trim(),
    parentCandidateId: form.value.parentCandidateId,
    orderNum: form.value.orderNum,
  });
  await saveCandidateTargets("object", form.value.id, form.value.targetIds);
  proxy.$modal.msgSuccess("修改成功");
  open.value = false;
  refresh();
}
</script>

<style scoped lang="scss">
.color-box {
  width: 25px;
  height: 25px;
  margin: 0 auto;
  border-radius: 50%;
}

.color-picker-circle :deep(.el-color-picker__trigger) {
  width: 30px;
  height: 30px;
  overflow: hidden;
  border-radius: 50%;
}

.color-picker-circle :deep(.el-color-picker__color) {
  overflow: hidden;
  border-radius: 50%;
}

.toggle-expand-all .svg-icon {
  font-size: 12px;
  margin-right: 6px;
}

/* 与建模目标详情一致：嵌入页签的搜索区不重复添加容器内边距。 */
.candidate-tab-page :deep(.qt-wrap--search) {
  padding: 0;
}

.name-input {
  display: flex;
  gap: 0px;
  width: 100%;
}

.character-count :deep(.el-textarea__inner) {
  padding-bottom: 24px;
}

.toolbar-with-tip {
  display: flex;
  align-items: center;
  gap: 12px;
}

.target-table {
  margin: 0 0 10px 120px;
}

.candidate-tab-page :deep(.el-dialog) {
  max-width: calc(100vw - 32px);
}

@media (max-width: 600px) {
  .target-table {
    margin-left: 0;
  }

  .name-input {
    flex-wrap: wrap;
  }
}
</style>

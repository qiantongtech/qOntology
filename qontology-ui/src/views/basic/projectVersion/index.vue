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
  <div
    :class="props.embedded ? 'project-version-embedded' : 'app-container'"
    ref="app-container"
  >
    <GuideTip v-if="!props.embedded" tip-id="basic/projectVersion.list" />

    <qt-wrap
      :columns="tableStore.columns"
      :table-ref="tableRef"
      :config="{
        fullContent: !props.embedded,
        searchShadow: !props.embedded,
      }"
    >
      <template #search v-if="!props.embedded">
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
          :loading="loadingVersions"
          @click="handleAdd"
          v-hasPermi="['basic:project:projectversion:add']"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['basic:project:projectversion:remove']"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
        </el-button>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <!-- 纯文本列沿用统一 text 插槽渲染。 -->
        <template #text="{ row, column_data }">{{
          row[column_data.prop]
        }}</template>
        <!-- 版本号列保留“当前版本”标签。 -->
        <template #version="{ row }">
          <span class="text-ellipsis" :title="row.version || ''">{{
            row.version || "-"
          }}</span>
          <el-tag
            v-if="Number(versionId) === Number(row.id)"
            type="primary"
            class="ml4"
          >
            当前版本
          </el-tag>
        </template>
        <!-- 状态列：独立页用开关交互，嵌入详情页时只读展示。 -->
        <template #status="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            :loading="statusSaving[row.id] === true"
            :disabled="
              !auth.hasPermi('basic:project:projectversion:edit') ||
              statusSaving[row.id] === true
            "
            :aria-label="`${row.version}状态`"
            @change="(value) => handleStatusChange(row, value)"
          />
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
        <template #handle="{ row }">
          <el-button
            link
            type="primary"
            @click="handleDiff(row)"
            v-hasPermi="['basic:project:projectversion:diff']"
          >
            <svg-icon
              icon-class="meta-version"
              class="handle-svg-icon"
            />版本对比</el-button
          >
          <el-button
            link
            type="primary"
            icon="view"
            @click="handleDetail(row)"
            v-hasPermi="['basic:project:projectversion:query']"
            >详情</el-button
          >
          <el-popover
            v-if="
              auth.hasPermiOr([
                'basic:project:projectversion:edit',
                'basic:project:projectversion:remove',
              ])
            "
            placement="bottom"
            :width="150"
            popper-class="handle-popover"
            trigger="click"
          >
            <template #reference>
              <el-button link type="primary" icon="ArrowDown">更多</el-button>
            </template>
            <el-button
              v-if="auth.hasPermi('basic:project:projectversion:edit')"
              link
              type="primary"
              icon="Edit"
              :disabled="Number(row.status) === 1"
              @click="handleUpdate(row)"
              >修改</el-button
            >
            <el-button
              v-if="auth.hasPermi('basic:project:projectversion:remove')"
              link
              type="danger"
              icon="Delete"
              :disabled="Number(row.status) === 1"
              @click="handleDelete(row)"
              >删除</el-button
            >
          </el-popover>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 添加或修改项目版本对话框 -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
      <guide-tip-panel
        type="hint"
        class="mb15"
        allow-wrap
        title="维护项目版本，填写版本号、状态与描述，并关联基准版本，支持本体模型的版本管理与差异对比。"
      />
      <el-form
        ref="projectVersionRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        class="version-form"
        @submit.prevent
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <qt-form-item
              label="版本号"
              prop="version"
              tip="填写本版本的标识，例如 V1.0，用于区分不同版本。"
            >
              <el-input v-model="form.version" placeholder="请输入版本号" />
            </qt-form-item>
          </el-col>
          <el-col :span="24">
            <qt-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio
                  v-for="dict in project_status"
                  :key="Number(dict.value)"
                  :value="Number(dict.value)"
                >
                  {{ dict.label }}
                </el-radio>
              </el-radio-group>
            </qt-form-item>
          </el-col>
          <el-col :span="24">
            <qt-form-item label="描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                placeholder="请输入描述"
                maxlength="256 个字符"
                show-word-limit
              />
            </qt-form-item>
          </el-col>
          <el-col :span="24">
            <qt-form-item
              label="基准版本"
              prop="baseVersionId"
              tip="新增时从所选版本复制业务数据，创建后不可更改。"
            >
              <el-select
                v-if="form.id == null"
                v-model="form.baseVersionId"
                :disabled="!baseVersions.length || saving"
                :placeholder="baseVersions.length ? '请选择基准版本' : '首个版本，无基准版本'"
                filterable
              >
                <el-option
                  v-for="item in baseVersions"
                  :key="item.dictValue"
                  :label="item.dictLabel"
                  :value="item.dictValue"
                />
              </el-select>
              <el-input
                v-else
                :model-value="form.baseVersion || '-'"
                disabled
              />
            </qt-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" :loading="saving" @click="submitForm"
            >确 定</el-button
          >
        </div>
      </template>
    </el-dialog>

    <!-- 项目版本详情对话框 -->
    <el-dialog
      :title="title"
      v-model="openDetail"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="版本号" prop="version">
          <div class="form-readonly">
            {{ form.version }}
          </div>
        </el-form-item>
        <el-form-item label="基准版本" prop="baseVersion">
          <div class="form-readonly">
            {{ form.baseVersion || "-" }}
          </div>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <div class="form-readonly textarea">
            {{ form.description }}
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <dict-tag :options="project_status" :value="form.status" />
        </el-form-item>
        <el-form-item label="创建人" prop="createBy">
          <div class="form-readonly">
            {{ form.createBy || "-" }}
          </div>
        </el-form-item>
        <el-form-item label="联系方式">
          <div class="form-readonly">
            {{ creatorPhones[form.creatorId] || "-" }}
          </div>
        </el-form-item>
        <el-form-item label="创建时间" prop="createTime">
          <div class="form-readonly">
            {{ parseTime(form.createTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ProjectVersion">
import { useRoute, useRouter } from "vue-router";
import {
  addProjectVersion,
  delProjectVersion,
  getProjectVersion,
  getProjectVersionDict,
  listProjectVersion,
  updateProjectVersion,
  updateProjectVersionStatus,
} from "@/api/basic/project/projectVersion.js";
import auth from "@/plugins/auth";
import { useCreatorPhones } from "@/utils/useCreatorPhones";

// 项目详情页以页签形式内嵌本页，固定项目编号与项目当前版本号；不传参数时保持路由驱动的独立页面行为。
const props = defineProps({
  embedded: { type: Boolean, default: false },
  projectId: { type: [String, Number], default: undefined },
  currentVersion: { type: String, default: "" },
});

const { proxy } = getCurrentInstance();
const { creatorPhones } = useCreatorPhones();
const { project_status } = proxy.useDict("project_status");
const route = useRoute();
const router = useRouter();

const tableRef = ref();
const projectVersionRef = ref();
const statusSaving = reactive({});

// 表格配置
const tableStore = reactive({
  config: {
    sort: true,
    // 首查延迟到路由 versionId 解析出 projectId 之后，由 watch 手动触发。
    initResquest: false,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    { type: "selection", width: 55, minWidth: 55 },
    {
      label: "编号",
      prop: "id",
      slot: "text",
      width: 60,
      minWidth: 60,
      align: "center",
      sortable: true,
    },
    {
      label: "版本号",
      prop: "version",
      slot: "version",
      width: 200,
      minWidth: 200,
      align: "left",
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
      label: "基准版本",
      prop: "baseVersion",
      slot: "text",
      width: 180,
      minWidth: 180,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "状态",
      prop: "status",
      slot: "status",
      width: 90,
      minWidth: 90,
      align: "center",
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
      date: true,
      width: 160,
      minWidth: 160,
      align: "center",
      sortable: true,
    },
    {
      label: "操作",
      slot: "handle",
      width: 240,
      minWidth: 240,
      fixed: "right",
    },
  ],
  func: listProjectVersion,
  params: {
    projectId: null,
    version: null,
    status: null,
  },
});

// 搜索项配置
const searchStore = reactive({
  items: [
    { label: "版本号", prop: "version", component: { is: "input" } },
    {
      label: "状态",
      prop: "status",
      component: { is: "select", options: project_status },
    },
  ],
});

const open = ref(false);
const openDetail = ref(false);
const saving = ref(false);
const ids = ref([]);
const multiple = ref(true);
const title = ref("");

const versionId = ref(route.params.versionId || null);
const routeVersion = ref(null);
const baseVersions = ref([]);
const loadingVersions = ref(false);

const data = reactive({
  form: {},
  rules: {
    version: [{ required: true, message: "版本号不能为空", trigger: "blur" }],
    status: [
      {
        required: true,
        type: "number",
        enum: [0, 1],
        message: "请选择状态",
        trigger: "change",
      },
    ],
  },
});

const { form, rules } = toRefs(data);

// 独立页面：路由版本变化时先取当前版本信息，落定 projectId 后再刷新列表。
watch(
  () => route.params.versionId,
  async () => {
    if (props.embedded) return;
    versionId.value = route.params.versionId || null;
    routeVersion.value = null;
    if (!versionId.value) return;
    const response = await getProjectVersion(versionId.value);
    if (String(response.data.id) !== String(versionId.value)) return;
    routeVersion.value = response.data;
    tableStore.params.projectId = routeVersion.value.projectId;
    await nextTick();
    tableRef.value?.resetQuery();
  },
  { immediate: true }
);

// 内嵌页面：项目编号由项目详情传入，变更时重置分页并重新拉取当前项目的版本。
watch(
  () => props.projectId,
  async (pid) => {
    if (!props.embedded || !pid) return;
    tableStore.params.projectId = pid;
    await nextTick();
    tableRef.value?.resetQuery();
  },
  { immediate: true }
);

/** 关闭新增/修改与详情弹窗并重置表单。 */
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

/** 重置表单，新增时待版本列表加载完成后再设置基准版本。 */
function reset() {
  form.value = {
    id: null,
    projectId: props.embedded ? props.projectId : routeVersion.value?.projectId,
    version: null,
    description: null,
    status: 1,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
    baseVersion: null,
    baseVersionId: null,
  };
  projectVersionRef.value?.resetFields();
}

/**
 * 多选框选中数据，同步批量删除按钮的禁用状态。
 * @param {Array} selection 当前选中的行数据
 */
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  multiple.value = !selection.length;
}

/**
 * 启用/禁用项目版本，确认后只提交状态；取消或请求失败时回滚开关。
 * @param {Object} row 当前行数据
 * @param {Number} value 切换后的状态：0 禁用，1 启用
 */
async function handleStatusChange(row, value) {
  const previous = value === 1 ? 0 : 1;
  const text = value === 1 ? "启用" : "停用";
  statusSaving[row.id] = true;
  try {
    await proxy.$modal.confirm(`确认要${text}项目版本“${row.version}”吗？`);
    await updateProjectVersionStatus({ id: row.id, status: value });
  } catch {
    row.status = previous;
    return;
  } finally {
    delete statusSaving[row.id];
  }
  proxy.$modal.msgSuccess("操作成功");
  tableRef.value?.getList();
  notifyProjectVersionChanged();
}

/** 加载本项目可用版本，优先使用导航栏选中的版本，否则取自增 ID 最大的版本。 */
async function handleAdd() {
  if (loadingVersions.value) return;
  reset();
  const draft = form.value;
  if (!draft.projectId) {
    proxy.$modal.msgWarning("暂未获取到项目编号，请稍后重试");
    return;
  }
  loadingVersions.value = true;
  try {
    const { data: versions } = await getProjectVersionDict(draft.projectId);
    if (form.value !== draft || draft.projectId !== tableStore.params.projectId) return;
    if (!Array.isArray(versions)) {
      proxy.$modal.msgWarning("获取基准版本失败，请重试");
      return;
    }
    baseVersions.value = versions
      .filter((item) => item.status == null || Number(item.status) === 1)
      .sort((a, b) => String(b.dictValue).localeCompare(String(a.dictValue), "en", { numeric: true }));
    if (versions.length && !baseVersions.value.length) {
      proxy.$modal.msgWarning("暂无可用的基准版本，请先启用一个项目版本");
      return;
    }
    const selected = baseVersions.value.find(
      (item) => String(item.dictValue) === String(routeVersion.value?.id)
    );
    draft.baseVersionId = selected?.dictValue ?? baseVersions.value[0]?.dictValue ?? null;
    open.value = true;
    title.value = "新增项目版本";
  } catch {
    // 请求层统一提示错误，加载失败时不创建空白版本。
  } finally {
    loadingVersions.value = false;
  }
}

/**
 * 修改按钮操作。
 * @param {Object} row 当前行数据
 */
function handleUpdate(row) {
  reset();
  const targetId = row.id || ids.value[0];
  getProjectVersion(targetId).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改项目版本";
  });
}

/**
 * 详情按钮操作。
 * @param {Object} row 当前行数据
 */
function handleDetail(row) {
  reset();
  const targetId = row.id || ids.value[0];
  getProjectVersion(targetId).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = "项目版本详情";
  });
}

/** 通知 Navbar 刷新项目版本下拉选项数据。 */
function notifyProjectVersionChanged() {
  window.dispatchEvent(new CustomEvent("project-version-changed"));
}

/** 提交新增/修改表单，提交期间锁定确定按钮避免重复入库。 */
async function submitForm() {
  if (saving.value) return;
  const valid = await projectVersionRef.value.validate().catch(() => false);
  if (!valid || saving.value || !open.value) return;
  saving.value = true;
  try {
    if (form.value.id != null) {
      await updateProjectVersion(form.value);
      proxy.$modal.msgSuccess("修改成功");
    } else {
      const base = baseVersions.value.find((item) => item.dictValue === form.value.baseVersionId);
      if (baseVersions.value.length && !base) {
        proxy.$modal.msgWarning("请选择基准版本");
        return;
      }
      await addProjectVersion({ ...form.value, baseVersion: base?.dictLabel ?? null });
      proxy.$modal.msgSuccess("新增成功");
    }
    open.value = false;
    tableRef.value?.getList();
    notifyProjectVersionChanged();
  } catch {
    // 接口错误由全局请求层提示；保留弹窗草稿，允许用户修改后重新提交。
  } finally {
    saving.value = false;
  }
}

/**
 * 删除按钮操作：行内删除取当前行编号，顶部按钮删除取多选编号。
 * @param {Object} [row] 当前行数据，顶部批量按钮点击时为 MouseEvent
 */
function handleDelete(row) {
  const deleteIds = row?.id ?? ids.value;
  // 单条删除统一为“是否确认删除编号为X 的数据项？”（与批量删除同为系统提示风格）。
  const confirmText = row?.id
    ? `是否确认删除编号为${row.id} 的数据项？`
    : '是否确认删除项目版本编号为"' + deleteIds + '"的数据项？';
  proxy.$modal
    .confirm(confirmText)
    .then(function () {
      return delProjectVersion(deleteIds);
    })
    .then(() => {
      tableRef.value?.getList();
      notifyProjectVersionChanged();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

/**
 * 跳转版本对比页，携带项目编号与待对比版本编号。
 * 项目详情页没有导航栏当前版本，改以点击的版本作为基准版本，并标记来源供对比页返回详情页。
 * @param {Object} row 当前行数据
 */
function handleDiff(row) {
  let versionId = props.embedded ? row.id : route.params.versionId;
  let projectId = props.embedded ? props.projectId : row.projectId;
  let compareVersion = row.id;
  if (route.path === "/basic/project/detail") {
    router.push({
      path: `/basic/project/detail/versionDiff`,
      query: {
        projectId: projectId,
        currentVersion: versionId,
        compareVersion: compareVersion,
      },
    });
  } else {
    router.push({
      path: `/om/${props.embedded ? row.id : versionId}/projectVersion/diff`,
      query: {
        projectId: projectId,
        ...(props.embedded
          ? { from: "projectDetail" }
          : { compareVersion: compareVersion }),
      },
    });
  }
}
</script>

<style scoped lang="scss">
.handle-svg-icon {
  /* 操作列图标固定 12*12 */
  width: 12px;
  height: 12px;
  margin-right: 4px;
  vertical-align: -0.125em;
  /* 跟随按钮文字颜色（含 hover / active） */
  fill: currentColor;
  color: inherit;
}

/* 对齐对象类型新增页的间隔：带描述提示的表单项底部留白，避免说明文字贴到下一字段。 */
.version-form :deep(.el-form-item.has-tip) {
  margin-bottom: 25px;
}

/* 内嵌详情页时去除容器边框与内边距，避免与详情卡片双层包裹。 */
.project-version-embedded {
  padding: 0;
  margin: 0;
  border: none;
  background: transparent;
  box-shadow: none;

  :deep(.qt-wrap) {
    padding: 0;
  }

  :deep(.el-table) {
    border: none;
  }
}
</style>

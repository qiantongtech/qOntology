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
  <div v-loading="loading" class="app-container enum-detail-page">
    <!-- 使用自由布局保留枚举专属字段；返回行为由本页接管，确保关闭详情后回到枚举列表。 -->
    <detail-info
      v-if="detail.enumId != null"
      :data="detail"
      :header="{
        className: 'clearfixs',
        idKey: 'enumId',
        nameKey: 'enumName',
        statusKey: 'status',
        statusOptions: enumStatusOptions,
        routerBack: false,
      }"
      :items="detailItems"
      mode="free"
      @back="handleReturn"
    />
    <el-empty
      v-if="!loading && detail.enumId == null"
      :description="emptyMessage"
    />
    <!-- 两个标签页分别校验列表权限，仅有业务数据类型权限时也允许查看关联列表。 -->
    <div
      v-if="
        detail.enumId != null &&
        (auth.hasPermi(permissions.data) || auth.hasPermi(permissions.dataType))
      "
      class="pagecont-bottom"
    >
      <el-tabs v-model="activeName">
        <el-tab-pane
          v-if="auth.hasPermi(permissions.data)"
          label="枚举数据"
          name="data"
        >
          <EnumData
            :key="detail.enumId"
            :enum-type="detail.enumType"
            @data-change="loadDataCount"
          />
        </el-tab-pane>
        <!-- 直接复用业务数据类型页面；首次切换时加载，并以内嵌模式管理当前枚举的关联业务数据类型。 -->
        <el-tab-pane
          v-if="auth.hasPermi(permissions.dataType)"
          label="业务数据类型"
          name="related"
          lazy
        >
          <BusinessDataTypes
            :key="detail.enumId"
            :enum-type="detail.enumType"
            embedded
          />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="BasicEnumDetail">
import { toEnumStatusOptions } from "@/utils/enumStatus";
import {
  computed,
  defineAsyncComponent,
  getCurrentInstance,
  onBeforeUnmount,
  ref,
  watch,
} from "vue";
import { useRoute } from "vue-router";
import { getType as getGlobalType } from "@/api/basic/enumeration/type";
import { listData as listGlobalData } from "@/api/basic/enumeration/data";
import auth from "@/plugins/auth";
import { useCreatorPhones } from "@/utils/useCreatorPhones";
import GlobalEnumData from "../data/index.vue";
import GlobalBusinessDataTypes from "@/views/basic/dataType/index.vue";

// 项目枚举复用相同详情布局，只切换接口、权限和项目版本范围。
import { useOntologyVersion } from "@/views/om/useOntologyVersion";
import { getType as getProjectType } from "@/api/om/enumeration/type";
import { listData as listProjectData } from "@/api/om/enumeration/data";

const props = defineProps({
  scope: { type: String, default: "global" },
});
const isProject = computed(() => props.scope === "project");
const { versionId } = useOntologyVersion();
const ProjectEnumData = defineAsyncComponent(() =>
  import("@/views/om/semantic/enum/data/index.vue")
);
const ProjectBusinessDataTypes = defineAsyncComponent(() =>
  import("@/views/om/semantic/dataType/index.vue")
);
const EnumData = computed(() =>
  isProject.value ? ProjectEnumData : GlobalEnumData
);
const BusinessDataTypes = computed(() =>
  isProject.value ? ProjectBusinessDataTypes : GlobalBusinessDataTypes
);
const permissions = computed(() => ({
  data: `${isProject.value ? "om" : "basic"}:enumeration:data:list`,
  dataType: `${isProject.value ? "om" : "basic"}:dataType:datatype:list`,
}));
function getType(enumId) {
  return isProject.value ? getProjectType(enumId) : getGlobalType(enumId);
}
function listData(params) {
  return isProject.value
    ? listProjectData({ ...params, versionId: versionId.value })
    : listGlobalData(params);
}

const { proxy } = getCurrentInstance();
const { project_status } = proxy.useDict("project_status");
const enumStatusOptions = computed(() =>
  toEnumStatusOptions(project_status.value)
);
const route = useRoute();
const { creatorPhones } = useCreatorPhones();
const detail = ref({});
const loading = ref(false);
const activeName = ref("data");
const emptyMessage = ref("枚举类型已不存在");
// 自由布局完整声明概要字段，避免通用组件默认追加与枚举无关的描述字段。
const detailItems = computed(() => [
  { label: "枚举名称", key: "enumName" },
  { label: "枚举类型", key: "enumType" },
  { label: "枚举数据数", key: "enumDataCount" },
  {
    label: "描述",
    key: "description",
    span: 24,
    className: "mt2 mb2",
    formatter: (value) => value?.trim() || "-",
  },
  { label: "创建人", key: "createBy", formatter: formatCreator },
  {
    label: "创建时间",
    key: "createTime",
    type: "time",
    formatter: (d) => proxy.parseTime(d.createTime, "{y}-{m}-{d} {h}:{i}"),
  },
  {
    label: "更新时间",
    key: "updateTime",
    type: "time",
    formatter: (d) => proxy.parseTime(d.updateTime, "{y}-{m}-{d} {h}:{i}"),
  },
]);
/** 复用用户电话关联结果，创建人与联系电话用斜杠分隔，未维护电话时仅显示姓名。 */
function formatCreator(name, record) {
  const phone = creatorPhones.value[record.creatorId];
  return phone ? `${name || "-"} / ${phone}` : name || "-";
}

// 详情与数量分别记录请求版本；数量请求还需校验详情版本，防止切换枚举后旧响应回写。
let requestVersion = 0;
let countRequest = 0;

/** 跟随路由重新加载枚举详情，清空旧数据并选择当前用户可访问的标签页。 */
watch(
  () => [route.params.enumId, isProject.value ? versionId.value : undefined],
  async ([enumId]) => {
    const request = ++requestVersion;
    detail.value = {};
    activeName.value = auth.hasPermi(permissions.value.data)
      ? "data"
      : "related";
    emptyMessage.value = "枚举类型已不存在";
    loading.value = false;
    if (!enumId || (isProject.value && !versionId.value)) return;
    loading.value = true;
    try {
      const response = await getType(enumId);
      // 仅采纳当前枚举的最新详情响应，忽略切换前仍未完成的请求。
      if (request !== requestVersion) return;
      if (
        isProject.value &&
        response.data &&
        String(response.data.versionId) !== String(versionId.value)
      ) {
        emptyMessage.value = "枚举不属于当前项目版本";
        return;
      }
      detail.value = response.data || {};
      loadDataCount();
    } catch {
      if (request === requestVersion)
        emptyMessage.value = "详情加载失败，请刷新重试";
    } finally {
      if (request === requestVersion) loading.value = false;
    }
  },
  { immediate: true }
);

// 同一枚举只变更路由页签参数时也切回首个页签，无需重新请求枚举详情。
watch(
  () => route.query.tab,
  (tab) => {
    if (tab === "data" && auth.hasPermi(permissions.value.data))
      activeName.value = "data";
  },
  { immediate: true }
);

/** 查询当前枚举的全部数据条数；首次加载和数据增删改成功后调用，不使用表格筛选总数。 */
async function loadDataCount() {
  const request = ++countRequest;
  const version = requestVersion;
  // 缺少关联键或列表权限时不请求数据接口，避免无效查询及权限错误。
  if (!detail.value.enumType || !auth.hasPermi(permissions.value.data)) return;
  try {
    // 单独查询未筛选的总数，避免标签或状态筛选影响详情概要。
    const response = await listData({
      enumType: detail.value.enumType,
      pageNum: 1,
      pageSize: 1,
    });
    // 同时校验数量请求与详情请求，防止旧计数覆盖新枚举或更新后的计数。
    if (request !== countRequest || version !== requestVersion) return;
    detail.value.enumDataCount = response.data.total;
  } catch {
    // 查询失败时显示占位符，避免将未知数量误显示为零或保留失效的旧计数。
    if (request === countRequest && version === requestVersion)
      detail.value.enumDataCount = undefined;
  }
}

// 离开详情后使所有在途请求失效，避免销毁后继续回写页面状态。
onBeforeUnmount(() => {
  ++requestVersion;
  ++countRequest;
});

/** 关闭当前详情页签，并返回固定的枚举列表入口。 */
function handleReturn() {
  proxy.$tab.closeOpenPage({
    path: isProject.value
      ? `/om/${versionId.value}/semantic/omEnum`
      : "/basic/basicEnum",
  });
}
</script>

<style lang="scss" scoped>
// 两个页签共用详情容器的内边距，搜索栏与操作栏、表格保持左对齐。
.enum-detail-page :deep(.qt-wrap--search) {
  padding: 0;
}
</style>

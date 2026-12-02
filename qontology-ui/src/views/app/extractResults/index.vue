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
  <div class="app-container" ref="appContainer" v-loading="loading">
    <div class="head-title">
      <div class="name">{{ taskInfo.name }}</div>
      <div class="btns">
        <el-button icon="Back" @click="handleBack">返回</el-button>
        <el-button
          v-if="!releaseStatus"
          :disabled="graphData.entities.length === 0"
          icon="Upload"
          type="primary"
          @click="handleRelease"
        >
          发布
        </el-button>
        <el-button
          v-else
          :disabled="graphData.entities.length === 0"
          icon="Upload"
          type="primary"
          @click="handleCancelRelease"
        >
          取消发布
        </el-button>
      </div>
    </div>
    <graph
      embedded
      :task-info-source="taskInfo"
      :graph-data-source="graphData"
      :release-status-source="releaseStatus"
      :text-list-source="textList"
      :doc-list-source="docList"
      @refresh="getExtractionResult"
    />
  </div>
</template>

<script setup name="AppExtractResults">
import { ref, computed, onMounted, getCurrentInstance } from "vue";
import { useRoute } from "vue-router";
import Graph from "@/views/app/graph/graph/index.vue";
import { getGraph } from "@/api/app/graph";
import {
  strutReleaseByTaskId,
  strutCancelReleaseByTaskId,
} from "@/api/app/structTask";
import {
  cancelReleaseUnstructTask,
  getUnstructTaskTextList,
  releaseUnstructTask,
} from "@/api/app/unstructTask";

const { proxy } = getCurrentInstance();
const route = useRoute();

const loading = ref(false);
const releaseStatus = ref(false);
const graphData = ref({ entities: [], relationships: [] });
const textList = ref([]);
const docList = ref([]);
const isStructured = computed(() => String(route.query.pageType) === "1");
const taskInfo = ref({
  id: Number(route.query.id),
  name: route.query.name,
  pageType: route.query.pageType,
  pageNum: route.query.pageNum,
  pageSize: route.query.pageSize,
});

/** 查询结构化或非结构化抽取结果及其关联内容。 */
async function getExtractionResult() {
  const taskId = taskInfo.value.id;
  const pageType = taskInfo.value.pageType;
  loading.value = true;
  try {
    const graphResponse = await getGraph({
      entityType: pageType,
      entityId: taskId,
    });
    graphData.value = {
      entities: graphResponse.data?.entities || [],
      relationships: graphResponse.data?.relationships || [],
    };
    releaseStatus.value = graphData.value.entities.some(
      (entity) => entity.releaseStatus === 1
    );

    if (isStructured.value) {
      textList.value = [];
      docList.value = [];
      return;
    }
    const textResponse = await getUnstructTaskTextList({
      taskId,
    });
    textList.value = textResponse.data?.textListByTaskId || [];
    docList.value = (textResponse.data?.docListByTaskId || []).map(
      (document) => ({
        ...document,
        name: document.fileName,
        path: document.filePath,
      })
    );
  } finally {
    loading.value = false;
  }
}

/** 关闭当前页签并返回当前类型的抽取任务列表。 */
function handleBack() {
  proxy.$tab.closeOpenPage({
    path: isStructured.value ? "/app/graph/structTask" : "/app/graph/unstructTask",
    query: {
      pageNum: taskInfo.value.pageNum,
      pageSize: taskInfo.value.pageSize,
    },
  });
}

/** 发布当前结构化或非结构化抽取结果。 */
function handleRelease() {
  proxy.$modal.confirm("是否确认发布？").then(() => {
    const request = isStructured.value
      ? strutReleaseByTaskId({ taskId: taskInfo.value.id })
      : releaseUnstructTask(taskInfo.value.id);
    request.then((response) => {
      if (response && response.code === 200) {
        releaseStatus.value = true;
        proxy.$modal.msgSuccess("发布成功");
      }
    });
  });
}

/** 取消发布当前结构化或非结构化抽取结果。 */
function handleCancelRelease() {
  proxy.$modal.confirm("是否确认取消发布？").then(() => {
    const request = isStructured.value
      ? strutCancelReleaseByTaskId({ taskId: taskInfo.value.id })
      : cancelReleaseUnstructTask(taskInfo.value.id);
    request.then((response) => {
      if (response && response.code === 200) {
        releaseStatus.value = false;
        proxy.$modal.msgSuccess("取消发布成功");
      }
    });
  });
}

onMounted(getExtractionResult);
</script>

<style scoped lang="scss">
.app-container {
  .head-title {
    height: 46px;
    background: #fff;
    padding: 0 15px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-shrink: 0;

    .name {
      font-family: PingFang SC;
      font-size: 16px;
      display: flex;
      align-items: center;

      &::before {
        content: "";
        display: inline-block;
        background: var(--qt-primary, #2666fb);
        width: 6px;
        height: 16px;
        border-radius: 2px;
        margin-right: 10px;
      }
    }

    .btns {
      float: right;

      .el-button {
        height: 28px;
      }
    }
  }
}
</style>

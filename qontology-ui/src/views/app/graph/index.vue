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
  <div class="app-container">
    <guide-tip tip-id="kg/graphExploration" />
    <div class="graph-exploration__content">
      <div class="page-tabs">
        <el-tabs v-model="pageAct" @tab-click="tabsClick">
          <el-tab-pane label="常规视图" name="General"> </el-tab-pane>
          <el-tab-pane label="关系视图" name="Relation"> </el-tab-pane>
          <el-tab-pane label="时序视图" name="TimeLine"> </el-tab-pane>
          <el-tab-pane label="表格视图" name="Table"> </el-tab-pane>
        </el-tabs>
      </div>
      <graph ref="graph" v-if="pageAct === 'General'" />
      <relation-view ref="relationView" v-if="pageAct === 'Relation'" />
      <time-line-view ref="timeLineView" v-if="pageAct === 'TimeLine'" />
      <table-view ref="tableView" v-if="pageAct === 'Table'" />
    </div>
  </div>
</template>
<script setup name="ExploreIndex">
import Graph from './graph/index.vue';
import RelationView from './relation/index.vue';
import TableView from './table/index.vue';
import TimeLineView from './timeLine/index.vue';
import {useRoute, useRouter} from "vue-router";
const router = useRouter();
const route = useRoute();
const pageAct = ref('');
const tabsClick = (tab) => {
  router.push({
    name: tab.paneName
  });
};
watch(
    () => route.name,
    (val) => {
      pageAct.value = val;
    },
    {
      immediate: true
    }
);
</script>
<style lang="scss" scoped>
.app-container {
  display: flex;
  flex-direction: column;
  .graph-exploration__content {
    flex: 1;
    border-radius: 2px;
    :deep(.page-tabs) {
      background: var(--qt-surface-background);
      .el-tabs--top .el-tabs__item.is-top:nth-child(2) {
        padding-left: 36px;
      }
      .el-tabs__nav-wrap:after {
        height: 1px;
        background-color: var(--qt-graph-divider);
      }
      .el-tabs__item {
        height: 50px;
      }
      .el-tabs__item:hover,
      .el-tabs__item.is-active,
      .el-tabs__active-bar {
        color: var(--qt-element-fixed-primary);
      }
      .el-tabs__header {
        margin: 0;
      }
      .el-tab-pane {
        padding: 0 0;
      }
    }
    :deep(.view-form) {
      margin-bottom: var(--qt-space-4);
      padding: var(--qt-space-4) var(--qt-space-4) 0;
      background-color: var(--qt-surface-background);
    }
    :deep(.view-main) {
      padding: var(--qt-space-5);
      background-color: var(--qt-surface-background);
    }
  }
}
</style>

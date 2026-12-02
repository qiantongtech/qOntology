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
  <el-dialog
    v-model="open"
    width="800px"
    draggable
    @close="handleClose"
    destroy-on-close
  >
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ title }}
      </span>
    </template>
    <el-form
      ref="handleRef"
      :model="form"
      :rules="rules"
      label-width="80px"
      @submit.prevent
    >
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="实体" prop="tableData">
            <template #label> 实体 </template>
            <el-button type="primary" class="mb15" @click="addItem" plain
              >新增实体</el-button
            >
            <qt-table
              v-bind="editTableStore"
              ref="editTableRef"
              class="graph-edit-table"
            >
              <template #name="scope">
                <el-input
                  v-model="scope.row.name"
                  type="text"
                  placeholder="请填写名称"
                />
              </template>
              <template #description="scope">
                <el-input
                  v-model="scope.row.description"
                  autosize
                  type="textarea"
                  placeholder="请填写描述"
                />
              </template>
              <!-- 操作列 -->
              <template #actions="scope">
                <el-button
                  type="danger"
                  @click="deleteItem(scope.$index, scope.row)"
                  plain
                  >删除
                </el-button>
              </template>
            </qt-table>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="submitForm">提交</el-button>
        <el-button @click="handleClose">取 消</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="AddEntity">
import {
  ref,
  reactive,
  computed,
  toRefs,
  getCurrentInstance,
  watch,
  nextTick,
} from "vue";
import { useRoute } from "vue-router";
import { addNode, deleteNodeByIds } from "@/api/app/graph";

const { proxy } = getCurrentInstance();

// eslint-disable-next-line vue/valid-define-emits
const emit = defineEmits();
const route = useRoute();

const props = defineProps({
  title: {
    type: String,
    default: "实体",
  },
  graphId: {
    default: {},
  },
});
const open = ref(false);
const title = computed(() => props.title);
const graphId = computed(() => props.graphId.id);
const itemData = () => {
  const entityType = Number(props.graphId.pageType);
  const baseData = {
    name: "",
    description: "",
    entityType: entityType,
    workspaceId: 0,
    graphId: Number(route.params.kgId) || null,
  };
  if ([1, 2].includes(entityType)) {
    baseData.taskId = graphId.value;
  } else if (entityType === 3) {
    baseData.graphId = graphId.value;
  }
  return baseData;
};
const openDialog = (row) => {
  reset();
  let data = row.map((item) => {
    const baseData = {
      id: item.id,
      name: item.name,
      description: item.description,
      entityType: item.entityType,
      workspaceId: 0,
      graphId: item.graphId,
    };
    if ([1, 2].includes(item.entityType)) {
      baseData.taskId = graphId.value;
    } else if (item.entityType === 3) {
      baseData.graphId = graphId.value;
    }
    return baseData;
  });
  open.value = true;
  if (data.length > 0) {
    form.value = {
      tableData: [...data],
    };
  } else {
    form.value = {
      tableData: [itemData()],
    };
  }
};
// 表单重置
function reset() {
  ids.value = [];
  form.value = {
    tableData: [itemData()],
  };
  proxy.resetForm("handleRef");
}

function handleClose() {
  reset();
  open.value = false;
}

const data = reactive({
  form: {
    tableData: [],
  },
  rules: {
    tableData: [{ required: true, message: "实体不能为空", trigger: "blur" }],
  },
});

const { form, rules } = toRefs(data);
const editTableRef = ref();
const editTableStore = reactive({
  config: { notPagination: true, table: { stripe: true } },
  columns: [
    { label: "实体名称", slot: "name", minWidth: 180 },
    { label: "描述", slot: "description", minWidth: 180 },
    { label: "操作", slot: "actions", minWidth: 70 },
  ],
  func: () => Promise.resolve({ data: form.value.tableData }),
});
watch(
  () => [form.value.tableData, form.value.tableData.length],
  () => nextTick(() => editTableRef.value?.getList())
);

/** 提交按钮 */
function submitForm() {
  proxy.$refs["handleRef"].validate(async (valid) => {
    if (valid) {
      if (!form.value.tableData[0].name) {
        form.value.tableData = [];
      }
      if (ids.value.length > 0) {
        await deleteNodeByIds(ids.value);
      }
      const addRes = await addNode(form.value.tableData);
      if (addRes.code == 200) {
        proxy.$modal.msgSuccess("提交成功");
        emit("handleRefresh");
        handleClose();
      }
    }
  });
}
const ids = ref([]);
// 删除操作
const deleteItem = (index, row) => {
  if (row.id) {
    proxy.$modal
      .confirm(`是否确认删除实体为【${row.name}】的数据项？`)
      .then(() => {
        // 使用 splice 方法根据索引删除数据
        form.value.tableData.splice(index, 1);
        ids.value.push(row.id);
        // 最后一条清空不删掉
        form.value.tableData.length == 0 &&
          form.value.tableData.push(itemData());
      })
      .catch(() => {});
  } else {
    // 使用 splice 方法根据索引删除数据
    form.value.tableData.splice(index, 1);
    // 最后一条清空不删掉
    form.value.tableData.length == 0 && form.value.tableData.push(itemData());
  }
};

const addItem = () => {
  form.value.tableData.push(itemData());
};

const refreshData = (newRowData) => {
  // 接收最新数据，重新初始化表单
  let data = newRowData.map((item) => {
    const baseData = {
      id: item.id,
      name: item.name,
      description: item.description,
      entityType: item.entityType,
      workspaceId: 0,
      graphId: item.graphId,
    };
    if ([1, 2].includes(item.entityType)) {
      baseData.taskId = graphId.value;
    } else if (item.entityType === 3) {
      baseData.graphId = graphId.value;
    }
    return baseData;
  });
  // 更新表单数据，表格自动渲染
  form.value = {
    tableData: data.length ? [...data] : [itemData()],
  };
};

defineExpose({ openDialog, refreshData });
</script>

<style scoped lang="scss">
.graph-edit-table {
  width: 100%;
}
</style>

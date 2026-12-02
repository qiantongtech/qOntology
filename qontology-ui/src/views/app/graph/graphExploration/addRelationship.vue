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
          <el-form-item label="实体关系" prop="tableData">
            <template #label> 实体关系 </template>
            <el-button
              type="primary"
              class="graph-edit-add"
              @click="addItem"
              plain
              >新增实体关系</el-button
            >
            <qt-table
              v-bind="editTableStore"
              ref="editTableRef"
              class="graph-edit-table"
            >
              <template #entityName1="scope">
                <el-input
                  v-model="scope.row.entityName1"
                  readonly
                  @click="openEntity(scope.row, 'pre')"
                  type="text"
                  placeholder="请选择实体名称"
                />
              </template>
              <template #relationshipType="scope">
                <el-input
                  v-model="scope.row.relationshipType"
                  type="text"
                  placeholder="请填写名称"
                />
              </template>
              <template #entityName2="scope">
                <el-input
                  v-model="scope.row.entityName2"
                  readonly
                  @click="openEntity(scope.row, 'post')"
                  type="text"
                  placeholder="请选择实体名称"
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
  <EntitySingle
    ref="entitySingle"
    :graphId="graphId"
    @confirm="confirm"
  ></EntitySingle>
</template>

<script setup name="AddRelationship">
import { watch, nextTick } from "vue";
import EntitySingle from "./selection/entitySingle.vue";
import { addTripletRel, deleteRelationshipsByIds } from "@/api/app/graph";

const { proxy } = getCurrentInstance();

// eslint-disable-next-line vue/valid-define-emits
const emit = defineEmits();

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
const graphId = computed(() => props.graphId);
const itemData = () => {
  return {
    entityId1: null,
    entityName1: null,
    relationshipType: null,
    entityId2: null,
    entityName2: null,
  };
};
const openDialog = (row) => {
  let data = row.map((item) => {
    return {
      id: item.id.replace(/edge/g, ""),
      entityId1: item.startId,
      entityName1: item.startName,
      relationshipType: item.relationType,
      entityId2: item.endId,
      entityName2: item.endName,
    };
  });
  reset();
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
    tableData: [],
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
    { label: "实体名称1", slot: "entityName1", minWidth: 180 },
    { label: "关系名称", slot: "relationshipType", minWidth: 180 },
    { label: "实体名称2", slot: "entityName2", minWidth: 180 },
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
      if (
        form.value.tableData[0].entityId1 == null ||
        form.value.tableData[0].entityId1 == undefined
      ) {
        form.value.tableData = [];
      }
      if (ids.value.length > 0) {
        await deleteRelationshipsByIds(ids.value);
      }
      const addRes = await addTripletRel(form.value.tableData);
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
    // 使用 splice 方法根据索引删除数据
    proxy.$modal
      .confirm(`是否确认删除当前三元组？`)
      .then(() => {
        form.value.tableData.splice(index, 1);
        row.id && ids.value.push(row.id);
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

let selectData = null;
let selectType = null;
const openEntity = (data, type) => {
  proxy.$refs["entitySingle"].open();
  selectData = data;
  selectType = type;
};

const confirm = (data) => {
  if (selectType === "pre") {
    selectData.entityId1 = data.id;
    selectData.entityName1 = data.name;
  } else {
    selectData.entityId2 = data.id;
    selectData.entityName2 = data.name;
  }
};
defineExpose({ openDialog });
</script>

<style scoped lang="scss">
.graph-edit-add {
  margin-bottom: 15px;
}

.graph-edit-table {
  width: 100%;
}
</style>

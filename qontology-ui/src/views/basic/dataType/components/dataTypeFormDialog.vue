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
    v-model="dialogVisible"
    :title="title"
    width="800px"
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
      title="定义可复用的业务数据类型，统一基础类型、取值约束及格式规则，为本体属性建模提供标准化的数据定义。"
      type="hint"
      class="mb15"
      allow-wrap
    />
    <!-- 类型切换会改变动态规则，仅更新配置字段，不因规则变化自动校验整张表单。 -->
    <el-form
      ref="formRef"
      :model="localForm"
      :rules="formRules"
      :validate-on-rule-change="false"
      :disabled="saving"
      label-width="110px"
      class="column-form"
      @submit.prevent="submitForm"
    >
      <qt-form-item label="业务数据名称" prop="name" class="row-full">
        <el-input
          v-model="localForm.name"
          :maxlength="128"
          placeholder="请输入业务数据名称"
        />
      </qt-form-item>
      <qt-form-item label="业务数据类型" prop="dataType" class="row-full">
        <!-- 类型选择只切换配置区，不触发选择框校验；点击确定时统一校验。 -->
        <el-select
          v-model="localForm.dataType"
          :validate-event="false"
          :disabled="fixedEnumType !== undefined"
          placeholder="请选择数据类型"
        >
          <el-option
            v-for="item in dataTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </qt-form-item>

      <template v-if="localForm.dataType === DATA_TYPE.TEXT">
        <qt-form-item
          label="格式校验"
          prop="validationType"
          class="row-full"
          :tip="
            showFieldTips
              ? '为文本类型选择内置校验规则或自定义正则，控制取值格式。'
              : undefined
          "
        >
          <el-select
            v-model="localForm.validationType"
            placeholder="请选择格式校验"
          >
            <el-option
              v-for="item in validationOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </qt-form-item>
        <qt-form-item
          label="最小长度"
          prop="minLength"
          class="row-full"
          :tip="
            showFieldTips
              ? '不填写最小长度时，表示不设置字符长度下限。'
              : undefined
          "
        >
          <el-input-number
            v-model="localForm.minLength"
            :min="0"
            :max="2147483647"
            :precision="0"
            placeholder="不限制"
            controls-position="right"
          />
        </qt-form-item>
        <qt-form-item
          label="最大长度"
          prop="maxLength"
          class="row-full"
          :tip="
            showFieldTips
              ? '不填写最大长度时，表示业务层不设置字符长度上限，实际存储仍受数据源限制。'
              : undefined
          "
        >
          <el-input-number
            v-model="localForm.maxLength"
            :min="0"
            :max="2147483647"
            :precision="0"
            placeholder="不限制"
            controls-position="right"
          />
        </qt-form-item>
        <qt-form-item
          v-if="localForm.validationType === 'CUSTOM'"
          label="正则表达式"
          prop="validationPattern"
          class="row-full"
          :tip="
            showFieldTips
              ? '使用兼容 JavaScript 的正则表达式，具体落地应与后端校验引擎一致。'
              : undefined
          "
        >
          <el-input
            v-model="localForm.validationPattern"
            :maxlength="256"
            placeholder="请输入正则表达式，如 ^[A-Za-z]+$（不含两侧 /）"
          />
        </qt-form-item>
      </template>

      <qt-form-item
        v-if="localForm.dataType === DATA_TYPE.DECIMAL"
        label="总精度"
        prop="allPlaces"
        class="row-full"
        :tip="
          showFieldTips
            ? '数值类型的总位数，需为正整数且不小于小数位数。'
            : undefined
        "
      >
        <el-input-number
          v-model="localForm.allPlaces"
          :min="1"
          :max="2147483647"
          :precision="0"
          controls-position="right"
        />
      </qt-form-item>
      <qt-form-item
        v-if="localForm.dataType === DATA_TYPE.DECIMAL"
        label="小数位数"
        prop="decimalPlaces"
        class="row-full"
        :tip="
          showFieldTips ? '数值类型保留的小数位数，不能超过总精度。' : undefined
        "
      >
        <el-input-number
          v-model="localForm.decimalPlaces"
          :min="0"
          :max="2147483647"
          :precision="0"
          controls-position="right"
        />
      </qt-form-item>
      <!-- 整数与小数共用数值范围；整数只允许整数边界，小数保留输入的小数边界。 -->
      <template v-if="isNumeric">
        <qt-form-item
          label="最小值"
          prop="minLength"
          class="row-full"
          :tip="showFieldTips ? '不填写表示不限制取值下限。' : undefined"
        >
          <el-input-number
            v-model="localForm.minLength"
            :precision="
              localForm.dataType === DATA_TYPE.INTEGER ? 0 : undefined
            "
            controls-position="right"
            placeholder="不限制"
          />
        </qt-form-item>
        <qt-form-item
          label="最大值"
          prop="maxLength"
          class="row-full"
          :tip="showFieldTips ? '不填写表示不限制取值上限。' : undefined"
        >
          <el-input-number
            v-model="localForm.maxLength"
            :precision="
              localForm.dataType === DATA_TYPE.INTEGER ? 0 : undefined
            "
            controls-position="right"
            placeholder="不限制"
          />
        </qt-form-item>
      </template>
      <qt-form-item
        v-if="isNumeric"
        label="单位"
        prop="unit"
        class="row-full"
        :tip="
          showFieldTips
            ? '填写数值的计量单位，例如元、千克，用于展示与说明。'
            : undefined
        "
      >
        <el-input
          v-model="localForm.unit"
          :maxlength="32"
          placeholder="请输入单位"
        />
      </qt-form-item>
      <!-- 布尔文案默认“是／否”，允许按业务语义修改，并随表单快照提交。 -->
      <template v-if="localForm.dataType === DATA_TYPE.BOOLEAN">
        <qt-form-item
          label="true 对应文案"
          class="row-full"
          :tip="
            showFieldTips
              ? '布尔类型 true 值展示的业务文案，默认为“是”。'
              : undefined
          "
        >
          <el-input
            v-model="localForm.trueLabel"
            placeholder="请输入 true 对应文案"
          />
        </qt-form-item>
        <qt-form-item
          label="false 对应文案"
          class="row-full"
          :tip="
            showFieldTips
              ? '请为两种状态提供明确且相互区分的业务名称。'
              : undefined
          "
        >
          <el-input
            v-model="localForm.falseLabel"
            placeholder="请输入 false 对应文案"
          />
        </qt-form-item>
      </template>
      <template v-if="localForm.dataType === DATA_TYPE.DATE">
        <qt-form-item
          label="展示格式"
          prop="format"
          class="row-full"
          :tip="
            showFieldTips
              ? '日期类型在前端展示时使用的格式，存储仍为标准日期。'
              : undefined
          "
        >
          <el-select v-model="localForm.format" placeholder="请选择展示格式">
            <el-option
              v-for="format in dateFormats"
              :key="format"
              :label="format"
              :value="format"
            />
          </el-select>
        </qt-form-item>
        <qt-form-item
          label="最早日期"
          prop="earliestTime"
          class="row-full"
          :tip="
            showFieldTips ? '选填；用于约束允许录入的最早日期。' : undefined
          "
        >
          <el-date-picker
            v-model="localForm.earliestTime"
            type="date"
            :format="localForm.format"
            value-format="YYYY-MM-DD"
            :disabled-date="disableEarliestTime"
            clearable
            placeholder="不限制"
          />
        </qt-form-item>
        <qt-form-item
          label="最晚日期"
          prop="latestTime"
          class="row-full"
          :tip="
            showFieldTips ? '选填；用于约束允许录入的日期范围。' : undefined
          "
        >
          <el-date-picker
            v-model="localForm.latestTime"
            type="date"
            :format="localForm.format"
            value-format="YYYY-MM-DD"
            :disabled-date="disableLatestTime"
            clearable
            placeholder="不限制"
          />
        </qt-form-item>
      </template>
      <template v-if="localForm.dataType === DATA_TYPE.ENUM">
        <slot name="enum-source" :form="localForm" />
        <slot name="enum-selector" :form="localForm">
          <qt-form-item
            label="枚举类型"
            prop="enumType"
            class="row-full"
            :tip="
              showFieldTips
                ? '仅允许引用已存在的枚举定义；枚举值在“枚举管理”中维护。'
                : undefined
            "
          >
            <el-select
              v-model="localForm.enumType"
              :disabled="fixedEnumType !== undefined"
              placeholder="请选择枚举类型"
              filterable
            >
              <el-option
                v-for="item in enumOptions"
                :key="item.enumType"
                :label="item.enumName"
                :value="item.enumType"
              />
            </el-select>
          </qt-form-item>
        </slot>
      </template>
      <!-- 描述字段前的扩展插槽，供父页面注入状态等表单项；form 与提交快照同源。 -->
      <slot name="before-description" :form="localForm" />
      <qt-form-item label="描述" prop="description" class="row-full">
        <el-input
          v-model="localForm.description"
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
        <el-button
          :size="footerButtonSize"
          :disabled="saving"
          @click="handleCancel"
          >取 消</el-button
        >
        <el-button
          type="primary"
          :size="footerButtonSize"
          :loading="saving"
          :disabled="validating"
          @click="submitForm"
          >确 定
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="DataTypeFormDialog">
import { computed, nextTick, ref, watch } from "vue";

/** 业务数据类型编辑组件：管理本地草稿与类型配置，校验后由父页面保存并刷新列表。 */
const props = defineProps({
  showFieldTips: { type: Boolean, default: true },
  footerButtonSize: { type: String, default: "mini" },
  open: { type: Boolean, required: true },
  title: { type: String, required: true },
  form: { type: Object, required: true },
  rules: { type: Object, required: true },
  dataTypeOptions: { type: Array, default: () => [] },
  enumOptions: { type: Array, default: () => [] },
  fixedEnumType: { type: String, default: undefined },
  saving: { type: Boolean, default: false },
  appendTo: { type: [String, Object], default: undefined },
});
const emit = defineEmits(["update:open", "cancel", "submit"]);
const formRef = ref();
const validating = ref(false);
const DATA_TYPE = {
  TEXT: "0",
  INTEGER: "1",
  DECIMAL: "2",
  BOOLEAN: "3",
  DATE: "4",
  ENUM: "5",
};

/** 初始化每种类型现有的配置字段，防止新建时残留上次编辑内容。 */
function createEmptyForm() {
  return {
    id: null,
    name: null,
    // 新增默认文本类型，父页面传入的编辑数据或固定枚举类型会覆盖该初值。
    dataType: DATA_TYPE.TEXT,
    description: null,
    unit: null,
    decimalPlaces: 2,
    allPlaces: 10,
    trueLabel: "是",
    falseLabel: "否",
    earliestTime: null,
    latestTime: null,
    format: "YYYY-MM-DD",
    enumType: null,
    minLength: null,
    maxLength: null,
    validationType: "NONE",
    validationPattern: null,
    exampleValue: null,
  };
}

const localForm = ref(createEmptyForm());
const isNumeric = computed(() =>
  [DATA_TYPE.INTEGER, DATA_TYPE.DECIMAL].includes(localForm.value.dataType)
);
// 格式选项保留独立编码，预设规则只需选择类型，自定义规则才需要填写表达式。
const validationOptions = [
  { label: "无校验", value: "NONE" },
  { label: "手机号码", value: "PHONE" },
  { label: "身份证号", value: "ID_CARD" },
  { label: "电子邮箱", value: "EMAIL" },
  { label: "URL地址", value: "URL" },
  { label: "自定义正则表达式", value: "CUSTOM" },
];

// 展示格式与存储格式分离，日期边界始终提交 YYYY-MM-DD，切换展示格式不改变日期值。
const dateFormats = ["YYYY-MM-DD", "YYYY/MM/DD", "YYYY年MM月DD日"];

/** 检查数值上下限：可不填，整数类型不允许小数，两个边界均填写时必须有序。 */
function validateValueRange(_rule, value, callback) {
  if (
    value != null &&
    (!Number.isFinite(value) ||
      (localForm.value.dataType === DATA_TYPE.INTEGER &&
        !Number.isInteger(value)))
  ) {
    return callback(
      new Error(
        localForm.value.dataType === DATA_TYPE.INTEGER
          ? "请输入整数"
          : "请输入有效数值"
      )
    );
  }
  const { minLength, maxLength } = localForm.value;
  callback(
    minLength != null && maxLength != null && minLength > maxLength
      ? new Error("最小值不能大于最大值")
      : undefined
  );
}

/** 总精度包含整数与小数部分，小数位数必须为非负整数且不能超过总精度。 */
function validatePrecision(_rule, _value, callback) {
  const { allPlaces, decimalPlaces } = localForm.value;
  if (!Number.isInteger(allPlaces) || allPlaces < 1 || allPlaces > 2147483647) {
    return callback(new Error("总精度必须为正整数"));
  }
  if (!Number.isInteger(decimalPlaces) || decimalPlaces < 0)
    return callback(new Error("小数位数必须为非负整数"));
  callback(
    decimalPlaces > allPlaces ? new Error("小数位数不能大于总精度") : undefined
  );
}

/** 日期选择器固定输出 ISO 日期字符串，可直接比较先后；留空表示不限制。 */
function validateDateRange(_rule, _value, callback) {
  const { earliestTime, latestTime } = localForm.value;
  callback(
    earliestTime && latestTime && earliestTime > latestTime
      ? new Error("最早日期不能晚于最晚日期")
      : undefined
  );
}

/** 按本地日历日期生成比较键，避免使用 UTC 解析导致日期边界偏移。 */
function dateKey(date) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(
    2,
    "0"
  )}-${String(date.getDate()).padStart(2, "0")}`;
}

/** 禁止选择晚于已设最晚日期的起始日期，相等日期允许选择。 */
function disableEarliestTime(date) {
  return Boolean(
    localForm.value.latestTime && dateKey(date) > localForm.value.latestTime
  );
}

/** 禁止选择早于已设最早日期的结束日期，相等日期允许选择。 */
function disableLatestTime(date) {
  return Boolean(
    localForm.value.earliestTime && dateKey(date) < localForm.value.earliestTime
  );
}

/** 检查长度为非负整数，并同时检查上下限，空值表示不限制。 */
function validateLength(_rule, value, callback) {
  if (
    value != null &&
    (!Number.isInteger(value) || value < 0 || value > 2147483647)
  ) {
    callback(new Error("长度必须为非负整数"));
    return;
  }
  const { minLength, maxLength } = localForm.value;
  callback(
    minLength != null && maxLength != null && minLength > maxLength
      ? new Error("最小长度不能大于最大长度")
      : undefined
  );
}

/** 自定义正则必填并校验语法，其他格式不使用正则输入框。 */
function validatePattern(_rule, value, callback) {
  if (localForm.value.validationType !== "CUSTOM") return callback();
  if (!value || !value.trim()) return callback(new Error("请输入正则表达式"));
  try {
    new RegExp(value);
    callback();
  } catch {
    callback(new Error("正则表达式语法不正确"));
  }
}

// 仅添加当前数据类型的配置校验，隐藏类型的约束不会阻止当前表单提交。
const formRules = computed(() => ({
  ...props.rules,
  ...(localForm.value.dataType === DATA_TYPE.TEXT
    ? {
        minLength: [{ validator: validateLength, trigger: "change" }],
        maxLength: [{ validator: validateLength, trigger: "change" }],
        validationType: [
          { required: true, message: "请选择格式校验", trigger: "change" },
        ],
        validationPattern: [
          {
            required: localForm.value.validationType === "CUSTOM",
            validator: validatePattern,
            trigger: "blur",
          },
        ],
      }
    : {}),
  ...(isNumeric.value
    ? {
        minLength: [{ validator: validateValueRange, trigger: "change" }],
        maxLength: [{ validator: validateValueRange, trigger: "change" }],
      }
    : {}),
  ...(localForm.value.dataType === DATA_TYPE.DECIMAL
    ? {
        allPlaces: [
          { required: true, validator: validatePrecision, trigger: "change" },
        ],
        decimalPlaces: [
          { required: true, validator: validatePrecision, trigger: "change" },
        ],
      }
    : {}),
  ...(localForm.value.dataType === DATA_TYPE.DATE
    ? {
        format: [
          { required: true, message: "请选择展示格式", trigger: "change" },
        ],
        earliestTime: [{ validator: validateDateRange, trigger: "change" }],
        latestTime: [{ validator: validateDateRange, trigger: "change" }],
      }
    : {}),
}));

const dialogVisible = computed({
  get: () => props.open,
  set: (value) => {
    if (!props.saving) emit("update:open", value);
  },
});

/** 复制父页面初值；固定枚举入口强制绑定当前枚举，取消本地编辑不修改父级数据。 */
watch(
  () => [props.form, props.fixedEnumType],
  ([form, enumType]) => {
    localForm.value = { ...createEmptyForm(), ...form };
    localForm.value.validationType = form.validationType || "NONE";
    if (
      localForm.value.dataType === DATA_TYPE.DATE &&
      !dateFormats.includes(localForm.value.format)
    )
      localForm.value.format = dateFormats[0];
    if (enumType !== undefined) {
      localForm.value.dataType = DATA_TYPE.ENUM;
      localForm.value.enumType = enumType;
    }
    nextTick(() => formRef.value?.clearValidate());
  },
  { immediate: true, deep: true }
);

/** 切换类型后等待配置项完成挂载，再清除之前类型的校验提示。 */
watch(
  () => localForm.value.dataType,
  async () => {
    // 日期类型仅允许三种展示格式；切换类型时补齐默认值。
    if (
      localForm.value.dataType === DATA_TYPE.DATE &&
      !dateFormats.includes(localForm.value.format)
    )
      localForm.value.format = dateFormats[0];
    await nextTick();
    formRef.value?.clearValidate();
  }
);

/** 切换格式后移除隐藏表达式的旧校验提示，避免已不适用的错误留在表单中。 */
watch(
  () => localForm.value.validationType,
  async () => {
    await nextTick();
    formRef.value?.clearValidate("validationPattern");
  }
);

/** 保存期间阻止通过标题栏或键盘关闭弹窗。 */
function handleBeforeClose(done) {
  if (!props.saving) done();
}

/** 通知父页面取消编辑并重置状态。 */
function handleCancel() {
  if (!props.saving) emit("cancel");
}

/** 校验当前已显示的基础字段与类型配置，提交独立快照并阻止旧草稿的迟到校验结果。 */
async function submitForm() {
  if (props.saving || validating.value || !props.open) return;
  const draft = localForm.value;
  validating.value = true;
  try {
    const valid = await formRef.value.validate().catch(() => false);
    if (!valid || !props.open || props.saving || draft !== localForm.value)
      return;
    // 非自定义格式不保存隐藏的旧正则，避免后续回显产生歧义。
    emit("submit", {
      ...draft,
      validationPattern:
        draft.validationType === "CUSTOM" ? draft.validationPattern : null,
    });
  } finally {
    validating.value = false;
  }
}
</script>

<style scoped>
/* 分区标题独占表单整行，与单列基础字段及动态配置字段保持统一间距。 */
.h2-title {
  grid-column: span 2;
  display: flex;
  align-items: center;
  font-size: 16px;
  font-weight: 500;
  color: rgba(0, 0, 0, 0.85);
  margin: 8px 0;
}

.h2-title::before {
  content: "";
  width: 6px;
  height: 16px;
  border-radius: 3px;
  background: var(--el-color-primary);
  margin-right: 8px;
}

:deep(.el-input-number),
:deep(.el-date-editor) {
  width: 100%;
}
</style>

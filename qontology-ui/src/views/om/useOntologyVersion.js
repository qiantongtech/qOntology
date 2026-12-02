/*
 * This file is part of qOntology.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qOntology logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html
 */

import {computed} from 'vue';
import {useRoute} from 'vue-router';
import {ElMessage} from 'element-plus';

// 路径中的项目版本为当前页面的数据范围，不使用工作区 ID 代替版本。
export function useOntologyVersion(providedVersion = () => undefined) {
  const route = useRoute();
  const versionId = computed(() => {
    const value = route.params.versionId ?? providedVersion() ?? route.query.versionId;
    return typeof value !== 'object' && /^[1-9]\d*$/.test(String(value)) ? String(value) : undefined;
  });
  function requireVersion() {
    if (versionId.value) return true;
    ElMessage.warning('请先选择项目版本，再打开此页面');
    return false;
  }
  return {versionId, requireVersion};
}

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

import { adoptCandidate, checkCandidateDeletable, deleteCandidate, getCandidateEvidence, listCandidates } from '@/api/om/aiModeling'

/** AI 候选页签通用分页、选择、批量采纳和批量删除逻辑。 */
export function useCandidateTab(type, taskId, validateAdopt = () => [], options = {}) {
  const { proxy } = getCurrentInstance()
  const rows = ref([])
  const total = ref(0)
  const loading = ref(false)
  const deleting = ref(false)
  const deleteLoading = ref({})
  const batchDeleteLoading = ref(false)
  const selectedIds = ref([])
  const selectedRows = ref([])
  const pageSize = options.pageSize ?? 10
  const query = reactive({
    taskId,
    pageNum: 1,
    pageSize,
    orderByColumn: 'createTime',
    isAsc: 'desc'
  })
  const evidenceVisible = ref(false)
  const evidences = ref([])
  const tableRef = ref(null)

  /**
   * 供 QtTable 使用的取数方法；强制携带任务编号，避免无上下文查询。
   * @param {Object} params QtTable 合并分页、排序后的查询参数
   * @returns {Promise<Object>} 候选列表接口返回体
   */
  function fetchRows(params) {
    return listCandidates(type, { ...params, taskId })
  }

  function refresh() {
    return tableRef.value ? tableRef.value.getList() : load()
  }

  async function load() {
    loading.value = true
    try {
      const response = await listCandidates(type, query)
      rows.value = response.data?.rows || []
      total.value = Number(response.data?.total || 0)
      selectedIds.value = []
      selectedRows.value = []
    } finally {
      loading.value = false
    }
  }

  function handleSortChange({ prop, order }) {
    query.orderByColumn = order ? prop : 'createTime'
    query.isAsc = order === 'ascending' ? 'asc' : 'desc'
    query.pageNum = 1
    load()
  }

  function select(selection) {
    selectedRows.value = selection
    selectedIds.value = selection.map(item => item.id)
  }

  function missingMessage(row) {
    const missing = validateAdopt(row).filter(Boolean)
    return missing.length
      ? `当前候选缺少必填项“${missing.join('、')}”，直接采纳会失败。请先编辑并补全数据后再采纳。`
      : ''
  }

  async function adoptOne(row) {
    const message = missingMessage(row)
    if (message) { proxy.$modal.msgWarning(message); return }
    await proxy.$modal.confirm('AI 抽取结果可能存在字段缺失或内容不完整。请先核对并补全必填数据；数据不完整将导致采纳失败。是否确认采纳当前候选？')
    try {
      await adoptCandidate(type, row.id)
      proxy.$modal.msgSuccess('采纳成功')
    } finally {
      await refresh()
    }
  }

  async function adoptBatch() {
    const candidates = selectedRows.value.filter(row => row.adoptStatus !== 1)
    if (!candidates.length) return
    const invalid = candidates.find(row => missingMessage(row))
    if (invalid) { proxy.$modal.msgWarning(missingMessage(invalid)); return }
    await proxy.$modal.confirm(`AI 抽取结果可能存在字段缺失或内容不完整。请先核对并补全必填数据；任一候选数据不完整都可能导致采纳失败。是否确认采纳选中的 ${candidates.length} 条候选数据？`)
    let success = 0
    let failed = 0
    const failureMessages = []
    for (const row of candidates) {
      try {
        await adoptCandidate(type, row.id)
        success++
      } catch (error) {
        failed++
        const reason = error?.message || error?.msg || '关联数据尚未采纳或候选数据不完整'
        if (!failureMessages.includes(reason)) failureMessages.push(reason)
      }
    }
    const reasonText = failureMessages.length ? `；失败原因：${failureMessages.slice(0, 3).join('；')}` : ''
    proxy.$modal[failed ? 'msgWarning' : 'msgSuccess'](`批量采纳完成：成功 ${success} 条，失败 ${failed} 条${reasonText}`)
    await refresh()
  }

  /**
   * 删除当前行或所选候选：
   * 单条先弹“是否确认删除编号为X 的数据项？”，点击确定后再调后端校验，不可删时提示原因并终止；
   * 批量先调后端校验算出可删/不可删数量，统一弹“可删除X个，不可删除Y个，是否删除可删除部分？”（即使可删数为 0 也弹框），确认后只删可删部分。
   */
  async function remove(row) {
    if (deleting.value) return
    const isSingle = row?.id != null
    const records = isSingle ? [row] : [...selectedRows.value]
    const ids = records.map(item => item?.id).filter(id => id != null)
    if (!ids.length) return
    // blockedMap 键为字符串化的候选编号，命中即为不可删。
    let deletableIds = []
    if (isSingle) {
      // 单条：先弹编号确认框，点击确定后再调后端校验取回不可删原因。
      try {
        await proxy.$modal.confirm(`是否确认删除编号为${row.id} 的数据项？`)
      } catch {
        return
      }
      let blockedMap = {}
      try {
        const response = await checkCandidateDeletable(type, ids)
        blockedMap = response.data || {}
      } catch {
        return
      }
      const reason = blockedMap[String(row.id)]
      if (reason) { proxy.$modal.msgWarning(reason); return }
      deletableIds = ids
    } else {
      // 批量：先调后端校验算出可删/不可删数量，再统一弹“可删除X/不可删除Y”确认，确认后只删可删部分。
      let blockedMap = {}
      try {
        const response = await checkCandidateDeletable(type, ids)
        blockedMap = response.data || {}
      } catch {
        return
      }
      deletableIds = ids.filter(id => !blockedMap[String(id)])
      const cannotDeleteCount = ids.length - deletableIds.length
      try {
        await proxy.$modal.confirm(`可删除${deletableIds.length}个，不可删除${cannotDeleteCount}个，是否删除可删除部分？`)
      } catch {
        return
      }
    }
    // 确认后只删可删部分；无可删部分时不发起删除请求。
    if (!deletableIds.length) return
    deleting.value = true
    if (isSingle) deleteLoading.value[row.id] = true
    else batchDeleteLoading.value = true
    try {
      await deleteCandidate(type, deletableIds.join(','))
      proxy.$modal.msgSuccess('删除成功')
      await refresh()
    } finally {
      deleting.value = false
      if (isSingle) deleteLoading.value[row.id] = false
      else batchDeleteLoading.value = false
    }
  }

  async function showEvidence(row) {
    const response = await getCandidateEvidence(type, row.id)
    evidences.value = response.data || []
    evidenceVisible.value = true
  }

  return { rows, total, loading, deleting, deleteLoading, batchDeleteLoading, selectedIds, selectedRows, query, evidenceVisible, evidences, tableRef, pageSize, fetchRows, refresh, load, select, handleSortChange, adoptOne, adoptBatch, remove, showEvidence }
}

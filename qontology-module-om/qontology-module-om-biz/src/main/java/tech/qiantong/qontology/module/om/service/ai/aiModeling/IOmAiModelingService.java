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

package tech.qiantong.qontology.module.om.service.ai.aiModeling;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiTask.vo.OmAiTaskCreateReqVO;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiTask.vo.OmAiTaskFilesUpdateReqVO;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiTask.vo.OmAiTaskPageReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiFile.OmAiFileDO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiStage.OmAiStageDO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiTask.OmAiTaskDO;

/**
 * AI 辅助建模业务服务。
 */
public interface IOmAiModelingService {

    /** 获得 AI 建模任务分页列表。 */
    PageResult<OmAiTaskDO> page(OmAiTaskPageReqVO request);

    /** 获得 AI 建模任务详情。 */
    OmAiTaskDO get(Long id);

    /** 上传文件并创建 AI 建模任务。 */
    Long create(OmAiTaskCreateReqVO request, Long workspaceId);

    /** 保存修改后的文件列表，不启动解析。 */
    void updateFiles(OmAiTaskFilesUpdateReqVO request);

    /** 启动已保存任务的异步解析。 */
    void start(Long id);

    /** 删除 AI 建模任务。 */
    int delete(Collection<Long> ids);

    /** 全量重新解析 AI 建模任务。 */
    void reparse(Long id);

    /** 从成功阶段和窗口检查点继续解析中断任务。 */
    void resume(Long id);

    /** 获得任务上传文件。 */
    List<OmAiFileDO> files(Long taskId);

    /** 获得任务解析时间线。 */
    List<OmAiStageDO> stages(Long taskId);

    /** 获得候选数据来源证据。 */
    List<Map<String, Object>> evidence(String type, Long id);

    List<Map<String, Object>> candidateTargets(String type, Long id);

    void saveCandidateTargets(String type, Long id, List<Long> targetIds);

    List<Map<String, Object>> attributeBusinessTypes(Long taskId, String source);

    List<Map<String, Object>> attributeEnumOptions(Long taskId, String source);

    /** 获得一键采纳前置条件。 */
    Map<String, Object> adoptionRequirements(Long taskId);

    /** 采纳单条候选数据。 */
    int adopt(String type, Long id);

    /** 按依赖顺序采纳全部候选数据。 */
    Map<String, Integer> adoptAll(Long taskId);
}

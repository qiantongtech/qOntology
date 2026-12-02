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

package tech.qiantong.qontology.module.app.service.appUnstructTaskDocRel;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTaskDocRel.vo.*;
import tech.qiantong.qontology.module.app.dal.dataobject.appUnstructTaskDocRel.AppUnstructTaskDocRelDO;
import java.util.*;

/** 任务文件关联 Service 接口。 */
public interface IAppUnstructTaskDocRelService extends IService<AppUnstructTaskDocRelDO> {
    /** 获得任务文件关联分页列表。 */
    PageResult<AppUnstructTaskDocRelDO> getAppUnstructTaskDocRelPage(AppUnstructTaskDocRelPageReqVO pageReqVO);
    /** 创建任务文件关联。 */
    Long createAppUnstructTaskDocRel(AppUnstructTaskDocRelSaveReqVO createReqVO);
    /** 更新任务文件关联。 */
    int updateAppUnstructTaskDocRel(AppUnstructTaskDocRelSaveReqVO updateReqVO);
    /** 删除任务文件关联。 */
    int removeAppUnstructTaskDocRel(Collection<Long> idList);
    /** 获得任务文件关联详情。 */
    AppUnstructTaskDocRelDO getAppUnstructTaskDocRelById(Long id);
    /** 获得全部任务文件关联列表。 */
    List<AppUnstructTaskDocRelDO> getAppUnstructTaskDocRelList();
    /** 获得全部任务文件关联 Map。 */
    Map<Long, AppUnstructTaskDocRelDO> getAppUnstructTaskDocRelMap();
    /** 导入任务文件关联。 */
    String importAppUnstructTaskDocRel(List<AppUnstructTaskDocRelRespVO> importExcelList,
                                       boolean isUpdateSupport, String operName);
    /** 根据任务 ID 获得文件关联列表。 */
    List<AppUnstructTaskDocRelDO> findByTaskId(Long taskId);
    /** 根据任务 ID 删除文件关联。 */
    int removeByTaskId(Long taskId);
    /** 编辑任务时物理清理旧文件关联，释放任务-文件唯一键。 */
    int deletePhysicallyByTaskId(Long taskId);
}

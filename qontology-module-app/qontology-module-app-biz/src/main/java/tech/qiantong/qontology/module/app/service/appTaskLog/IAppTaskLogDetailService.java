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

package tech.qiantong.qontology.module.app.service.appTaskLog;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.appTaskLog.vo.*;
import tech.qiantong.qontology.module.app.dal.dataobject.appTaskLog.AppTaskLogDetailDO;
import java.util.*;

/** 抽取任务执行日志详情 Service 接口。 */
public interface IAppTaskLogDetailService extends IService<AppTaskLogDetailDO> {
    /** 获得日志详情分页列表。 */
    PageResult<AppTaskLogDetailDO> getAppTaskLogDetailPage(AppTaskLogDetailPageReqVO pageReqVO);
    /** 创建日志详情。 */
    Long createAppTaskLogDetail(AppTaskLogDetailSaveReqVO createReqVO);
    /** 更新日志详情。 */
    int updateAppTaskLogDetail(AppTaskLogDetailSaveReqVO updateReqVO);
    /** 删除日志详情。 */
    int removeAppTaskLogDetail(Collection<Long> idList);
    /** 获得日志详情。 */
    AppTaskLogDetailDO getAppTaskLogDetailById(Long id);
    /** 获得全部日志详情列表。 */
    List<AppTaskLogDetailDO> getAppTaskLogDetailList();
    /** 获得全部日志详情 Map。 */
    Map<Long, AppTaskLogDetailDO> getAppTaskLogDetailMap();
}

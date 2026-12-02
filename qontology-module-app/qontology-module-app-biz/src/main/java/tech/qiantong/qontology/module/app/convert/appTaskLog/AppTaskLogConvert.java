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

package tech.qiantong.qontology.module.app.convert.appTaskLog;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.app.controller.admin.appTaskLog.vo.*;
import tech.qiantong.qontology.module.app.dal.dataobject.appTaskLog.*;
import java.util.List;

/** 抽取任务执行日志对象转换器。 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AppTaskLogConvert {
    AppTaskLogConvert INSTANCE = Mappers.getMapper(AppTaskLogConvert.class);

    /** 将分页请求转换为数据对象。 */
    AppTaskLogDO convertToDO(AppTaskLogPageReqVO pageReqVO);

    /** 将日志保存请求转换为数据对象。 */
    AppTaskLogDO convertToDO(AppTaskLogSaveReqVO saveReqVO);

    /** 将日志数据对象转换为响应对象。 */
    AppTaskLogRespVO convertToRespVO(AppTaskLogDO taskLogDO);

    /** 将日志列表转换为响应对象列表。 */
    List<AppTaskLogRespVO> convertToRespVOList(List<AppTaskLogDO> taskLogDOList);
}

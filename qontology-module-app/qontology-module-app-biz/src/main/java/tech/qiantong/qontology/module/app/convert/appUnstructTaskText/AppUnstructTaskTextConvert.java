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

package tech.qiantong.qontology.module.app.convert.appUnstructTaskText;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTaskText.vo.*;
import tech.qiantong.qontology.module.app.dal.dataobject.appUnstructTaskText.AppUnstructTaskTextDO;
import java.util.List;

/** 任务文件段落关联对象转换器。 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AppUnstructTaskTextConvert {
    AppUnstructTaskTextConvert INSTANCE = Mappers.getMapper(AppUnstructTaskTextConvert.class);

    /** 将分页请求转换为数据对象。 */
    AppUnstructTaskTextDO convertToDO(AppUnstructTaskTextPageReqVO pageReqVO);

    /** 将保存请求转换为数据对象。 */
    AppUnstructTaskTextDO convertToDO(AppUnstructTaskTextSaveReqVO saveReqVO);

    /** 将数据对象转换为响应对象。 */
    AppUnstructTaskTextRespVO convertToRespVO(AppUnstructTaskTextDO textDO);

    /** 将数据对象列表转换为响应对象列表。 */
    List<AppUnstructTaskTextRespVO> convertToRespVOList(List<AppUnstructTaskTextDO> textDOList);
}

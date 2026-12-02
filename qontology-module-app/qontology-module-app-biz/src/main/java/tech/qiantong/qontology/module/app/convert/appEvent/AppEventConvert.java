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

package tech.qiantong.qontology.module.app.convert.appEvent;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.app.controller.admin.appEvent.vo.AppEventPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appEvent.vo.AppEventRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appEvent.vo.AppEventSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appEvent.AppEventDO;

import java.util.List;

/**
 * 事件管理 Convert
 *
 * @author qknow
 * @date 2025-11-11
 */
@Mapper
public interface AppEventConvert {
    AppEventConvert INSTANCE = Mappers.getMapper(AppEventConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param AppEventPageReqVO 请求参数
     * @return AppEventDO
     */
    AppEventDO convertToDO(AppEventPageReqVO AppEventPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param AppEventSaveReqVO 保存请求参数
     * @return AppEventDO
     */
    AppEventDO convertToDO(AppEventSaveReqVO AppEventSaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param AppEventDO 实体对象
     * @return AppEventRespVO
     */
    AppEventRespVO convertToRespVO(AppEventDO AppEventDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param AppEventDOList 实体对象列表
     * @return List<AppEventRespVO>
     */
    List<AppEventRespVO> convertToRespVOList(List<AppEventDO> AppEventDOList);
}

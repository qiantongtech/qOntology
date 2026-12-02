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
import tech.qiantong.qontology.module.app.controller.admin.appEvent.vo.AppEventEntityPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appEvent.vo.AppEventEntityRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appEvent.vo.AppEventEntitySaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appEvent.AppEventEntityDO;

import java.util.List;

/**
 * 事件实体关联 Convert
 *
 * @author qknow
 * @date 2025-11-11
 */
@Mapper
public interface AppEventEntityConvert {
    AppEventEntityConvert INSTANCE = Mappers.getMapper(AppEventEntityConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param AppEventEntityPageReqVO 请求参数
     * @return AppEventEntityDO
     */
    AppEventEntityDO convertToDO(AppEventEntityPageReqVO AppEventEntityPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param AppEventEntitySaveReqVO 保存请求参数
     * @return AppEventEntityDO
     */
    AppEventEntityDO convertToDO(AppEventEntitySaveReqVO AppEventEntitySaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param AppEventEntityDO 实体对象
     * @return AppEventEntityRespVO
     */
    AppEventEntityRespVO convertToRespVO(AppEventEntityDO AppEventEntityDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param AppEventEntityDOList 实体对象列表
     * @return List<AppEventEntityRespVO>
     */
    List<AppEventEntityRespVO> convertToRespVOList(List<AppEventEntityDO> AppEventEntityDOList);
}

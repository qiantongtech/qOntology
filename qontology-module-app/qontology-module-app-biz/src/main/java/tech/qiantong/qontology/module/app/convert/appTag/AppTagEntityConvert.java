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

package tech.qiantong.qontology.module.app.convert.appTag;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagEntityPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagEntityRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagEntitySaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appTag.AppTagEntityDO;

import java.util.List;

/**
 * 实体标签 Convert
 *
 * @author qknow
 * @date 2025-11-13
 */
@Mapper
public interface AppTagEntityConvert {
    AppTagEntityConvert INSTANCE = Mappers.getMapper(AppTagEntityConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param AppTagEntityPageReqVO 请求参数
     * @return AppTagEntityDO
     */
    AppTagEntityDO convertToDO(AppTagEntityPageReqVO AppTagEntityPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param AppTagEntitySaveReqVO 保存请求参数
     * @return AppTagEntityDO
     */
    AppTagEntityDO convertToDO(AppTagEntitySaveReqVO AppTagEntitySaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param AppTagEntityDO 实体对象
     * @return AppTagEntityRespVO
     */
    AppTagEntityRespVO convertToRespVO(AppTagEntityDO AppTagEntityDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param AppTagEntityDOList 实体对象列表
     * @return List<AppTagEntityRespVO>
     */
    List<AppTagEntityRespVO> convertToRespVOList(List<AppTagEntityDO> AppTagEntityDOList);
}

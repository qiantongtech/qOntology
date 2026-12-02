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

package tech.qiantong.qontology.module.app.convert.appRelationMappingMiddle;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.app.controller.admin.appRelationMappingMiddle.vo.AppRelationMappingMiddlePageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appRelationMappingMiddle.vo.AppRelationMappingMiddleRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appRelationMappingMiddle.vo.AppRelationMappingMiddleSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appRelationMappingMiddle.AppRelationMappingMiddleDO;

import java.util.List;

/**
 * 关系映射中间 Convert
 *
 * @author qknow
 * @date 2025-12-16
 */
@Mapper
public interface AppRelationMappingMiddleConvert {
    AppRelationMappingMiddleConvert INSTANCE = Mappers.getMapper(AppRelationMappingMiddleConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param appRelationMappingMiddlePageReqVO 请求参数
     * @return AppRelationMappingMiddleDO
     */
     AppRelationMappingMiddleDO convertToDO(AppRelationMappingMiddlePageReqVO appRelationMappingMiddlePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param appRelationMappingMiddleSaveReqVO 保存请求参数
     * @return AppRelationMappingMiddleDO
     */
     AppRelationMappingMiddleDO convertToDO(AppRelationMappingMiddleSaveReqVO appRelationMappingMiddleSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param appRelationMappingMiddleDO 实体对象
     * @return AppRelationMappingMiddleRespVO
     */
     AppRelationMappingMiddleRespVO convertToRespVO(AppRelationMappingMiddleDO appRelationMappingMiddleDO);

    /**
     * DOList 转换为 RespVOList
     * @param appRelationMappingMiddleDOList 实体对象列表
     * @return List<AppRelationMappingMiddleRespVO>
     */
     List<AppRelationMappingMiddleRespVO> convertToRespVOList(List<AppRelationMappingMiddleDO> appRelationMappingMiddleDOList);
}


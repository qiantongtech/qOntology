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

package tech.qiantong.qontology.module.app.convert.appSchemaMapping;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.app.controller.admin.appSchemaMapping.vo.AppSchemaMappingPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appSchemaMapping.vo.AppSchemaMappingRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appSchemaMapping.vo.AppSchemaMappingSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appSchemaMapping.AppSchemaMappingDO;

/**
 * 概念映射 Convert
 *
 * @author qknow
 * @date 2025-02-25
 */
@Mapper
public interface AppSchemaMappingConvert {
    AppSchemaMappingConvert INSTANCE = Mappers.getMapper(AppSchemaMappingConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param appSchemaMappingPageReqVO 请求参数
     * @return AppSchemaMappingDO
     */
     AppSchemaMappingDO convertToDO(AppSchemaMappingPageReqVO appSchemaMappingPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param appSchemaMappingSaveReqVO 保存请求参数
     * @return AppSchemaMappingDO
     */
     AppSchemaMappingDO convertToDO(AppSchemaMappingSaveReqVO appSchemaMappingSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param appSchemaMappingDO 实体对象
     * @return AppSchemaMappingRespVO
     */
     AppSchemaMappingRespVO convertToRespVO(AppSchemaMappingDO appSchemaMappingDO);

    /**
     * DOList 转换为 RespVOList
     * @param appSchemaMappingDOList 实体对象列表
     * @return List<AppSchemaMappingRespVO>
     */
     List<AppSchemaMappingRespVO> convertToRespVOList(List<AppSchemaMappingDO> appSchemaMappingDOList);
}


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

package tech.qiantong.qontology.module.app.convert.appRelationMapping;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.app.controller.admin.appRelationMapping.vo.AppRelationMappingPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appRelationMapping.vo.AppRelationMappingRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appRelationMapping.vo.AppRelationMappingSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appRelationMapping.AppRelationMappingDO;

/**
 * 关系映射 Convert
 *
 * @author qknow
 * @date 2025-02-25
 */
@Mapper
public interface AppRelationMappingConvert {
    AppRelationMappingConvert INSTANCE = Mappers.getMapper(AppRelationMappingConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param appRelationMappingPageReqVO 请求参数
     * @return AppRelationMappingDO
     */
     AppRelationMappingDO convertToDO(AppRelationMappingPageReqVO appRelationMappingPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param appRelationMappingSaveReqVO 保存请求参数
     * @return AppRelationMappingDO
     */
     AppRelationMappingDO convertToDO(AppRelationMappingSaveReqVO appRelationMappingSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param appRelationMappingDO 实体对象
     * @return AppRelationMappingRespVO
     */
     AppRelationMappingRespVO convertToRespVO(AppRelationMappingDO appRelationMappingDO);

    /**
     * DOList 转换为 RespVOList
     * @param appRelationMappingDOList 实体对象列表
     * @return List<AppRelationMappingRespVO>
     */
     List<AppRelationMappingRespVO> convertToRespVOList(List<AppRelationMappingDO> appRelationMappingDOList);
}


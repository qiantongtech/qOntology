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

package tech.qiantong.qontology.module.app.convert.appAttributeMapping;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.app.controller.admin.appAttributeMapping.vo.AppAttributeMappingPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appAttributeMapping.vo.AppAttributeMappingRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appAttributeMapping.vo.AppAttributeMappingSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appAttributeMapping.AppAttributeMappingDO;

/**
 * 属性映射 Convert
 *
 * @author qknow
 * @date 2025-02-25
 */
@Mapper
public interface AppAttributeMappingConvert {
    AppAttributeMappingConvert INSTANCE = Mappers.getMapper(AppAttributeMappingConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param appAttributeMappingPageReqVO 请求参数
     * @return AppAttributeMappingDO
     */
     AppAttributeMappingDO convertToDO(AppAttributeMappingPageReqVO appAttributeMappingPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param appAttributeMappingSaveReqVO 保存请求参数
     * @return AppAttributeMappingDO
     */
     AppAttributeMappingDO convertToDO(AppAttributeMappingSaveReqVO appAttributeMappingSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param appAttributeMappingDO 实体对象
     * @return AppAttributeMappingRespVO
     */
     AppAttributeMappingRespVO convertToRespVO(AppAttributeMappingDO appAttributeMappingDO);

    /**
     * DOList 转换为 RespVOList
     * @param appAttributeMappingDOList 实体对象列表
     * @return List<AppAttributeMappingRespVO>
     */
     List<AppAttributeMappingRespVO> convertToRespVOList(List<AppAttributeMappingDO> appAttributeMappingDOList);
}


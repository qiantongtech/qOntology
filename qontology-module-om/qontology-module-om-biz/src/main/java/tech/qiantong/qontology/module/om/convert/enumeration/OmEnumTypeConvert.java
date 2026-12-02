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

package tech.qiantong.qontology.module.om.convert.enumeration;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypeRespVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypeSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.enumeration.OmEnumTypeDO;

/**
 * 枚举类型 Convert
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Mapper
public interface OmEnumTypeConvert {
    /** MapStruct 对象转换器实例 */
    OmEnumTypeConvert INSTANCE = Mappers.getMapper(OmEnumTypeConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param omEnumTypePageReqVO 请求参数
     * @return OmEnumTypeDO
     */
    OmEnumTypeDO convertToDO(OmEnumTypePageReqVO omEnumTypePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param omEnumTypeSaveReqVO 保存请求参数
     * @return OmEnumTypeDO
     */
    OmEnumTypeDO convertToDO(OmEnumTypeSaveReqVO omEnumTypeSaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param omEnumTypeDO 实体对象
     * @return OmEnumTypeRespVO
     */
    OmEnumTypeRespVO convertToRespVO(OmEnumTypeDO omEnumTypeDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param omEnumTypeDOList 实体对象列表
     * @return List<OmEnumTypeRespVO>
     */
    List<OmEnumTypeRespVO> convertToRespVOList(List<OmEnumTypeDO> omEnumTypeDOList);
}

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

package tech.qiantong.qontology.module.om.convert.object;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypeRespVO;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypeSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;

/**
 * 对象类型 Convert
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Mapper
public interface OmObjectTypeConvert {
    /** MapStruct 对象转换器实例 */
    OmObjectTypeConvert INSTANCE = Mappers.getMapper(OmObjectTypeConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param omObjectTypePageReqVO 请求参数
     * @return OmObjectTypeDO
     */
    OmObjectTypeDO convertToDO(OmObjectTypePageReqVO omObjectTypePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param omObjectTypeSaveReqVO 保存请求参数
     * @return OmObjectTypeDO
     */
    OmObjectTypeDO convertToDO(OmObjectTypeSaveReqVO omObjectTypeSaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param omObjectTypeDO 实体对象
     * @return OmObjectTypeRespVO
     */
    OmObjectTypeRespVO convertToRespVO(OmObjectTypeDO omObjectTypeDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param omObjectTypeDOList 实体对象列表
     * @return List<OmObjectTypeRespVO>
     */
    List<OmObjectTypeRespVO> convertToRespVOList(List<OmObjectTypeDO> omObjectTypeDOList);
}

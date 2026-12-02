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
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumDataPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumDataRespVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumDataSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.enumeration.OmEnumDataDO;

/**
 * 枚举数据 Convert
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Mapper
public interface OmEnumDataConvert {
    /** MapStruct 对象转换器实例 */
    OmEnumDataConvert INSTANCE = Mappers.getMapper(OmEnumDataConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param omEnumDataPageReqVO 请求参数
     * @return OmEnumDataDO
     */
    OmEnumDataDO convertToDO(OmEnumDataPageReqVO omEnumDataPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param omEnumDataSaveReqVO 保存请求参数
     * @return OmEnumDataDO
     */
    OmEnumDataDO convertToDO(OmEnumDataSaveReqVO omEnumDataSaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param omEnumDataDO 实体对象
     * @return OmEnumDataRespVO
     */
    OmEnumDataRespVO convertToRespVO(OmEnumDataDO omEnumDataDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param omEnumDataDOList 实体对象列表
     * @return List<OmEnumDataRespVO>
     */
    List<OmEnumDataRespVO> convertToRespVOList(List<OmEnumDataDO> omEnumDataDOList);
}

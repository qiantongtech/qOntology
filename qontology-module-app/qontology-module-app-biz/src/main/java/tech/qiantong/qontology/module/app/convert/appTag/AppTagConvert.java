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
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appTag.AppTagDO;

import java.util.List;

/**
 * 知识标签 Convert
 *
 * @author qknow
 * @date 2025-11-13
 */
@Mapper
public interface AppTagConvert {
    AppTagConvert INSTANCE = Mappers.getMapper(AppTagConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param AppTagPageReqVO 请求参数
     * @return AppTagDO
     */
    AppTagDO convertToDO(AppTagPageReqVO AppTagPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param AppTagSaveReqVO 保存请求参数
     * @return AppTagDO
     */
    AppTagDO convertToDO(AppTagSaveReqVO AppTagSaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param AppTagDO 实体对象
     * @return AppTagRespVO
     */
    AppTagRespVO convertToRespVO(AppTagDO AppTagDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param AppTagDOList 实体对象列表
     * @return List<AppTagRespVO>
     */
    List<AppTagRespVO> convertToRespVOList(List<AppTagDO> AppTagDOList);
}

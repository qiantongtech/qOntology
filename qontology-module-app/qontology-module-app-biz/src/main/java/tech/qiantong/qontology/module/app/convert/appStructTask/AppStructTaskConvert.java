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

package tech.qiantong.qontology.module.app.convert.appStructTask;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qontology.module.app.controller.admin.appStructTask.vo.AppStructTaskPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appStructTask.vo.AppStructTaskRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appStructTask.vo.AppStructTaskSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appStructTask.AppStructTaskDO;

/**
 * 结构化抽取任务 Convert
 *
 * @author qknow
 * @date 2025-02-25
 */
@Mapper
public interface AppStructTaskConvert {
    AppStructTaskConvert INSTANCE = Mappers.getMapper(AppStructTaskConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param appStructTaskPageReqVO 请求参数
     * @return AppStructTaskDO
     */
     AppStructTaskDO convertToDO(AppStructTaskPageReqVO appStructTaskPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param appStructTaskSaveReqVO 保存请求参数
     * @return AppStructTaskDO
     */
     AppStructTaskDO convertToDO(AppStructTaskSaveReqVO appStructTaskSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param appStructTaskDO 实体对象
     * @return AppStructTaskRespVO
     */
     AppStructTaskRespVO convertToRespVO(AppStructTaskDO appStructTaskDO);

    /**
     * DOList 转换为 RespVOList
     * @param appStructTaskDOList 实体对象列表
     * @return List<AppStructTaskRespVO>
     */
     List<AppStructTaskRespVO> convertToRespVOList(List<AppStructTaskDO> appStructTaskDOList);
}


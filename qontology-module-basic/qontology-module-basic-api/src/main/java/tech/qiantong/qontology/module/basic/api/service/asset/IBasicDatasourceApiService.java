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

package tech.qiantong.qontology.module.basic.api.service.asset;

import java.util.List;
import tech.qiantong.qontology.module.basic.api.dto.datasource.BasicDatasourceReqDO;
import tech.qiantong.qontology.module.basic.api.dto.datasource.BasicDatasourceRespDTO;

/**
 * 数据源Service接口
 *
 * @author lhs
 * @date 2025-01-21
 */
public interface IBasicDatasourceApiService {

    /**
     * 根据 ID 查询数据源信息
     *
     * @param id 数据源 ID
     * @return 数据源信息
     */
    BasicDatasourceRespDTO getDatasourceById(Long id);

    /**
     * 根据查询条件获取数据源分页结果中的记录
     *
     * @param reqDO 数据源查询条件，包含分页及筛选参数
     * @return 当前查询结果中的数据源集合
     */
    List<BasicDatasourceRespDTO> getDmDatasource(BasicDatasourceReqDO reqDO);
}

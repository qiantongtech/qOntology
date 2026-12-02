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

package tech.qiantong.qontology.module.basic.api.datascource;

import com.google.common.collect.Lists;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.basic.api.dto.datasource.BasicDatasourceReqDO;
import tech.qiantong.qontology.module.basic.api.dto.datasource.BasicDatasourceRespDTO;
import tech.qiantong.qontology.module.basic.api.service.asset.IBasicDatasourceApiService;
import tech.qiantong.qontology.module.basic.controller.admin.datasource.vo.BasicDatasourcePageReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.datasource.BasicDatasourceDO;
import tech.qiantong.qontology.module.basic.service.datasource.IBasicDatasourceService;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zyg
 * @version 1.0.0
 * <p>
 * class description goes here
 * descritpion:
 * @date 2025/11/17 14:04
 */
@Service("dataSourceApiService")
public class IBasicDatasourceApiServiceImpl implements IBasicDatasourceApiService {
    @Resource
    private IBasicDatasourceService basicDatasourceService;

    @Override
    public BasicDatasourceRespDTO getDatasourceById(Long id) {
        BasicDatasourceDO datasource = basicDatasourceService.getDaDatasourceById(id);
        return datasource == null ? null : BeanUtils.toBean(datasource, BasicDatasourceRespDTO.class);
    }

    @Override
    public List<BasicDatasourceRespDTO> getDmDatasource(BasicDatasourceReqDO reqDO) {
        BasicDatasourcePageReqVO bean = BeanUtils.toBean(reqDO, BasicDatasourcePageReqVO.class);
        ArrayList<BasicDatasourceRespDTO> dtos = Lists.newArrayList();
        List<?> rows = basicDatasourceService.getDmDatasourcePage(bean).getRows();
        for (Object row : rows) {
            BasicDatasourceRespDTO dto = BeanUtils.toBean(row, BasicDatasourceRespDTO.class);
            dtos.add(dto);
        }
        return dtos;
    }
}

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

package tech.qiantong.qontology.module.basic.api.dataType;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import tech.qiantong.qontology.module.basic.api.dto.dataType.BasicDataTypeOptionDTO;
import tech.qiantong.qontology.module.basic.api.service.dataType.IBasicDataTypeApiService;
import tech.qiantong.qontology.module.basic.dal.dataobject.dataType.BasicDataTypeDO;
import tech.qiantong.qontology.module.basic.dal.mapper.dataType.BasicDataTypeMapper;

@Service
public class BasicDataTypeApiServiceImpl implements IBasicDataTypeApiService {
    @Resource
    private BasicDataTypeMapper mapper;

    @Override
    public List<BasicDataTypeOptionDTO> getAvailableDataTypes() {
        return mapper.selectList(new QueryWrapper<BasicDataTypeDO>()
                .eq("valid_flag", true).orderByAsc("id")).stream()
                .map(this::toOption).collect(Collectors.toList());
    }

    @Override
    public BasicDataTypeOptionDTO getAvailableDataType(Long id) {
        BasicDataTypeDO type = id == null ? null : mapper.selectById(id);
        return type == null || !Boolean.TRUE.equals(type.getValidFlag()) ? null : toOption(type);
    }

    private BasicDataTypeOptionDTO toOption(BasicDataTypeDO type) {
        BasicDataTypeOptionDTO option = new BasicDataTypeOptionDTO();
        option.setId(type.getId());
        option.setName(type.getName());
        option.setDataType(type.getDataType() == null ? null : type.getDataType().getCode());
        option.setDescription(type.getDescription());
        option.setUnit(type.getUnit());
        option.setDecimalPlaces(type.getDecimalPlaces());
        option.setFormat(type.getFormat());
        option.setEnumType(type.getEnumType());
        option.setEnumSource("GLOBAL");
        return option;
    }
}

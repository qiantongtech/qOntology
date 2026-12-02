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

package tech.qiantong.qontology.module.basic.api.enumeration;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import tech.qiantong.qontology.module.basic.api.dto.enumeration.BasicEnumTypeOptionDTO;
import tech.qiantong.qontology.module.basic.api.service.enumeration.IBasicEnumTypeApiService;
import tech.qiantong.qontology.module.basic.dal.dataobject.enumeration.BasicEnumTypeDO;
import tech.qiantong.qontology.module.basic.dal.mapper.enumeration.BasicEnumTypeMapper;

@Service
public class BasicEnumTypeApiServiceImpl implements IBasicEnumTypeApiService {
    @Resource
    private BasicEnumTypeMapper mapper;

    @Override
    public List<BasicEnumTypeOptionDTO> getAvailableEnumTypes() {
        return mapper.selectList(new QueryWrapper<BasicEnumTypeDO>()
                .eq("status", "0").eq("valid_flag", true).orderByAsc("enum_id"))
                .stream().map(type -> {
                    BasicEnumTypeOptionDTO option = new BasicEnumTypeOptionDTO();
                    option.setEnumName(type.getEnumName());
                    option.setEnumType(type.getEnumType());
                    return option;
                }).collect(Collectors.toList());
    }

    @Override
    public boolean isAvailableEnumType(String enumType) {
        return enumType != null && mapper.selectCount(new QueryWrapper<BasicEnumTypeDO>()
                .eq("enum_type", enumType).eq("status", "0").eq("valid_flag", true)) > 0;
    }
}

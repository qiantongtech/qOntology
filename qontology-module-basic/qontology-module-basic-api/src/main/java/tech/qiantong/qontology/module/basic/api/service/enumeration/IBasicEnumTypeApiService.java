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

package tech.qiantong.qontology.module.basic.api.service.enumeration;

import java.util.List;
import tech.qiantong.qontology.module.basic.api.dto.enumeration.BasicEnumTypeOptionDTO;

/**
 * 全局枚举类型跨模块查询接口
 */
public interface IBasicEnumTypeApiService {
    /**
     * 查询状态正常且有效的全局枚举类型选项
     *
     * @return 按枚举类型 ID 升序排列的枚举选项集合
     */
    List<BasicEnumTypeOptionDTO> getAvailableEnumTypes();

    /**
     * 校验指定编码的全局枚举类型是否正常且有效
     *
     * @param enumType 枚举类型编码，不是枚举类型记录 ID
     * @return 枚举类型存在、状态正常且有效时返回 true，否则返回 false
     */
    boolean isAvailableEnumType(String enumType);
}

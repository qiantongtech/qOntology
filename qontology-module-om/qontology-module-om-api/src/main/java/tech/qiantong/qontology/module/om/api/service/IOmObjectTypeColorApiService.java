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

package tech.qiantong.qontology.module.om.api.service;

import java.util.Collection;
import java.util.Map;

/** 向应用模块提供映射对象类型的最新颜色，不暴露本体内部数据访问组件。 */
public interface IOmObjectTypeColorApiService {
    /**
     * 批量查询有效对象类型颜色。
     * @param ids 对象类型 ID 集合
     * @return ID 与颜色映射；无效、已删除或未配置颜色的类型不返回
     */
    Map<Long, String> getColors(Collection<Long> ids);
}

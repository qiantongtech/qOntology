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

// 可复制的接口标识
public interface IProjectRepeatable {
    /**
     * 复制
     *
     * @param context 项目版本复制上下文，承载源/目标版本、操作用户及跨表ID映射
     * @return 是否复制成功
     */
    Boolean copy(ProjectCopyContext context);

    /**
     * 复制执行顺序，值越小越先执行。
     *
     * <p>存在外键依赖的关联表需将其 {@code copyOrder} 排在被依赖的父表之后，
     * 以便父表复制产生的「旧ID->新ID」映射已登记到 {@link ProjectCopyContext} 中。
     * 无依赖的实现保持默认值即可。</p>
     */
    default int copyOrder() {
        return 0;
    }

}

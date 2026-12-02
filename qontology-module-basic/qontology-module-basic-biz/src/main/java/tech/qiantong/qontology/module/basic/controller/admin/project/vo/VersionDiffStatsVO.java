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

package tech.qiantong.qontology.module.basic.controller.admin.project.vo;

import lombok.Data;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectVersionDO;

/**
 * 版本差异统计
 */
@Data
public class VersionDiffStatsVO {
    /**
     * 源版本
     */
    private BasicProjectVersionDO projectVersion;

    /**
     * 建模目标数量
     */
    private Integer omTargetCount;

    /**
     * 建模目标覆盖率
     */
    private Float omTargetCoveredRate;

    /**
     * 术语数量
     */
    private Integer termCount;

    /**
     * 枚举数量
     */
    private Integer enumerationCount;

    /**
     * 对象类型数量
     */
    private Integer objectTypeCount;

    /**
     * 对象类型属性数量
     */
    private Integer objectTypeAttributeCount;

    /**
     * 关系数量
     */
    private Integer relationCount;

    /**
     * 模型公理数量
     */
    private Integer modelAxiomCount;

    /**
     * 数据规则数量
     */
    private Integer dataRuleCount;
}

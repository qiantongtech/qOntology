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

package tech.qiantong.qontology.module.basic.dal.dataobject.dataType;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qontology.core.domain.BaseEntity;
import tech.qiantong.qontology.module.basic.enums.DataTypeEnum;

/**
 * 数据类型 DO 对象 basic_data_type
 *
 * @author qOntology
 * @date 2026-10-16
 */
@Data
@TableName(value = "basic_data_type")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("basic_data_type_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BasicDataTypeDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 名称
     */
    private String name;

    /**
     * 数据类型 0-文本、1-整数、2-小数、3-布尔、4-日期、5-枚举
     */
    private DataTypeEnum dataType;

    /**
     * 描述
     */
    private String description;

    /**
     * 单位
     */
    private String unit;

    /**
     * 小数位数
     */
    private Integer decimalPlaces;

    /**
     * 格式
     */
    private String format;

    /**
     * 枚举类型
     */
    private String enumType;
    /**
     * 最大长度
     */
    private Integer maxLength;
    /**
     * 最小长度
     */
    private Integer minLength;
    /**
     * 最早日期
     */
    private String earliestTime;
    /**
     * 最晚日期
     */
    private String latestTime;
    /**
     * true 对应文案
     */
    private String trueLabel;
    /**
     * false 对应文案
     */
    private String falseLabel;
    /**
     * 总位数
     */
    private Integer allPlaces;

    /**
     * 格式验证
     */
    private String validationType;

    /**
     * 正则表达式
     */
    private String validationPattern;

    /**
     * 是否有效
     */
    private Boolean validFlag;

    /**
     * 删除标志
     */
    @TableLogic
    private Boolean delFlag;

    /** 状态：0 禁用，1 启用。 */
    private Integer status;

    private String exampleValue;

    private java.math.BigDecimal minValue;

    private java.math.BigDecimal maxValue;
}

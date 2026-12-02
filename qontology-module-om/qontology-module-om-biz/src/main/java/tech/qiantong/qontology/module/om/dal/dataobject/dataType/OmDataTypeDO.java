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

package tech.qiantong.qontology.module.om.dal.dataobject.dataType;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;
import tech.qiantong.qontology.core.domain.BaseEntity;
import tech.qiantong.qontology.module.om.enums.DataTypeEnum;

/**
 * 数据类型 DO 对象 om_data_type
 *
 * @author qOntology
 * @date 2026-10-16
 */
@Data
@TableName(value = "om_data_type")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("om_data_type_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OmDataTypeDO extends BaseEntity {

    /** 状态：0 禁用，1 启用。 */
    private Integer status;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目版本 ID，用于限定数据所属的本体版本 */
    private Long versionId;

    /** 名称 */
    private String name;

    /** 基础类型编码：0 文本、1 整数、2 小数、3 布尔、4 日期、5 枚举 */
    private DataTypeEnum dataType;

    /** 描述 */
    private String description;

    /** 整数、小数类型的计量单位，例如个、元；其他类型不使用 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String unit;

    /** 小数类型的小数位数，0 表示不保留小数 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer decimalPlaces;

    /** 日期类型的格式，例如 yyyy-MM-dd HH:mm:ss */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String format;

    /** 枚举类型编码；与枚举来源共同定位枚举类型，不是枚举记录 ID */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String enumType;

    /** 枚举来源：PROJECT 当前项目版本，GLOBAL 全局；与 enumType 配合使用 */
    private String enumSource;

    /** 文本最大长度 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer maxLength;

    /** 文本最小长度 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer minLength;

    /** 最早日期 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDateTime earliestTime;

    /** 最晚日期 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDateTime latestTime;

    /** true 对应文案 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String trueValue;

    /** false 对应文案 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String falseValue;

    /** 总位数 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer allPlaces;

    /** 文本格式校验编码 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String validationType;

    /** 自定义正则表达式 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String validationPattern;

    /** 示例值 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String exampleValue;

    /** 数值最小值 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal minValue;

    /** 数值最大值 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal maxValue;

    /** 是否有效：true 有效，false 无效 */
    private Boolean validFlag;

    /** 逻辑删除标志：true 已删除，false 未删除 */
    @TableLogic
    private Boolean delFlag;
}

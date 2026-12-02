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

package tech.qiantong.qontology.module.basic.api.dto.dataType;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * 全局业务数据类型选项，供本体属性等模块引用；业务类型编码对应其底层基础数据类型
 */
@Data
public class BasicDataTypeOptionDTO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 业务数据类型名称 */
    private String name;

    /** 基础类型编码：0 文本、1 整数、2 小数、3 布尔、4 日期、5 枚举 */
    private String dataType;

    /** 业务数据类型说明 */
    private String description;

    /** 整数、小数类型的计量单位，例如个、元；其他类型不使用 */
    private String unit;

    /** 小数类型的小数位数，0 表示不保留小数 */
    private Integer decimalPlaces;

    /** 日期类型的格式，例如 yyyy-MM-dd HH:mm:ss */
    private String format;

    /** 枚举类型编码；与枚举来源共同定位枚举类型，不是枚举记录 ID */
    private String enumType;

    /** 枚举来源：PROJECT 当前项目版本，GLOBAL 全局；与 enumType 配合使用 */
    private String enumSource;
}

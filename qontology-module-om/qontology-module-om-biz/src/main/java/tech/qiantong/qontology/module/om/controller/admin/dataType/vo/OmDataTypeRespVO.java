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

package tech.qiantong.qontology.module.om.controller.admin.dataType.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import lombok.Data;
import tech.qiantong.qontology.core.annotation.Excel;
import tech.qiantong.qontology.module.om.enums.DataTypeEnum;

/**
 * 数据类型 Response VO 对象 om_data_type
 *
 * @author qOntology
 * @date 2026-10-16
 */
@Schema(description = "数据类型 Response VO")
@Data
public class OmDataTypeRespVO implements Serializable {

    /** 状态：0 禁用，1 启用。 */
    private Integer status;


    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    @Excel(name = "ID")
    private Long id;

    @Schema(description = "项目版本 ID，用于限定数据所属的本体版本")
    private Long versionId;

    @Schema(description = "名称", example = "")
    @Excel(name = "名称")
    private String name;

    @Schema(description = "基础类型编码：0 文本、1 整数、2 小数、3 布尔、4 日期、5 枚举", example = "")
    @Excel(name = "数据类型")
    private DataTypeEnum dataType;

    @Schema(description = "描述", example = "")
    @Excel(name = "描述")
    private String description;

    @Schema(description = "整数、小数类型的计量单位，例如个、元；其他类型不使用", example = "")
    @Excel(name = "单位")
    private String unit;

    @Schema(description = "小数类型的小数位数，0 表示不保留小数", example = "")
    @Excel(name = "小数位数")
    private Integer decimalPlaces;

    @Schema(description = "日期类型的格式，例如 yyyy-MM-dd HH:mm:ss", example = "")
    @Excel(name = "格式")
    private String format;

    @Schema(description = "枚举类型编码；与枚举来源共同定位枚举类型，不是枚举记录 ID", example = "")
    @Excel(name = "枚举类型")
    private String enumType;

    @Schema(description = "枚举来源：PROJECT 当前项目版本，GLOBAL 全局；与 enumType 配合使用")
    private String enumSource;

    /** 文本最大长度 */
    @Schema(description = "文本最大长度")
    private Integer maxLength;

    /** 文本最小长度 */
    @Schema(description = "文本最小长度")
    private Integer minLength;

    /** 最早日期 */
    @Schema(description = "最早日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime earliestTime;

    /** 最晚日期 */
    @Schema(description = "最晚日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime latestTime;

    /** true 对应文案 */
    @Schema(description = "true 对应文案")
    private String trueValue;

    /** false 对应文案 */
    @Schema(description = "false 对应文案")
    private String falseValue;

    /** 总位数 */
    @Schema(description = "总位数")
    private Integer allPlaces;

    /** 文本格式校验编码 */
    @Schema(description = "文本格式校验编码")
    private String validationType;

    /** 自定义正则表达式 */
    @Schema(description = "自定义正则表达式")
    private String validationPattern;

    /** 示例值 */
    @Schema(description = "示例值")
    private String exampleValue;

    /** 数值最小值 */
    @Schema(description = "数值最小值")
    private BigDecimal minValue;

    /** 数值最大值 */
    @Schema(description = "数值最大值")
    private BigDecimal maxValue;

    @Schema(description = "是否有效：true 有效，false 无效", example = "")
    @Excel(name = "是否有效")
    private Boolean validFlag;

    @Schema(description = "逻辑删除标志：true 已删除，false 未删除", example = "")
    @Excel(name = "删除标志")
    private Boolean delFlag;

    @Schema(description = "创建人", example = "")
    @Excel(name = "创建人")
    private String createBy;

    @Schema(description = "创建人 ID", example = "")
    @Excel(name = "创建人id")
    private Long creatorId;

    @Schema(description = "创建时间", example = "")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Schema(description = "更新人", example = "")
    @Excel(name = "更新人")
    private String updateBy;

    @Schema(description = "更新人 ID", example = "")
    @Excel(name = "更新人id")
    private Long updaterId;

    @Schema(description = "更新时间", example = "")
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @Schema(description = "备注信息", example = "")
    @Excel(name = "备注")
    private String remark;
}

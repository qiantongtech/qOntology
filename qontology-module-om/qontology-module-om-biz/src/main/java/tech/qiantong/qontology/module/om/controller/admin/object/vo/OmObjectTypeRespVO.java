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

package tech.qiantong.qontology.module.om.controller.admin.object.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.*;
import tech.qiantong.qontology.core.annotation.Excel;

/**
 * 对象类型 Response VO 对象 om_object_type
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Schema(description = "对象类型 Response VO")
@Data
public class OmObjectTypeRespVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    @Excel(name = "ID")
    private Long id;

    @Schema(description = "工作区 ID，用于限定数据所属工作区", example = "")
    @Excel(name = "工作区id")
    private Long workspaceId;

    @Schema(description = "项目版本 ID，用于限定数据所属的本体版本", example = "")
    @Excel(name = "版本id")
    private Long versionId;

    @Schema(description = "对象类型名称", example = "")
    @Excel(name = "对象类型名称")
    private String name;

    /** 对象类型颜色，格式为 #RRGGBB。 */
    private String color;

    @Schema(description = "描述", example = "")
    @Excel(name = "描述")
    private String description;

    @Schema(description = "上级对象类型 ID；根节点的父级按对象类型树规则处理", example = "")
    @Excel(name = "父级id")
    private Long parentId;

    @Schema(description = "祖级对象类型 ID 路径，用于维护对象类型层级", example = "")
    @Excel(name = "祖级列表")
    private String ancestors;

    @Schema(description = "对象类型在同级节点中的显示顺序", example = "")
    @Excel(name = "显示顺序")
    private Long orderNum;

    @Schema(description = "对象类型的属性数量")
    private Long attributeCount;

    @Schema(description = "对象类型关联的关系数量")
    private Long relationCount;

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

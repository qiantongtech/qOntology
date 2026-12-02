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

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qontology.core.annotation.Excel;
import tech.qiantong.qontology.module.basic.enums.ProjectStatusEnum;

import java.util.Date;
import java.io.Serializable;

/**
 * 项目管理 Response VO 对象 basic_project
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Schema(description = "项目管理 Response VO")
@Data
public class BasicProjectRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "项目名称")
    @Schema(description = "项目名称", example = "")
    private String name;

    @Schema(description = "项目图标路径")
    private String icon;

    @Excel(name = "项目领域")
    @Schema(description = "项目领域", example = "")
    private String domain;

    @Excel(name = "命名空间")
    @Schema(description = "命名空间", example = "")
    private String namespace;

    @Excel(name = "状态")
    @Schema(description = "状态", example = "")
    private ProjectStatusEnum status;

    @Schema(description = "责任人用户编号")
    private Long responsibleUserId;

    @Excel(name = "责任人")
    @Schema(description = "责任人姓名")
    private String responsiblePersonName;

    @Excel(name = "联系电话")
    @Schema(description = "责任人联系电话")
    private String responsiblePersonPhone;

    @Excel(name = "当前版本")
    @Schema(description = "当前版本", example = "")
    private String currentVersion;

    @Excel(name = "包含范围")
    @Schema(description = "包含范围", example = "")
    private String includeRange;

    @Excel(name = "排除范围")
    @Schema(description = "排除范围", example = "")
    private String excludeRange;

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    private String description;

    @Excel(name = "是否有效")
    @Schema(description = "是否有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志")
    @Schema(description = "删除标志", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Excel(name = "创建人id")
    @Schema(description = "创建人id", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Excel(name = "更新人id")
    @Schema(description = "更新人id", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

}

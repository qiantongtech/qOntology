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

package tech.qiantong.qontology.module.app.controller.admin.appStructTask.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qontology.core.annotation.Excel;

import java.io.Serializable;
import java.util.Date;

/**
 * 结构化抽取任务 Response VO 对象 app_struct_task
 *
 * @author qknow
 * @date 2025-02-25
 */
@Schema(description = "结构化抽取任务 Response VO")
@Data
public class AppStructTaskRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "工作区id")
    @Schema(description = "工作区id", example = "")
    private Long workspaceId;

    @Schema(description = "项目编号")
    private Long projectId;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "项目版本编号")
    private Long projectVersionId;

    @Schema(description = "项目版本名称")
    private String projectVersionName;

    @Schema(description = "所属图谱", example = "")
    private Long graphId;

    @Excel(name = "任务名称")
    @Schema(description = "任务名称", example = "")
    private String name;

    @Excel(name = "任务状态")
    @Schema(description = "任务状态", example = "")
    private Integer status;

    @Excel(name = "发布状态")
    @Schema(description = "发布状态", example = "")
    private Integer publishStatus;

    @Excel(name = "发布时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "发布时间", example = "")
    private Date publishTime;

    @Excel(name = "发布人id")
    @Schema(description = "发布人id", example = "")
    private Long publisherId;

    @Excel(name = "发布人")
    @Schema(description = "发布人", example = "")
    private String publishBy;

    @Excel(name = "更新类型")
    @Schema(description = "更新类型", example = "")
    private Integer updateType;

    @Excel(name = "更新频率")
    @Schema(description = "更新频率", example = "")
    private String updateFrequency;

    @Excel(name = "定时更新状态")
    @Schema(description = "定时更新状态", example = "")
    private Integer updateStatus;

    @Excel(name = "数据源id")
    @Schema(description = "数据源id", example = "")
    private Long datasourceId;

    @Excel(name = "数据源名称")
    @Schema(description = "数据源名称", example = "")
    private String datasourceName;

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

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "最后执行时间", example = "")
    private Date lastExecuteTime;
    @Schema(description = "执行时长", example = "")
    private Integer executeDuration;
    @Schema(description = "调度状态", example = "")
    private Integer schedulingStatus;
    /**
     * 责任人用户编号；允许显式更新为空，以支持清除责任人。
     */
    private Long responsibleUserId;

    /**
     * 保存项目时从用户资料读取的责任人姓名快照。
     */
    private String responsiblePersonName;

}


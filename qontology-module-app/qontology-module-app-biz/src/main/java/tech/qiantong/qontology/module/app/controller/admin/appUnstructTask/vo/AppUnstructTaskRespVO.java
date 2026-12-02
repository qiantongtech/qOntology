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

package tech.qiantong.qontology.module.app.controller.admin.appUnstructTask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTaskDocRel.vo.AppUnstructTaskDocRelRespVO;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/** 非结构化抽取任务 Response VO。 */
@Data
@Schema(description = "非结构化抽取任务 Response VO")
public class AppUnstructTaskRespVO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "ID")
    private Long id;
    @Schema(description = "工作区ID")
    private Long workspaceId;
    @Schema(description = "任务名称")
    private String name;
    @Schema(description = "TTL文件名称")
    private String ttlFileName;
    @Schema(description = "TTL文件存储地址")
    private String ttlFilePath;
    @Schema(description = "任务状态")
    private Integer status;
    @Schema(description = "最后执行时间")
    private Date lastExecuteTime;
    @Schema(description = "执行时长")
    private Integer executeDuration;
    /**
     * 责任人用户编号；允许显式更新为空，以支持清除责任人。
     */
    private Long responsibleUserId;

    /**
     * 保存项目时从用户资料读取的责任人姓名快照。
     */
    private String responsiblePersonName;
    @Schema(description = "发布状态")
    private Integer publishStatus;
    @Schema(description = "发布时间")
    private Date publishTime;
    @Schema(description = "发布人ID")
    private Long publisherId;
    @Schema(description = "发布人")
    private String publishBy;
    @Schema(description = "是否有效")
    private Boolean validFlag;
    @Schema(description = "删除标志")
    private Boolean delFlag;
    @Schema(description = "创建人")
    private String createBy;
    @Schema(description = "创建人ID")
    private Long creatorId;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "更新人")
    private String updateBy;
    @Schema(description = "更新人ID")
    private Long updaterId;
    @Schema(description = "更新时间")
    private Date updateTime;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "关联文件列表")
    private List<AppUnstructTaskDocRelRespVO> relPageReqVOS;
}

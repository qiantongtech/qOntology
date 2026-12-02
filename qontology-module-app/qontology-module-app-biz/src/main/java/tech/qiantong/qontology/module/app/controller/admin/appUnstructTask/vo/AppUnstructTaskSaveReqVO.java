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
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qontology.core.domain.BaseEntity;

/** 非结构化抽取任务创建/修改 Request VO。 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "非结构化抽取任务创建/修改 Request VO")
public class AppUnstructTaskSaveReqVO extends BaseEntity {
    private static final long serialVersionUID = 1L;
    @Schema(description = "ID")
    private Long id;
    @NotBlank(message = "任务名称不能为空")
    @Size(max = 256, message = "任务名称长度不能超过256个字符")
    @Schema(description = "任务名称")
    private String name;
    @NotBlank(message = "TTL文件名称不能为空")
    @Pattern(regexp = "(?i)^.*\\.ttl$", message = "请上传TTL格式文件")
    @Schema(description = "TTL文件名称")
    private String ttlFileName;
    @NotBlank(message = "TTL文件地址不能为空")
    @Schema(description = "TTL文件存储地址")
    private String ttlFilePath;
    @Schema(description = "工作区ID")
    private Long workspaceId;
    @Schema(description = "任务状态")
    private Integer status;
    @Schema(description = "发布状态")
    private Integer publishStatus;

    /**
     * 责任人用户编号；允许显式更新为空，以支持清除责任人。
     */
    private Long responsibleUserId;

    /**
     * 保存项目时从用户资料读取的责任人姓名快照。
     */
    private String responsiblePersonName;
}

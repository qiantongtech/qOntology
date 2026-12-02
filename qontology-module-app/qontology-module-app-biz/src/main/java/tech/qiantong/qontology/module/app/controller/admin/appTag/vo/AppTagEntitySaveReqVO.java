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

package tech.qiantong.qontology.module.app.controller.admin.appTag.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import tech.qiantong.qontology.core.domain.BaseEntity;
import tech.qiantong.qontology.module.app.dal.dataobject.appTag.AppTagDO;

import java.util.List;

/**
 * 实体标签 创建/修改 Request VO kg_tag_entity
 *
 * @author qknow
 * @date 2025-11-13
 */
@Schema(description = "实体标签 Response VO")
@Data
public class AppTagEntitySaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "工作区id", example = "")
    private Long workspaceId;

    @Schema(description = "图谱id", example = "")
    @NotNull(message = "图谱id不能为空")
    private Long graphId;

    @Schema(description = "标签id", example = "")
    @NotNull(message = "标签id不能为空")
    private Long tagId;

    @Schema(description = "实体id", example = "")
    @NotNull(message = "实体id不能为空")
    private Long entityId;

    @Schema(description = "描述", example = "")
    @NotBlank(message = "描述不能为空")
    @Size(max = 1024, message = "描述长度不能超过1024个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @NotBlank(message = "备注不能为空")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;

    private List<AppTagDO> tagIds;


}

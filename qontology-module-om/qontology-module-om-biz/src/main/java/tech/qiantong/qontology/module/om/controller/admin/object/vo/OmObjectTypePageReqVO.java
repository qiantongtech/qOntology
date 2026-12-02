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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import tech.qiantong.qontology.core.page.PageParam;

/**
 * 对象类型 Request VO 对象 om_object_type
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Schema(description = "对象类型 Request VO")
@Data
public class OmObjectTypePageReqVO extends PageParam {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID", example = "")
    private Long id;

    @Schema(description = "工作区 ID，用于限定数据所属工作区", example = "")
    private Long workspaceId;

    @Schema(description = "项目版本 ID，用于限定数据所属的本体版本", example = "")
    private Long versionId;

    @Schema(description = "对象类型名称", example = "")
    private String name;

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "上级对象类型 ID；根节点的父级按对象类型树规则处理", example = "")
    private Long parentId;

    @Schema(description = "祖级对象类型 ID 路径，用于维护对象类型层级", example = "")
    private String ancestors;

    @Schema(description = "对象类型在同级节点中的显示顺序", example = "")
    private Long orderNum;

    @Schema(description = "用于筛选已关联建模目标的 ID 列表", example = "")
    private List<Long> targetIdList;
}

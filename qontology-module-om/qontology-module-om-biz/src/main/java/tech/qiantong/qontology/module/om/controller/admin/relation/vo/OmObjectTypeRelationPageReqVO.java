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

package tech.qiantong.qontology.module.om.controller.admin.relation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qontology.core.page.PageParam;

/**
 * 对象关系分页查询请求
 */
@Schema(description = "对象类型关系分页请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class OmObjectTypeRelationPageReqVO extends PageParam {

    public OmObjectTypeRelationPageReqVO() {
        setPageSize(10);
    }

    @Schema(description = "工作区 ID，用于限定数据所属工作区")
    private Long workspaceId;

    @Schema(description = "项目版本 ID，用于限定数据所属的本体版本")
    private Long versionId;

    @Schema(description = "名称")
    @Size(max = 128, message = "关系名称不能超过128个字符")
    private String name;

    @Schema(description = "关系是否可逆：0 否，1 是")
    @Min(value = 0, message = "是否可逆只能为0或1")
    @Max(value = 1, message = "是否可逆只能为0或1")
    private Integer reversibleFlag;

    @Schema(description = "用于筛选已关联建模目标的 ID 列表", example = "")
    private List<Long> targetIdList;
}

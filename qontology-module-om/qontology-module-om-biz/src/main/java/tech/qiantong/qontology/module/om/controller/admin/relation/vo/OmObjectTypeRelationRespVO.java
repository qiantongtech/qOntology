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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * 对象关系响应对象
 */
@Schema(description = "对象类型关系响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class OmObjectTypeRelationRespVO extends BaseEntity {

    @Schema(description = "ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @Schema(description = "工作区 ID，用于限定数据所属工作区")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long workspaceId;

    @Schema(description = "项目版本 ID，用于限定数据所属的本体版本")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "关系起点的对象类型 ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long startTypeId;

    @Schema(description = "关系终点的对象类型 ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long endTypeId;

    @Schema(description = "关系起点的对象类型名称")
    private String startTypeName;

    @Schema(description = "关系终点的对象类型名称")
    private String endTypeName;

    @Schema(description = "关系是否可逆：0 否，1 是")
    private Integer reversibleFlag;

    @Schema(description = "可逆关系的反向名称")
    private String reverseName;

    @Schema(description = "是否有效：true 有效，false 无效")
    private Boolean validFlag;
}

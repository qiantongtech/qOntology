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

package tech.qiantong.qontology.module.om.dal.dataobject.relation;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * 对象类型关系 DO 对象 om_object_type_relation
 *
 * @author qOntology
 * @date 2026-10-13
 */
@Data
@TableName("om_object_type_relation")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OmObjectTypeRelationDO extends BaseEntity {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 工作区 ID，用于限定数据所属工作区 */
    private Long workspaceId;

    /** 项目版本 ID，用于限定数据所属的本体版本 */
    private Long versionId;

    /** 名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 关系起点的对象类型 ID */
    private Long startTypeId;

    /** 关系终点的对象类型 ID */
    private Long endTypeId;

    /** 关系起点的对象类型名称 */
    @TableField(exist = false)
    private String startTypeName;

    /** 关系终点的对象类型名称 */
    @TableField(exist = false)
    private String endTypeName;

    /** 关系是否可逆：0 否，1 是 */
    @Builder.Default
    private Integer reversibleFlag = 0;

    /** 可逆关系的反向名称 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String reverseName;

    /** 是否有效：true 有效，false 无效 */
    @Builder.Default
    private Boolean validFlag = true;

    /** 逻辑删除标志：true 已删除，false 未删除 */
    @TableLogic
    @Builder.Default
    private Boolean delFlag = false;
}

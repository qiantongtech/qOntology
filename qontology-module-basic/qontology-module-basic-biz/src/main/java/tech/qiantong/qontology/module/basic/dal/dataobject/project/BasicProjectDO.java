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

package tech.qiantong.qontology.module.basic.dal.dataobject.project;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qontology.core.domain.BaseEntity;
import tech.qiantong.qontology.module.basic.enums.ProjectStatusEnum;

/**
 * 项目管理 DO 对象 basic_project
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Data
@TableName(value = "basic_project")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("basic_project_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BasicProjectDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 项目名称
     */
    private String name;

    /** 项目展示图标路径，空字符串表示使用默认图标。 */
    private String icon;

    /**
     * 项目领域
     */
    private String domain;

    /**
     * 命名空间
     */
    private String namespace;

    /**
     * 状态
     */
    private ProjectStatusEnum status;

    /**
     * 责任人用户编号；允许显式更新为空，以支持清除责任人。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long responsibleUserId;

    /**
     * 保存项目时从用户资料读取的责任人姓名快照。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String responsiblePersonName;

    /**
     * 保存项目时从用户资料读取的联系电话快照。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String responsiblePersonPhone;

    /**
     * 当前版本
     */
    private String currentVersion;

    /**
     * 包含范围
     */
    private String includeRange;

    /**
     * 排除范围
     */
    private String excludeRange;

    /**
     * 描述
     */
    private String description;

    /**
     * 是否有效
     */
    private Boolean validFlag;

    /**
     * 删除标志
     */
    @TableLogic
    private Boolean delFlag;


}

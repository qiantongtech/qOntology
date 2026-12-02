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

package tech.qiantong.qontology.module.om.dal.dataobject.enumeration;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * 枚举数据 DO 对象 om_enum_data
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Data
@TableName(value = "om_enum_data")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写
// @KeySequence("om_enum_data_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OmEnumDataDO extends BaseEntity {

    /** 工作区 ID，用于限定数据所属工作区 */
    private Long workspaceId;

    /** 项目版本 ID，用于限定数据所属的本体版本 */
    private Long versionId;

    /** 序列化版本号 */
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 枚举数据记录 ID */
    @TableId(value = "enum_code", type = IdType.AUTO)
    private Long enumCode;

    /** 枚举项显示顺序 */
    private Long enumSort;

    /** 枚举项的显示标签 */
    private String enumLabel;

    /** 枚举项保存的业务键值 */
    private String enumValue;

    /** 枚举类型编码；与枚举来源共同定位枚举类型，不是枚举记录 ID */
    private String enumType;

    /** 状态 */
    private String status;

    /** 是否有效：true 有效，false 无效 */
    private Boolean validFlag;

    /** 逻辑删除标志：true 已删除，false 未删除 */
    @TableLogic
    private Boolean delFlag;
    /** 描述 */
    private String description;
}

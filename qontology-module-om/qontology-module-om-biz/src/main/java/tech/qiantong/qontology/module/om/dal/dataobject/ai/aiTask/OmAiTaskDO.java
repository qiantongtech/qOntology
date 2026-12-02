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

package tech.qiantong.qontology.module.om.dal.dataobject.ai.aiTask;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qontology.core.domain.BaseEntity;
import java.util.Date;

/**
 * AI辅助建模任务 DO 对象，对应表 {@code om_ai_task}。
 *
 * @author qOntology
 * @date 2026-10-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("om_ai_task")
public class OmAiTaskDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务名称。 */
    private String taskName;
    /** 任务描述。 */
    private String description;
    /** 工作区ID。 */
    private Long workspaceId;
    /** 项目版本ID。 */
    private Long versionId;
    /** 文件来源：UPLOAD 用户上传，SYSTEM 系统文件。 */
    private String fileSource;
    /** 任务状态：0待执行 1解析中 2解析成功 3解析失败。 */
    private Integer status;
    /** 当前解析阶段。 */
    private String currentStage;
    /** 候选数据数量。 */
    private Integer candidateCount;
    /** 开始时间。 */
    private Date startedTime;
    /** 完成时间。 */
    private Date finishedTime;
    /** 失败原因。 */
    private String failureReason;
    /** 删除标志。 */
    @TableLogic
    private Boolean delFlag;
}

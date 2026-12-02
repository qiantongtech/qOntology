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

package tech.qiantong.qontology.module.om.dal.dataobject.ai.aiFile;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qontology.core.domain.BaseEntity;

/**
 * AI辅助建模文件 DO 对象，对应表 {@code om_ai_file}。
 *
 * @author qOntology
 * @date 2026-10-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("om_ai_file")
public class OmAiFileDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务ID。 */
    private Long taskId;
    /** 系统文件编号；用户上传文件为空。 */
    private Long sourceFileId;
    /** 文件名称。 */
    private String fileName;
    /** 文件地址。 */
    private String fileUrl;
    /** 文件扩展名。 */
    private String fileExt;
    /** 文件大小。 */
    private Long fileSize;
    /** 内容哈希。 */
    private String contentHash;
    /** 解析状态。 */
    private Integer parseStatus;
    /** 页数。 */
    private Integer pageCount;
    /** 证据块数量。 */
    private Integer blockCount;
    /** 删除标志。 */
    @TableLogic
    private Boolean delFlag;
}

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

package tech.qiantong.qontology.module.om.controller.admin.enumeration.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qontology.core.page.PageParam;

/**
 * 枚举数据 Request VO 对象 om_enum_data
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Schema(description = "枚举数据 Request VO")
@Data
public class OmEnumDataPageReqVO extends PageParam {

    @Schema(description = "工作区 ID，用于限定数据所属工作区")
    private Long workspaceId;

    @Schema(description = "项目版本 ID，用于限定数据所属的本体版本")
    private Long versionId;

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    @Schema(description = "枚举项显示顺序", example = "")
    private Long enumSort;

    @Schema(description = "枚举项的显示标签", example = "")
    private String enumLabel;

    @Schema(description = "枚举项保存的业务键值", example = "")
    private String enumValue;

    @Schema(description = "枚举类型编码；与枚举来源共同定位枚举类型，不是枚举记录 ID", example = "")
    private String enumType;

    @Schema(description = "状态", example = "")
    private String status;
}

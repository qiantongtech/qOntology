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

package tech.qiantong.qontology.module.om.controller.admin.ai.aiTask.vo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/** AI 建模任务文件列表更新请求；仅保存文件，不启动解析。 */
@Data
public class OmAiTaskFilesUpdateReqVO {
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
    @Pattern(regexp = "UPLOAD|SYSTEM", message = "文件来源只能是 UPLOAD 或 SYSTEM")
    private String fileSource;
    private List<Long> retainedFileIds = new ArrayList<>();
    @Valid
    private List<OmAiUploadedFileReqVO> files = new ArrayList<>();
}

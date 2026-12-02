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

package tech.qiantong.qontology.module.om.controller.admin.qa.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;

/** 本体问答消息 Response VO。 */
@Data
@Schema(description = "本体问答消息 Response VO")
public class OmQaMessageRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "角色：user用户，assistant助手")
    private String role;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息状态：0正常，1中断")
    private Integer status;

    @Schema(description = "回答证据级别：INSTANCE 或 ONTOLOGY_SCHEMA")
    private String answerLevel;

    @Schema(description = "实际执行的只读 Neo4j 查询")
    private String cypher;

    @Schema(description = "关联实体")
    private List<String> entities;

    @Schema(description = "本体推理步骤")
    private List<String> reasoningSteps;

    private List<OmQaExecutionStepVO> executionSteps;

    private Long durationMs;

    @Schema(description = "回答依据")
    private List<OmQaSourceRespVO> sources;

    @Schema(description = "置信度")
    private Integer confidence;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}

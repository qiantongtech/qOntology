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

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/** 本体知识问答 Response VO。 */
@Schema(description = "本体知识问答 Response VO")
@Data
public class OmQaAnswerRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "回答内容")
    private String answer;

    @Schema(description = "所属会话ID（自动新建时为新生成的会话ID）")
    private Long sessionId;

    @Schema(description = "回答证据级别：INSTANCE 或 ONTOLOGY_SCHEMA")
    private String answerLevel;

    @Schema(description = "关联实体")
    private List<String> entities;

    @Schema(description = "置信度")
    private Integer confidence;

    @Schema(description = "本体推理步骤")
    private List<String> steps;

    private List<OmQaExecutionStepVO> executionSteps;

    private Long durationMs;

    @Schema(description = "回答依据")
    private List<OmQaSourceRespVO> sources;

    @Schema(description = "实际执行的只读 Neo4j 查询")
    private String cypher;
}

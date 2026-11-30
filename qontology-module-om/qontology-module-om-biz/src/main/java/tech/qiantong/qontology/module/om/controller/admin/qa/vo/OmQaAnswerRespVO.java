/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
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

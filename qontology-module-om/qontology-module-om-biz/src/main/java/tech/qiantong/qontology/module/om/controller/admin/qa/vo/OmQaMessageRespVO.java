/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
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

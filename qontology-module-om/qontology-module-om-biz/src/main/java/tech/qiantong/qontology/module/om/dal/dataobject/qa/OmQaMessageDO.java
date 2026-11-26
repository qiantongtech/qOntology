/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.om.dal.dataobject.qa;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import tech.qiantong.qontology.core.domain.BaseEntity;

/** 本体问答消息 DO 对象，对应表 {@code app_qa_message}。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("app_qa_message")
public class OmQaMessageDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 消息状态：正常。 */
    public static final int STATUS_OK = 0;
    /** 消息状态：中断（流被取消或出错，content 为已输出部分）。 */
    public static final int STATUS_INCOMPLETE = 1;

    /** 消息ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会话ID。 */
    private Long sessionId;
    /** 角色：user用户，assistant助手。 */
    private String role;
    /** 消息内容。 */
    private String content;
    /** 消息状态：0正常，1中断。 */
    private Integer status;
    /** done事件处理阶段编号。 */
    private String pipelineStage;
    /** 回答证据级别：INSTANCE 或 ONTOLOGY_SCHEMA。 */
    private String answerLevel;
    /** 实际执行的只读 Neo4j 查询。 */
    private String cypher;
    /** 关联实体列表（JSON 数组字符串）。 */
    private String entities;
    /** 回答依据列表（JSON 数组字符串）。 */
    private String sources;
    /** 本体推理步骤列表（JSON 数组字符串）。 */
    private String reasoningSteps;
    /** 置信度百分比。 */
    private Integer confidence;
    /** 问答耗时毫秒。 */
    private Long durationMs;
    /** 删除标志。 */
    @TableLogic
    private Boolean delFlag;
}

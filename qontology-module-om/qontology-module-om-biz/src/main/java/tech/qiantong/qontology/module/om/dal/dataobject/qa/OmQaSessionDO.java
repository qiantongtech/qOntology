/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.om.dal.dataobject.qa;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import tech.qiantong.qontology.core.domain.BaseEntity;

/** 本体问答会话 DO 对象，对应表 {@code app_qa_session}。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("app_qa_session")
public class OmQaSessionDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 会话ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 工作区ID。 */
    private Long workspaceId;
    /** 所属用户ID。 */
    private Long userId;
    /** 会话标题（首轮问题自动生成）。 */
    private String title;
    /** 项目ID。 */
    private Long projectId;
    /** 项目版本ID。 */
    private Long versionId;
    /** 最后一条消息时间。 */
    private Date lastMessageTime;
    /** 删除标志。 */
    @TableLogic
    private Boolean delFlag;
}

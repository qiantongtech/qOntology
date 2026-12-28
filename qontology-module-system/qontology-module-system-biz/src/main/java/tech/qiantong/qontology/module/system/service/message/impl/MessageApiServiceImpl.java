/*
 * Copyright (c) 2026 Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.system.service.message.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tech.qiantong.qontology.module.system.api.message.service.IMessageApiService;
import tech.qiantong.qontology.module.system.controller.admin.system.message.websocket.WebSocketMessageServer;
import tech.qiantong.qontology.module.system.dal.dataobject.message.MessageDO;
import tech.qiantong.qontology.module.system.dal.dataobject.message.enums.ExtractionTaskStatusEnums;
import tech.qiantong.qontology.module.system.dal.dataobject.message.enums.ExtractionTaskTypeEnums;
import tech.qiantong.qontology.module.system.dal.dataobject.message.enums.MessageCategoryEnums;
import tech.qiantong.qontology.module.system.dal.dataobject.message.enums.MessageEntityTypeEnums;
import tech.qiantong.qontology.module.system.dal.dataobject.message.enums.MessageFlagEnums;
import tech.qiantong.qontology.module.system.dal.dataobject.message.enums.MessageLevelEnums;
import tech.qiantong.qontology.module.system.dal.dataobject.message.enums.MessageHasReadEnums;
import tech.qiantong.qontology.module.system.dal.dataobject.message.enums.MessageModuleEnums;
import tech.qiantong.qontology.module.system.dal.mapper.message.MessageMapper;

import jakarta.annotation.Resource;
import java.util.Date;

/**
 * 供后台业务工作线程调用的消息接口实现。
 */
@Service
public class MessageApiServiceImpl implements IMessageApiService {

    @Resource
    private MessageMapper messageMapper;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void sendExtractionTaskStatus(Long operatorId, String operatorName,
                                         String taskType, Long taskId, String taskName,
                                         Integer status, String error) {
        // 系统作业创建的任务可能没有所属用户，此时没有安全的接收人，
        // 但抽取任务本身仍需正常继续执行。
        if (operatorId == null || taskId == null) {
            return;
        }

        ExtractionTaskTypeEnums taskTypeEnum = ExtractionTaskTypeEnums.from(taskType);
        String typeName = taskTypeEnum.getLabel();
        ExtractionTaskStatusEnums statusEnum = ExtractionTaskStatusEnums.from(status);
        String statusName = statusEnum.getLabel();

        String safeTaskName = taskName == null || taskName.isBlank() ? String.valueOf(taskId) : taskName;
        // 限制生成的标题和内容长度，避免超出消息表字段限制。
        if (safeTaskName.length() > 80) {
            safeTaskName = safeTaskName.substring(0, 80);
        }
        // 将任务和当前状态放入标题，便于顶部消息下拉框直接展示进度，
        // 详细信息仍保留在消息内容中。
        String title = typeName + "抽取任务【" + safeTaskName + "】" + statusName;
        StringBuilder content = new StringBuilder("任务【")
                .append(safeTaskName)
                .append("】当前状态：")
                .append(statusName);
        if (error != null && !error.isBlank()) {
            content.append("。原因：").append(error.length() > 1500 ? error.substring(0, 1500) : error);
        }

        MessageDO message = new MessageDO();
        String createBy = operatorName == null || operatorName.isBlank() ? "系统" : operatorName;
        // 任务发起人同时作为消息接收人。由于后续状态变化可能在没有 HTTP
        // 安全上下文的线程中执行，因此这些字段必须显式赋值，不能依赖 MyBatis 自动填充。
        message.setSenderId(operatorId);
        message.setReceiverId(operatorId);
        message.setTitle(title);
        message.setContent(content.toString());
        // 抽取任务消息默认归类为“通知”。
        message.setCategory(MessageCategoryEnums.NOTIFICATION.getCode());
        message.setMsgLevel(statusEnum == ExtractionTaskStatusEnums.FAILED
                ? MessageLevelEnums.WARNING.getCode() : MessageLevelEnums.NORMAL.getCode());
        message.setModule(MessageModuleEnums.EXTRACTION.getCode());
        message.setEntityType(MessageEntityTypeEnums.EXTRACTION_TASK.getCode());
        message.setEntityId(taskId);
        message.setEntityUrl("/app/" + taskTypeEnum.getPath() + "/detail?taskId=" + taskId);
        message.setHasRead(MessageHasReadEnums.WD.getCode());
        message.setHasRetraction(MessageFlagEnums.NO.getCode());
        message.setValidFlag(Boolean.TRUE);
        message.setDelFlag(MessageFlagEnums.NO.getCode());
        message.setCreatorId(operatorId);
        message.setCreateBy(createBy);
        message.setUpdaterId(operatorId);
        message.setUpdateBy(createBy);
        Date now = new Date();
        message.setCreateTime(now);
        message.setUpdateTime(now);

        messageMapper.insert(message);
        // 提交后再推送，接收人打开消息时即可查询并标记已读。
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                WebSocketMessageServer.notifyInboxChanged(operatorId);
            }
        });
    }
}

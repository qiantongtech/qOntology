/*
 * Copyright (c) 2026 Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.system.api.message.service;

/**
 * 供其他业务模块调用的系统消息接口。
 *
 * <p>接口显式接收执行人身份，因此也可以在没有 HTTP 安全上下文的后台工作线程中调用。</p>
 */
public interface IMessageApiService {

    /**
     * 保存抽取任务状态消息，并推送给发起执行的执行人。
     *
     * @param operatorId   发起抽取并接收消息的用户 ID
     * @param operatorName 用户显示名称
     * @param taskType   抽取任务类型：结构化或非结构化
     * @param taskId     抽取任务 ID
     * @param taskName   抽取任务名称
     * @param status     任务状态编码
     * @param error      可选的失败详情
     */
    void sendExtractionTaskStatus(Long operatorId, String operatorName,
                                  String taskType, Long taskId, String taskName,
                                  Integer status, String error);
}

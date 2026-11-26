/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.om.controller.admin.qa.vo;

import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

/** 本体知识问答 SSE 事件。 */
@Data
@AllArgsConstructor
public class OmQaStreamEventVO {

    private String type;
    private String stage;
    private String status;
    private String message;
    private Object data;
    private long timestamp;

    /**
     * 创建普通问答事件。
     *
     * @param type    事件类型
     * @param stage   处理阶段
     * @param status  阶段状态
     * @param message 前端展示文案
     * @param data    事件数据
     * @return SSE 事件
     */
    public static OmQaStreamEventVO of(String type, String stage, String status, String message, Object data) {
        return new OmQaStreamEventVO(type, stage, status, message, data, Instant.now().toEpochMilli());
    }

    /**
     * 创建错误事件，不向客户端暴露内部异常堆栈。
     *
     * @param message 可展示的错误信息
     * @return SSE 错误事件
     */
    public static OmQaStreamEventVO error(String message) {
        return of("error", null, "failed", message, List.of());
    }
}

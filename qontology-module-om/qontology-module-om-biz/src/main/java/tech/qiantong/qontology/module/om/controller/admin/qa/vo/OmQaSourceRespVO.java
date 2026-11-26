/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.om.controller.admin.qa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 本体知识问答来源 Response VO。 */
@Schema(description = "本体知识问答来源 Response VO")
@Data
public class OmQaSourceRespVO {

    @Schema(description = "来源类型")
    private String type;

    @Schema(description = "来源标题")
    private String title;

    @Schema(description = "来源说明")
    private String detail;
}

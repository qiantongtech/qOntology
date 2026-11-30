package tech.qiantong.qontology.module.om.controller.admin.qa.vo;

import java.util.List;
import lombok.Data;

/** 可展示、可回放的执行结果摘要。 */
@Data
public class OmQaExecutionStepVO {
    private String id;
    private String title;
    private String status;
    private String summary;
    private List<String> details = List.of();
    private long startedAt;
    private long durationMs;
}

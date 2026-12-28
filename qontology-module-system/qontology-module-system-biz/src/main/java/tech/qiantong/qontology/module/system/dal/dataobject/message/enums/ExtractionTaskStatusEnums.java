package tech.qiantong.qontology.module.system.dal.dataobject.message.enums;

/** 抽取任务状态及展示文案。 */
public enum ExtractionTaskStatusEnums {
    UNEXECUTED(0, "未执行"),
    IN_PROGRESS(1, "进行中"),
    COMPLETED(2, "已完成"),
    FAILED(3, "执行失败"),
    QUEUED(4, "队列中"),
    UNKNOWN(-1, "状态已更新");

    private final Integer code;
    private final String label;

    ExtractionTaskStatusEnums(Integer code, String label) {
        this.code = code;
        this.label = label;
    }

    public Integer getCode() { return code; }
    public String getLabel() { return label; }

    public static ExtractionTaskStatusEnums from(Integer code) {
        for (ExtractionTaskStatusEnums status : values()) {
            if (status.code.equals(code)) return status;
        }
        return UNKNOWN;
    }
}

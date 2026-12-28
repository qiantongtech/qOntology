package tech.qiantong.qontology.module.system.dal.dataobject.message.enums;

/** 抽取任务类型及展示信息。 */
public enum ExtractionTaskTypeEnums {
    STRUCTURED("结构化", "structTask"),
    UNSTRUCTURED("非结构化", "unstructTask");

    private final String label;
    private final String path;

    ExtractionTaskTypeEnums(String label, String path) {
        this.label = label;
        this.path = path;
    }

    public String getLabel() { return label; }
    public String getPath() { return path; }

    public static ExtractionTaskTypeEnums from(String value) {
        return UNSTRUCTURED.getLabel().equals(value) ? UNSTRUCTURED : STRUCTURED;
    }
}

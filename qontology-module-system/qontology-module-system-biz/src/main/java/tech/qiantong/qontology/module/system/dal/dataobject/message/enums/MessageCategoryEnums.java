package tech.qiantong.qontology.module.system.dal.dataobject.message.enums;

/** 消息类型（对应 system_dict_data.message_category）。 */
public enum MessageCategoryEnums {
    NOTIFICATION(0, "通知"),
    ANNOUNCEMENT(1, "公告"),
    APPROVAL(2, "审批"),
    OTHER(3, "其他");

    private final Integer code;
    private final String label;

    MessageCategoryEnums(Integer code, String label) {
        this.code = code;
        this.label = label;
    }

    public Integer getCode() { return code; }
    public String getLabel() { return label; }
}

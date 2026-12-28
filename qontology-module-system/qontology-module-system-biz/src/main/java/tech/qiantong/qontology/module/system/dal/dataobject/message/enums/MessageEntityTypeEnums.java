package tech.qiantong.qontology.module.system.dal.dataobject.message.enums;

/** 消息关联实体类型。 */
public enum MessageEntityTypeEnums {
    EXTRACTION_TASK(1);

    private final Integer code;

    MessageEntityTypeEnums(Integer code) { this.code = code; }

    public Integer getCode() { return code; }
}

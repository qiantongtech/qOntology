package tech.qiantong.qontology.module.system.dal.dataobject.message.enums;

/** 消息等级。 */
public enum MessageLevelEnums {
    IMPORTANT(0),
    NORMAL(1),
    WARNING(2);

    private final Integer code;

    MessageLevelEnums(Integer code) { this.code = code; }

    public Integer getCode() { return code; }
}

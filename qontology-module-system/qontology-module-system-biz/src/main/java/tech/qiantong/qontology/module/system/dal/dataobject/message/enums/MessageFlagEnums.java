package tech.qiantong.qontology.module.system.dal.dataobject.message.enums;

/** 消息整型标志位。 */
public enum MessageFlagEnums {
    NO(0),
    YES(1);

    private final Integer code;

    MessageFlagEnums(Integer code) { this.code = code; }

    public Integer getCode() { return code; }
}

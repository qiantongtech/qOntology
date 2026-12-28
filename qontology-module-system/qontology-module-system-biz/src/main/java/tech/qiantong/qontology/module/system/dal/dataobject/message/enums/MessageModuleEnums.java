package tech.qiantong.qontology.module.system.dal.dataobject.message.enums;

/** 消息所属模块。 */
public enum MessageModuleEnums {
    EXTRACTION(0);

    private final Integer code;

    MessageModuleEnums(Integer code) { this.code = code; }

    public Integer getCode() { return code; }
}

package cn.fintecher.fplms.common.enums;

public enum OutboundSceneEnum implements EnumMessage{


    /**
     * 拨号1
     */
    DIAL_ONE("拨号1"),
    /**
     * 拨号2
     */
    DIAL_TWO("拨号2"),
    /**
     * 一键多呼
     */
    MULTI_CALL("一键多呼"),

    /**
     * 工作手机
     */
    WORK_PHONE("工作手机"),

    /**
     * 拨号3
     */
    DIAL_SIM("拨号3"),

    ;

    private String desc;

    OutboundSceneEnum(String desc) {
        this.desc = desc;
    }
}

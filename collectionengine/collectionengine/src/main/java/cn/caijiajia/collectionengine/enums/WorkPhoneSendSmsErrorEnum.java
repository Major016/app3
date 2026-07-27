package cn.caijiajia.collectionengine.enums;

/**
 * 工作手机发送短信错误枚举
 */
public enum WorkPhoneSendSmsErrorEnum {
    ACTION_SERIAL_REPEAT(3000,"actionSerial重复"),
    UID_NOT_EXIST(3001,"uid对应的数据不存在"),
    DEVICE_ID_NOT_EXIST(3002,"deviceId对应的数据不合法"),
    TEMPLATE_CODE_NOT_EXIST(3003,"templateCode对应的数据不合法"),
    CASE_INFO_STATUS_STOP(3004,"案件停催"),
    OWEN_PHONE_NOT_EXIST(3005,"本人注册手机号不存在"),
    OWEN_PHONE_STATUS_STOP(3006,"本人注册手机号停止发短信"),
    STRATEGY_ERROR(3007,"策略报错"),

    STRATEGY_IS_NULL(3008,"策略为空"),
    STRATEGY_REFUSE(3009,"策略拒绝"),

    AOCHUANG_SEND_ERROR(3010,"奥创发送失败"),

    PARAM_IS_NULL(3011,"参数为空"),

    STRATEGY_SIM_PHONE_IS_NULL(3012,"simPhone为空"),
    SIM_SLOT_INVALID(3013,"simSlot不合法"),
    ;
    private Integer code;
    private String msg;

    WorkPhoneSendSmsErrorEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

}

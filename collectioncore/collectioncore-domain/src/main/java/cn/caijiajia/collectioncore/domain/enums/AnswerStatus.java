package cn.caijiajia.collectioncore.domain.enums;

import java.util.stream.Stream;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 16:49
 */
public enum AnswerStatus {

    CONNECTED(0, "已接通"),
    RING_MISSED(1,"振铃未接"),
    SHUT_DOWN(2,"关机"),
    EMPTY_NUMBER(3,"空号"),
    CLOSING_DOWN(4,"停机"),
    ON_THE_PHONE(5,"正在通话中"),
    USER_REFUSED(6,"用户拒接"),
    NOT_AVAILABLE(7,"无法接通"),
    TEM_OUT_OF_SERVICE(8,"暂停服务"),
    USER_BUSY(9,"用户正忙"),
    INCORRECT_DIALING_MODE(10,"拨打方式不正确"),
    CALL_IN_RESTRICTION(11,"呼入限制"),
    CALL_REMINDER(12,"来电提醒"),
    CALL_FORWARDING_FAILED(13,"呼叫转移失败"),
    NETWORK_BUSY(14,"网络忙"),
    NO_ANSWER(15,"无人接听"),
    ARREARS(16,"欠费"),
    CAN_NOT_ANSWER(17,"无法接听"),
    CHANGE_NUMBER(18,"改号"),
    LINE_FAULT(19,"线路故障"),
    DIAL_LATER(20,"稍后再拨"),
    BUSY_TONE(21,"忙音"),
    CRBT(22,"彩铃"),
    UNRECOGNIZED_TONE(23,"未识别的提示音"),
    MUTE(24,"静音"),
    UNKNOWN_REASON(25,"未知的原因"),
    RING_BACK_TONE(26,"回铃音");

    private int code;
    private String value;

    AnswerStatus(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static AnswerStatus valueOf(Integer code) {
        return Stream.of(AnswerStatus.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}

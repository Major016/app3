package cn.caijiajia.aresplus.dto.enums;

/**
 * 公证停催业务类型
 * @author liuyafei
 */

public enum NotaryBusinessTypeEnum {
    STOP_CALL("STOP_CALL", "停催"),

    REDUCE("REDUCE", "减免"),

    NEGOTIATE_REPAYMENT("NEGOTIATE_REPAYMENT", "协商还款"),
    ;

    String code;
    String desc;

    NotaryBusinessTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}

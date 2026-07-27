package cn.fintecher.fplms.service.service.enums;

/**
 * 一键多呼外显状态
 */
public enum MultiCallStatusEnum {


    PENDING("-1", "外呼未开始(待外呼)"),

    IN_PROGRESS("1", "通话中"),

    COMPLETED("2", "通话完成)"),


    UNREACHED("3", "通话完成(未接通/异常)"),

    LOST_CALL("4", "通话完成(呼损)"),
    ;

    private final String code;
    private final String desc;

    MultiCallStatusEnum(String code, String desc) {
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

package cn.fintecher.fplms.common.enums;

/**
 * 排班类型-给前端用
 *
 * @author shijianpeng
 */
public enum SchedulingType implements EnumMessage {
    /**
     * 仅限排班
     */
    SCHEDULING_ONLY("SCHEDULING_ONLY", "仅限排班"),
    SCHEDULING_INCLUDE("SCHEDULING_INCLUDE", "包含排班"),
    NO_LIMIT("NO_LIMIT", "不设限");

    private final String code;
    private final String desc;

    SchedulingType(String code, String desc) {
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

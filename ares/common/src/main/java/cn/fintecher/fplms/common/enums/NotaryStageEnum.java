package cn.fintecher.fplms.common.enums;

public enum NotaryStageEnum implements EnumMessage{

    APPLY("APPLY", "申请"),

    EXECUTE("EXECUTE", "执行"),


    ;

    String code;
    String desc;

    NotaryStageEnum(String code, String desc) {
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

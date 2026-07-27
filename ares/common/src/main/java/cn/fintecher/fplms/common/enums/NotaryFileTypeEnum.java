package cn.fintecher.fplms.common.enums;

public enum NotaryFileTypeEnum implements EnumMessage{

    LOAN("LOAN", "借款"),

    GUARANTEE("GUARANTEE", "担保"),

    EXECUTE("EXECUTE", "执行"),

    APPLY("APPLY", "申请"),

    OTHER("OTHER", "其他"),

    CUSTOMER("CUSTOMER", "客户信息"),

    SUPPLEMENT("SUPPLEMENT", "补充"),


    ;

    String code;
    String desc;


    NotaryFileTypeEnum(String code, String desc) {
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

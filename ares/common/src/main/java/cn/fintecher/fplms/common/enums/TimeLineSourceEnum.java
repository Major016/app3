package cn.fintecher.fplms.common.enums;

public enum TimeLineSourceEnum implements EnumMessage {


    SHUHE("SHUHE", "数禾"),

    OTHER("OTHER", "其他"),



    ;
    private String code;
    private String desc;

    TimeLineSourceEnum(String code, String desc) {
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

package cn.fintecher.fplms.service.model;

public enum ContactSourceEnum {
    ORI_SYS("ori_sys","原始"),
    PHN_SYS("phn_sys","号码平台");
    private String code;
    private String desc;

    ContactSourceEnum(String code, String desc) {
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

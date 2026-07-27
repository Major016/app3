package cn.caijiajia.aresplus.dto.enums.notary;


public enum NotaryFlagEnum {

    NOTARY_WAIT(0, "未签署"),

    SUCCESS(1, "已签署"),

    NOTARY_APPLY(2, "签署中"),

    NOTARY_EXCEPTION(3, "签署失败"),

    ;

    Integer code;
    String desc;

    NotaryFlagEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}

package cn.caijiajia.themis.domain.enums;

/**
 * 凭证类型
 */
public enum CertEnum {

    LOAN("LOAN", "借款凭证"),

    COMPENSATION("COMPENSATION", "代偿凭证")
    ;

    String code;
    String desc;

    CertEnum(String code, String desc) {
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

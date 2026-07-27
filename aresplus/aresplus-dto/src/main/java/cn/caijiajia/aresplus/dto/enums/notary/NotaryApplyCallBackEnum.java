package cn.caijiajia.aresplus.dto.enums.notary;

/**
 * 公证申请回调
 * @author liuyafei
 */

public enum NotaryApplyCallBackEnum {

    NOTARY_TO_BE_ISSUED("104025", "公证待出证"),

    NOTARY_HAS_BEEN_ISSUED("104035", "公证已出证"),

    CANCEL("104040", "撤销"),

    ;

    String code;
    String desc;

    NotaryApplyCallBackEnum(String code, String desc) {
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

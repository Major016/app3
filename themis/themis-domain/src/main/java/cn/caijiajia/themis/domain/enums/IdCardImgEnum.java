package cn.caijiajia.themis.domain.enums;

/**
 * 身份证照片类型
 */
public enum IdCardImgEnum {

    /**
     * Idcard front id card img enum.
     */
    IDCARD_FRONT("IDCARD_FRONT", "身份证正面"),
    /**
     * Idcard back id card img enum.
     */
    IDCARD_BACK("IDCARD_BACK", "身份证背面"),
    ;

    private String code;
    private String desc;

    IdCardImgEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets code.
     *
     * @return the code
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets desc.
     *
     * @return the desc
     */
    public String getDesc() {
        return desc;
    }


}

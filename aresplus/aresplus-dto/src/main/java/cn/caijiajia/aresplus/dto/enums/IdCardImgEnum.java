package cn.caijiajia.aresplus.dto.enums;

/**
 * 身份证照片类型
 */
public enum IdCardImgEnum {

    IDCARD_FRONT("IDCARD_FRONT", "身份证正面"),
    IDCARD_BACK("IDCARD_BACK", "身份证背面"),
    FACE("FACE01", "意愿人脸"),
    LIVENESS_DATA("LIVENESS_DATA", "意愿视频"),

    ;

    private String code;
    private String desc;

    IdCardImgEnum(String code, String desc) {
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

package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
public enum QualityDataTypeEnum {


    /**
     * 质检meta元数据类型
     */
    AUDIO("audio", "录音"),

    TEXT("text", "文本"),

    WORK_PHONE("workPhone", "页面拨打"),

    GENESYS("genesys", "手机拨打"),

    DU_YAN("duyan", "度言"),

    MSG_TYPE("MSG", "短信文本类型"),

    WECHAT_TYPE("WECHAT", "微信文本类型"),

    WECHAT("WECHAT", "微信"),

    SMS("SMS", "短信"),

    UN_KNOW("UN_KNOW", "未知"),

    HECC("hecc", "自建呼叫中心");


    private final String code;
    private final String value;

    QualityDataTypeEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}

package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
public enum CycleQualityTypeEnum {


    /**
     * 循环回调类型
     */
    ASR("ASR", "语音识别完成回调"),
    AI("AI", "智能质检完成回调"),
    MANUAL("MANUAL", "人工复检回调");


    private final String code;
    private final String value;

    CycleQualityTypeEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static CycleQualityTypeEnum getEnum(String code) {
        for (CycleQualityTypeEnum cleQualityTypeEnum : values()) {
            if (cleQualityTypeEnum.getCode().equals(code)) {
                return cleQualityTypeEnum;
            }
        }
        return null;
    }
}

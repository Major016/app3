package cn.caijiajia.collectioncore.domain.enums.cycle;


public enum CycleCallBackTypeEnum {


    QUALITY_GROUP_RESULT_AUTO("QUALITY_GROUP_RESULT_AUTO", "AI机器质检回调"),
    QUALITY_GROUP_RESULT_HM("QUALITY_GROUP_RESULT_HM", "人工审核回调");

    private final String code;
    private final String value;

    CycleCallBackTypeEnum(String code, String value) {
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

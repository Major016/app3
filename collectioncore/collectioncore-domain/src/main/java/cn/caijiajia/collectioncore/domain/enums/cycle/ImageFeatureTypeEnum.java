package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author liuxiang2640
 * @date 2022/4/2
 * description: 画像类型
 */
public enum ImageFeatureTypeEnum {


    /**
     * 画像类型
     */
    GOOD("GOOD", "好"),
    BAD("BAD", "坏"),
    NORMAL("NORMAL", "普通"),
    PREMISE("PREMISE", "前置条件"),
    UN_KNOW("UN_KNOW", "未知");


    private final String code;
    private final String value;

    ImageFeatureTypeEnum(String code, String value) {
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

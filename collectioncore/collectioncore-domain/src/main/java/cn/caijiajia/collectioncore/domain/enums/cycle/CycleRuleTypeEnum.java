package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author liuxiang2640
 * @date 2022/4/2
 * description: 标签类型
 */
public enum CycleRuleTypeEnum {


    /**
     * 标签类型
     */
    Positive("Positive", "加分"),
    Negative("Negative", "扣分"),
    Portrait("Portrait", "画像"),
    Premise("Premise", "前提");


    private final String code;
    private final String value;

    CycleRuleTypeEnum(String code, String value) {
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

package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * 计算日类型
 */
public enum CalculationDayType {
    /**
     * 是
     */
    CURRENT_MONTH("CURRENT_MONTH", "当月"),
    /**
     * 否
     */
    LAST_MONTH("LAST_MONTH", "上月"),
    ;

    private final String code;
    private final String desc;

    CalculationDayType(String code, String desc) {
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

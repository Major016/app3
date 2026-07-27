package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * PerformComparisonInputType
 *
 * @author shijianpeng
 */
public enum PerformComparisonInputType {
    /**
     * 比例录入
     */
    PROPORTION("PROPORTION", "比例录入"),

    /**
     *
     */
    MANU("MANU", "手工录入"),
    ;

    private final String code;
    private final String desc;

    PerformComparisonInputType(String code, String desc) {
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
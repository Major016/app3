package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * CommonFlag
 *
 * @author shijianpeng
 */
public enum PlanFrequency {
    /**
     * 是
     */
    MONTH("MONTH", "每月"),
    /**
     * 否
     */
    DAY("DAY", "每天"),
    ;

    private final String code;
    private final String desc;

    PlanFrequency(String code, String desc) {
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

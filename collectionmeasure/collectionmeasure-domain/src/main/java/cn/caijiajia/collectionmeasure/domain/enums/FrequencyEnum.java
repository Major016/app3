package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * @author wangdayong
 */

public enum FrequencyEnum {

    MANUAL("manual", "手动"),
    BY_DAY("byday", "按日"),
    BY_MONTH("bymonth", "按月");

    private final String code;
    private final String desc;

    FrequencyEnum(String code, String desc) {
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

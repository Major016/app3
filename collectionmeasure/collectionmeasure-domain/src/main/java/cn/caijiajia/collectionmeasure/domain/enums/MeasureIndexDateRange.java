package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * 指标-日期范围
 *
 * @author shijianpeng
 */
@Getter
public enum MeasureIndexDateRange {
    /**
     * 当天
     */
    TODAY("TODAY", "当天"),
    /**
     * 本月~上半月
     */
    CURRENT_UP_HALF_MONTH("CURRENT_UP_HALF_MONTH", "本月~上半月"),
    /**
     * 本月~下半月
     */
    CURRENT_DOWN_HALF_MONTH("CURRENT_DOWN_HALF_MONTH", "本月~下半月"),
    /**
     * 本月至当天
     */
    UNTILDAY("UNTILDAY", "本月至当天"),
    /**
     * 上个月
     */
    LASTMONTH("LASTMONTH", "上个月"),
    /**
     * 上个月~上半月
     */
    LAST_UP_HALF_MONTH("LAST_UP_HALF_MONTH", "上个月~上半月"),
    /**
     * 上个月~下半月
     */
    LAST_DOWN_HALF_MONTH("LAST_DOWN_HALF_MONTH", "上个月~下半月"),
    ;

    private final String code;
    private final String desc;

    MeasureIndexDateRange(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}

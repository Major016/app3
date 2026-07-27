package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

import java.util.stream.Stream;

/**
 * 指标-统计函数
 *
 * @author shijianpeng
 */
@Getter
public enum MeasureIndexFunction {
    /**
     * 平均数
     */
    AVG("AVG", "平均数"),
    /**
     * 累计
     */
    SUM("SUM", "累计"),

    /**
     * 最大值
     */
    MAX("MAX","最大值"),

    /**
     * 最小值
     */
    MIN("MIN","最小值"),

    /**
     * 最小值
     */
    MEDIAN("MEDIAN","中位数"),
    ;

    private final String code;
    private final String desc;

    MeasureIndexFunction(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MeasureIndexFunction getByCode(String function) {
        return Stream.of(MeasureIndexFunction.values()).filter(type -> function.equals(type.getCode()))
                .findFirst().orElse(null);
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}

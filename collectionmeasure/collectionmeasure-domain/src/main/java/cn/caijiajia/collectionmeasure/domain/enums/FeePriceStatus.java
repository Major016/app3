package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * @author admin
 */

public enum FeePriceStatus {

    FAILURE("1", "已失效"),
    EFFECTIVE("2", "生效中"),
    STAY("3", "待生效");

    private final String code;
    private final String desc;

    FeePriceStatus(String code, String desc) {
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

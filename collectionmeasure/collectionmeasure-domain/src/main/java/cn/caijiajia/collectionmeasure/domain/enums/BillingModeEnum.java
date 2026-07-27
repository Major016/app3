package cn.caijiajia.collectionmeasure.domain.enums;

import java.util.Objects;
import java.util.stream.Stream;

public enum BillingModeEnum {

    CONTRACT("contract", "合同制"),
    PRICE("price", "单价制"),
    COMMISSION("commission","佣金制");

    private final String code;
    private final String desc;

    BillingModeEnum(String code, String desc) {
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

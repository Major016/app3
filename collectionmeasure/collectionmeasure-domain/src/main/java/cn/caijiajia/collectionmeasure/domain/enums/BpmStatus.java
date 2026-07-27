package cn.caijiajia.collectionmeasure.domain.enums;

import java.util.Objects;
import java.util.stream.Stream;

public enum BpmStatus {

    INIT(1, "审批中"),
    APPROVAL_PASS(2, "审批通过"),
    APPROVAL_REFUSE(3,"审批不通过");

    private final Integer code;
    private final String desc;

    BpmStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static BpmStatus valueOf(Integer code) {
        return Stream.of(BpmStatus.values()).filter(type -> Objects.equals(code, type.getCode()))
                .findFirst().orElse(null);
    }
}

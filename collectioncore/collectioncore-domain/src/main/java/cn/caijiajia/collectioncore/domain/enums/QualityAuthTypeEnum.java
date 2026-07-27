package cn.caijiajia.collectioncore.domain.enums;

import java.util.stream.Stream;

/**
 * @author wdy
 * @date 2022-02-15
 */
public enum QualityAuthTypeEnum {
    CLASSIFY("CLASSIFY", "违规分类"),
    ILLEGAL_ITEM("ILLEGAL_ITEM","违规项"),
    PARAM("PARAM","自定义参数");

    private String code;
    private String value;

    QualityAuthTypeEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static OutbondTarget valueOf(Integer code) {
        return Stream.of(OutbondTarget.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}

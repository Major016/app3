package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

import java.util.stream.Stream;

/**
 * @author sukailiang
 * @date 2023/09/08
 * description: 供应商类型枚举
 */
@Getter
public enum SupplierTypeEnum {

    LINE("line", "线路"),
    SMS("sms", "短信"),
    AI("AI", "AI"),
    OUT_SOURCE("outsource", "委外"),
    MEDIATE("mediate", "调解"),
    LEGAL_ACTION("legal", "法诉"),
    WORKPHONE("workphone", "工作手机"),
    WORKPHONE_CARD("phonecard", "工作手机卡"),
    TECHNICAL_SERVICE("technical", "技术服务"),
    OTHER("other", "其他");

    private final String code;
    private final String desc;

    SupplierTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static SupplierTypeEnum getDesc(String code) {
        return Stream.of(SupplierTypeEnum.values()).filter(type -> type.getCode().equals(code))
                .findFirst().orElse(null);
    }
}

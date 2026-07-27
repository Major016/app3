package cn.caijiajia.collectionmeasure.domain.enums;

import java.util.stream.Stream;

/**
 * @author Vinson
 * @description: 指标加工类型枚举
 * @date 2023/7/24 11:28
 */
public enum IndexProcessTypeEnum {

    SYSTEM("SYSTEM","原生指标"),
    CUSTOM_GC("CUSTOM","公式指标"),
    CUSTOM_PM("CUSTOM","排名指标"),
    CUSTOM_DZ("CUSTOM","对照指标"),
    CUSTOM_TJ("CUSTOM","统计指标");

    private String code;

    private String desc;

    IndexProcessTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static IndexProcessTypeEnum getByName(String name) {
        return Stream.of(IndexProcessTypeEnum.values()).filter(type -> name.equals(type.name()))
                .findFirst().orElse(null);
    }
}



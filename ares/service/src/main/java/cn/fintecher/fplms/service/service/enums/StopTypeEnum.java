package cn.fintecher.fplms.service.service.enums;

import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Objects;

public enum StopTypeEnum {
    CASE("CASE", "案件停催"),
    PHONE("PHONE", "号码停催"),
    SMS("SMS", "短信停催"),
    ;
    private String type;
    private String desc;

    StopTypeEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public static StopTypeEnum findByType(String type) {
        for (StopTypeEnum e : StopTypeEnum.values()) {
            if (Objects.equals(e.getType(), type)) {
                return e;
            }
        }
        throw new CjjClientException(500, "停催类型错误");
    }

}

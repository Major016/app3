package cn.fintecher.fplms.service.service.enums;

import java.util.Objects;

/**
 * 号码社会关系映射枚举
 */
public enum PhoneUserRelationMapEnum {
    USER_SELF("本人", "USER_RELATION_SELF", "本人"),
    USER_FAMILY("家人", "USER_RELATION_FAMILY", "家人"),
    USER_FRIEND("朋友", "USER_RELATION_FRIEND", "朋友"),
    USER_COLLEAGUE("同事", "USER_RELATION_COLLEAGUE", "同事"),
    USER_SPOUSE("配偶", "USER_RELATION_SPOUSE", "配偶"),
    USER_OTHER("其他", "USER_RELATION_OTHER", "其他"),
    ;
    private String aresValue;
    private String platformValue;
    private String desc;

    PhoneUserRelationMapEnum(String aresValue, String platformValue, String desc) {
        this.aresValue = aresValue;
        this.platformValue = platformValue;
        this.desc = desc;
    }

    public String getAresValue() {
        return aresValue;
    }

    public String getPlatformValue() {
        return platformValue;
    }

    public String getDesc() {
        return desc;
    }

    public static PhoneUserRelationMapEnum findByAresValue(String value) {
        for (PhoneUserRelationMapEnum e : PhoneUserRelationMapEnum.values()) {
            if (Objects.equals(e.getAresValue(), value)) {
                return e;
            }
        }
        return PhoneUserRelationMapEnum.USER_OTHER;
    }

}

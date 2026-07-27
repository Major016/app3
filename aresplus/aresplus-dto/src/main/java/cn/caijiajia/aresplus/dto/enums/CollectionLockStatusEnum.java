package cn.caijiajia.aresplus.dto.enums;

/**
 * 锁单状态
 * @author liuyafei
 */

public enum CollectionLockStatusEnum {
    LOCK("LOCK", "锁单"),

    UNLOCK("UNLOCK", "解锁"),
    ;

    String code;
    String desc;

    CollectionLockStatusEnum(String code, String desc) {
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

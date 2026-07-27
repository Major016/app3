package cn.caijiajia.aresplus.dto.enums;

/**
 * 公证来源
 */
public enum NotaryShowPageEnum {

    YES("YES", "是"),
    NO("NO", "否"),
    ;

    private String type;
    private String desc;

    NotaryShowPageEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }


}

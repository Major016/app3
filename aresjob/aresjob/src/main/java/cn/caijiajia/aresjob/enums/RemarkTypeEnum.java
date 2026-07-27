package cn.caijiajia.aresjob.enums;

/**
 * 日志备注
 *
 * @author shijianpeng
 */
public enum RemarkTypeEnum {
    /**
     * 自动退出
     */
    AUTO_LOGIN_OUT("AUTO_LOGIN_OUT", "自动退出"),
    ;
    private final String name;
    private final String desc;

    RemarkTypeEnum(String name, String desc) {
        this.name = name;
        this.desc = desc;
    }

    public String getName() {
        return name;
    }

    public String getDesc() {
        return desc;
    }

}

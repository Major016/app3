package cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin;

/**
 * 是否默认卡
 *
 * @author shijianpeng
 */
public enum CardDefault {
    /**
     * 默认卡
     */
    DEFAULT("01", "默认卡"),
    NOT_DEFAULT("02", "非默认卡");

    private final String code;
    private final String desc;

    CardDefault(String code, String desc) {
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

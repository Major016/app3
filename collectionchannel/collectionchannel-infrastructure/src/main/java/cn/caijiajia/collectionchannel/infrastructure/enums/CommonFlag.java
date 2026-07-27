package cn.caijiajia.collectionchannel.infrastructure.enums;

/**
 * CommonFlag
 *
 * @author shijianpeng
 */
public enum CommonFlag {
    /**
     * CommonFlag
     */
    YES("是"),
    Y("是"),
    NO("否"),
    N("否");

    private final String Desc;

    CommonFlag(String desc) {
        Desc = desc;
    }

    public String getDesc() {
        return Desc;
    }
}

package cn.caijiajia.collection.common.constant;

/**
 * 催收状态
 *
 * @author shijianpeng
 */
public enum CollectionStatusEnum {
    /**
     * 入催
     */
    IN("入催"),
    /**
     * 出催
     */
    OUT("出催"),
    ;

    private final String desc;

    CollectionStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return this.desc;
    }

}

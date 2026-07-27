package cn.fintecher.fplms.service.service.enums;

/**
 * 催收状态
 *
 * @author shijianpeng
 */
public enum CollectionStatus {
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

    CollectionStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return this.desc;
    }

}

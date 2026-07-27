package cn.caijiajia.collectioncore.domain.enums;

/**
 * BatchOrSingleEnum
 * @author liuxiang2640
 * @date 2024/4/30
 * description: BatchOrSingleEnum
 */
public enum BatchOrSingleEnum {
    SINGLE("单个"),
    BATCH("批量");
    private final String desc;

    BatchOrSingleEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}

package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * PerformComparisonIsAll
 *
 * @author shijianpeng
 */
public enum PerformComparisonIsAll {
    /**
     * 全部
     */
    ALL("ALL", "全部"),
    /**
     * 其他
     */
    OTHER("OTHER", "其他"),
    ;

    private final String code;
    private final String desc;

    PerformComparisonIsAll(String code, String desc) {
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

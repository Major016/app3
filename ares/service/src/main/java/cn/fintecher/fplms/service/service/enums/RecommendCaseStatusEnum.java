package cn.fintecher.fplms.service.service.enums;

/**
 * 案件推荐状态
 *
 * @author shijianpeng
 */
public enum RecommendCaseStatusEnum {
    /**
     * 待处理
     */
    PENDING("待处理"),
    /**
     * 处理中
     */
    PROCESSING("处理中"),
    /**
     * 已处理
     */
    PROCESSED("已处理"),
    /**
     * 已还清
     */
    PAID_OFF("已还清"),
    ;

    private final String desc;

    RecommendCaseStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

}

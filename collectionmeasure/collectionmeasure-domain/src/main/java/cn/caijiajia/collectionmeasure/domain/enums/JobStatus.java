package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * JobStatus
 *
 * @author shijianpeng
 */
public enum JobStatus {
    /**
     * 运行中
     */
    RUNNING("RUNNING", "运行中"),
    /**
     * 暂停
     */
    PAUSED("PAUSED", "暂停"),
    /**
     * 已完成
     */
    DONE("DONE", "已完成"),
    /**
     * 完成
     */
    OVER("OVER", "完成"),
    ;

    private final String code;
    private final String desc;

    JobStatus(String code, String desc) {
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

package cn.caijiajia.collectioncore.domain.enums.aidecision;

/**
 * 大脑批次 Job 执行状态
 *
 * @author claude
 * @date 2026/05/24
 */
public enum BrainBatchJobStatusEnum {

    CREATED("CREATED", "已创建"),
    RUNNING("RUNNING", "执行中"),
    PAUSED("PAUSED", "已暂停"),
    DONE("DONE", "已完成");

    private final String code;
    private final String desc;

    BrainBatchJobStatusEnum(String code, String desc) {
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

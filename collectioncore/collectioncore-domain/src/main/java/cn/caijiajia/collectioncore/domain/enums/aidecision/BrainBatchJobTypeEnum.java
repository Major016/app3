package cn.caijiajia.collectioncore.domain.enums.aidecision;

/**
 * 大脑批次 Job 类型
 *
 * @author claude
 * @date 2026/05/24
 */
public enum BrainBatchJobTypeEnum {

    BRAIN_CASE_INIT("BRAIN_CASE_INIT", "大脑案件初始化"),
    BRAIN_SCHEDULE_INIT("BRAIN_SCHEDULE_INIT", "大脑 Schedule 初始化");

    private final String code;
    private final String desc;

    BrainBatchJobTypeEnum(String code, String desc) {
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

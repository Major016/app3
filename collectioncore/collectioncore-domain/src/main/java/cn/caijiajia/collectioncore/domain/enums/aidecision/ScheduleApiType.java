package cn.caijiajia.collectioncore.domain.enums.aidecision;

/**
 * 大脑 API 类型枚举
 * <p>
 * 对应 schedule_api_log 表的 api_type 字段，区分审计日志记录的大脑 API 调用类型。
 * </p>
 *
 * <ul>
 *   READY    - 大脑就绪探测 GET /brain/ready
 *   SCHEDULE - 案件 Schedule 拉取 GET /brain/schedule/{case_id}/{uid}
 * </ul>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
public enum ScheduleApiType {

    READY("READY", "大脑就绪探测"),
    SCHEDULE("SCHEDULE", "Schedule拉取");

    private final String code;
    private final String desc;

    ScheduleApiType(String code, String desc) {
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

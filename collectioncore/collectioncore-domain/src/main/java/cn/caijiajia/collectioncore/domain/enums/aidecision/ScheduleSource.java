package cn.caijiajia.collectioncore.domain.enums.aidecision;

/**
 * 案件执行计划数据来源枚举
 * <p>
 * 对应 case_schedule 表的 source 字段，标识 Schedule 数据的获取方式，
 * 用于区分正常调用和降级场景。
 * </p>
 *
 * <ul>
 *   SCHEDULE_API          - 正常从大脑 API 拉取
 *   FALLBACK_PREV_DAY     - 降级：沿用上日 Schedule
 *   DEFAULT_CONSERVATIVE  - 降级：首次入催默认保守策略（仅短信）
 * </ul>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
public enum ScheduleSource {

    SCHEDULE_API("SCHEDULE_API", "大脑API拉取"),
    FALLBACK_PREV_DAY("FALLBACK_PREV_DAY", "降级-上日Schedule"),
    DEFAULT_CONSERVATIVE("DEFAULT_CONSERVATIVE", "降级-默认保守策略");

    private final String code;
    private final String desc;

    ScheduleSource(String code, String desc) {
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

package cn.caijiajia.collectioncore.domain.enums.aidecision;

/**
 * 小脑决策触发类型枚举
 * <p>
 * 对应 decision_api_log 表的 trigger_type 字段。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
public enum TriggerType {

    ON_TIMER("ON_TIMER", "定时触发"),
    ON_EVENT("ON_EVENT", "事件驱动");

    private final String code;
    private final String desc;

    TriggerType(String code, String desc) {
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

package cn.caijiajia.collectioncore.domain.enums.aidecision;

/**
 * 小脑决策事件类型枚举
 * <p>
 * 对应 decision_api_log 表的 event_type 字段，
 * trigger_type=ON_EVENT 时标识具体的事件类型。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
public enum EventType {

    ACTION_RESULT("ACTION_RESULT", "动作执行结果回流（含成功/失败/被拦截，由 result_code 区分）"),
    REPAYMENT_SUCCESS("REPAYMENT_SUCCESS", "用户主动还款"),
    STOP_COLLECTION("STOP_COLLECTION", "停催事件（含投诉、人工介入、特殊交涉等触发的全面停催）"),
    APP_LOGIN("APP_LOGIN", "用户登录 App");

    private final String code;
    private final String desc;

    EventType(String code, String desc) {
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

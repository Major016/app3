package cn.caijiajia.collectioncore.domain.enums.aidecision;

/**
 * 催收动作类型枚举
 * <p>
 * 对应 execution_schedule 和 action_execute_record 中的 action_type 字段，
 * 表示大小脑决策输出的催收动作类型。
 * </p>
 *
 * @author claude
 * @date 2026/05/08
 */
public enum ActionType {

    CALL_SELF("CALL_SELF", "拨打本人电话"),
    CALL_THIRD("CALL_THIRD", "拨打三方电话"),
    SEND_SMS("SEND_SMS", "发送催收短信"),
    DEDUCTION("DEDUCTION", "发起代扣");

    private final String code;
    private final String desc;

    ActionType(String code, String desc) {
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

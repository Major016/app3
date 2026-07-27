package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程结束原因枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum FlowEndReason {

    /** 正常完成 */
    COMPLETED("COMPLETED"),

    /** 转人工 */
    TRANSFER_TO_HUMAN("TRANSFER_TO_HUMAN"),

    /** 升级 */
    ESCALATE("ESCALATE"),

    /** 驻留次数超限 */
    STAY_COUNT_EXCEEDED("STAY_COUNT_EXCEEDED"),

    /** 会话超时 */
    SESSION_TIMEOUT("SESSION_TIMEOUT"),

    /** 异常 */
    ERROR("ERROR"),

    /** 异常-转人工（callApi/模板渲染异常时自动转人工） */
    ERROR_TRANSFER_TO_HUMAN("ERROR_TRANSFER_TO_HUMAN"),

    /** 异常-退出流程（callApi exceptionHandling=exitFlow） */
    ERROR_EXIT_FLOW("ERROR_EXIT_FLOW"),

    /** 用户关闭 */
    USER_CLOSED("USER_CLOSED");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    FlowEndReason(String code) {
        this.code = code;
    }

    /**
     * 获取编码值。
     *
     * @return 编码值
     */
    public String getCode() {
        return code;
    }
}

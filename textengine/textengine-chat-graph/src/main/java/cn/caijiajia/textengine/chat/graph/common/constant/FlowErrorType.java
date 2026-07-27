package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程级错误类型枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum FlowErrorType {

    /** 模板渲染失败 */
    TEMPLATE_RENDER_FAILED("TEMPLATE_RENDER_FAILED"),

    /** 条件判断无匹配 */
    JUDGEMENT_NO_MATCH("JUDGEMENT_NO_MATCH"),

    /** 条件表达式执行异常 */
    CONDITION_EVAL_ERROR("CONDITION_EVAL_ERROR"),

    /** LLM 调用失败 */
    LLM_CALL_FAILED("LLM_CALL_FAILED"),

    /** LLM 结果解析失败 */
    LLM_PARSE_FAILED("LLM_PARSE_FAILED"),

    /** 外部API调用失败 */
    API_CALL_FAILED("API_CALL_FAILED"),

    /** 必填参数为空 */
    REQUIRED_PARAM_NULL("REQUIRED_PARAM_NULL"),

    /** 子流程执行异常 */
    SUB_FLOW_ERROR("SUB_FLOW_ERROR"),

    /** 子流程嵌套超限 */
    SUB_FLOW_DEPTH_EXCEEDED("SUB_FLOW_DEPTH_EXCEEDED"),

    /** 节点执行器未找到 */
    EXECUTOR_NOT_FOUND("EXECUTOR_NOT_FOUND"),

    /** 引擎级别错误（主循环异常、节点不存在、步数超限等） */
    ENGINE_ERROR("ENGINE_ERROR"),

    /** 未知错误 */
    UNKNOWN("UNKNOWN");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    FlowErrorType(String code) {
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

    /**
     * 根据编码值查找枚举实例。
     *
     * @param code 编码值
     * @return 对应的枚举实例
     * @throws IllegalArgumentException 找不到对应枚举时抛出
     */
    public static FlowErrorType fromCode(String code) {
        for (FlowErrorType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown FlowErrorType code: " + code);
    }
}

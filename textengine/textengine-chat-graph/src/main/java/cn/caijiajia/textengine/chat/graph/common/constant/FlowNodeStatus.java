package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程节点状态枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum FlowNodeStatus {

    /** 渲染回复中 */
    RENDERING_REPLY("RENDERING_REPLY"),

    /** 调用服务中 */
    CALLING_SERVICE("CALLING_SERVICE"),

    /** 收集参数中 */
    COLLECTING("COLLECTING"),

    /** 等待用户输入 */
    WAITING_INPUT("WAITING_INPUT"),

    /** 已完成 */
    COMPLETED("COMPLETED"),

    /** 失败 */
    FAILED("FAILED");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    FlowNodeStatus(String code) {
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

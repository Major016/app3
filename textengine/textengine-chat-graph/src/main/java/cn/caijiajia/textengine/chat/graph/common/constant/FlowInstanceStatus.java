package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程实例状态枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum FlowInstanceStatus {

    /** 已初始化 */
    INITIALIZED("INITIALIZED"),

    /** 执行中 */
    EXECUTING("EXECUTING"),

    /** 暂停（等待用户输入） */
    PAUSED("PAUSED"),

    /** 已结束 */
    ENDED("ENDED");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    FlowInstanceStatus(String code) {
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

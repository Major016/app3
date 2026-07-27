package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程类型枚举。
 *
 * @author wuyongle
 * @date 2026-05-09
 */
public enum FlowType {

    /** 主流程 */
    MAIN("MAIN", "主流程"),

    /** 子流程 */
    SUB("SUB", "子流程");

    private final String code;
    private final String desc;

    FlowType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据编码获取枚举。
     *
     * @param code 编码
     * @return 枚举值，不存在返回 null
     */
    public static FlowType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (FlowType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为子流程。
     *
     * @param code 流程类型编码
     * @return true 表示子流程
     */
    public static boolean isSubFlow(String code) {
        return SUB.code.equals(code);
    }
}

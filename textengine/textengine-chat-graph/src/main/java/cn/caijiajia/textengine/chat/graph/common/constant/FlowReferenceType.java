package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程引用类型枚举。
 * <p>
 * 对应 flow_reference 表的 ref_type 字段。
 * </p>
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public enum FlowReferenceType {

    /**
     * API服务引用
     */
    API("API", "API服务引用"),

    /**
     * 子流程引用
     */
    SUB_FLOW("SUB_FLOW", "子流程引用");

    private final String code;
    private final String desc;

    FlowReferenceType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 获取引用类型编码。
     *
     * @return 编码
     */
    public String getCode() {
        return code;
    }

    /**
     * 获取引用类型描述。
     *
     * @return 描述
     */
    public String getDesc() {
        return desc;
    }
}

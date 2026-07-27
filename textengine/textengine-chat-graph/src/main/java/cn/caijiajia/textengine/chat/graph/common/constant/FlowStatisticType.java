package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程统计类型枚举。
 * <p>
 * 对应 flow_statistic 表的 stat_type 字段。
 * </p>
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public enum FlowStatisticType {

    /**
     * 结构统计：节点数、边数、API数、各类型节点统计
     */
    STRUCTURE("STRUCTURE", "结构统计"),

    /**
     * 会话变量：slot变量定义列表
     */
    SLOT_VAR("SLOT_VAR", "会话变量"),

    /**
     * API数据：API调用产生的数据变量
     */
    API_DATA("API_DATA", "API数据"),

    /**
     * 变量引用关系：变量的写入节点和读取节点关系
     */
    VAR_REF("VAR_REF", "变量引用关系"),

    /**
     * 随路参数：流程入口定义的随路参数列表
     */
    VENDOR_PARAM("VENDOR_PARAM", "随路参数");

    private final String code;
    private final String desc;

    FlowStatisticType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 获取统计类型编码。
     *
     * @return 编码
     */
    public String getCode() {
        return code;
    }

    /**
     * 获取统计类型描述。
     *
     * @return 描述
     */
    public String getDesc() {
        return desc;
    }
}

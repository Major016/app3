package cn.caijiajia.textengine.chat.graph.common.constant;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.ConditionEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.DirectEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.UserSayEdge;

/**
 * 流程边类型枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum FlowEdgeType {

    /** 直连边（无条件跳转） */
    DIRECT("direct", DirectEdge.class),

    /** 条件边（Aviator 表达式） */
    CONDITION("condition", ConditionEdge.class),

    /** 用户意图边（基于用户输入的意图分类） */
    USER_SAY("userSay", UserSayEdge.class),

    /** 默认边（所有条件不满足时的兜底） */
    DEFAULT("default", null);

    /** 编码值 */
    private final String code;

    /** 边配置类型 */
    private final Class<?> yamlEdgeClass;

    /**
     * 构造方法。
     *
     * @param code 编码值
     * @param yamlEdgeClass 对应的YAML解析边类
     */
    FlowEdgeType(String code, Class<?> yamlEdgeClass) {
        this.code = code;
        this.yamlEdgeClass = yamlEdgeClass;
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
     * 获取YAML解析边类。
     *
     * @return 对应的边类，DEFAULT类型返回null
     */
    public Class<?> getYamlEdgeClass() {
        return yamlEdgeClass;
    }

    /**
     * 根据编码值查找枚举实例。
     *
     * @param code 编码值
     * @return 对应的枚举实例
     * @throws IllegalArgumentException 找不到对应枚举时抛出
     */
    public static FlowEdgeType fromCode(String code) {
        for (FlowEdgeType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown FlowEdgeType code: " + code);
    }
}

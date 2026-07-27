package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程实例类型枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum InstanceType {

    /** 生产实例 */
    PROD("PROD"),

    /** 灰度实例 */
    GRAY("GRAY"),

    /** 试运行实例 */
    DRY_RUN("DRY_RUN"),

    /** 测试实例 */
    TEST("TEST");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    InstanceType(String code) {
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
    public static InstanceType fromCode(String code) {
        for (InstanceType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown InstanceType code: " + code);
    }

    /**
     * 根据流程版本状态推断实例类型。
     *
     * @param status 流程版本状态
     * @return 对应的实例类型
     */
    public static InstanceType fromVersionStatus(FlowVersionStatus status) {
        if (status == FlowVersionStatus.PUBLISHED) {
            return PROD;
        }
        if (status == FlowVersionStatus.GRAY) {
            return GRAY;
        }
        if (status == FlowVersionStatus.DRY_RUN) {
            return DRY_RUN;
        }
        return PROD;
    }
}

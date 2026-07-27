package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程版本操作类型枚举。
 * <p>
 * 定义流程版本的所有操作类型，用于记录版本状态变更日志。
 * 存储到数据库时使用 code 字段值。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
public enum FlowVersionAction {

    /** 新建版本 */
    CREATE("CREATE", "新建版本"),

    /** 删除版本 */
    DELETE_VERSION("DELETE_VERSION", "删除版本"),

    /** 开始空跑 */
    START_DRY_RUN("START_DRY_RUN", "开始空跑"),

    /** 结束空跑 */
    END_DRY_RUN("END_DRY_RUN", "结束空跑"),

    /** 再次空跑 */
    RESTART_DRY_RUN("RESTART_DRY_RUN", "再次空跑"),

    /** 开始灰度 */
    START_GRAY("START_GRAY", "开始灰度"),

    /** 调整灰度 */
    ADJUST_GRAY("ADJUST_GRAY", "调整灰度"),

    /** 发布 */
    PUBLISH("PUBLISH", "发布"),

    /** 回滚 */
    ROLLBACK("ROLLBACK", "回滚"),

    /** 自动废弃 */
    AUTO_DEPRECATE("AUTO_DEPRECATE", "自动废弃");

    /** 编码值，存储到数据库 */
    private final String code;

    /** 中文描述 */
    private final String desc;

    FlowVersionAction(String code, String desc) {
        this.code = code;
        this.desc = desc;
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
     * 获取中文描述。
     *
     * @return 中文描述
     */
    public String getDesc() {
        return desc;
    }

    /**
     * 根据编码值获取枚举实例。
     *
     * @param code 编码值
     * @return 对应的枚举实例
     * @throws IllegalArgumentException 如果编码值不存在
     */
    public static FlowVersionAction fromCode(String code) {
        for (FlowVersionAction action : values()) {
            if (action.code.equals(code)) {
                return action;
            }
        }
        throw new IllegalArgumentException("Unknown FlowVersionAction code: " + code);
    }
}

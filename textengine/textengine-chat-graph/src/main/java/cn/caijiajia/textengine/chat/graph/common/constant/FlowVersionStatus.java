package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程版本状态枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum FlowVersionStatus {

    /** 草稿 */
    DRAFT("DRAFT", "草稿"),

    /** 试运行 */
    DRY_RUN("DRY_RUN", "空跑中"),

    /** 试运行结束 */
    DRY_RUN_DONE("DRY_RUN_DONE", "空跑结束"),

    /** 灰度中 */
    GRAY("GRAY", "灰度中"),

    /** 已发布 */
    PUBLISHED("PUBLISHED", "已发布"),

    /** 已废弃 */
    DEPRECATED("DEPRECATED", "已废弃"),

    /** 已归档 */
    ARCHIVED("ARCHIVED", "已归档");

    /** 编码值 */
    private final String code;
    private final String desc;

    /**
     * 构造方法。
     *
     * @param code 编码值
     * @param desc 描述
     */
    FlowVersionStatus(String code, String desc) {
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
     * 根据编码值查找枚举实例。
     *
     * @param code 编码值
     * @return 对应的枚举实例
     * @throws IllegalArgumentException 找不到对应枚举时抛出
     */
    public static FlowVersionStatus fromCode(String code) {
        for (FlowVersionStatus type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown FlowVersionStatus code: " + code);
    }
}

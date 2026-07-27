package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 版本操作动作枚举。
 *
 * @author AI
 * @date 2026-05-09
 */
public enum VersionAction {

    /** 新建版本 */
    CREATE("CREATE"),

    /** 开始空跑 */
    START_DRY_RUN("START_DRY_RUN"),

    /** 结束空跑 */
    END_DRY_RUN("END_DRY_RUN"),

    /** 再次空跑 */
    RESTART_DRY_RUN("RESTART_DRY_RUN"),

    /** 回滚 */
    ROLLBACK("ROLLBACK"),

    /** 开始灰度 */
    START_GRAY("START_GRAY"),

    /** 调整灰度 */
    ADJUST_GRAY("ADJUST_GRAY"),

    /** 发布 */
    PUBLISH("PUBLISH"),

    /** 自动废弃 */
    AUTO_DEPRECATE("AUTO_DEPRECATE"),

    /** 删除版本 */
    DELETE_VERSION("DELETE_VERSION");

    private final String code;

    VersionAction(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static VersionAction fromCode(String code) {
        for (VersionAction action : values()) {
            if (action.code.equals(code)) {
                return action;
            }
        }
        throw new IllegalArgumentException("Unknown VersionAction code: " + code);
    }
}

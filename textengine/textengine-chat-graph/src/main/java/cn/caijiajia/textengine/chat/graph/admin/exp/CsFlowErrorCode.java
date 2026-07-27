package cn.caijiajia.textengine.chat.graph.admin.exp;

/**
 * CS-Flow 错误码枚举
 *
 * @author wuyongle
 * @date 2026-05-09
 */
public enum CsFlowErrorCode {

    // ==================== 通用错误 10xx ====================

    /**
     * 租户信息缺失
     */
    TENANT_CODE_MISSING(1003, "租户编码缺失"),

    /**
     * 用户信息缺失
     */
    USER_INFO_MISSING(1004, "用户信息缺失"),

    // ==================== 流程错误 11xx ====================

    /**
     * 流程不存在
     */
    FLOW_NOT_EXISTS(1101, "流程不存在"),

    /**
     * 流程名称已存在
     */
    FLOW_NAME_ALREADY_EXISTS(1103, "流程名称已存在"),

    /**
     * 流程编码已存在
     */
    FLOW_CODE_EXISTS(1104, "流程编码已存在"),

    /**
     * 流程编码格式错误
     */
    INVALID_FLOW_CODE_FORMAT(1106, "流程编码仅允许小写字母、数字和下划线，且以小写字母开头"),

    /**
     * 流程非初始化状态
     */
    FLOW_NOT_INITIALIZED(1110, "流程非初始化状态"),

    /**
     * 流程非停用状态
     */
    FLOW_NOT_DISABLED(1111, "流程非停用状态"),

    /**
     * 流程非启用状态
     */
    FLOW_NOT_ENABLED(1112, "流程非启用状态"),

    /**
     * 流程已停用
     */
    FLOW_IS_DISABLED(1113, "流程已停用"),

    /**
     * 子流程被已启用的主流程引用
     */
    SUB_FLOW_REFERENCED_BY_ENABLED_MAIN(1114, "子流程被已启用的主流程引用"),

    // ==================== 版本错误 12xx ====================

    /**
     * 版本不存在
     */
    VERSION_NOT_FOUND(1201, "版本不存在"),

    /**
     * 不能删除唯一版本
     */
    VERSION_DELETE_ONLY_VERSION(1213, "不能删除流程唯一版本"),

    /**
     * 版本状态不允许此操作
     */
    VERSION_STATUS_NOT_ALLOWED(1214, "版本状态不允许此操作"),

    /**
     * 版本配置内容为空
     */
    VERSION_CONFIG_EMPTY(1215, "版本配置内容为空"),

    /**
     * 没有已发布版本
     */
    NO_PUBLISHED_VERSION(1218, "没有已发布版本"),

    /**
     * 存在进行中的版本
     */
    HAS_IN_PROGRESS_VERSION(1220, "存在进行中的版本"),

    // ==================== 测试场景错误 13xx ====================

    /**
     * 场景名称为空
     */
    SCENARIO_NAME_EMPTY(1301, "场景名称不能为空"),

    /**
     * 场景名称重复
     */
    SCENARIO_NAME_DUPLICATED(1302, "场景名称已存在"),

    /**
     * 默认场景重复
     */
    SCENARIO_DEFAULT_DUPLICATED(1303, "每个流程只能有一个默认场景"),

    /**
     * 场景YAML格式错误
     */
    SCENARIO_YAML_PARSE_ERROR(1304, "场景YAML格式错误"),

    /**
     * 场景不存在
     */
    SCENARIO_NOT_FOUND(1306, "测试场景不存在");

    private final int code;
    private final String message;

    CsFlowErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    /**
     * 获取完整的错误信息
     *
     * @return 完整错误信息，格式：code: message
     */
    public String getFullMessage() {
        return code + ": " + message;
    }

    /**
     * 根据错误码获取枚举
     *
     * @param code 错误码
     * @return 对应的枚举，未找到时返回 null
     */
    public static CsFlowErrorCode fromCode(int code) {
        for (CsFlowErrorCode error : values()) {
            if (error.code == code) {
                return error;
            }
        }
        return null;
    }
}

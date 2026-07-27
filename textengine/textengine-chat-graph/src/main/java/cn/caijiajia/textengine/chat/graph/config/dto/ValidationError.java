package cn.caijiajia.textengine.chat.graph.config.dto;

/**
 * 校验错误。
 * <p>
 * 用于表示流程配置校验过程中发现的错误或警告。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public class ValidationError {

    /**
     * 错误级别: ERROR-错误, WARN-警告
     */
    private String level;

    /**
     * 错误位置路径。
     * 例如: "nodes[0].edges[0].to", "vendorParams[1].name"
     */
    private String path;

    /**
     * 错误编码。
     * 例如: "EDGE_TARGET_NOT_FOUND", "DUPLICATE_NODE_CODE"
     */
    private String code;

    /**
     * 错误描述。
     */
    private String message;

    /**
     * 默认构造函数。
     */
    public ValidationError() {
    }

    /**
     * 全参构造函数。
     *
     * @param level   错误级别
     * @param path    错误位置路径
     * @param code    错误编码
     * @param message 错误描述
     */
    public ValidationError(String level, String path, String code, String message) {
        this.level = level;
        this.path = path;
        this.code = code;
        this.message = message;
    }

    /**
     * 创建错误级别的校验错误。
     *
     * @param path    错误位置路径
     * @param code    错误编码
     * @param message 错误描述
     * @return ValidationError 实例
     */
    public static ValidationError error(String path, String code, String message) {
        return new ValidationError("ERROR", path, code, message);
    }

    /**
     * 创建警告级别的校验错误。
     *
     * @param path    错误位置路径
     * @param code    错误编码
     * @param message 错误描述
     * @return ValidationError 实例
     */
    public static ValidationError warn(String path, String code, String message) {
        return new ValidationError("WARN", path, code, message);
    }

    // ======================== Getter/Setter ========================

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "ValidationError{" +
                "level='" + level + '\'' +
                ", path='" + path + '\'' +
                ", code='" + code + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}

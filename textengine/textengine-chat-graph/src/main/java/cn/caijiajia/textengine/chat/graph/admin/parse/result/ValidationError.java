package cn.caijiajia.textengine.chat.graph.admin.parse.result;

/**
 * 校验错误。
 * <p>
 * 用于表示流程配置校验过程中发现的错误。
 * 包含错误位置（path 或行号）和错误描述两个核心信息。
 * <p>
 * path 可以是：
 * <ul>
 *   <li>精确路径：nodes[0].edges[0].to</li>
 *   <li>行号格式：line:6</li>
 *   <li>简单标识：nodes、yaml</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public class ValidationError {

    /**
     * 错误位置路径。
     * 例如: "nodes[0].edges[0].to", "line:6", "nodes", "yaml"
     */
    private String path;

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
     * @param path    错误位置路径
     * @param message 错误描述
     */
    public ValidationError(String path, String message) {
        this.path = path;
        this.message = message;
    }

    /**
     * 创建校验错误。
     *
     * @param path    错误位置路径
     * @param message 错误描述
     * @return ValidationError 实例
     */
    public static ValidationError error(String path, String message) {
        return new ValidationError(path, message);
    }

    /**
     * 创建校验错误（使用行号）。
     * <p>
     * 行号会被格式化为 "line:N" 格式存入 path。
     *
     * @param line    错误所在行号（从1开始）
     * @param message 错误描述
     * @return ValidationError 实例
     */
    public static ValidationError error(int line, String message) {
        return new ValidationError(line > 0 ? "line:" + line : null, message);
    }

    // ======================== Getter/Setter ========================

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("ValidationError{");
        if (path != null) {
            sb.append("path='").append(path).append("', ");
        }
        sb.append("message='").append(message).append("'}");
        return sb.toString();
    }
}

package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

/**
 * YAML解析异常。
 * <p>
 * 当YAML语法错误或结构不符合预期时抛出。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public class YamlParseException extends RuntimeException {

    /**
     * 错误路径。
     */
    private final String path;

    /**
     * 错误编码。
     */
    private final String code;

    public YamlParseException(String message) {
        super(message);
        this.path = null;
        this.code = "YAML_SYNTAX_ERROR";
    }

    public YamlParseException(String message, String path, String code) {
        super(message);
        this.path = path;
        this.code = code;
    }

    public YamlParseException(String message, Throwable cause) {
        super(message, cause);
        this.path = null;
        this.code = "YAML_SYNTAX_ERROR";
    }

    public String getPath() {
        return path;
    }

    public String getCode() {
        return code;
    }
}

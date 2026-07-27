package cn.caijiajia.textengine.chat.graph.admin.parse.exception;

import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;

import java.util.Collections;
import java.util.List;

/**
 * YAML 校验异常。
 * <p>
 * 当 YAML 配置校验失败时抛出，包含所有校验错误详情。
 * 统一用于 YAML 语法错误和业务规则校验失败。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
public class YamlValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 校验错误列表 */
    private final List<ValidationError> errors;

    /**
     * 构造函数。
     *
     * @param errors 校验错误列表
     */
    public YamlValidationException(List<ValidationError> errors) {
        super(buildMessage(errors));
        this.errors = Collections.unmodifiableList(errors);
    }

    /**
     * 获取校验错误列表。
     *
     * @return 错误列表
     */
    public List<ValidationError> getErrors() {
        return errors;
    }

    /**
     * 构建异常消息。
     */
    private static String buildMessage(List<ValidationError> errors) {
        if (errors == null || errors.isEmpty()) {
            return "YAML校验失败";
        }

        StringBuilder sb = new StringBuilder("YAML校验失败，共").append(errors.size()).append("个错误：\n");
        for (ValidationError error : errors) {
            sb.append(error.getPath()).append(": ")
                    .append(error.getMessage()).append("\n");
        }

        return sb.toString();
    }
}

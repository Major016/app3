package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.config.dto.ValidationError;

import java.util.Collections;
import java.util.List;

/**
 * 流程校验异常。
 * <p>
 * 当YAML配置校验失败时抛出，包含所有校验错误详情。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
public class ValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 校验错误列表 */
    private final List<ValidationError> errors;

    /**
     * 构造函数。
     *
     * @param errors 校验错误列表
     */
    public ValidationException(List<ValidationError> errors) {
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
            return "流程校验失败";
        }

        StringBuilder sb = new StringBuilder("流程校验失败，共").append(errors.size()).append("个错误：\n");
        for (int i = 0; i < errors.size() && i < 5; i++) {
            ValidationError error = errors.get(i);
            sb.append("  [").append(error.getCode()).append("] ")
                    .append(error.getPath()).append(": ")
                    .append(error.getMessage()).append("\n");
        }
        if (errors.size() > 5) {
            sb.append("  ... 还有").append(errors.size() - 5).append("个错误\n");
        }
        return sb.toString();
    }
}

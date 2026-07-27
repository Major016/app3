package cn.caijiajia.textengine.chat.graph.admin.parse.result;

import lombok.Getter;

import java.util.Collections;
import java.util.List;

/**
 * 解析结果。
 * <p>
 * 统一的解析结果结构，包含数据和校验错误列表。
 * 调用方通过 {@link #isValid()} 判断解析是否成功，
 * 通过 {@link #getErrors()} 获取详细的校验错误信息。
 *
 * @param <T> 解析后的数据类型
 * @author wuyongle
 * @date 2026-05-15
 */
@Getter
public class ParseResult<T> {

    /** 解析后的数据（校验失败时可能为 null 或部分数据） */
    private final T data;

    /** 校验错误列表（成功时为空列表） */
    private final List<ValidationError> errors;

    /**
     * 构造函数。
     *
     * @param data   解析后的数据
     * @param errors 校验错误列表
     */
    public ParseResult(T data, List<ValidationError> errors) {
        this.data = data;
        this.errors = errors != null ? errors : Collections.emptyList();
    }

    /**
     * 是否校验通过。
     *
     * @return true-通过，false-有错误
     */
    public boolean isValid() {
        return errors.isEmpty();
    }

    /**
     * 创建成功的解析结果。
     *
     * @param data 解析后的数据
     * @param <T>  数据类型
     * @return 解析结果
     */
    public static <T> ParseResult<T> success(T data) {
        return new ParseResult<>(data, Collections.emptyList());
    }

    /**
     * 创建失败的解析结果。
     *
     * @param errors 校验错误列表
     * @param <T>    数据类型
     * @return 解析结果
     */
    public static <T> ParseResult<T> failure(List<ValidationError> errors) {
        return new ParseResult<>(null, errors);
    }

    /**
     * 创建失败的解析结果（带部分数据）。
     *
     * @param data   部分解析数据
     * @param errors 校验错误列表
     * @param <T>    数据类型
     * @return 解析结果
     */
    public static <T> ParseResult<T> of(T data, List<ValidationError> errors) {
        return new ParseResult<>(data, errors);
    }

    /**
     * 将校验错误列表格式化为消息字符串。
     * <p>
     * 用于在业务层抛出异常或返回错误响应时，将错误列表转换为可读的描述信息。
     *
     * @return 格式化的错误消息，无错误时返回空字符串
     */
    public String formatErrors() {
        if (errors.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("配置校验失败，共").append(errors.size()).append("个错误：");
        for (int i = 0; i < errors.size(); i++) {
            ValidationError error = errors.get(i);
            if (i > 0) {
                sb.append("；");
            }
            sb.append(error.getPath()).append(": ").append(error.getMessage());
        }
        return sb.toString();
    }
}

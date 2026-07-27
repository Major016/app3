package cn.caijiajia.textengine.exp;

import cn.caijiajia.textengine.enums.OpenAiErrorEnum;
import lombok.Getter;

/**
 * OpenAI业务异常：封装OpenAI错误枚举，全局异常处理器按枚举返回标准错误
 */
@Getter
public class OpenAiBizException extends RuntimeException {
    /**
     * OpenAI错误枚举（绑定type/code/HTTP状态码）
     */
    private final OpenAiErrorEnum errorEnum;

    /**
     * OpenAiBizException
     *
     * @param errorEnum errorEnum
     * @param message message
     */
    public OpenAiBizException(OpenAiErrorEnum errorEnum, String message) {
        super(message);
        this.errorEnum = errorEnum;
    }
}

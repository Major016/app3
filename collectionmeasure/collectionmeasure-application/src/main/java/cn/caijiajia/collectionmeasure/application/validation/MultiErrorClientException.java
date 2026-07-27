package cn.caijiajia.collectionmeasure.application.validation;

import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Collections;
import java.util.List;

/**
 * 包含多个错误详情的客户端异常
 * @author wukaiho
 * @date 2025/9/29
 * description: MultiErrorClientException
 */
public class MultiErrorClientException extends CjjClientException {
    private static final long serialVersionUID = 1L;

    private final List<ErrorDetail> errors;

    /**
     * 构造函数
     * @param topCode 顶层错误码
     * @param combinedMsg 拼接后的错误信息
     * @param errors 具体错误详情列表
     */
    public MultiErrorClientException(int topCode, String combinedMsg, List<ErrorDetail> errors) {
        super(topCode, combinedMsg);
        this.errors = (errors == null) ? Collections.emptyList() : Collections.unmodifiableList(errors);
    }

    /**
     * 获取具体错误详情列表
     * @return 错误详情列表
     */

    public List<ErrorDetail> getErrors() {
        return errors;
    }
}

package cn.caijiajia.collectionmeasure.application.validation;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 错误详情
 * @author wukaiho
 * @date 2025/9/29
 * description: ErrorDetail
 */
@Data
@AllArgsConstructor
public class ErrorDetail {
    private int code;
    private String msg;
}

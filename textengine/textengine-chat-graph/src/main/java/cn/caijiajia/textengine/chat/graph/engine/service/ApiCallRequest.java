package cn.caijiajia.textengine.chat.graph.engine.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * API 调用请求。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiCallRequest {

    /** 服务编码 */
    private String serviceCode;

    /** 请求方法（GET/POST） */
    private String method;

    /** 请求地址 */
    private String url;

    /** 超时时间（毫秒） */
    private Integer timeoutMs;

    /** 请求参数 */
    private Map<String, Object> params;
}

package cn.caijiajia.textengine.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * OpenAI官方标准错误枚举
 * 严格对齐官方type/code/HTTP状态码规范，每个枚举项含精准中文业务描述
 * 按【鉴权/请求参数/限流/资源/权限/服务端/模型】分类编排，便于开发查找
 */
@Getter
@AllArgsConstructor
public enum OpenAiErrorEnum {

    // ========================= 第一类：鉴权相关错误（401）=========================
    /**
     * ApiKey非法/过期/格式错误，请求头中携带的ApiKey无效
     */
    INVALID_API_KEY("invalid_request_error", "invalid_api_key", HttpStatus.UNAUTHORIZED),
    /**
     * ApiKey鉴权流程失败（如签名验证错误、ApiKey被封禁）
     */
    AUTHENTICATION_ERROR("invalid_request_error", "authentication_error", HttpStatus.UNAUTHORIZED),
    /**
     * 请求头中完全未携带ApiKey，缺失鉴权凭证
     */
    MISSING_API_KEY("invalid_request_error", "missing_api_key", HttpStatus.UNAUTHORIZED),

    // ========================= 第二类：请求参数相关错误（400）=========================
    /**
     * 通用请求参数错误（如参数类型不匹配、格式非法）
     */
    INVALID_PARAM("invalid_request_error", "invalid_param", HttpStatus.BAD_REQUEST),
    /**
     * 缺少接口必传请求参数（如未传model、messages核心参数）
     */
    MISSING_PARAM("invalid_request_error", "missing_param", HttpStatus.BAD_REQUEST),
    /**
     * 聊天接口专属参数错误（如messages数组为空、role值非法<非user/assistant/system>）
     */
    INVALID_CHAT_COMPLETION_REQUEST("invalid_request_error", "invalid_chat_completion_request", HttpStatus.BAD_REQUEST),
    /**
     * 请求内容违反OpenAI内容政策（涉政/暴力/色情等，模型拒绝生成响应）
     */
    CONTENT_POLICY_VIOLATION("model_error", "content_policy_violation", HttpStatus.BAD_REQUEST),

    // ========================= 第三类：限流相关错误（429）=========================
    /**
     * 超出限流规则（ApiKey调用次数超限/单IP请求频率超限/令牌桶限流触发）
     */
    RATE_LIMIT_EXCEEDED("rate_limit_exceeded", "rate_limit_exceeded", HttpStatus.TOO_MANY_REQUESTS),

    // ========================= 第四类：资源不存在错误（404）=========================
    /**
     * 请求的模型不存在/未开通（如传gpt-3.5-turbo-invalid、未开通gpt-4权限却调用）
     */
    MODEL_NOT_FOUND("not_found_error", "model_not_found", HttpStatus.NOT_FOUND),
    /**
     * 请求的接口地址不存在（如路径写/v1/chat/completion、/v1/invalid-endpoint）
     */
    ENDPOINT_NOT_FOUND("not_found_error", "endpoint_not_found", HttpStatus.NOT_FOUND),

    // ========================= 第五类：权限不足错误（403）=========================
    /**
     * ApiKey无对应资源权限（如免费Key调用gpt-4、未开通函数调用/多模态权限）
     */
    INSUFFICIENT_PERMISSIONS("permission_error", "insufficient_permissions", HttpStatus.FORBIDDEN),
    /**
     * ApiKey所属账号余额不足/账单超限，请求被拒绝
     */
    BILLING_HARD_LIMIT_REACHED("permission_error", "billing_hard_limit_reached", HttpStatus.FORBIDDEN),
    /**
     * ApiKey未激活/账号未完成邮箱验证/账号被平台限制使用
     */
    API_KEY_NOT_ACTIVATED("permission_error", "api_key_not_activated", HttpStatus.FORBIDDEN),

    // ========================= 第六类：服务端相关错误（500/503/504）=========================
    /**
     * OpenAI服务端内部错误（非客户端问题，如模型服务异常、底层数据库故障）
     */
    INTERNAL_SERVER_ERROR("server_error", "internal_server_error", HttpStatus.INTERNAL_SERVER_ERROR),
    /**
     * OpenAI服务暂不可用（如平台维护、服务过载、区域服务下线）
     */
    SERVICE_UNAVAILABLE("server_error", "service_unavailable", HttpStatus.SERVICE_UNAVAILABLE),
    /**
     * 请求超时（模型生成响应超时时长/网络链路超时/网关转发超时）
     */
    TIMEOUT("server_error", "timeout", HttpStatus.GATEWAY_TIMEOUT),

    // ========================= 第七类：模型相关错误（503/400）=========================
    /**
     * 目标模型过载，暂时无法处理请求（如gpt-4高峰期限流、模型节点故障）
     */
    MODEL_OVERLOADED("model_error", "model_overloaded", HttpStatus.SERVICE_UNAVAILABLE);

    /**
     * OpenAI官方错误类型（type）- 不可自定义，严格遵循官方枚举
     */
    private final String errorType;
    /**
     * OpenAI官方错误码（code）- 不可自定义，严格遵循官方枚举
     */
    private final String errorCode;
    /**
     * 对应HTTP状态码 - 严格对齐OpenAI官方绑定规范
     */
    private final HttpStatus httpStatus;

}
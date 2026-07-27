package cn.caijiajia.textengine.chat.graph.common.constant;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 多轮对话流程引擎通用常量。
 * <p>
 * 所有非 Redis 的通用常量统一在此管理，禁止在业务类中 private static final 定义常量。
 *
 * @author AI
 * @date 2026-05-09
 */
public final class Constants {

    // ========== 全局 / 作用域 ==========

    /** 全局作用域路径 */
    public static final String GLOBAL_SCOPE_PATH = "_global";

    /** 作用域路径分隔符 */
    public static final String SCOPE_PATH_SEPARATOR = ".";

    /** 会话开始虚拟节点编码 */
    public static final String SESSION_START_NODE_CODE = "sessionStart";

    /** 会话结束虚拟节点编码 */
    public static final String SESSION_END_NODE_CODE = "sessionEnd";

    /** 会话开始虚拟节点名称 */
    public static final String SESSION_START_NODE_NAME = "会话开始";

    /** 会话结束虚拟节点名称 */
    public static final String SESSION_END_NODE_NAME = "会话结束";

    /** 默认租户编码 */
    public static final String DEFAULT_TENANT_CODE = "";

    /** 未知流程编码兜底 */
    public static final String UNKNOWN_FLOW_CODE = "unknown";

    /** 系统用户标识 */
    public static final String SYS_USER = "SYS";

    // ========== 执行限制 ==========

    /** 节点执行主循环的最大步数限制，防止死循环 */
    public static final int MAX_EXECUTION_STEPS = 500;

    /** 多轮采集节点默认最大停留次数 */
    public static final int DEFAULT_MAX_STAY_COUNT = 3;

    /** 流程上下文缓存 TTL（秒） */
    public static final int DEFAULT_CONTEXT_TTL_SECONDS = 1800;

    /** 节点实例日志默认批量入库数量 */
    public static final int DEFAULT_FLOW_LOG_BATCH_SIZE = 50;

    /** 节点实例日志标题最大长度，对齐 flow_node_instance_log.title 字段长度 */
    public static final int FLOW_LOG_TITLE_MAX_LENGTH = 256;

    // ========== ID 前缀 ==========

    /** 流程实例 ID 前缀 */
    public static final String FLOW_INSTANCE_ID_PREFIX = "FI";

    /** 节点实例 ID 前缀 */
    public static final String NODE_INSTANCE_ID_PREFIX = "NI";

    /** 消息 ID 前缀 */
    public static final String MESSAGE_ID_PREFIX = "FM";

    // ========== 消息相关 ==========

    /** 消息来源 — 用户 */
    public static final String MESSAGE_SOURCE_USER = "USER";

    /** 消息来源 — 机器人 */
    public static final String MESSAGE_SOURCE_BOT = "BOT";

    /** 消息类型 — 文本 */
    public static final String MESSAGE_TYPE_TEXT = "TEXT";

    // ========== 表达式变量键名 ==========

    /** Aviator 表达式根变量 — 随路参数 */
    public static final String EXPR_VAR_VENDOR_PARAM = "vendorParam";

    /** Aviator 表达式根变量 — 槽位 */
    public static final String EXPR_VAR_SLOT = "slot";

    /** Aviator 表达式根变量 — 服务调用结果 */
    public static final String EXPR_VAR_SVC = "svc";

    // ========== 参数采集状态 ==========

    /** 参数已填充状态 */
    public static final String PARAM_STATUS_FILLED = "FILLED";

    /** 参数缺失状态 */
    public static final String PARAM_STATUS_MISSING = "MISSING";

    // ========== API 服务调用 ==========

    /** API 服务默认超时时间（毫秒） */
    public static final int API_DEFAULT_TIMEOUT_MS = 3000;

    /** API 服务默认重试次数 */
    public static final int API_DEFAULT_RETRY = 0;

    /** API 服务成功业务码 */
    public static final int API_RESPONSE_SUCCESS_CODE = 0;

    /** API 服务统一响应字段 — 业务码 */
    public static final String API_RESPONSE_KEY_CODE = "code";

    /** API 服务统一响应字段 — 业务消息 */
    public static final String API_RESPONSE_KEY_MESSAGE = "message";

    /** API 服务统一响应字段 — 业务数据 */
    public static final String API_RESPONSE_KEY_DATA = "data";

    /** API Mock 调用序列字段 */
    public static final String API_MOCK_SEQUENCE_KEY = "sequence";

    /** HTTP 方法 — GET */
    public static final String HTTP_METHOD_GET = "GET";

    /** HTTP 方法 — POST */
    public static final String HTTP_METHOD_POST = "POST";

    /** HTTP 状态码 — 200 OK */
    public static final int HTTP_STATUS_OK = 200;

    /** 服务调用变量字段 — 输入参数 */
    public static final String SVC_FIELD_INPUT = "input";

    /** 服务调用变量字段 — 输出结果 */
    public static final String SVC_FIELD_OUTPUT = "output";

    /** YAML 配置中合法的 HTTP 方法 */
    public static final List<String> VALID_HTTP_METHODS = Collections.unmodifiableList(
            Arrays.asList(HTTP_METHOD_GET, HTTP_METHOD_POST));

    // ========== LLM 服务调用 ==========

    /** LLM 默认模型标识 */
    public static final String LLM_DEFAULT_MODEL = "deepseek-v4-flash";

    /** LLM 默认温度参数 */
    public static final double LLM_DEFAULT_TEMPERATURE = 0.7;

    /** LLM 默认历史消息截取条数 */
    public static final int LLM_DEFAULT_HISTORY_SIZE = 10;

    /** OpenAI 协议 — system 角色 */
    public static final String LLM_ROLE_SYSTEM = "system";

    /** OpenAI 协议 — user 角色 */
    public static final String LLM_ROLE_USER = "user";

    /** OpenAI 协议 — assistant 角色 */
    public static final String LLM_ROLE_ASSISTANT = "assistant";

    /** LLM PRD 协议 — 意图匹配目标 key */
    public static final String LLM_PROTOCOL_KEY_MATCHED_TO = "matchedTo";

    /** LLM PRD 协议 — 话术回复 key */
    public static final String LLM_PROTOCOL_KEY_REPLY = "reply";

    /** LLM PRD 协议 — 参数提取 key */
    public static final String LLM_PROTOCOL_KEY_EXTRACTED = "extracted";

    /** LLM 提示词配置 — 默认租户编码 */
    public static final String LLM_PROMPT_DEFAULT_TENANT_CODE = "default";

    /** LLM 回复生成失败默认兜底话术 */
    public static final String DEFAULT_LLM_REPLY_FAILURE_FALLBACK_REPLY = "系统繁忙，正在为您转接人工客服";

    /** LLM 意图识别失败默认兜底话术 */
    public static final String DEFAULT_LLM_INTENT_FAILURE_FALLBACK_REPLY = "暂时无法识别您的诉求，正在转接人工";

    /** LLM 话术模式 — 继续追问 */
    public static final String LLM_REPLY_MODE_FOLLOW_UP = "follow_up";

    /** LLM 话术模式 — 礼貌收口 */
    public static final String LLM_REPLY_MODE_FINAL = "final";

    /** OpenAI 协议 — response_format 字段名 */
    public static final String LLM_REQUEST_KEY_RESPONSE_FORMAT = "response_format";

    /** OpenAI 协议 — type 字段名 */
    public static final String LLM_REQUEST_KEY_TYPE = "type";

    /** Qwen JSON mode — json_object 类型 */
    public static final String LLM_RESPONSE_FORMAT_JSON_OBJECT = "json_object";

    /** OpenAI 协议 — messages 字段名 */
    public static final String LLM_REQUEST_KEY_MESSAGES = "messages";

    /** LLM 消息 — role 键名 */
    public static final String LLM_MESSAGE_KEY_ROLE = "role";

    /** LLM 消息 — content 键名 */
    public static final String LLM_MESSAGE_KEY_CONTENT = "content";

    /** LLM HTTP 请求 — Authorization 请求头键名 */
    public static final String HEADER_AUTHORIZATION = "Authorization";

    /** LLM HTTP 请求 — Bearer 认证前缀 */
    public static final String AUTH_BEARER_PREFIX = "Bearer ";

    /** OpenAI 协议 — thinking（深度推理）请求参数键名 */
    public static final String LLM_REQUEST_KEY_THINKING = "thinking";

    /** OpenAI 协议 — thinking type 字段值：启用深度推理 */
    public static final String LLM_THINKING_TYPE_ENABLED = "enabled";

    /** OpenAI 协议 — thinking type 字段值：禁用深度推理 */
    public static final String LLM_THINKING_TYPE_DISABLED = "disabled";

    /** OpenAI 协议 — 响应消息中 reasoning_content（思考内容）字段名 */
    public static final String LLM_RESPONSE_KEY_REASONING_CONTENT = "reasoning_content";

    /** LLM 提示词模板占位符正则 */
    public static final String LLM_TEMPLATE_PLACEHOLDER_REGEX = "\\{\\{([^}]+)}}";

    // ========== 手动测试页面 ==========

    /** 流程测试页面 classpath 资源路径 */
    public static final String FLOW_TEST_PAGE_RESOURCE_PATH = "static/flow-test.html";

    /** HTML 响应媒体类型 */
    public static final String MEDIA_TYPE_TEXT_HTML_UTF8 = "text/html;charset=UTF-8";

    /**
     * 私有构造方法，防止实例化常量类。
     */
    private Constants() {
    }
}

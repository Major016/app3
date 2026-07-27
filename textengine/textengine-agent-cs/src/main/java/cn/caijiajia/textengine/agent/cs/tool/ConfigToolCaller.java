package cn.caijiajia.textengine.agent.cs.tool;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.textengine.agent.cs.agent.context.AgentContext;
import cn.caijiajia.textengine.agent.cs.agent.context.AgentContextHolder;
import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import com.alibaba.fastjson.JSON;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 配置工具调用器
 *
 * <p>负责执行通过 YAML 声明式配置的 API 工具</p>
 *
 * <p>执行流程：</p>
 * <ol>
 *   <li>解析 LLM 返回的参数</li>
 *   <li>注入上下文参数（如 uid）</li>
 *   <li>合并固定参数</li>
 *   <li>发起 HTTP 请求</li>
 *   <li>返回响应结果</li>
 * </ol>
 *
 * @author zhangshixi + claude
 * @since 2026-03-09
 */
@Slf4j
@Component
public class ConfigToolCaller {

    @Resource
    private HttpClientServiceTemplate httpClientServiceTemplate;

    /**
     * 执行 API 工具
     *
     * @param toolName 工具名称
     * @param toolDef  工具定义
     * @param request  工具执行请求
     * @return 执行结果
     */
    public String execute(String toolName, CsAgentProperties.ToolDef toolDef,
                          ToolExecutionRequest request) {
        CsAgentProperties.HttpDef http = toolDef.getHttp();
        String serviceId = http.getServiceId();
        String path = http.getPath();
        String httpMethod = http.getMethod();

        try {
            // 1. 解析 LLM 参数
            Map<String, Object> params = new LinkedHashMap<>();
            String argumentsJson = request.arguments();
            if (StringUtils.isNotBlank(argumentsJson)) {
                Map<String, Object> llmParams = JSON.parseObject(argumentsJson, Map.class);
                if (llmParams != null) {
                    params.putAll(llmParams);
                }
            }

            // 2. 注入上下文参数（从 AgentContext 中提取）
            if (toolDef.getContextParams() != null && !toolDef.getContextParams().isEmpty()) {
                Map<String, Object> contextParams = extractContextParams(toolDef.getContextParams());
                params.putAll(contextParams);
            }

            // 3. 合并 fixedParams（覆盖/追加到请求体）
            if (toolDef.getFixedParams() != null) {
                params.putAll(toolDef.getFixedParams());
            }

            // 4. 根据 HTTP 方法发起请求
            String url = this.appendQueryParams(path, toolDef.getFixedUrlParams());

            // 5. 获取请求头
            Map<String, String> headers = http.getHeaders();

            String resp;
            if ("GET".equalsIgnoreCase(httpMethod)) {
                // GET 请求：参数作为 query parameters
                Map<String, String> queryParams = new HashMap<>();
                params.forEach((k, v) -> {
                    if (v != null) {
                        queryParams.put(k, v.toString());
                    }
                });
                log.debug("执行动态配置的Api工具: name={}, method=GET, serviceId={}, path={}", toolName, serviceId, url);
                resp = httpClientServiceTemplate.doGet(serviceId, url, queryParams, headers, null);
            } else {
                String requestBody = JSON.toJSONString(params);
                log.debug("执行动态配置的Api工具: name={}, method=POST, serviceId={}, path={}, body={}", toolName, serviceId, url, requestBody);
                resp = httpClientServiceTemplate.doPostJson(serviceId, url, requestBody, headers, null);
            }

            log.info("动态配置的Api工具执行完成: name={}, responseLength={}",
                    toolName, resp != null ? resp.length() : 0);

            return resp;

        } catch (Exception e) {
            log.error("动态配置的Api工具执行失败: name={}, serviceId={}, path={}, error={}", toolName, serviceId, path, e.getMessage(), e);
            Map<String, Object> errorResp = new LinkedHashMap<>();
            errorResp.put("success", false);
            errorResp.put("message", e.getMessage() != null ? e.getMessage() : "动态配置的Api工具执行异常");
            return JSON.toJSONString(errorResp);
        }
    }

    /**
     * 递归尝试将被转义的 JSON 字符串还原为真实结构
     *
     * <p>大模型有时会将数组/对象值多层转义为字符串输出，例如：</p>
     * <ul>
     *   <li>单层：{@code "[\"OPEN\", \"INIT\"]"} → {@code ["OPEN", "INIT"]}</li>
     *   <li>多层：{@code "{\"status\": \"[\\\"OPEN\\\"]\"}"} → {@code {"status": ["OPEN"]}}</li>
     * </ul>
     *
     * @param value 原始值
     * @return 解析后的值，若非 JSON 字符串则原样返回
     */
    @SuppressWarnings("unchecked")
    private Object tryParseJsonValue(Object value) {
        if (value instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) value;
            map.replaceAll((k, v) -> tryParseJsonValue(v));
            return map;
        }
        if (value instanceof List) {
            List<Object> list = (List<Object>) value;
            list.replaceAll(this::tryParseJsonValue);
            return list;
        }
        if (!(value instanceof String)) {
            return value;
        }
        String str = ((String) value).trim();
        if ((str.startsWith("[") && str.endsWith("]")) || (str.startsWith("{") && str.endsWith("}"))) {
            try {
                Object parsed = JSON.parse(str);
                // 递归处理解析后的结果，内层可能仍有转义
                return tryParseJsonValue(parsed);
            } catch (Exception e) {
                return value;
            }
        }
        return value;
    }

    /**
     * 从 AgentContext 中提取上下文参数
     *
     * @param contextParamsConfig 上下文参数配置
     * @return 提取的参数 Map
     */
    private Map<String, Object> extractContextParams(Map<String, String> contextParamsConfig) {
        Map<String, Object> result = new LinkedHashMap<>();

        // 获取 AgentContext
        AgentContext agentContext = AgentContextHolder.get();
        if (agentContext == null) {
            log.warn("AgentContext 未设置，无法提取上下文参数");
            return result;
        }

        // 获取 userId
        String userId = agentContext.getUserId();
        if (userId == null) {
            log.warn("AgentContext.userId 为空，无法注入 UID 参数");
            return result;
        }

        // 遍历配置，将 userId 注入到对应的参数名中
        for (Map.Entry<String, String> entry : contextParamsConfig.entrySet()) {
            String paramName = entry.getKey();
            String contextField = entry.getValue();

            if ("uid".equalsIgnoreCase(contextField)) {
                result.put(paramName, userId);
                log.debug("注入 UID 参数: paramName={}, userId={}", paramName, userId);
            } else {
                log.warn("不支持的上下文字段: contextField={}, 仅支持 'uid'", contextField);
            }
        }

        return result;
    }

    /**
     * 将固定 Url 参数拼接到 URL path 上
     *
     * @param path      原始路径
     * @param urlParams 需要拼接的 URL 参数
     * @return 拼接后的路径
     */
    private String appendQueryParams(String path, Map<String, String> urlParams) {
        if (urlParams == null || urlParams.isEmpty()) {
            return path;
        }

        StringBuilder sb = new StringBuilder(path);
        sb.append(path.contains("?") ? "&" : "?");

        boolean first = true;
        for (Map.Entry<String, String> entry : urlParams.entrySet()) {
            if (!first) {
                sb.append("&");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
            first = false;
        }

        return sb.toString();
    }
}

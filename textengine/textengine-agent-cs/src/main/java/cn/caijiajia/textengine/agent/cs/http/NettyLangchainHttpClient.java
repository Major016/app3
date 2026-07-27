package cn.caijiajia.textengine.agent.cs.http;

import cn.caijiajia.textengine.agent.cs.agent.prompt.PromptBuilder;
import cn.caijiajia.textengine.agent.cs.agent.llm.LlmProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.langchain4j.exception.HttpException;
import dev.langchain4j.http.client.HttpClient;
import dev.langchain4j.http.client.HttpMethod;
import dev.langchain4j.http.client.HttpRequest;
import dev.langchain4j.http.client.SuccessfulHttpResponse;
import dev.langchain4j.http.client.sse.ServerSentEventListener;
import dev.langchain4j.http.client.sse.ServerSentEventParser;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.HttpHeaderNames;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 基于 Reactor Netty 实现的 Langchain4j HttpClient SPI
 *
 * <p>核心优势：</p>
 * <ul>
 *   <li>Reactor Netty 内置 ConnectionProvider 连接池：支持 maxConnections、maxIdleTime、maxLifeTime 等精细配置</li>
 *   <li>非阻塞IO：Netty EventLoop 线程在等待响应时不阻塞，可处理其他请求</li>
 *   <li>配合 {@code subscribeOn(Schedulers.boundedElastic())} 释放 Tomcat 线程</li>
 * </ul>
 *
 * <p>当前仅实现同步请求（{@link #execute(HttpRequest)}），SSE 流式按需扩展</p>
 *
 * @author zhangshixi + claude
 * @since 2026-03-13
 * @see <a href="https://docs.langchain4j.dev/tutorials/customizable-http-client/">Langchain4j Customizable HTTP Client</a>
 */
@Slf4j
public class NettyLangchainHttpClient implements HttpClient {

    private static final ObjectMapper mapper = new ObjectMapper();

    private final reactor.netty.http.client.HttpClient delegate;
    private final Duration readTimeout;
    private final Supplier<Boolean> cacheEnabled;

    NettyLangchainHttpClient(reactor.netty.http.client.HttpClient delegate, Duration readTimeout,
                             Supplier<Boolean> cacheEnabled) {
        this.delegate = delegate;
        this.readTimeout = readTimeout;
        this.cacheEnabled = cacheEnabled != null ? cacheEnabled : () -> false;
    }

    /**
     * 执行同步 HTTP 请求
     *
     * <p>内部使用 Reactor Netty 非阻塞IO发送请求，通过 {@code block()} 等待结果。
     * 虽然此处 block() 阻塞当前线程，但配合 CsAgentRobotExecutor 的
     * {@code subscribeOn(Schedulers.boundedElastic())} 可确保不阻塞 Tomcat 线程。</p>
     *
     * @param request Langchain4j HTTP 请求
     * @return 成功响应
     * @throws HttpException 当响应状态码不在 2xx 范围时
     */
    @Override
    public SuccessfulHttpResponse execute(HttpRequest request) throws HttpException {
        // 0. 尝试注入缓存标记
        HttpRequest cachedRequest = tryInjectCacheControl(request);

        // 1. 准备请求体
        byte[] bodyBytes = cachedRequest.body() != null
                ? cachedRequest.body().getBytes(StandardCharsets.UTF_8)
                : new byte[0];

        // 2. 使用 responseSingle 获取完整响应
        SuccessfulHttpResponse result = delegate
                .headers(headers -> {
                    if (cachedRequest.headers() != null) {
                        cachedRequest.headers().forEach((name, values) ->
                                values.forEach(value -> headers.add(name, value)));
                    }
                    // 确保 Content-Type 已设置
                    if (cachedRequest.body() != null && !headers.contains(HttpHeaderNames.CONTENT_TYPE)) {
                        headers.add(HttpHeaderNames.CONTENT_TYPE, "application/json");
                    }
                })
                .request(toNettyMethod(cachedRequest.method()))
                .uri(cachedRequest.url())
                .send(Mono.just(Unpooled.wrappedBuffer(bodyBytes)))
                .responseSingle((response, bodyMono) -> {
                    int statusCode = response.status().code();
                    // 收集响应头
                    Map<String, List<String>> responseHeaders = new HashMap<>();
                    response.responseHeaders().forEach(entry ->
                            responseHeaders.computeIfAbsent(entry.getKey(), k -> new java.util.ArrayList<>())
                                    .add(entry.getValue()));

                    return bodyMono.asString(StandardCharsets.UTF_8)
                            .defaultIfEmpty("")
                            .map(body -> {
                                if (statusCode >= 200 && statusCode < 300) {
                                    return SuccessfulHttpResponse.builder()
                                            .statusCode(statusCode)
                                            .headers(responseHeaders)
                                            .body(body)
                                            .build();
                                } else {
                                    throw new HttpException(statusCode, body);
                                }
                            });
                })
                .block(readTimeout);

        if (result == null) {
            throw new RuntimeException("HTTP request returned null response");
        }

        return result;
    }

    /**
     * 执行 SSE 流式请求（当前未使用，按需扩展）
     */
    @Override
    public void execute(HttpRequest request, ServerSentEventParser parser, ServerSentEventListener listener) {
        throw new UnsupportedOperationException(
                "SSE streaming is not yet implemented for NettyLangchainHttpClient. " +
                "Current CsAgent uses non-streaming mode.");
    }

    /**
     * 对 Qwen 模型请求注入 cache_control 标记
     *
     * <p>检测请求体中的 model 字段，仅 Qwen 模型触发。
     * 按 CACHE_BREAK 分隔符拆分 system message 为多个 content 块，
     * 非末尾块添加 cache_control: {"type": "ephemeral"}</p>
     *
     * @param request 原始请求
     * @return 注入后的请求（非 Qwen 模型原样返回）
     */
    private HttpRequest tryInjectCacheControl(HttpRequest request) {
        if (Boolean.FALSE.equals(cacheEnabled.get()) || request.body() == null) {
            return request;
        }

        try {
            JsonNode root = mapper.readTree(request.body());

            // 仅 Qwen 模型注入
            String model = root.path("model").asText("");
            if (LlmProvider.fromModelName(model) != LlmProvider.QWEN) {
                return request;
            }

            ArrayNode messages = (ArrayNode) root.get("messages");
            if (messages == null) {
                return request;
            }

            for (JsonNode msg : messages) {
                if (!"system".equals(msg.path("role").asText()) || !msg.path("content").isTextual()) {
                    continue;
                }

                String content = msg.get("content").asText();
                if (!content.contains(PromptBuilder.CACHE_BREAK)) {
                    break;
                }

                String[] segments = content.split(PromptBuilder.CACHE_BREAK);

                ArrayNode contentArray = mapper.createArrayNode();
                for (int i = 0; i < segments.length; i++) {
                    if (segments[i].isBlank()) continue;

                    ObjectNode part = mapper.createObjectNode()
                            .put("type", "text")
                            .put("text", segments[i]);

                    // 最后一段不打标记（动态内容）
                    if (i < segments.length - 1) {
                        part.set("cache_control",
                                mapper.createObjectNode().put("type", "ephemeral"));
                    }
                    contentArray.add(part);
                }

                ((ObjectNode) msg).set("content", contentArray);
                log.info("已注入 cache_control: model={}, segments={}", model, contentArray.size());
                break;
            }

            String newBody = mapper.writeValueAsString(root);
            log.debug("LLM请求体: length={}, body={}", newBody.length(), newBody);

            return HttpRequest.builder()
                    .url(request.url())
                    .method(request.method())
                    .headers(request.headers())
                    .body(newBody)
                    .build();

        } catch (Exception e) {
            log.warn("注入 cache_control 失败，使用原始请求: {}", e.getMessage());
            return request;
        }
    }

    private io.netty.handler.codec.http.HttpMethod toNettyMethod(HttpMethod method) {
        return switch (method) {
            case GET -> io.netty.handler.codec.http.HttpMethod.GET;
            case POST -> io.netty.handler.codec.http.HttpMethod.POST;
            case DELETE -> io.netty.handler.codec.http.HttpMethod.DELETE;
        };
    }
}

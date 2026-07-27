package cn.caijiajia.textengine.util;

import cn.caijiajia.framework.exceptions.HttpClientException;
import io.netty.handler.codec.http.HttpHeaderNames;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.ByteBufFlux;
import reactor.netty.http.client.HttpClient;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * HTTP客户端工具类，基于 reactor-netty HttpClient 实现
 * 支持流式响应处理
 *
 * @author yaosongbing
 */
@Slf4j
@Component
public class HttpClientUtil {

    @Autowired
    private HttpClient httpClient;

    private static final String SSE_DATA_PREFIX = "data: ";
    private static final String SSE_DONE = "[DONE]";


    /**
     * post
     *
     * @param url url
     * @param jsonBody jsonBody
     * @return String
     */
    public String post(String url, String jsonBody) {
        return post(url, jsonBody, Collections.emptyMap(), 10000);
    }

    /**
     * post
     *
     * @param url url
     * @param jsonBody jsonBody
     * @param headers headers
     * @return String
     */
    public String post(String url, String jsonBody, Map<String, String> headers) {
        return post(url, jsonBody, headers, 10000);
    }

    /**
     * post
     *
     * @param url url
     * @param jsonBody jsonBody
     * @param headers headers
     * @param timeoutMillis timeoutMillis
     * @return String
     */
    public String post(String url, String jsonBody, Map<String, String> headers, long timeoutMillis) {
        return postAsync(url, jsonBody, headers).block(Duration.ofMillis(timeoutMillis));
    }

    /**
     * postAsync
     *
     * @param url url
     * @param jsonBody jsonBody
     * @param headers headers
     * @return Mono<String>
     */
    public Mono<String> postAsync(String url, String jsonBody, Map<String, String> headers) {
        return buildRequest(httpClient, url, jsonBody, headers)
                .responseSingle((resp, body) -> body.asString())
                .doOnError(e -> log.error("HttpClient post error: url={}, error={}", url, e.getMessage()))
                .onErrorMap(e -> new HttpClientException("HTTP POST request failed: url=" + url, e));
    }


    /**
     * 原始流式请求：返回原始 TCP chunk 字符串，不做任何解析
     * @param url url
     * @param jsonBody jsonBody
     * @param headers headers
     * @return Flux<String>
     */
    public Flux<String> postStream(String url, String jsonBody, Map<String, String> headers) {
        return doPostStream(httpClient, url, jsonBody, headers)
                .doOnError(e -> log.error("HttpClient stream error: url={}, error={}", url, e.getMessage()))
                .onErrorMap(e -> new HttpClientException("HTTP POST stream request failed: url=" + url, e));
    }

    /**
     * SSE 流式请求：自动解析 SSE 格式，返回纯 JSON 数据行（已剥离 "data: " 前缀）
     *
     * @param url      url
     * @param jsonBody jsonBody
     * @return Flux<String>
     */
    public Flux<String> postStreamSse(String url, String jsonBody) {
        return postStreamSse(url, jsonBody, Collections.emptyMap());
    }


    /**
     * SSE 流式请求：自动解析 SSE 格式，返回纯 JSON 数据行（已剥离 "data: " 前缀）
     *
     * @param url      url
     * @param jsonBody jsonBody
     * @param headers  headers
     * @return Flux<String>
     */
    public Flux<String> postStreamSse(String url, String jsonBody, Map<String, String> headers) {
        AtomicReference<String> lineBuffer = new AtomicReference<>("");
        return doPostStream(httpClient, url, jsonBody, headers)
                .flatMapIterable(chunk -> parseSseChunk(lineBuffer, chunk))
                .doOnError(e -> log.error("HttpClient sse stream error: url={}, error={}", url, e.getMessage()))
                .onErrorMap(e -> new HttpClientException("HTTP POST sse stream request failed: url=" + url, e));
    }


    /**
     * 构建 POST 请求（含请求头），返回 ResponseReceiver 供调用方选择响应处理方式
     * @param client client
     * @param url url
     * @param jsonBody jsonBody
     * @param headers headers
     * @return HttpClient.ResponseReceiver<?>
     */
    private HttpClient.ResponseReceiver<?> buildRequest(HttpClient client, String url, String jsonBody,
                                                        Map<String, String> headers) {
        return client
                .headers(h -> {
                    h.set(HttpHeaderNames.CONTENT_TYPE, "application/json");
                    if (headers != null && !headers.isEmpty()) {
                        headers.forEach(h::set);
                    }
                })
                .post()
                .uri(url)
                .send(ByteBufFlux.fromString(Mono.just(jsonBody)));
    }

    /**
     * 发送流式 POST 请求，返回原始 TCP chunk 字符串 Flux（postStream / postStreamSse 共用）
     *
     * @param client   client
     * @param url      url
     * @param jsonBody jsonBody
     * @param headers  headers
     * @return Flux<String>
     */
    private Flux<String> doPostStream(HttpClient client, String url, String jsonBody, Map<String, String> headers) {
        return buildRequest(client, url, jsonBody, headers)
                .responseContent()
                .asString(StandardCharsets.UTF_8);
    }


    /**
     * SSE chunk 解析器：跨 chunk 拼接完整行，剥离 "data: " 前缀，过滤空行和 "[DONE]"
     *
     * @param buffer buffer
     * @param chunk  chunk
     * @return List<String>
     */
    private List<String> parseSseChunk(AtomicReference<String> buffer, String chunk) {
        String combined = buffer.get() + chunk;
        String[] parts = combined.split("\n", -1);
        buffer.set(parts[parts.length - 1]);

        List<String> results = new ArrayList<>();
        for (int i = 0; i < parts.length - 1; i++) {
            String line = parts[i].trim();
            if (!line.startsWith(SSE_DATA_PREFIX)) {
                continue;
            }
            String data = line.substring(SSE_DATA_PREFIX.length()).trim();
            if (!data.isEmpty() && !SSE_DONE.equals(data)) {
                results.add(data);
            }
        }
        return results;
    }
}

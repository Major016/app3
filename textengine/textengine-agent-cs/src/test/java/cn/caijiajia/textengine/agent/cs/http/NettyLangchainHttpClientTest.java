package cn.caijiajia.textengine.agent.cs.http;

import dev.langchain4j.exception.HttpException;
import dev.langchain4j.http.client.HttpClient;
import dev.langchain4j.http.client.HttpMethod;
import dev.langchain4j.http.client.HttpRequest;
import dev.langchain4j.http.client.SuccessfulHttpResponse;
import dev.langchain4j.http.client.sse.ServerSentEventParser;
import cn.caijiajia.textengine.agent.cs.agent.prompt.PromptBuilder;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * NettyLangchainHttpClient 单元测试
 *
 * <p>使用 OkHttp MockWebServer 模拟 HTTP 服务端，验证请求发送和响应处理逻辑</p>
 *
 * @author zhangshixi + claude
 * @since 2026-03-13
 */
class NettyLangchainHttpClientTest {

    private MockWebServer server;
    private HttpClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();

        client = NettyLangchainHttpClientBuilder.builder()
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(10))
                .build();
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    // ========== 成功响应 ==========

    @Test
    void shouldExecutePostRequestAndReturn200() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"id\":\"chatcmpl-123\",\"choices\":[]}"));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/v1/chat/completions").toString())
                .headers(Map.of(
                        "Authorization", List.of("Bearer test-token"),
                        "Content-Type", List.of("application/json")
                ))
                .body("{\"model\":\"gpt-4\",\"messages\":[{\"role\":\"user\",\"content\":\"hello\"}]}")
                .build();

        SuccessfulHttpResponse response = client.execute(request);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("chatcmpl-123");

        // 验证服务端收到的请求
        RecordedRequest recorded = server.takeRequest();
        assertThat(recorded.getMethod()).isEqualTo("POST");
        assertThat(recorded.getPath()).isEqualTo("/v1/chat/completions");
        assertThat(recorded.getHeader("Authorization")).isEqualTo("Bearer test-token");
        assertThat(recorded.getBody().readUtf8()).contains("gpt-4");
    }

    @Test
    void shouldExecuteGetRequest() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"status\":\"ok\"}"));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.GET)
                .url(server.url("/health").toString())
                .build();

        SuccessfulHttpResponse response = client.execute(request);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("{\"status\":\"ok\"}");
    }

    @Test
    void shouldExecuteDeleteRequest() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(204));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.DELETE)
                .url(server.url("/resource/1").toString())
                .build();

        SuccessfulHttpResponse response = client.execute(request);

        assertThat(response.statusCode()).isEqualTo(204);
    }

    @Test
    void shouldHandleEmptyResponseBody() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.GET)
                .url(server.url("/empty").toString())
                .build();

        SuccessfulHttpResponse response = client.execute(request);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEmpty();
    }

    // ========== 响应头 ==========

    @Test
    void shouldCaptureResponseHeaders() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("X-Request-Id", "req-abc-123")
                .setHeader("Content-Type", "application/json")
                .setBody("{}"));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.GET)
                .url(server.url("/with-headers").toString())
                .build();

        SuccessfulHttpResponse response = client.execute(request);

        assertThat(response.headers()).containsKey("X-Request-Id");
        assertThat(response.headers().get("X-Request-Id")).contains("req-abc-123");
    }

    // ========== 请求头传递 ==========

    @Test
    void shouldForwardAllRequestHeaders() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{}"));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/api").toString())
                .headers(Map.of(
                        "Authorization", List.of("Bearer my-key"),
                        "X-Custom-Header", List.of("custom-value"),
                        "Content-Type", List.of("application/json")
                ))
                .body("{}")
                .build();

        client.execute(request);

        RecordedRequest recorded = server.takeRequest();
        assertThat(recorded.getHeader("Authorization")).isEqualTo("Bearer my-key");
        assertThat(recorded.getHeader("X-Custom-Header")).isEqualTo("custom-value");
    }

    @Test
    void shouldAutoSetContentTypeWhenMissing() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{}"));

        // 不设置 Content-Type header，但有 body
        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/api").toString())
                .body("{\"key\":\"value\"}")
                .build();

        client.execute(request);

        RecordedRequest recorded = server.takeRequest();
        assertThat(recorded.getHeader("Content-Type")).isEqualTo("application/json");
    }

    // ========== 错误响应 ==========

    @Test
    void shouldThrowHttpExceptionOn4xx() {
        server.enqueue(new MockResponse()
                .setResponseCode(401)
                .setBody("{\"error\":{\"message\":\"Invalid API key\"}}"));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/v1/chat/completions").toString())
                .headers(Map.of("Content-Type", List.of("application/json")))
                .body("{}")
                .build();

        assertThatThrownBy(() -> client.execute(request))
                .isInstanceOf(HttpException.class)
                .satisfies(e -> {
                    HttpException he = (HttpException) e;
                    assertThat(he.statusCode()).isEqualTo(401);
                });
    }

    @Test
    void shouldThrowHttpExceptionOn5xx() {
        server.enqueue(new MockResponse()
                .setResponseCode(500)
                .setBody("{\"error\":\"Internal Server Error\"}"));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/v1/chat/completions").toString())
                .headers(Map.of("Content-Type", List.of("application/json")))
                .body("{}")
                .build();

        assertThatThrownBy(() -> client.execute(request))
                .isInstanceOf(HttpException.class)
                .satisfies(e -> {
                    HttpException he = (HttpException) e;
                    assertThat(he.statusCode()).isEqualTo(500);
                });
    }

    @Test
    void shouldThrowHttpExceptionOn429RateLimit() {
        server.enqueue(new MockResponse()
                .setResponseCode(429)
                .setBody("{\"error\":{\"message\":\"Rate limit exceeded\"}}"));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/v1/chat/completions").toString())
                .headers(Map.of("Content-Type", List.of("application/json")))
                .body("{}")
                .build();

        assertThatThrownBy(() -> client.execute(request))
                .isInstanceOf(HttpException.class)
                .satisfies(e -> {
                    HttpException he = (HttpException) e;
                    assertThat(he.statusCode()).isEqualTo(429);
                });
    }

    // ========== SSE 不支持 ==========

    @Test
    void shouldThrowUnsupportedOperationExceptionForSse() {
        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url("http://localhost/v1/chat/completions")
                .body("{\"stream\":true}")
                .build();

        assertThatThrownBy(() -> client.execute(request, (ServerSentEventParser) null, null))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("SSE streaming is not yet implemented");
    }

    // ========== Null body ==========

    @Test
    void shouldHandleNullRequestBody() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{}"));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/api").toString())
                .body(null)
                .build();

        SuccessfulHttpResponse response = client.execute(request);
        assertThat(response.statusCode()).isEqualTo(200);
    }

    @Test
    void shouldHandleNullHeaders() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{}"));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.GET)
                .url(server.url("/api").toString())
                .build();

        SuccessfulHttpResponse response = client.execute(request);
        assertThat(response.statusCode()).isEqualTo(200);
    }

    // ========== 中文内容 ==========

    @Test
    void shouldHandleChineseContent() throws Exception {
        String chineseResponse = "{\"choices\":[{\"message\":{\"content\":\"你好，有什么可以帮助你的？\"}}]}";
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json; charset=utf-8")
                .setBody(chineseResponse));

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/v1/chat/completions").toString())
                .headers(Map.of("Content-Type", List.of("application/json")))
                .body("{\"messages\":[{\"role\":\"user\",\"content\":\"你好\"}]}")
                .build();

        SuccessfulHttpResponse response = client.execute(request);

        assertThat(response.body()).contains("你好，有什么可以帮助你的？");

        RecordedRequest recorded = server.takeRequest();
        assertThat(recorded.getBody().readUtf8()).contains("你好");
    }

    // ========== cache_control 注入测试 ==========

    @Test
    void shouldInjectCacheControlForQwenModel() throws Exception {
        // 构建带 cacheEnabled 的 client
        HttpClient cacheClient = NettyLangchainHttpClientBuilder.builder()
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(10))
                .cacheEnabled(() -> true)
                .build();

        String responseBody = "{\"id\":\"chatcmpl-123\",\"choices\":[],\"usage\":{\"prompt_tokens\":100}}";
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(responseBody));

        // 构建带 CACHE_BREAK 的 Qwen 请求
        String systemContent = "Base prompt" + PromptBuilder.CACHE_BREAK + "Dynamic content";
        String body = String.format(
                "{\"model\":\"pub_qwen3.5-plus_bailian\",\"messages\":[{\"role\":\"system\",\"content\":\"%s\"},{\"role\":\"user\",\"content\":\"hello\"}]}",
                systemContent.replace("\n", "\\n")
        );

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/v1/chat/completions").toString())
                .headers(Map.of("Content-Type", List.of("application/json")))
                .body(body)
                .build();

        SuccessfulHttpResponse response = cacheClient.execute(request);
        assertThat(response.statusCode()).isEqualTo(200);

        // 验证服务端收到的请求体包含 cache_control
        RecordedRequest recorded = server.takeRequest();
        String sentBody = recorded.getBody().readUtf8();
        assertThat(sentBody).contains("cache_control");
        assertThat(sentBody).contains("ephemeral");
    }

    @Test
    void shouldNotInjectCacheControlForNonQwenModel() throws Exception {
        HttpClient cacheClient = NettyLangchainHttpClientBuilder.builder()
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(10))
                .cacheEnabled(() -> true)
                .build();

        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"id\":\"chatcmpl-123\",\"choices\":[]}"));

        // DeepSeek 模型不应注入 cache_control
        String systemContent = "Base prompt" + PromptBuilder.CACHE_BREAK + "Dynamic content";
        String body = String.format(
                "{\"model\":\"deepseek-v3\",\"messages\":[{\"role\":\"system\",\"content\":\"%s\"},{\"role\":\"user\",\"content\":\"hello\"}]}",
                systemContent.replace("\n", "\\n")
        );

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/v1/chat/completions").toString())
                .headers(Map.of("Content-Type", List.of("application/json")))
                .body(body)
                .build();

        cacheClient.execute(request);

        RecordedRequest recorded = server.takeRequest();
        String sentBody = recorded.getBody().readUtf8();
        assertThat(sentBody).doesNotContain("cache_control");
    }

    @Test
    void shouldNotInjectCacheControlWhenDisabled() throws Exception {
        HttpClient noCacheClient = NettyLangchainHttpClientBuilder.builder()
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(10))
                .cacheEnabled(() -> false)
                .build();

        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"id\":\"chatcmpl-123\",\"choices\":[]}"));

        // 即使是 Qwen 模型，cache 关闭时也不应注入
        String systemContent = "Base prompt" + PromptBuilder.CACHE_BREAK + "Dynamic content";
        String body = String.format(
                "{\"model\":\"pub_qwen3.5-plus_bailian\",\"messages\":[{\"role\":\"system\",\"content\":\"%s\"},{\"role\":\"user\",\"content\":\"hello\"}]}",
                systemContent.replace("\n", "\\n")
        );

        HttpRequest request = HttpRequest.builder()
                .method(HttpMethod.POST)
                .url(server.url("/v1/chat/completions").toString())
                .headers(Map.of("Content-Type", List.of("application/json")))
                .body(body)
                .build();

        noCacheClient.execute(request);

        RecordedRequest recorded = server.takeRequest();
        String sentBody = recorded.getBody().readUtf8();
        assertThat(sentBody).doesNotContain("cache_control");
    }
}

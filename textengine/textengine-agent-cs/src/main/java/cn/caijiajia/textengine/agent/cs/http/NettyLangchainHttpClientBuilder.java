package cn.caijiajia.textengine.agent.cs.http;

import dev.langchain4j.http.client.HttpClient;
import dev.langchain4j.http.client.HttpClientBuilder;
import io.netty.channel.ChannelOption;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Reactor Netty 版 Langchain4j HttpClientBuilder
 *
 * <p>支持配置 Reactor Netty 连接池参数，通过 {@code OpenAiChatModel.builder().httpClientBuilder()} 注入</p>
 *
 * <h3>为什么自行实现而非使用 Spring RestClient？</h3>
 * <p>Langchain4j 官方提供了 {@code langchain4j-http-client-spring-restclient} 模块，
 * 可通过 Spring 的 {@code RestClient} 接入自定义 HTTP 客户端。但本项目无法使用该方案：</p>
 * <ol>
 *   <li><b>Spring Boot 版本限制</b>：{@code RestClient} 是 Spring Framework 6.1 引入的新API，
 *       最低要求 Spring Boot 3.2+。本项目基于 Spring Boot 2.7，不支持 {@code RestClient}</li>
 *   <li><b>制品成熟度不足</b>：{@code langchain4j-http-client-spring-restclient} 截至 1.12.2
 *       仅发布了 beta 版本（1.12.2-beta22），不适合生产环境使用</li>
 * </ol>
 * <p>因此直接实现 Langchain4j {@link HttpClientBuilder} SPI，底层使用 Reactor Netty，
 * 获得非阻塞IO和精细连接池管理能力，同时不依赖 Spring Boot 3.x 的API。</p>
 *
 * <p>使用示例：</p>
 * <pre>{@code
 * ConnectionProvider provider = ConnectionProvider.builder("llm-pool")
 *         .maxConnections(100)
 *         .maxIdleTime(Duration.ofMinutes(5))
 *         .build();
 *
 * NettyLangchainHttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder()
 *         .connectionProvider(provider);
 *
 * OpenAiChatModel model = OpenAiChatModel.builder()
 *         .httpClientBuilder(builder)
 *         .baseUrl("http://llmgateway...")
 *         .build();
 * }</pre>
 *
 * @author zhangshixi + claude
 * @since 2026-03-13
 * @see <a href="https://docs.langchain4j.dev/tutorials/customizable-http-client/">Langchain4j Customizable HTTP Client</a>
 */
public class NettyLangchainHttpClientBuilder implements HttpClientBuilder {

    private ConnectionProvider connectionProvider;
    private Duration connectTimeout = Duration.ofSeconds(5);
    private Duration readTimeout = Duration.ofSeconds(60);
    private Supplier<Boolean> cacheEnabled;

    /**
     * 创建新的 {@link NettyLangchainHttpClientBuilder} 实例
     *
     * @return 新的 Builder 实例
     */
    public static NettyLangchainHttpClientBuilder builder() {
        return new NettyLangchainHttpClientBuilder();
    }

    /**
     * 设置 Reactor Netty 连接池
     *
     * @param connectionProvider 连接池配置
     * @return this
     */
    public NettyLangchainHttpClientBuilder connectionProvider(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
        return this;
    }

    /**
     * 设置缓存开关
     *
     * @param cacheEnabled 缓存开关供应者（支持动态刷新）
     * @return this
     */
    public NettyLangchainHttpClientBuilder cacheEnabled(Supplier<Boolean> cacheEnabled) {
        this.cacheEnabled = cacheEnabled;
        return this;
    }

    @Override
    public Duration connectTimeout() {
        return connectTimeout;
    }

    @Override
    public NettyLangchainHttpClientBuilder connectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
        return this;
    }

    @Override
    public Duration readTimeout() {
        return readTimeout;
    }

    @Override
    public NettyLangchainHttpClientBuilder readTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
        return this;
    }

    @Override
    public HttpClient build() {
        // 构建 Reactor Netty HttpClient
        reactor.netty.http.client.HttpClient nettyClient;

        if (connectionProvider != null) {
            nettyClient = reactor.netty.http.client.HttpClient.create(connectionProvider);
        } else {
            nettyClient = reactor.netty.http.client.HttpClient.create();
        }

        nettyClient = nettyClient
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, (int) connectTimeout.toMillis())
                .responseTimeout(readTimeout);

        return new NettyLangchainHttpClient(nettyClient, readTimeout, cacheEnabled);
    }
}

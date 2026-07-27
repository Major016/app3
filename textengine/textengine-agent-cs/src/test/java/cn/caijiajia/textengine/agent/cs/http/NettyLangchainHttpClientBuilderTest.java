package cn.caijiajia.textengine.agent.cs.http;

import dev.langchain4j.http.client.HttpClient;
import dev.langchain4j.http.client.HttpClientBuilder;
import org.junit.jupiter.api.Test;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * NettyLangchainHttpClientBuilder 单元测试
 *
 * @author zhangshixi + claude
 * @since 2026-03-13
 */
class NettyLangchainHttpClientBuilderTest {

    // ========== SPI 契约 ==========

    @Test
    void shouldImplementHttpClientBuilderSpi() {
        NettyLangchainHttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder();
        assertThat(builder).isInstanceOf(HttpClientBuilder.class);
    }

    @Test
    void buildShouldReturnNettyLangchainHttpClient() {
        HttpClient client = NettyLangchainHttpClientBuilder.builder().build();
        assertThat(client).isInstanceOf(NettyLangchainHttpClient.class);
    }

    // ========== 默认值 ==========

    @Test
    void shouldHaveDefaultConnectTimeout() {
        NettyLangchainHttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder();
        assertThat(builder.connectTimeout()).isEqualTo(Duration.ofSeconds(5));
    }

    @Test
    void shouldHaveDefaultReadTimeout() {
        NettyLangchainHttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder();
        assertThat(builder.readTimeout()).isEqualTo(Duration.ofSeconds(60));
    }

    // ========== 参数配置 ==========

    @Test
    void shouldSetConnectTimeout() {
        Duration timeout = Duration.ofMillis(3000);
        NettyLangchainHttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder()
                .connectTimeout(timeout);
        assertThat(builder.connectTimeout()).isEqualTo(timeout);
    }

    @Test
    void shouldSetReadTimeout() {
        Duration timeout = Duration.ofSeconds(120);
        NettyLangchainHttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder()
                .readTimeout(timeout);
        assertThat(builder.readTimeout()).isEqualTo(timeout);
    }

    @Test
    void shouldSupportFluentApi() {
        ConnectionProvider provider = ConnectionProvider.builder("test-pool")
                .maxConnections(50)
                .build();

        NettyLangchainHttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder()
                .connectionProvider(provider)
                .connectTimeout(Duration.ofMillis(2000))
                .readTimeout(Duration.ofSeconds(30));

        assertThat(builder.connectTimeout()).isEqualTo(Duration.ofMillis(2000));
        assertThat(builder.readTimeout()).isEqualTo(Duration.ofSeconds(30));

        HttpClient client = builder.build();
        assertThat(client).isNotNull();

        provider.dispose();
    }

    // ========== ConnectionProvider ==========

    @Test
    void shouldBuildWithoutConnectionProvider() {
        // 不设置 ConnectionProvider，使用 Reactor Netty 默认连接池
        HttpClient client = NettyLangchainHttpClientBuilder.builder()
                .connectTimeout(Duration.ofSeconds(3))
                .readTimeout(Duration.ofSeconds(30))
                .build();

        assertThat(client).isNotNull();
    }

    @Test
    void shouldBuildWithConnectionProvider() {
        ConnectionProvider provider = ConnectionProvider.builder("test-pool")
                .maxConnections(100)
                .maxIdleTime(Duration.ofMinutes(5))
                .maxLifeTime(Duration.ofMinutes(30))
                .pendingAcquireTimeout(Duration.ofSeconds(45))
                .evictInBackground(Duration.ofSeconds(120))
                .build();

        HttpClient client = NettyLangchainHttpClientBuilder.builder()
                .connectionProvider(provider)
                .build();

        assertThat(client).isNotNull();

        provider.dispose();
    }

    // ========== 返回类型（链式调用） ==========

    @Test
    void connectTimeoutShouldReturnSameBuilderType() {
        HttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder();
        HttpClientBuilder returned = builder.connectTimeout(Duration.ofSeconds(3));
        assertThat(returned).isSameAs(builder);
    }

    @Test
    void readTimeoutShouldReturnSameBuilderType() {
        HttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder();
        HttpClientBuilder returned = builder.readTimeout(Duration.ofSeconds(30));
        assertThat(returned).isSameAs(builder);
    }

    // ========== cacheEnabled ==========

    @Test
    void shouldBuildWithCacheEnabled() {
        HttpClient client = NettyLangchainHttpClientBuilder.builder()
                .cacheEnabled(() -> true)
                .build();

        assertThat(client).isNotNull();
        assertThat(client).isInstanceOf(NettyLangchainHttpClient.class);
    }

    @Test
    void shouldBuildWithCacheDisabled() {
        HttpClient client = NettyLangchainHttpClientBuilder.builder()
                .cacheEnabled(() -> false)
                .build();

        assertThat(client).isNotNull();
    }

    @Test
    void shouldBuildWithNullCacheEnabled() {
        // cacheEnabled 为 null 时，应使用默认值 false
        HttpClient client = NettyLangchainHttpClientBuilder.builder()
                .cacheEnabled(null)
                .build();

        assertThat(client).isNotNull();
    }

    @Test
    void cacheEnabledShouldSupportFluentApi() {
        NettyLangchainHttpClientBuilder builder = NettyLangchainHttpClientBuilder.builder()
                .cacheEnabled(() -> true)
                .connectTimeout(Duration.ofSeconds(3))
                .readTimeout(Duration.ofSeconds(30));

        assertThat(builder.connectTimeout()).isEqualTo(Duration.ofSeconds(3));
        assertThat(builder.readTimeout()).isEqualTo(Duration.ofSeconds(30));

        HttpClient client = builder.build();
        assertThat(client).isNotNull();
    }
}

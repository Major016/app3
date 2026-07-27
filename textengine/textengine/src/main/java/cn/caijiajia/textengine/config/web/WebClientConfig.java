package cn.caijiajia.textengine.config.web;

import cn.caijiajia.textengine.config.configbean.WebClientPoolProperties;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.util.concurrent.TimeUnit;

/**
 * WebClientConfig
 *
 * @author yaosongbing
 **/
@Configuration
public class WebClientConfig {

    /**
     * 构建Reactor Netty连接池（基于外部配置）
     * @param properties properties
     * @return ConnectionProvider
     */
    @Bean
    public ConnectionProvider connectionProvider(WebClientPoolProperties properties) {
        return ConnectionProvider.builder("ai-api-connection-pool")
                .maxConnections(properties.getMaxConnections())
                .pendingAcquireMaxCount(properties.getPendingAcquireMaxCount())
                .pendingAcquireTimeout(properties.getPendingAcquireTimeout())
                .maxIdleTime(properties.getMaxIdleTime())
                .maxLifeTime(properties.getMaxLifeTime())
                .evictInBackground(properties.getEvictInBackground())
                .metrics(properties.isMetrics())
                .build();
    }

    /**
     * 构建Reactor Netty HttpClient（整合连接池+超时配置）
     * @param connectionProvider connectionProvider
     * @param properties properties
     * @return HttpClient
     */
    @Bean
    public HttpClient httpClient(ConnectionProvider connectionProvider, WebClientPoolProperties properties) {
        return HttpClient.create(connectionProvider)
                // TCP连接超时
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, properties.getConnectTimeout())
                // TCP保活配置
                .option(ChannelOption.SO_KEEPALIVE, true)
                // 响应超时，控制整个 HTTP 请求（包括 DNS 解析、连接、读取）的总时间
                .responseTimeout(java.time.Duration.ofSeconds(properties.getResponseTimeout()))
                // 读写超时
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(properties.getReadTimeout(), TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(properties.getWriteTimeout(), TimeUnit.SECONDS)))
                // Gzip压缩
                .compress(properties.isCompress())
                // Wiretap日志
                .wiretap(properties.isWiretap());
    }

}

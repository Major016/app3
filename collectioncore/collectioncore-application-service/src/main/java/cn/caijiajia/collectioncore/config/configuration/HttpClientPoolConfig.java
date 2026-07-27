package cn.caijiajia.collectioncore.config.configuration;

import cn.caijiajia.collectioncore.util.PooledHttpClientUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * HttpClient 连接池配置
 *
 * @author claude
 * @date 2026/05/11
 */
@Configuration
public class HttpClientPoolConfig {

    @Autowired
    private HttpClientPoolProperties httpClientPoolConfigs;

    /**
     * 配置 PooledHttpClientUtil 实例，基于 Apache HttpClient 连接池复用连接。
     *
     * @return 返回配置好的 PooledHttpClientUtil 实例，用于发起 HTTP 请求。
     *
     * PooledHttpClientUtil 使用 PoolingHttpClientConnectionManager 全局连接池复用连接，
     * 避免每次请求创建销毁连接，参数通过配置中心 collectioncore_http_pool_* 动态调整。
     */
    @Bean
    public PooledHttpClientUtil pooledHttpClientUtil() {
        PooledHttpClientUtil util = PooledHttpClientUtil.builder()
                .connectTimeout(httpClientPoolConfigs.getConnectTimeout())
                .socketTimeout(httpClientPoolConfigs.getSocketTimeout())
                .connectionRequestTimeout(httpClientPoolConfigs.getConnectionRequestTimeout())
                .maxTotalConnections(httpClientPoolConfigs.getMaxTotalConnections())
                .maxPerRouteConnections(httpClientPoolConfigs.getMaxPerRouteConnections())
                .build();
        util.init();
        return util;
    }
}

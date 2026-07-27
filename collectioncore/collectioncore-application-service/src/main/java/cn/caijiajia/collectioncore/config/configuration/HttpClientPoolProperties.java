package cn.caijiajia.collectioncore.config.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;

/**
 * HttpClient 连接池配置
 *
 * @author claude
 * @date 2026/05/11
 */
@Getter
@AppConf
public class HttpClientPoolProperties {

    /**
     * 连接超时（毫秒）
     */
    @ConfElement(name = "collectioncore_http_pool_connect_timeout")
    private Integer connectTimeout = 5000;

    /**
     * 读取超时（毫秒）
     */
    @ConfElement(name = "collectioncore_http_pool_socket_timeout")
    private Integer socketTimeout = 10000;

    /**
     * 从连接池获取连接的超时（毫秒）
     */
    @ConfElement(name = "collectioncore_http_pool_connection_request_timeout")
    private Integer connectionRequestTimeout = 3000;

    /**
     * 最大总连接数
     */
    @ConfElement(name = "collectioncore_http_pool_max_total")
    private Integer maxTotalConnections = 200;

    /**
     * 每个路由的最大连接数
     */
    @ConfElement(name = "collectioncore_http_pool_max_per_route")
    private Integer maxPerRouteConnections = 50;
}

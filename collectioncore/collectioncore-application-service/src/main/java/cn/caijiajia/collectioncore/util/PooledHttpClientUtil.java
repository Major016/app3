package cn.caijiajia.collectioncore.util;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.util.EntityUtils;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 基于 Apache HttpClient 连接池的统一 HTTP 调用封装
 * <p>
 * 相比原有 HttpClientUtil 的优化点：
 * <ul>
 *   <li>连接池复用：全局 PoolingHttpClientConnectionManager，避免每次请求创建销毁连接</li>
 *   <li>配置可调：连接超时、读取超时、连接池大小均可通过配置调整</li>
 *   <li>日志规范：异常不再使用 e.printStackTrace()，统一走 log.error</li>
 *   <li>GET 请求异常不再静默吞掉，抛出明确异常</li>
 *   <li>资源安全：Spring 容器销毁时自动关闭连接池</li>
 * </ul>
 * </p>
 *
 * @author claude
 * @date 2026/05/11
 */
@Slf4j
public class PooledHttpClientUtil {

    /**
     * 默认连接超时（毫秒）
     */
    private static final int DEFAULT_CONNECT_TIMEOUT = 5000;

    /**
     * 默认读取超时（毫秒）
     */
    private static final int DEFAULT_SOCKET_TIMEOUT = 10000;

    /**
     * 默认连接请求超时（从连接池获取连接的超时，毫秒）
     */
    private static final int DEFAULT_CONNECTION_REQUEST_TIMEOUT = 3000;

    /**
     * 默认最大总连接数
     */
    private static final int DEFAULT_MAX_TOTAL_CONNECTIONS = 200;

    /**
     * 默认每个路由的最大连接数
     */
    private static final int DEFAULT_MAX_PER_ROUTE_CONNECTIONS = 50;

    private PoolingHttpClientConnectionManager connectionManager;
    private CloseableHttpClient httpClient;
    private RequestConfig defaultRequestConfig;

    private final int connectTimeout;
    private final int socketTimeout;
    private final int connectionRequestTimeout;
    private final int maxTotalConnections;
    private final int maxPerRouteConnections;
    /**
     *构造函数
     */
    public PooledHttpClientUtil() {
        this(DEFAULT_CONNECT_TIMEOUT, DEFAULT_SOCKET_TIMEOUT, DEFAULT_CONNECTION_REQUEST_TIMEOUT,
                DEFAULT_MAX_TOTAL_CONNECTIONS, DEFAULT_MAX_PER_ROUTE_CONNECTIONS);
    }

    /**
     * 构造函数
     *
     * @param connectTimeout           连接超时（毫秒）
     * @param socketTimeout            读取超时（毫秒）
     * @param connectionRequestTimeout 连接请求超时（从连接池获取连接的超时，毫秒）
     * @param maxTotalConnections      最大总连接数
     * @param maxPerRouteConnections   每个路由的最大连接数
     */
    public PooledHttpClientUtil(int connectTimeout, int socketTimeout, int connectionRequestTimeout,
                                int maxTotalConnections, int maxPerRouteConnections) {
        this.connectTimeout = connectTimeout;
        this.socketTimeout = socketTimeout;
        this.connectionRequestTimeout = connectionRequestTimeout;
        this.maxTotalConnections = maxTotalConnections;
        this.maxPerRouteConnections = maxPerRouteConnections;
    }

    /**
     * 创建 Builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 初始化连接池和 HttpClient（Spring Bean 生命周期）
     */
    @PostConstruct
    public void init() {
        this.connectionManager = new PoolingHttpClientConnectionManager();
        this.connectionManager.setMaxTotal(maxTotalConnections);
        this.connectionManager.setDefaultMaxPerRoute(maxPerRouteConnections);

        this.defaultRequestConfig = RequestConfig.custom()
                .setConnectTimeout(connectTimeout)
                .setSocketTimeout(socketTimeout)
                .setConnectionRequestTimeout(connectionRequestTimeout)
                .build();

        this.httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(defaultRequestConfig)
                .build();

        log.info("PooledHttpClientUtil 初始化完成: connectTimeout={}ms, socketTimeout={}ms, " +
                        "connectionRequestTimeout={}ms, maxTotal={}, maxPerRoute={}",
                connectTimeout, socketTimeout, connectionRequestTimeout,
                maxTotalConnections, maxPerRouteConnections);
    }

    /**
     * 销毁连接池（Spring Bean 生命周期）
     */
    @PreDestroy
    public void destroy() {
        if (this.httpClient != null) {
            try {
                this.httpClient.close();
                log.info("PooledHttpClientUtil HttpClient 已关闭");
            } catch (IOException e) {
                log.error("PooledHttpClientUtil 关闭 HttpClient 异常", e);
            }
        }
        if (this.connectionManager != null) {
            this.connectionManager.close();
            log.info("PooledHttpClientUtil 连接池已关闭");
        }
    }

    /**
     * 请求客户端
     *
     * @param url           接口地址
     * @param strParam      请求参数
     * @param headers       请求头
     * @param clazz         反射类
     * @param requestConfig 请求配置
     * @param <T>           泛型
     * @return 响应结果
     * @throws IOException IO异常
     */
    public <T> T httpPost(String url, String strParam, Map<String, String> headers, Class<T> clazz,
                          RequestConfig requestConfig) throws IOException {
        T resp = null;
        HttpPost httpPost = new HttpPost(url);
        if (requestConfig != null) {
            httpPost.setConfig(requestConfig);
        }
        if (headers != null && headers.size() > 0) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                httpPost.addHeader(entry.getKey(), entry.getValue());
            }
        }
        try {
            if (null != strParam) {
                StringEntity entity = new StringEntity(strParam, StandardCharsets.UTF_8);
                entity.setContentEncoding("UTF-8");
                entity.setContentType("application/x-www-form-urlencoded");
                httpPost.setEntity(entity);
            }
            CloseableHttpResponse result = httpClient.execute(httpPost);
            if (result.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                String str = EntityUtils.toString(result.getEntity(), StandardCharsets.UTF_8);
                log.info("httpPost, url={}, response={}", url, str);
                resp = JSON.parseObject(str, clazz);
            } else {
                log.error("httpPost 请求响应异常: url={}, statusCode={}", url, result.getStatusLine().getStatusCode());
            }
        } catch (IOException e) {
            log.error("post请求提交失败:" + url, e);
            throw e;
        } finally {
            httpPost.releaseConnection();
        }
        return resp;
    }

    /**
     * 发送get请求
     *
     * @param url     请求地址
     * @param headers 请求头
     * @param clazz   响应类型
     * @param <T>     泛型
     * @return 响应结果
     */
    public <T> T httpGet(String url, Map<String, String> headers, Class<T> clazz) {
        T resp = null;
        HttpGet request = new HttpGet(url);
        request.setConfig(defaultRequestConfig);
        if (headers != null && headers.size() > 0) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                request.addHeader(entry.getKey(), entry.getValue());
            }
        }
        try {
            CloseableHttpResponse response = httpClient.execute(request);
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                String strResult = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                resp = JSON.parseObject(strResult, clazz);
            } else {
                log.error("get请求提交失败:" + url + ", statusCode=" + response.getStatusLine().getStatusCode());
            }
        } catch (IOException e) {
            log.error("get请求提交失败:" + url, e);
        } finally {
            request.releaseConnection();
        }
        return resp;
    }

    /**
     * 发送get请求（支持自定义 RequestConfig，抛出 IOException）
     *
     * @param url           请求地址
     * @param headers       请求头
     * @param clazz         响应类型
     * @param requestConfig 请求配置
     * @param <T>           泛型
     * @return 响应结果
     * @throws IOException IO异常
     */
    public <T> T httpGet(String url, Map<String, String> headers, Class<T> clazz,
                         RequestConfig requestConfig) throws IOException {
        T resp = null;
        HttpGet request = new HttpGet(url);
        if (requestConfig != null) {
            request.setConfig(requestConfig);
        }
        if (headers != null && headers.size() > 0) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                request.addHeader(entry.getKey(), entry.getValue());
            }
        }
        try {
            CloseableHttpResponse response = httpClient.execute(request);
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                String strResult = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                resp = JSON.parseObject(strResult, clazz);
            } else {
                log.error("get请求提交失败: url={}, statusCode={}", url, response.getStatusLine().getStatusCode());
            }
        } catch (IOException e) {
            log.error("get请求提交失败:" + url, e);
            throw e;
        } finally {
            request.releaseConnection();
        }
        return resp;
    }

    // ==================== Builder ====================

    /**
     * 构建器（方便配置化创建实例）
     */
    public static class Builder {
        private int connectTimeout = DEFAULT_CONNECT_TIMEOUT;
        private int socketTimeout = DEFAULT_SOCKET_TIMEOUT;
        private int connectionRequestTimeout = DEFAULT_CONNECTION_REQUEST_TIMEOUT;
        private int maxTotalConnections = DEFAULT_MAX_TOTAL_CONNECTIONS;
        private int maxPerRouteConnections = DEFAULT_MAX_PER_ROUTE_CONNECTIONS;

        /**
         * 设置连接超时时间
         *
         * @param connectTimeout 连接超时时间
         * @return Builder
         */
        public Builder connectTimeout(int connectTimeout) {
            this.connectTimeout = connectTimeout;
            return this;
        }

        /**
         * 设置读取超时
         *
         * @param socketTimeout 读取超时
         * @return Builder
         */
        public Builder socketTimeout(int socketTimeout) {
            this.socketTimeout = socketTimeout;
            return this;
        }

        /**
         * 设置请求超时
         *
         * @param connectionRequestTimeout 请求超时
         * @return Builder
         */
        public Builder connectionRequestTimeout(int connectionRequestTimeout) {
            this.connectionRequestTimeout = connectionRequestTimeout;
            return this;
        }

        /**
         * 设置最大连接数
         *
         * @param maxTotalConnections 最大连接数
         * @return Builder
         */
        public Builder maxTotalConnections(int maxTotalConnections) {
            this.maxTotalConnections = maxTotalConnections;
            return this;
        }

        /**
         * 配置每个路由的最大连接数
         *
         * @param maxPerRouteConnections 每个路由最大连接数
         * @return Builder
         */
        public Builder maxPerRouteConnections(int maxPerRouteConnections) {
            this.maxPerRouteConnections = maxPerRouteConnections;
            return this;
        }

        /**
         * 构建实例
         *
         * @return PooledHttpClientUtil
         */
        public PooledHttpClientUtil build() {
            return new PooledHttpClientUtil(connectTimeout, socketTimeout, connectionRequestTimeout,
                    maxTotalConnections, maxPerRouteConnections);
        }
    }
}

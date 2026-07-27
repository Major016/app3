package cn.caijiajia.textengine.config.configbean;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * WebClientPoolProperties
 *
 * @author yaosongbing
 **/
@Data
@Component
@ConfigurationProperties(prefix = "webclient.pool")
public class WebClientPoolProperties {


    /**
     * 是否开启连接池预热（核心开关）
     */
    private boolean warmupEnabled = true;

    /**
     * 预热的目标URL（建议填轻量的健康检查接口）
     */
    private String warmupUrl = "localhost:8080/textengine/home";


    /**
     * 预热请求的超时时间（毫秒）
     */
    private Duration warmupTimeout = Duration.ofMillis(5000);


    /**
     * 最大连接数（核心参数）
     */
    private int maxConnections = 100;

    /**
     * 等待获取连接的最大队列数
     */
    private int pendingAcquireMaxCount = 500;

    /**
     * 等待获取连接的超时时间（毫秒）
     */
    private Duration pendingAcquireTimeout = Duration.ofMillis(3000);

    /**
     * 连接最大空闲时间
     */
    private Duration maxIdleTime = Duration.ofSeconds(60);

    /**
     * 连接最大存活时间
     */
    private Duration maxLifeTime = Duration.ofMinutes(10);

    /**
     * 后台清理空闲连接的间隔
     */
    private Duration evictInBackground = Duration.ofSeconds(30);

    /**
     * 是否开启监控指标
     */
    private boolean metrics = true;

    /**
     * TCP连接超时时间（毫秒）
     * 推荐 2 秒：正常情况下 TCP 三次握手应该在几百毫秒内完成
     */
    private int connectTimeout = 2000;


    /**
     * 响应超时时间（秒）- 控制整个 HTTP 请求（包括 DNS 解析、连接、读取）的总时间
     *
     * 【重要】超时层级设计（假设 SseEmitter = 5s）：
     * - SseEmitter timeout = 5s（最外层，给用户的承诺）
     * - Flux.timeout = 4s（给 SSE 留 1s 处理错误）
     * - responseTimeout = 3s（给 Flux 留 1s 处理错误并返回兜底话术）
     *
     * 确保内层先失败，外层有时间优雅降级
     */
    private int responseTimeout = 10;

    /**
     * 读超时时间（秒）
     * 应该 <= responseTimeout，控制单次读操作的超时
     * 推荐与 responseTimeout 保持一致
     */
    private int readTimeout = 10;

    /**
     * 写超时时间（秒）
     * 控制写操作的超时，通常比读超时小
     */
    private int writeTimeout = 3;

    /**
     * 是否启用Gzip压缩
     */
    private boolean compress = true;

    /**
     * 是否开启wiretap日志（生产环境建议关闭）
     */
    private boolean wiretap = false;

    /**
     * 最大内存缓冲区大小（MB）
     */
    private int maxInMemorySize = 10;
}

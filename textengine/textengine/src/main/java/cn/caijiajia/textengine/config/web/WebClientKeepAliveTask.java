package cn.caijiajia.textengine.config.web;

import cn.caijiajia.textengine.config.configbean.WebClientPoolProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import javax.annotation.Resource;

/**
 * HttpClient连接池保活与预热任务
 *
 * @author yaosongbing
 **/
@Component
@EnableScheduling
@Slf4j
public class WebClientKeepAliveTask implements ApplicationRunner {

    @Resource
    private HttpClient httpClient;

    @Resource
    private WebClientPoolProperties properties;


    /**
     * 连接池保活
     */
    @Scheduled(fixedRate = 50000) // 50秒执行一次（小于60秒的maxIdleTime）
    public void keepAlive() {
        httpClient.get()
                .uri(properties.getWarmupUrl())
                .responseSingle((resp, body) -> {
                    if (resp.status().code() >= 300) {
                        log.warn("心跳请求返回非2xx状态码：{}", resp.status().code());
                    }
                    return body.asString();
                })
                .timeout(properties.getWarmupTimeout())
                .onErrorResume(e -> {
                    log.warn("心跳失败：{}", e.getMessage());
                    return Mono.just("keepalive error");
                })
                .block();
        log.debug("心跳执行完成，维持连接活性");
    }


    /**
     * 应用启动后预热连接池（核心优化点）
     * 在Bean初始化完成后执行，确保资源已加载
     * @param args args
     * @throws Exception Exception
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!properties.isWarmupEnabled()) {
            log.info("连接池预热功能已关闭");
            return;
        }

        int warmupConnections = properties.getMaxConnections() / 2;
        log.info("开始预热连接池，目标连接数：{}", warmupConnections);
        long startTime = System.currentTimeMillis();

        try {
            // 1. 预热HttpClient：主动建立指定数量的连接，初始化Netty资源
            httpClient.warmup().block();

            // 2. 预热具体的目标接口
            if (properties.getWarmupUrl() != null && !properties.getWarmupUrl().isEmpty()) {
                for (int i = 0; i < warmupConnections; i++) {
                    int finalI = i;
                    httpClient.get()
                            .uri(properties.getWarmupUrl())
                            .responseSingle((resp, body) -> body.asString())
                            .timeout(properties.getWarmupTimeout(), Mono.just("warmup completed"))
                            .onErrorResume(e -> {
                                log.warn("第{}次预热请求失败：{}", finalI + 1, e.getMessage());
                                return Mono.just("warmup error");
                            })
                            .block();
                }
            }

            long costTime = System.currentTimeMillis() - startTime;
            log.info("连接池预热完成，耗时{}ms", costTime);
        } catch (Exception e) {
            log.error("连接池预热失败", e);
        }
    }
}

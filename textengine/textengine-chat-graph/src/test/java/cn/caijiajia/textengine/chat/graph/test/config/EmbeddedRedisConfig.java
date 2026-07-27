package cn.caijiajia.textengine.chat.graph.test.config;

import com.github.fppt.jedismock.RedisServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;
import java.net.BindException;

/**
 * 测试内存 Redis 配置。
 *
 * @author AI
 * @since 2026-05-21
 */
@Slf4j
@TestConfiguration
public class EmbeddedRedisConfig {

    /** Redis 端口。 */
    private static final int REDIS_PORT = 6380;

    /** JVM 内共享的内存 Redis 服务。 */
    private static RedisServer sharedRedisServer;

    /**
     * 启动固定端口 Redis。
     *
     * @throws IOException Redis 启动异常
     */
    @PostConstruct
    public void startRedis() throws IOException {
        synchronized (EmbeddedRedisConfig.class) {
            if (sharedRedisServer != null) {
                log.info("Redis Mock already started on port: {}", sharedRedisServer.getBindPort());
                return;
            }
            try {
                sharedRedisServer = RedisServer.newRedisServer(REDIS_PORT);
                sharedRedisServer.start();
                log.info("Redis Mock started on port: {}", sharedRedisServer.getBindPort());
            } catch (BindException bindException) {
                log.info("Redis Mock port {} already in use, reusing existing server", REDIS_PORT);
            }
        }
    }

    /**
     * 获取 Redis 服务。
     *
     * @return Redis 服务
     */
    @Bean
    @Primary
    public RedisServer redisServer() {
        return sharedRedisServer;
    }

    /**
     * 停止 Redis 服务。
     *
     * @throws IOException Redis 停止异常
     */
    @PreDestroy
    public void stop() throws IOException {
        log.info("Redis Mock kept for shared test contexts");
    }
}

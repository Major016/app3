package cn.caijiajia.textengine.chat.graph.log.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 流程日志异步线程池配置。
 *
 * @author AI
 * @date 2026-05-07
 */
@Configuration
public class FlowLogAsyncConfig {

    /**
     * 异步日志写入线程池。
     * <p>
     * core=2, max=4, queue=1000，拒绝策略为 CallerRunsPolicy。
     */
    @Bean("flowLogExecutor")
    public Executor flowLogExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("flow-log-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}

package cn.caijiajia.textengine.knowledge.rule.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 客服规则引擎配置类
 *
 * <p>配置消息持久化专用异步线程池，与主流程解耦，不阻塞对话响应。</p>
 * <p>使用 {@code @EnableAsync} 开启 Spring 异步注解支持，
 * 配合 {@link cn.caijiajia.textengine.knowledge.rule.event.FlowMessageEventListener}
 * 中的 {@code @Async("csRulePersistenceExecutor")} 实现异步持久化。</p>
 *
 * @author claude
 * @since 2026-04-15
 */
@Slf4j
@Configuration
@EnableAsync
public class RuleConfiguration {

    /**
     * 消息持久化异步线程池
     *
     * <p>用于异步持久化用户问题消息和机器人答案消息到 flow_message 表。</p>
     * <p>线程池参数：</p>
     * <ul>
     *   <li>核心线程数：CPU 核心数 * 2（IO密集型）</li>
     *   <li>最大线程数：核心线程数 * 2</li>
     *   <li>队列容量：1000</li>
     *   <li>拒绝策略：CallerRunsPolicy（降级为调用线程同步执行）</li>
     * </ul>
     *
     * @return 配置好的线程池执行器
     */
    @Bean("csRulePersistenceExecutor")
    public Executor csRulePersistenceExecutor() {
        int corePoolSize = Runtime.getRuntime().availableProcessors() * 2;

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(corePoolSize * 2);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("cs-rule-persistence-");
        // 拒绝策略：降级为调用者线程同步执行，避免消息丢失
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 等待所有持久化任务完成后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();

        log.info("[RuleConfiguration] 持久化线程池初始化完成: corePoolSize={}, maxPoolSize={}, queueCapacity={}",
                corePoolSize, corePoolSize * 2, 1000);

        return executor;
    }
}

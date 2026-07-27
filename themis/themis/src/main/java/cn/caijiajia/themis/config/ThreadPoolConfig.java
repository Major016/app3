package cn.caijiajia.themis.config;

import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.tp.starter.core.Dtp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * ThreadPoolConfig
 *
 * @author shijianpeng
 */
@Slf4j
@Configuration
@EnableAsync
public class ThreadPoolConfig {
    @Value("${themisTaskExecutor.corePoolSize:2}")
    private Integer themisTaskCorePoolSize;
    @Value("${themisTaskExecutor.maxPoolSize:10}")
    private Integer themisTaskMaxPoolSize;
    @Value("${themisTaskExecutor.queueCapacity:500}")
    private Integer themisTaskQueueCapacity;
    @Value("${themisTaskExecutor.keepAliveSeconds:300}")
    private Integer themisTaskKeepAliveSeconds;
    @Value("${themisTaskExecutor.threadNamePrefix:ThemisTaskExecutor-}")
    private String themisTaskThreadNamePrefix;

    /**
     * 法诉普通任务线程池，通常执行非核心的任务
     *
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = ThreadPoolConstants.THEMIS_TASK_EXECUTOR)
    @Lazy
    @Bean(name = ThreadPoolConstants.THEMIS_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor themisTaskExecutor() {
        log.info("init themisTaskExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(themisTaskCorePoolSize);
        executor.setMaxPoolSize(themisTaskMaxPoolSize);
        executor.setQueueCapacity(themisTaskQueueCapacity);
        executor.setKeepAliveSeconds(themisTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(themisTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }

    @Value("${themisCoreExecutor.corePoolSize:10}")
    private Integer themisCoreCorePoolSize;
    @Value("${themisCoreExecutor.maxPoolSize:20}")
    private Integer themisCoreMaxPoolSize;
    @Value("${themisCoreExecutor.queueCapacity:1000}")
    private Integer themisCoreQueueCapacity;
    @Value("${themisCoreExecutor.keepAliveSeconds:300}")
    private Integer themisCoreKeepAliveSeconds;
    @Value("${themisCoreExecutor.threadNamePrefix:ThemisCoreExecutor-}")
    private String themisCoreThreadNamePrefix;

    /**
     * 法诉核心线程池，通常执行较核心的任务，避免资源争抢
     *
     * @return ThreadPoolCoreExecutor
     */
    @Dtp(name = ThreadPoolConstants.THEMIS_CORE_EXECUTOR)
    @Lazy
    @Bean(name = ThreadPoolConstants.THEMIS_CORE_EXECUTOR)
    public ThreadPoolTaskExecutor themisCoreExecutor() {
        log.info("init themisCoreExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(themisCoreCorePoolSize);
        executor.setMaxPoolSize(themisCoreMaxPoolSize);
        executor.setQueueCapacity(themisCoreQueueCapacity);
        executor.setKeepAliveSeconds(themisCoreKeepAliveSeconds);
        executor.setThreadNamePrefix(themisCoreThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }

    @Value("${themisAssetTaskExecutor.corePoolSize:2}")
    private Integer themisAssetTaskCorePoolSize;
    @Value("${themisAssetTaskExecutor.maxPoolSize:10}")
    private Integer themisAssetTaskMaxPoolSize;
    @Value("${themisAssetTaskExecutor.queueCapacity:500}")
    private Integer themisAssetTaskQueueCapacity;
    @Value("${themisAssetTaskExecutor.keepAliveSeconds:300}")
    private Integer themisAssetTaskKeepAliveSeconds;
    @Value("${themisAssetTaskExecutor.threadNamePrefix:ThemisAssetTaskExecutor-}")
    private String themisAssetTaskThreadNamePrefix;

    /**
     * 资处普通任务线程池，通常执行非核心的任务
     *
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = ThreadPoolConstants.THEMIS_ASSET_TASK_EXECUTOR)
    @Lazy
    @Bean(name = ThreadPoolConstants.THEMIS_ASSET_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor themisAssetTaskExecutor() {
        log.info("init themisAssetTaskExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(themisAssetTaskCorePoolSize);
        executor.setMaxPoolSize(themisAssetTaskMaxPoolSize);
        executor.setQueueCapacity(themisAssetTaskQueueCapacity);
        executor.setKeepAliveSeconds(themisAssetTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(themisAssetTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }

    @Value("${themisAssetCoreExecutor.corePoolSize:10}")
    private Integer themisAssetCoreCorePoolSize;
    @Value("${themisAssetCoreExecutor.maxPoolSize:20}")
    private Integer themisAssetCoreMaxPoolSize;
    @Value("${themisAssetCoreExecutor.queueCapacity:1000}")
    private Integer themisAssetCoreQueueCapacity;
    @Value("${themisAssetCoreExecutor.keepAliveSeconds:300}")
    private Integer themisAssetCoreKeepAliveSeconds;
    @Value("${themisAssetCoreExecutor.threadNamePrefix:ThemisAssetCoreExecutor-}")
    private String themisAssetCoreThreadNamePrefix;

    /**
     * 资处核心线程池，通常执行较核心的任务，避免资源争抢
     *
     * @return ThreadPoolCoreExecutor
     */
    @Dtp(name = ThreadPoolConstants.THEMIS_ASSET_CORE_EXECUTOR)
    @Lazy
    @Bean(name = ThreadPoolConstants.THEMIS_ASSET_CORE_EXECUTOR)
    public ThreadPoolTaskExecutor themisAssetCoreExecutor() {
        log.info("init themisAssetCoreExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(themisAssetCoreCorePoolSize);
        executor.setMaxPoolSize(themisAssetCoreMaxPoolSize);
        executor.setQueueCapacity(themisAssetCoreQueueCapacity);
        executor.setKeepAliveSeconds(themisAssetCoreKeepAliveSeconds);
        executor.setThreadNamePrefix(themisAssetCoreThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 默认最大并发数
     */
    private static final int DEFAULT_MAX_CONCURRENT = Runtime.getRuntime().availableProcessors() * 4;
    /**
     * 默认队列大小
     */
    private static final int DEFAULT_SIZE = 15000;

    /**
     * 调解核心线程池
     *
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = ThreadPoolConstants.THEMIS_MED_CORE_EXECUTOR)
    @Bean(name = ThreadPoolConstants.THEMIS_MED_CORE_EXECUTOR)
    public ThreadPoolTaskExecutor themisMedCoreThreadPool() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(DEFAULT_MAX_CONCURRENT);
        executor.setMaxPoolSize(DEFAULT_MAX_CONCURRENT * 4);
        executor.setQueueCapacity(DEFAULT_SIZE);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return executor;
    }

}

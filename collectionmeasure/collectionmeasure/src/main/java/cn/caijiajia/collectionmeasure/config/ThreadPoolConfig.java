package cn.caijiajia.collectionmeasure.config;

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
    /**
     * 通用线程池
     */
    @Value("${taskExecutor.corePoolSize:10}")
    private Integer taskCorePoolSize;
    @Value("${taskExecutor.maxPoolSize:100}")
    private Integer taskMaxPoolSize;
    @Value("${taskExecutor.queueCapacity:500}")
    private Integer taskQueueCapacity;
    @Value("${taskExecutor.keepAliveSeconds:500}")
    private Integer taskKeepAliveSeconds;
    @Value("${taskExecutor.threadNamePrefix:taskExecutor-}")
    private String taskThreadNamePrefix;

    @Value("${trialTaskExecutor.corePoolSize:2}")
    private Integer trialTaskCorePoolSize;
    @Value("${trialTaskExecutor.maxPoolSize:10}")
    private Integer trialTaskMaxPoolSize;
    @Value("${trialTaskExecutor.queueCapacity:500}")
    private Integer trialTaskQueueCapacity;
    @Value("${trialTaskExecutor.keepAliveSeconds:300}")
    private Integer trialTaskKeepAliveSeconds;
    @Value("${trialTaskExecutor.threadNamePrefix:TrialTaskExecutor-}")
    private String trialTaskThreadNamePrefix;

    @Value("${realTaskExecutor.corePoolSize:0}")
    private Integer realTaskCorePoolSize;
    @Value("${realTaskExecutor.maxPoolSize:20}")
    private Integer realTaskMaxPoolSize;
    @Value("${realTaskExecutor.queueCapacity:500}")
    private Integer realTaskQueueCapacity;
    @Value("${realTaskExecutor.keepAliveSeconds:300}")
    private Integer realTaskKeepAliveSeconds;
    @Value("${realTaskExecutor.threadNamePrefix:RealTaskExecutor-}")
    private String realTaskThreadNamePrefix;

    @Value("${dpFileTaskExecutor.corePoolSize:0}")
    private Integer dpFileTaskCorePoolSize;
    @Value("${dpFileTaskExecutor.maxPoolSize:20}")
    private Integer dpFileTaskMaxPoolSize;
    @Value("${dpFileTaskExecutor.queueCapacity:500}")
    private Integer dpFileTaskQueueCapacity;
    @Value("${dpFileTaskExecutor.keepAliveSeconds:300}")
    private Integer dpFileTaskKeepAliveSeconds;
    @Value("${dpFileTaskExecutor.threadNamePrefix:DpFileTaskExecutor-}")
    private String dpFileTaskThreadNamePrefix;

    /**
     * 通用线程池
     *
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = "taskExecutor")
    @Bean(name = "taskExecutor")
    public ThreadPoolTaskExecutor getBatchTaskExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(taskCorePoolSize);
        taskExecutor.setMaxPoolSize(taskMaxPoolSize);
        taskExecutor.setKeepAliveSeconds(taskQueueCapacity);
        taskExecutor.setQueueCapacity(taskKeepAliveSeconds);
        taskExecutor.setThreadNamePrefix(taskThreadNamePrefix);
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return taskExecutor;
    }

    /**
     * trialTaskExecutor
     *
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = "trialTaskExecutor")
    @Lazy
    @Bean(name = "trialTaskExecutor")
    public ThreadPoolTaskExecutor trialTaskExecutor() {
        log.info("init trialTaskExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(trialTaskCorePoolSize);
        executor.setMaxPoolSize(trialTaskMaxPoolSize);
        executor.setQueueCapacity(trialTaskQueueCapacity);
        executor.setKeepAliveSeconds(trialTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(trialTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * realTaskExecutor
     *
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = "realTaskExecutor")
    @Lazy
    @Bean(name = "realTaskExecutor")
    public ThreadPoolTaskExecutor realTaskExecutor() {
        log.info("init realTaskExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(realTaskCorePoolSize);
        executor.setMaxPoolSize(realTaskMaxPoolSize);
        executor.setQueueCapacity(realTaskQueueCapacity);
        executor.setKeepAliveSeconds(realTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(realTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * dpFileTaskExecutor
     *
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = "dpFileTaskExecutor")
    @Lazy
    @Bean(name = "dpFileTaskExecutor")
    public ThreadPoolTaskExecutor dpFileTaskExecutor() {
        log.info("init dpFileTaskExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(dpFileTaskCorePoolSize);
        executor.setMaxPoolSize(dpFileTaskMaxPoolSize);
        executor.setQueueCapacity(dpFileTaskQueueCapacity);
        executor.setKeepAliveSeconds(dpFileTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(dpFileTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}

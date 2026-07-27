package cn.caijiajia.aresplus.application.config;

import cn.caijiajia.tp.starter.core.Dtp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置
 */
@Slf4j
@Configuration
public class ExecutorsConfig {

    /**
     * 通用线程池
     */
    @Value("${taskExecutor.corePoolSize:20}")
    private Integer taskCorePoolSize;
    @Value("${taskExecutor.maxPoolSize:200}")
    private Integer taskMaxPoolSize;
    @Value("${taskExecutor.queueCapacity:300}")
    private Integer taskQueueCapacity;
    @Value("${taskExecutor.keepAliveSeconds:1000}")
    private Integer taskKeepAliveSeconds;
    @Value("${taskExecutor.threadNamePrefix:taskExecutor-}")
    private String taskThreadNamePrefix;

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
     * 减免线程池
     */
    @Value("${reductionExecutor.corePoolSize:10}")
    private Integer reductionCorePoolSize;
    @Value("${reductionExecutor.maxPoolSize:10}")
    private Integer reductionMaxPoolSize;
    @Value("${reductionExecutor.queueCapacity:500}")
    private Integer reductionQueueCapacity;
    @Value("${reductionExecutor.keepAliveSeconds:300}")
    private Integer reductionKeepAliveSeconds;
    @Value("${reductionExecutor.threadNamePrefix:reductionExecutor-}")
    private String reductionThreadNamePrefix;

    /**
     * 创建并配置一个线程池任务执行器(ThreadPoolTaskExecutor)用于执行特定的减少(reduction)任务。
     * 这个执行器配置可能是基于应用的需求，例如处理大量并发的短生命周期任务。
     *
     * @return ThreadPoolTaskExecutor 一个配置好的线程池任务执行器实例，可用于执行任务。
     */
    @Lazy
    @Bean("reductionExecutor")
    public ThreadPoolTaskExecutor reductionExecutor() {
        log.info("init reductionExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(reductionCorePoolSize);
        executor.setMaxPoolSize(reductionMaxPoolSize);
        executor.setQueueCapacity(reductionQueueCapacity);
        executor.setKeepAliveSeconds(reductionKeepAliveSeconds);
        executor.setThreadNamePrefix(reductionThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 赋强公证上传文件线程池
     */
    @Value("${notaryUploadFileExecutor.corePoolSize:5}")
    private Integer notaryUploadFileCorePoolSize;
    @Value("${notaryUploadFileExecutor.maxPoolSize:10}")
    private Integer notaryUploadFileMaxPoolSize;
    @Value("${notaryUploadFileExecutor.queueCapacity:500}")
    private Integer notaryUploadFileQueueCapacity;
    @Value("${notaryUploadFileExecutor.keepAliveSeconds:60}")
    private Integer notaryUploadFileKeepAliveSeconds;
    @Value("${notaryUploadFileExecutor.threadNamePrefix:notaryUploadFileExecutor-}")
    private String notaryUploadFileThreadNamePrefix;
    /**
     * 创建并配置一个用于文件上传的线程池任务执行器（ThreadPoolTaskExecutor）。
     * 这个方法用于初始化一个执行器，它能够处理异步文件上传任务。
     *
     * @return ThreadPoolTaskExecutor 返回配置好的线程池任务执行器实例。
     */
    @Bean("notaryUploadFileExecutor")
    public ThreadPoolTaskExecutor notaryUploadFileExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(notaryUploadFileCorePoolSize);
        executor.setMaxPoolSize(notaryUploadFileMaxPoolSize);
        executor.setQueueCapacity(notaryUploadFileQueueCapacity);
        executor.setKeepAliveSeconds(notaryUploadFileKeepAliveSeconds);
        executor.setThreadNamePrefix(notaryUploadFileThreadNamePrefix);
        return executor;
    }

    /**
     * ai
     */
    @Value("${aiAssistTaskExecutor.corePoolSize:20}")
    private Integer aiAssistTaskCorePoolSize;
    @Value("${aiAssistTaskExecutor.maxPoolSize:30}")
    private Integer aiAssistTaskMaxPoolSize;
    @Value("${aiAssistTaskExecutor.queueCapacity:5000}")
    private Integer aiAssistTaskQueueCapacity;
    @Value("${aiAssistTaskExecutor.keepAliveSeconds:60}")
    private Integer aiAssistTaskKeepAliveSeconds;
    @Value("${aiAssistTaskExecutor.threadNamePrefix:aiAssistTaskExecutor-}")
    private String aiAssistTaskThreadNamePrefix;

    /**
     * 创建并配置一个用于执行AI辅助任务的线程池任务执行器。
     *
     * @return ThreadPoolTaskExecutor 返回配置好的线程池任务执行器实例。
     */
    @Bean("aiAssistTaskExecutor")
    public ThreadPoolTaskExecutor aiAssistTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(aiAssistTaskCorePoolSize);
        executor.setMaxPoolSize(aiAssistTaskMaxPoolSize);
        executor.setQueueCapacity(aiAssistTaskQueueCapacity);
        executor.setKeepAliveSeconds(aiAssistTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(aiAssistTaskThreadNamePrefix);
        return executor;
    }


    /**
     * 联系人
     */
    @Value("${personalContactTaskExecutor.corePoolSize:10}")
    private Integer personalContactTaskCorePoolSize;
    @Value("${personalContactTaskExecutor.maxPoolSize:200}")
    private Integer personalContactTaskMaxPoolSize;
    @Value("${personalContactTaskExecutor.queueCapacity:2}")
    private Integer personalContactTaskQueueCapacity;
    @Value("${personalContactTaskExecutor.keepAliveSeconds:60}")
    private Integer personalContactTaskKeepAliveSeconds;
    @Value("${personalContactTaskExecutor.threadNamePrefix:personalContactTaskExecutor-}")
    private String personalContactTaskThreadNamePrefix;

    /**
     * 创建一个用于处理个人联系任务的线程池任务执行器。
     *
     * @return ThreadPoolTaskExecutor 返回一个配置好的线程池任务执行器实例。
     */
    @Bean("personalContactTaskExecutor")
    public ThreadPoolTaskExecutor personalContactTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(personalContactTaskCorePoolSize);
        executor.setMaxPoolSize(personalContactTaskMaxPoolSize);
        executor.setQueueCapacity(personalContactTaskQueueCapacity);
        executor.setKeepAliveSeconds(personalContactTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(personalContactTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return executor;
    }

    /**
     * 联系人
     */
    @Value("${numberStrategyTaskExecutor.corePoolSize:20}")
    private Integer numberStrategyTaskCorePoolSize;
    @Value("${numberStrategyTaskExecutor.maxPoolSize:40}")
    private Integer numberStrategyTaskMaxPoolSize;
    @Value("${numberStrategyTaskExecutor.queueCapacity:6}")
    private Integer numberStrategyTaskQueueCapacity;
    @Value("${numberStrategyTaskExecutor.keepAliveSeconds:60}")
    private Integer numberStrategyTaskKeepAliveSeconds;
    @Value("${numberStrategyTaskExecutor.threadNamePrefix:numberStrategyTaskExecutor-}")
    private String numberStrategyTaskThreadNamePrefix;

    /**
     * 创建一个用于处理个人联系任务的线程池任务执行器。
     *
     * @return ThreadPoolTaskExecutor 返回一个配置好的线程池任务执行器实例。
     */
    @Dtp(name = "numberStrategyTaskExecutor")
    @Bean("numberStrategyTaskExecutor")
    public ThreadPoolTaskExecutor numberStrategyTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(numberStrategyTaskCorePoolSize);
        executor.setMaxPoolSize(numberStrategyTaskMaxPoolSize);
        executor.setQueueCapacity(numberStrategyTaskQueueCapacity);
        executor.setKeepAliveSeconds(numberStrategyTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(numberStrategyTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return executor;
    }

}

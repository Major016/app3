package cn.caijiajia.aresjob.threadpool;

import cn.caijiajia.aresjob.constant.ThreadPoolConstants;
import cn.caijiajia.tp.starter.core.Dtp;
import cn.caijiajia.tp.starter.core.DtpExecutor;
import cn.caijiajia.tp.starter.core.ThreadPoolExecutorProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.PostConstruct;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * ThreadPoolConfig
 * Created by ChenChang on 2019/6/10.
 * The type Thread pool config.
 *
 * @author Created  by ChenChang on 2019/6/10.
 */
@Slf4j
@Configuration
public class ThreadPoolConfig {

    /**
     * 自动委外线程池
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = "outSourceTaskExecutor")
    @Bean("outSourceTaskExecutor")
    public ThreadPoolTaskExecutor outSourceTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(50);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(100000);
        executor.setKeepAliveSeconds(6000);
        executor.setThreadNamePrefix("outSourceTaskExecutor-");
        return executor;
    }

    @Value("${aresjobCoreExecutor.corePoolSize:10}")
    private Integer aresjobCoreCorePoolSize;
    @Value("${aresjobCoreExecutor.maxPoolSize:20}")
    private Integer aresjobCoreMaxPoolSize;
    @Value("${aresjobCoreExecutor.queueCapacity:1000}")
    private Integer aresjobCoreQueueCapacity;
    @Value("${aresjobCoreExecutor.keepAliveSeconds:300}")
    private Integer aresjobCoreKeepAliveSeconds;
    @Value("${aresjobCoreExecutor.threadNamePrefix:AresjobCoreExecutor-}")
    private String aresjobCoreThreadNamePrefix;

    /**
     * 核心线程池，通常执行较核心的任务，避免资源争抢
     *
     * @return ThreadPoolCoreExecutor thread pool task executor
     */
    @Dtp(name = ThreadPoolConstants.ARESJOB_CORE_EXECUTOR)
    @Lazy
    @Bean(name = ThreadPoolConstants.ARESJOB_CORE_EXECUTOR)
    public ThreadPoolTaskExecutor aresjobCoreExecutor() {
        log.info("init aresjobCoreExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(aresjobCoreCorePoolSize);
        executor.setMaxPoolSize(aresjobCoreMaxPoolSize);
        executor.setQueueCapacity(aresjobCoreQueueCapacity);
        executor.setKeepAliveSeconds(aresjobCoreKeepAliveSeconds);
        executor.setThreadNamePrefix(aresjobCoreThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }

    @Value("${aresjobAiAutoSummaryExecutor.corePoolSize:10}")
    private Integer aresjobAiAutoSummaryCorePoolSize;
    @Value("${aresjobAiAutoSummaryExecutor.maxPoolSize:20}")
    private Integer aresjobAiAutoSummaryMaxPoolSize;
    @Value("${aresjobAiAutoSummaryExecutor.queueCapacity:60}")
    private Integer aresjobAiAutoSummaryCapacity;
    @Value("${aresjobAiAutoSummaryExecutor.keepAliveSeconds:300}")
    private Integer aresjobAiAutoSummarySeconds;
    @Value("${aresjobAiAutoSummaryExecutor.threadNamePrefix:AresjobAiAutoSummaryExecutor-}")
    private String aresjobAiAutoSummaryThreadNamePrefix;

    /**
     * AI自动摘要线程池
     *
     * @return ThreadPoolTaskExecutor thread pool task executor
     */
    @Bean(name = ThreadPoolConstants.ARESJOB_AI_AUTO_SUMMARY_EXECUTOR)
    public ThreadPoolTaskExecutor aresjobAiAutoSummaryExecutor() {
        log.info("init aresjobAiAutoSummaryExecutor:{},{},{},{},{}", aresjobAiAutoSummaryCorePoolSize, aresjobAiAutoSummaryMaxPoolSize, aresjobAiAutoSummaryCapacity, aresjobAiAutoSummarySeconds, aresjobAiAutoSummaryThreadNamePrefix);
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(aresjobAiAutoSummaryCorePoolSize);
        executor.setMaxPoolSize(aresjobAiAutoSummaryMaxPoolSize);
        executor.setQueueCapacity(aresjobAiAutoSummaryCapacity);
        executor.setKeepAliveSeconds(aresjobAiAutoSummarySeconds);
        executor.setThreadNamePrefix(aresjobAiAutoSummaryThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
//        executor.initialize();
        return executor;
    }



    private DtpExecutor dtpExecutor;

    /**
     * Ares ai auto summary executor.
     */
    @PostConstruct
    public void aresAiAutoSummaryExecutor() {
        log.info("init aresAiAutoSummaryExecutor");
        dtpExecutor=  DtpExecutor.newInstance(ThreadPoolConstants.ARESJOB_RT_AI_AUTO_SUMMARY_EXECUTOR, aresjobAiAutoSummaryCorePoolSize, aresjobAiAutoSummaryMaxPoolSize, aresjobAiAutoSummaryCapacity);
    }

    /**
     * Gets dtp executor.
     *
     * @return the dtp executor
     */
    public DtpExecutor getDtpExecutor() {
        return this.dtpExecutor;
    }

}
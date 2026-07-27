package cn.fintecher.fplms.service.config;

import cn.caijiajia.tp.starter.core.Dtp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.*;

/**
 * ThreadPoolConfig
 * @author
 * Created by ChenChang on 2019/6/10.
 */
@Slf4j
@Configuration
public class ThreadPoolConfig {
    /**
     * 线程池维护线程的最小数量
     */
    private static final int CORE_POOL_SIZE = 10;
    /**
     *  线程池维护线程的最大数量
     */
    private static final int MAX_POOL_SIZE =200;
    /**
     * 默认线程存活时间
     */
    private static final Long KEEP_ALIVE_SECONDS = 60L;
    /**
     * 默认队列大小
     */
    private static final int QUEUE_CAPACSITY = 500;
    /**
     * 线程名称前缀
     */
    private static final String THREAD_NAME_PREFIX = "alloc_";
    /**
     * 执行队列
     */
    private static final BlockingQueue<Runnable> WORKING_QUEUE = new ArrayBlockingQueue<Runnable>(QUEUE_CAPACSITY);
    /**
     * 任务拒绝策略
     */
    private static final RejectedExecutionHandler REJECTED_EXECUTION_HANDLER = new ThreadPoolExecutor.CallerRunsPolicy();

    private static final Boolean ALLOW_CORE_THREADTIMEOUT = false;

    private static final int MAX_QUEUE_SIZE = 1000;

    private static ThreadPoolExecutor poolExecutor = new
            ThreadPoolExecutor(CORE_POOL_SIZE,
            MAX_POOL_SIZE,
            KEEP_ALIVE_SECONDS,
            TimeUnit.SECONDS,
            WORKING_QUEUE,
            new MyRejectedExecutionHandler(MAX_QUEUE_SIZE));

    public static void submitTak(Runnable run) {
        poolExecutor.submit(run);
    }

    public static void shutdown() {
        poolExecutor.shutdown();
    }



    /**
     * 创建并配置一个线程池任务执行器。
     * @return ThreadPoolTaskExecutor 实例，配置了适合更新今日资金任务的线程池参数。
     */
    @Bean("taskExecutor")
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(10000);
        executor.setKeepAliveSeconds(300);
        executor.setAllowCoreThreadTimeOut(false);
        executor.setThreadNamePrefix(" zdTask-");
        executor.setRejectedExecutionHandler(REJECTED_EXECUTION_HANDLER);
        return executor;
    }
    /**
     * 创建并配置一个线程池任务执行器。
     * @return ThreadPoolTaskExecutor 实例，配置了适合更新今日资金任务的线程池参数。
     */
    @Bean("callAssisInputTaskExecutor")
    public ThreadPoolTaskExecutor callAssisInputTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(50);
        executor.setMaxPoolSize(100);
        executor.setQueueCapacity(1500);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("callAssisInputTaskExecutor-");
        return executor;
    }
    /**
     * 创建并配置一个线程池任务执行器。
     * @return ThreadPoolTaskExecutor 实例，配置了适合更新今日资金任务的线程池参数。
     */
    @Bean("callAssisTaskExecutor")
    public ThreadPoolTaskExecutor callAssisTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(CORE_POOL_SIZE);
        executor.setMaxPoolSize(30);
        executor.setQueueCapacity(1000);
        executor.setKeepAliveSeconds(180);
        executor.setThreadNamePrefix("callAssisTaskExecutor-");
        return executor;
    }
    /**
     * 创建并配置一个线程池任务执行器。
     * @return ThreadPoolTaskExecutor 实例，配置了适合更新今日资金任务的线程池参数。
     */
    @Bean("phoneCircuitCountTaskExecutor")
    public ThreadPoolTaskExecutor phoneCircuitCountTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(50);
        executor.setMaxPoolSize(100);
        executor.setQueueCapacity(10000);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("phoneCircuitCountTaskExecutor-");

        return executor;
    }
    /**
     * 配置一个用于外包任务的线程池执行器。
     * <p>
     * 该方法旨在创建并配置一个ThreadPoolTaskExecutor实例，用于处理外部系统或服务的调用任务。
     * 这些配置参数确保了线程池能够有效地管理对外部系统或服务的调用，避免资源耗尽或任务处理不及时的问题。
     *
     * @return ThreadPoolTaskExecutor 实例，配置完毕后可用于执行外包任务。
     */
    @Bean("outSourceTaskExecutor")
    public ThreadPoolTaskExecutor outSourceTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(50);
        executor.setMaxPoolSize(100);
        executor.setQueueCapacity(15000);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("outSourceTaskExecutor-");

        return executor;
    }

    @Value("${caseAllotTaskExecutor.corePoolSize:50}")
    private Integer caseAllotTaskCorePoolSize;
    @Value("${caseAllotTaskExecutor.maxPoolSize:100}")
    private Integer caseAllotTaskMaxPoolSize;
    @Value("${caseAllotTaskExecutor.queueCapacity:2000}")
    private Integer caseAllotTaskQueueCapacity;
    @Value("${caseAllotTaskExecutor.keepAliveSeconds:300}")
    private Integer caseAllotTaskKeepAliveSeconds;
    @Value("${caseAllotTaskExecutor.threadNamePrefix:caseAllot-}")
    private String caseAllotTaskThreadNamePrefix;

    /**
     * 委外分案专用线程池（BUG-21336）
     * <p>
     * 与 outSourceTaskExecutor 隔离，避免凌晨分案 Job 把 HTTP 接口 syncOutsourceFile 一起拖垮。
     * 拒绝策略采用 CallerRunsPolicy：池满时由 Job 主线程兜底执行，不丢任务（事故时通过移出事务保证不丢主分案数据）。
     * 队列默认 2000，配合 AutoOutCaseHandler 按批 50 提交后的任务数足够；接 DTP 后支持动态调参。
     *
     * @return 已初始化好的委外分案专用线程池（CallerRunsPolicy + DTP 监控）
     */
    @Dtp(name = "caseAllotTaskExecutor")
    @Bean("caseAllotTaskExecutor")
    public ThreadPoolTaskExecutor caseAllotTaskExecutor() {
        log.info("init caseAllotTaskExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(caseAllotTaskCorePoolSize);
        executor.setMaxPoolSize(caseAllotTaskMaxPoolSize);
        executor.setQueueCapacity(caseAllotTaskQueueCapacity);
        executor.setKeepAliveSeconds(caseAllotTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(caseAllotTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 配置一个线程池任务执行器，用于处理外包客户标签的任务。
     * <p>
     * 这个方法旨在创建并配置一个ThreadPoolTaskExecutor实例，专门用于执行与外包客户标签相关的任务。
     * 通过调整线程池的各种参数，可以优化任务的调度和执行，确保系统能够高效地处理这些任务。
     * </p>
     *
     * @return ThreadPoolTaskExecutor 实例，配置了适用于处理外包客户标签任务的参数。
     */
    @Bean("outSourceCustTagsExecutor")
    public ThreadPoolTaskExecutor outSourceCustTagsExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(50);
        executor.setMaxPoolSize(60);
        executor.setQueueCapacity(10000);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("outSourceCustTagsExecutor-");

        return executor;
    }

    @Value("${accountingTaskExecutor.corePoolSize:60}")
    private Integer accountingTaskCorePoolSize;
    @Value("${accountingTaskExecutor.maxPoolSize:60}")
    private Integer accountingTaskMaxPoolSize;
    @Value("${accountingTaskExecutor.queueCapacity:0}")
    private Integer accountingTaskQueueCapacity;
    @Value("${accountingTaskExecutor.keepAliveSeconds:60}")
    private Integer accountingTaskKeepAliveSeconds;
    @Value("${accountingTaskExecutor.threadNamePrefix:AccountingTaskExecutor-}")
    private String accountingTaskThreadNamePrefix;

    /**
     * 账务类（减免、扣款）任务线程池，通常执行非核心的任务
     *
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = "accountingTaskExecutor")
    @Lazy
    @Bean(name = "accountingTaskExecutor")
    public ThreadPoolTaskExecutor accountingTaskExecutor() {
        log.info("init accountingTaskExecutor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(accountingTaskCorePoolSize);
        executor.setMaxPoolSize(accountingTaskMaxPoolSize);
        executor.setQueueCapacity(accountingTaskQueueCapacity);
        executor.setKeepAliveSeconds(accountingTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(accountingTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 创建并配置一个用于更新今日资金信息的线程池任务执行器。
     * 此执行器专门处理与更新当天财务数据相关的任务，以确保这些任务在并发环境下安全并高效地执行。
     *
     * @return ThreadPoolTaskExecutor 实例，配置了适合更新今日资金任务的线程池参数。
     */
    @Bean("updateTodayMoneyExecutor")
    public ThreadPoolTaskExecutor updateTodayMoneyExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(6);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(20010);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("updateTodayMoneyExecutor-");
        return executor;
    }

    /**
     * 创建并配置一个用于处理号码策略的线程池任务执行器。
     * 此执行器专门处理号码策略相关的任务，以确保这些任务在并发环境下安全并高效地执行。
     * @return ThreadPoolTaskExecutor 实例，配置了号码策略任务的线程池参数。
     */
    @Value("${numberStrategyTaskExecutor.corePoolSize:20}")
    private Integer numberStrategyTaskCorePoolSize;
    @Value("${numberStrategyTaskExecutor.maxPoolSize:40}")
    private Integer numberStrategyTaskMaxPoolSize;
    @Value("${numberStrategyTaskExecutor.queueCapacity:60}")
    private Integer numberStrategyTaskQueueCapacity;
    @Value("${numberStrategyTaskExecutor.keepAliveSeconds:60}")
    private Integer numberStrategyTaskKeepAliveSeconds;
    @Value("${numberStrategyTaskExecutor.threadNamePrefix:numberStrategyTaskExecutor-}")
    private String numberStrategyTaskThreadNamePrefix;
    /**
     * 创建并返回一个线程池任务执行器，用于执行任务调度策略。
     *
     * @return ThreadPoolTaskExecutor 实例，用于异步执行任务。
     */
    @Dtp(name = "numberStrategyExecutor")
    @Bean("numberStrategyExecutor")
    public ThreadPoolTaskExecutor numberStrategyExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(numberStrategyTaskCorePoolSize);
        executor.setMaxPoolSize(numberStrategyTaskMaxPoolSize);
        executor.setQueueCapacity(numberStrategyTaskQueueCapacity);
        executor.setKeepAliveSeconds(numberStrategyTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(numberStrategyTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return executor;
    }

    @Value("${newCallAssisTaskExecutor.corePoolSize:30}")
    private Integer newCallAssisTaskCorePoolSize;
    @Value("${newCallAssisTaskExecutor.maxPoolSize:30}")
    private Integer newCallAssisTaskMaxPoolSize;
    @Value("${newCallAssisTaskExecutor.queueCapacity:60}")
    private Integer newCallAssisTaskQueueCapacity;
    @Value("${newCallAssisTaskExecutor.keepAliveSeconds:180}")
    private Integer newCallAssisTaskKeepAliveSeconds;
    @Value("${newCallAssisTaskExecutor.threadNamePrefix:newCallAssisTaskExecutor-}")
    private String newCallAssisTaskThreadNamePrefix;

    /**
     * 创建并配置一个用于处理呼叫助手任务的线程池任务执行器。
     * @return ThreadPoolTaskExecutor
     */
    @Dtp(name = "newCallAssisTaskExecutor")
    @Bean("newCallAssisTaskExecutor")
    public ThreadPoolTaskExecutor newCallAssisTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(newCallAssisTaskCorePoolSize);
        executor.setMaxPoolSize(newCallAssisTaskMaxPoolSize);
        executor.setQueueCapacity(newCallAssisTaskQueueCapacity);
        executor.setKeepAliveSeconds(newCallAssisTaskKeepAliveSeconds);
        executor.setThreadNamePrefix(newCallAssisTaskThreadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return executor;
    }


    /**
     * 创建并配置一个用于更新今日资金信息的线程池任务执行器。
     * 此执行器专门处理与更新当天财务数据相关的任务，以确保这些任务在并发环境下安全并高效地执行。
     *
     * @return ThreadPoolTaskExecutor 实例，配置了适合更新今日资金任务的线程池参数。
     */
    @Dtp(name = "yixunRecordFileTaskExecutor")
    @Bean("yixunRecordFileTaskExecutor")
    public ThreadPoolTaskExecutor yixunRecordFileTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(6);
        executor.setQueueCapacity(20000);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("yixunRecordFileTaskExecutor-");
        return executor;
    }

    /**
     * 创建并配置一个用于校验案件黑名单停催拦截的线程池任务执行器。
     * 此执行器专门处理与校验案件黑名的停催拦截相关的任务，以确保这些任务在并发环境下安全并高效地执行。
     *
     * @return ThreadPoolTaskExecutor 实例，配置了适合校验案件黑名的停催拦截任务的线程池参数。
     */
    @Dtp(name = "checkCaseAcceptTaskExecutor")
    @Bean("checkCaseAcceptTaskExecutor")
    public ThreadPoolTaskExecutor checkCaseAcceptTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(100);
        executor.setQueueCapacity(20);
        executor.setKeepAliveSeconds(180);
        executor.setThreadNamePrefix("checkCaseAcceptTaskExecutor-");
        return executor;
    }
}
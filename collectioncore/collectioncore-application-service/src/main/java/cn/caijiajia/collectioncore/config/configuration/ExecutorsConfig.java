package cn.caijiajia.collectioncore.config.configuration;


import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;
/**
 * 多线程执行
 * @author wangdayong
 * @date 2022/9/20 2:52 下午
 */
@EnableConfigurationProperties({TaskExecutorProperties.class, WorkPhoneTaskExecutorProperties.class, QualityBpmTaskExecutorProperties.class,
        MergeSmsTaskExecutorProperties.class, MergeWechatTaskExecutorProperties.class, SyncOrgAndStaffTaskExecutorProperties.class, CompensationTaskExecutorProperties.class,
        WorkPhoneMsgTaskExecutorProperties.class,QualityBpmInfoTaskExecutorProperties.class,AiCallSendThreadPoolProperties.class})
@Configuration
public class ExecutorsConfig {


    /**
     * 配置批处理任务的线程池执行器。
     *
     * @param taskExecutorProperties 线程池执行器的属性配置，用于定制线程池的行为。
     * @return 返回配置好的ThreadPoolTaskExecutor实例，用于执行批处理任务。
     *
     * @Bean 注解表明该方法返回的对象将被注册为Spring Bean，名称为"taskExecutor"。
     */
    @Bean(name = "taskExecutor")
    public ThreadPoolTaskExecutor getBatchTaskExecutor(TaskExecutorProperties taskExecutorProperties) {
        // 创建ThreadPoolTaskExecutor实例
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();

        // 根据属性配置线程池的核心池大小
        taskExecutor.setCorePoolSize(taskExecutorProperties.getCorePoolSize());
        // 根据属性配置线程池的最大池大小
        taskExecutor.setMaxPoolSize(taskExecutorProperties.getMaxPoolSize());
        // 根据属性配置线程池中线程的空闲保持时间
        taskExecutor.setKeepAliveSeconds(taskExecutorProperties.getKeepAliveSeconds());
        // 根据属性配置线程池任务队列的容量
        taskExecutor.setQueueCapacity(taskExecutorProperties.getQueueCapacity());
        // 设置线程池的拒绝策略为AbortPolicy，即抛出RejectedExecutionException
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());

        // 返回配置好的线程池执行器
        return taskExecutor;
    }


    /**
     * 配置工作电话任务执行器。
     *
     * @param workPhoneTaskExecutorProperties 用于配置任务执行器的属性，包括核心线程池大小、最大线程池大小、线程保持活跃时间等。
     * @return 返回配置好的ThreadPoolTaskExecutor实例，用于执行工作电话相关任务。
     *
     * @Bean 注解表明该方法返回的对象将被注册为Spring Bean，名称为"workPhoneTaskExecutor"。
     */
    @Bean(name = "workPhoneTaskExecutor")
    public ThreadPoolTaskExecutor getWorkPhoneTaskExecutor(WorkPhoneTaskExecutorProperties workPhoneTaskExecutorProperties) {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        // 根据配置属性设置核心线程池大小
        taskExecutor.setCorePoolSize(workPhoneTaskExecutorProperties.getCorePoolSize());
        // 根据配置属性设置最大线程池大小
        taskExecutor.setMaxPoolSize(workPhoneTaskExecutorProperties.getMaxPoolSize());
        // 根据配置属性设置线程的保持活跃时间
        taskExecutor.setKeepAliveSeconds(workPhoneTaskExecutorProperties.getKeepAliveSeconds());
        // 根据配置属性设置任务队列的容量
        taskExecutor.setQueueCapacity(workPhoneTaskExecutorProperties.getQueueCapacity());
        // 设置拒绝策略为CallerRunsPolicy，当队列满时，由调用者运行任务
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }


    /**
     * 配置质量BPM启动任务的线程池执行器。
     *
     * @param qualityBpmTaskExecutorProperties 线程池的属性配置，用于设置线程池的各种参数。
     * @return ThreadPoolTaskExecutor 实例，用于执行质量BPM启动任务。
     *
     * @Bean 注解用于将这个方法的返回值注册为一个Spring Bean，命名为"qualityBpmStartExecutor"。
     */
    @Bean(name = "qualityBpmStartExecutor")
    public ThreadPoolTaskExecutor getQualityBpmStartExecutor(QualityBpmTaskExecutorProperties qualityBpmTaskExecutorProperties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 根据配置属性设置线程池的核心大小
        executor.setCorePoolSize(qualityBpmTaskExecutorProperties.getCorePoolSize());
        // 根据配置属性设置线程池的最大大小
        executor.setMaxPoolSize(qualityBpmTaskExecutorProperties.getMaxPoolSize());
        // 根据配置属性设置线程池的任务队列容量
        executor.setQueueCapacity(qualityBpmTaskExecutorProperties.getQueueCapacity());
        // 根据配置属性设置线程的保持活跃时间
        executor.setKeepAliveSeconds(qualityBpmTaskExecutorProperties.getKeepAliveSeconds());
        // 设置线程名称的前缀
        // 线程前缀
        executor.setThreadNamePrefix("quality-bpmStartProcess-");
        // 设置拒绝策略为丢弃策略，当队列满时，新任务将被直接丢弃，而不是抛出异常
        // 高并发下队列满的话,任务直接丢弃,防止报错影响主流程
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
        return executor;
    }

    /**
     * 创建一个ThreadPoolTaskExecutor bean，用于执行合并短信任务。
     * 这个方法配置了线程池的各种参数，根据配置文件中的设置来确定线程池的大小和行为。
     * 使用CallerRunsPolicy处理拒绝执行的任务，以减少新任务的提交速度，避免系统过载。
     *
     * @param mergeSmsTaskExecutorProperties 线程池的配置属性，包括核心线程数、最大线程数、存活时间、队列容量等。
     * @return 返回配置好的ThreadPoolTaskExecutor实例，用于执行合并短信任务。
     */
    @Bean(name = "mergeSmsTaskExecutor")
    public ThreadPoolTaskExecutor getMergeTextTaskExecutor(MergeSmsTaskExecutorProperties mergeSmsTaskExecutorProperties) {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(mergeSmsTaskExecutorProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(mergeSmsTaskExecutorProperties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(mergeSmsTaskExecutorProperties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(mergeSmsTaskExecutorProperties.getQueueCapacity());
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }
    /**
     * 创建一个线程池任务执行器，用于处理微信合并相关任务。
     *
     * @param mergeWechatTaskExecutorProperties 线程池任务执行器的配置属性。
     * @return 返回配置好的线程池任务执行器实例。
     *
     * 此方法通过Spring框架的@Bean注解将实例化后的ThreadPoolTaskExecutor注册为一个Bean，
     * 其名称由"name = "mergeWechatTaskExecutor""指定。这样，在其他需要执行微信合并任务的地方，
     * 可以通过这个Bean名称来获取并使用这个线程池任务执行器。
     */
    @Bean(name = "mergeWechatTaskExecutor")
    public ThreadPoolTaskExecutor getMergeWechatTaskExecutor(MergeWechatTaskExecutorProperties mergeWechatTaskExecutorProperties) {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(mergeWechatTaskExecutorProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(mergeWechatTaskExecutorProperties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(mergeWechatTaskExecutorProperties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(mergeWechatTaskExecutorProperties.getQueueCapacity());
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }
    /**
     * 配置同步组织和员工信息的任务执行器。
     *
     * @param syncOrgAndStaffTaskExecutorProperties 任务执行器的属性配置，包括核心线程池大小、最大线程池大小、线程保持活跃时间等。
     * @return 返回配置好的ThreadPoolTaskExecutor实例，用于执行同步组织和员工信息的任务。
     *
     * @Bean 注解表明该方法返回的对象将被注册为Spring Bean，名称为"syncOrgAndStaffTaskExecutor"。
     */
    @Bean(name = "syncOrgAndStaffTaskExecutor")
    public ThreadPoolTaskExecutor getSyncOrgAndStaffTaskExecutor(SyncOrgAndStaffTaskExecutorProperties syncOrgAndStaffTaskExecutorProperties) {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(syncOrgAndStaffTaskExecutorProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(syncOrgAndStaffTaskExecutorProperties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(syncOrgAndStaffTaskExecutorProperties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(syncOrgAndStaffTaskExecutorProperties.getQueueCapacity());
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }
    /**
     * 创建一个线程池任务执行器，用于执行补偿任务。
     *
     * @param compensationTaskExecutorProperties 线程池任务执行器的配置属性。
     * @return 返回配置好的线程池任务执行器。
     *
     * 此方法通过Spring的@Bean注解将一个配置好的ThreadPoolTaskExecutor实例注入到Spring应用上下文中，
     * 使其可以被其他组件依赖和使用。线程池的配置参数来源于CompensationTaskExecutorProperties，
     * 这样可以通过配置文件灵活地调整线程池的参数，以适应不同的运行环境和负载需求。
     */
    @Bean(name = "compensationExecutor")
    public ThreadPoolTaskExecutor getCompensationExecutor(CompensationTaskExecutorProperties compensationTaskExecutorProperties) {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(compensationTaskExecutorProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(compensationTaskExecutorProperties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(compensationTaskExecutorProperties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(compensationTaskExecutorProperties.getQueueCapacity());
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }
    /**
     * 配置工作电话消息任务执行器。
     *
     * @param workPhoneMsgTaskExecutorProperties 用于配置任务执行器的属性，包括核心线程池大小、最大线程池大小、线程保持活跃时间等。
     * @return 返回配置好的ThreadPoolTaskExecutor实例，用于执行工作电话消息相关的任务。
     *
     * @Bean 注解表明该方法返回的对象将被注册为一个Spring Bean，命名为"workPhoneMsgTaskExecutor"。
     */
    @Bean(name = "workPhoneMsgTaskExecutor")
    public ThreadPoolTaskExecutor getWorkPhoneMsgTaskExecutor(WorkPhoneMsgTaskExecutorProperties workPhoneMsgTaskExecutorProperties){
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(workPhoneMsgTaskExecutorProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(workPhoneMsgTaskExecutorProperties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(workPhoneMsgTaskExecutorProperties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(workPhoneMsgTaskExecutorProperties.getQueueCapacity());
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return taskExecutor;
    }
    /**
     * 创建并配置用于AI呼叫发送任务的线程池执行器。
     *
     * @param aiCallSendThreadPoolProperties 线程池的配置属性，包括核心池大小、最大池大小、存活时间等。
     * @return 配置好的线程池执行器实例。
     *
     * 此方法通过Spring的@Bean注解将一个配置好的ThreadPoolTaskExecutor实例注入到应用上下文中，
     * 使用"aiCallSendExecutor"作为bean的名称。这样，其他组件就可以通过这个名称来依赖注入这个线程池执行器，
     * 用于执行AI呼叫发送相关的任务。线程池的配置参数来源于AiCallSendThreadPoolProperties，
     * 这样做可以方便地在配置文件中调整这些参数，而不需要修改代码。
     */
    @Bean(name = "aiCallSendExecutor")
    public ThreadPoolTaskExecutor getAiCallSendExecutor(AiCallSendThreadPoolProperties aiCallSendThreadPoolProperties){
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(aiCallSendThreadPoolProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(aiCallSendThreadPoolProperties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(aiCallSendThreadPoolProperties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(aiCallSendThreadPoolProperties.getQueueCapacity());
        taskExecutor.setThreadNamePrefix("ai-call-thread-");
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return taskExecutor;
    }


    /**
     * 配置一个线程池任务执行器，用于执行周期性质量结果获取任务。
     *
     * @param obtainQualityResultExecutorProperties 线程池的属性配置，包括核心池大小、最大池大小、存活时间等。
     * @return ThreadPoolTaskExecutor 实例，配置了相应的线程池参数。
     *
     * 此方法通过Spring的@Bean注解将一个配置好的ThreadPoolTaskExecutor实例注入到应用上下文中，
     * 该实例用于执行周期性质量结果获取任务。线程池的参数配置来自ObtainQualityResultExecutorProperties，
     * 这样可以通过配置文件灵活地调整线程池的参数，以适应不同的运行环境和负载需求。
     */
    @Bean(name = "obtainCycleQualityResultExecutor")
    public ThreadPoolTaskExecutor obtainCycleQualityResultExecutor(ObtainQualityResultExecutorProperties obtainQualityResultExecutorProperties) {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(obtainQualityResultExecutorProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(obtainQualityResultExecutorProperties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(obtainQualityResultExecutorProperties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(obtainQualityResultExecutorProperties.getQueueCapacity());
        taskExecutor.setThreadNamePrefix("obtainCycleQualityResult-thread-");
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return taskExecutor;
    }
    /**
     *配置一个线程池，用于执行录制文件移动操作。
     * 这个线程池被设计为具有固定的大小和超时策略，以确保系统的稳定性和性能。
     *
     * @return ThreadPoolTaskExecutor 返回一个配置好的线程池实例，用于执行特定任务。
     */
    @Bean(name = "moveExecutor")
    public ThreadPoolTaskExecutor recordingMoveExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(20);
        taskExecutor.setMaxPoolSize(20);
        taskExecutor.setKeepAliveSeconds(60);
        taskExecutor.setQueueCapacity(1000);
        taskExecutor.setThreadNamePrefix("aiRecordOssMove-thread-");
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return taskExecutor;
    }
    /**
     * 配置异步任务执行器，用于推送AI任务。
     * 使用ThreadPoolTaskExecutor来管理线程池，以异步方式执行AI任务推送。
     *
     * @return ThreadPoolTaskExecutor 实例化后的线程池执行器，用于AI任务推送。
     */
    @Bean(name = "agentsAiTaskPushExecutor")
    public ThreadPoolTaskExecutor agentsAiTaskPushExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(10);
        taskExecutor.setMaxPoolSize(30);
        taskExecutor.setKeepAliveSeconds(60);
        taskExecutor.setQueueCapacity(10000);
        taskExecutor.setThreadNamePrefix("agentsAiTaskPushExecutor-thread-");
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }

    /**
     * 交互式短信经营执行线程池
     * @return ThreadPoolTaskExecutor
     */
    @Bean(name = "aiSmsTriggerBizPlanExecutor")
    public ThreadPoolTaskExecutor aiSmsTriggerBizPlanExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(5);
        taskExecutor.setMaxPoolSize(20);
        taskExecutor.setKeepAliveSeconds(60);
        taskExecutor.setQueueCapacity(1000);
        taskExecutor.setThreadNamePrefix("aiSmsTriggerBizPlanExecutor-thread-");
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }

    /**
     * AI决策动作执行线程池
     * @return ThreadPoolTaskExecutor
     */
    @Bean(name = "aiDecisionActionExecuteExecutor")
    public ThreadPoolTaskExecutor aiDecisionActionExecuteExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(5);
        taskExecutor.setMaxPoolSize(20);
        taskExecutor.setKeepAliveSeconds(60);
        taskExecutor.setQueueCapacity(1000);
        taskExecutor.setThreadNamePrefix("aiDecisionActionExecuteExecutor-thread-");
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }

    /**
     *AI外呼话务结果处理（发送相关事件、录音下载等）线程池
     * @return ThreadPoolTaskExecutor
     */
    @Bean(name = "aiCallResultHandlerExecutor")
    public ThreadPoolTaskExecutor aiCallResultHandlerExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(5);
        taskExecutor.setMaxPoolSize(20);
        taskExecutor.setKeepAliveSeconds(60);
        taskExecutor.setQueueCapacity(0);
        taskExecutor.setThreadNamePrefix("dxAiCallCallBackExecutor-thread-");
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }

    /**
     * 电销AI外呼任务（单呼）推送线程池
     * @return ThreadPoolTaskExecutor
     */
    @Bean(name = "dxAiCallTaskPushJieTongExecutor")
    public ThreadPoolTaskExecutor dxAiCallTaskPushJieTongExecutor(DxAiCallTaskPushSupplierExecutorProperties properties) {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(properties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(properties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(properties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(properties.getQueueCapacity());
        taskExecutor.setThreadNamePrefix("dxAiCallTaskPushJieTongExecutor-thread-");
        //超过线程池最大值，由调用者线程执行，不能丢弃
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }

    /**
     * 贷后AI外呼任务（单呼）推送供应商线程池
     * @return ThreadPoolTaskExecutor
     */
    @Bean(name = "dhAiCallTaskPushSupplierExecutor")
    public ThreadPoolTaskExecutor dhAiCallTaskPushSupplierExecutor(DhAiCallTaskPushSupplierExecutorProperties properties) {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(properties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(properties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(properties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(properties.getQueueCapacity());
        taskExecutor.setThreadNamePrefix("dhAiCallTaskPushSupplierExecutor-thread-");
        //超过线程池最大值，由调用者线程执行，不能丢弃
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return taskExecutor;
    }




}

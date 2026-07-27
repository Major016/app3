package cn.caijiajia.textengine.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步任务线程池配置类
 *
 * @author yaosongbing
 **/
@Configuration
@EnableAsync
public class AsyncThreadPoolConfig {


    /**
     * 自定义IO密集型线程池（推荐）
     *
     * @return 线程池执行器
     */
    @Bean("ioAsyncExecutor") // 给线程池命名，供@Async指定使用
    public Executor ioAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数（默认CPU核心数，IO密集型可设为2*CPU核心数）
        int corePoolSize = Runtime.getRuntime().availableProcessors() * 2;
        executor.setCorePoolSize(corePoolSize);
        // 最大线程数（IO密集型可设为10*CPU核心数）
        executor.setMaxPoolSize(corePoolSize * 5);
        // 队列容量（缓冲队列，超出后会创建新线程直到最大线程数）
        executor.setQueueCapacity(1000);
        // 线程名称前缀（便于日志排查线程归属）
        executor.setThreadNamePrefix("IO-Async-");
        // 空闲线程存活时间（默认60秒，非核心线程空闲超时后销毁）
        executor.setKeepAliveSeconds(60);
        // 拒绝策略（当线程池满、队列满时的处理方式）
        // CallerRunsPolicy：由调用者线程执行（如主线程），避免任务丢失
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 初始化线程池
        executor.initialize();
        return executor;
    }

}

package cn.caijiajia.aresjob.config;

import cn.caijiajia.tp.starter.core.Dtp;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/12
 */
@Configuration
public class ExecutorsConfig {

    @Bean(name = "taskExecutor")
    public ThreadPoolTaskExecutor getBatchTaskExecutor(){
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(20);
        taskExecutor.setMaxPoolSize(200);
        taskExecutor.setKeepAliveSeconds(300);
        taskExecutor.setQueueCapacity(1000);
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return taskExecutor;
    }


    /**
     * 创建一个用于处理微信好友任务的线程池任务执行器。
     *
     * @return ThreadPoolTaskExecutor 返回一个配置好的线程池任务执行器实例。
     */
    @Dtp(name = "wechatFriendTaskExecutor")
    @Bean("wechatFriendTaskExecutor")
    public ThreadPoolTaskExecutor wechatFriendTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(8);
        executor.setMaxPoolSize(12);
        executor.setQueueCapacity(50000);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("wechatFriendTaskExecutor-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return executor;
    }


    /**
     * 创建一个用于处理日切任务的线程池任务执行器。
     *
     * @return ThreadPoolTaskExecutor 返回一个配置好的线程池任务执行器实例。
     */
    @Dtp(name = "clearDayTaskExecutor")
    @Bean("clearDayTaskExecutor")
    public ThreadPoolTaskExecutor clearDayTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(3000);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("clearDayTaskExecutor-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return executor;
    }
}

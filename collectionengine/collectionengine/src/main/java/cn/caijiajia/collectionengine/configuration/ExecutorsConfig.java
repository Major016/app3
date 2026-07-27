package cn.caijiajia.collectionengine.configuration;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

@EnableConfigurationProperties({TaskExecutorProperties.class,MigrateDataTaskExecutorProperties.class,LoanInfoExecutorProperties.class})
@Configuration
public class ExecutorsConfig {

    @Autowired
    private TaskExecutorProperties taskExecutorProperties;


    @Autowired
    private LoanInfoExecutorProperties loanInfoExecutorProperties;


    @Bean(name = "taskExecutor")
    public ThreadPoolTaskExecutor getBatchTaskExecutor(){
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(taskExecutorProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(taskExecutorProperties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(taskExecutorProperties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(taskExecutorProperties.getQueueCapacity());
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return taskExecutor;
    }

    @Bean(name = "loanInfoThreadPool")
    public ThreadPoolTaskExecutor getLoanInfoThreadPool(){
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(loanInfoExecutorProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(loanInfoExecutorProperties.getMaxPoolSize());
        taskExecutor.setQueueCapacity(loanInfoExecutorProperties.getQueueCapacity());
        taskExecutor.setKeepAliveSeconds(loanInfoExecutorProperties.getKeepAliveSeconds());
        return taskExecutor;
    }


}
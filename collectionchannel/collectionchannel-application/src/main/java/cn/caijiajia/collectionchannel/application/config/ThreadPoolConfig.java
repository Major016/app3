package cn.caijiajia.collectionchannel.application.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * ThreadPoolConfig
 *
 * @author shijianpeng
 */
@Configuration
@EnableAsync
public class ThreadPoolConfig {
    @Value("${channelTaskExecutor.corePoolSize:0}")
    private Integer corePoolSize;
    @Value("${channelTaskExecutor.maxPoolSize:100}")
    private Integer maxPoolSize;
    @Value("${channelTaskExecutor.queueCapacity:1000}")
    private Integer queueCapacity;
    @Value("${channelTaskExecutor.keepAliveSeconds:300}")
    private Integer keepAliveSeconds;
    @Value("${channelTaskExecutor.threadNamePrefix:ChannelTaskExecutor-}")
    private String threadNamePrefix;

///    /**
//     * channelTaskExecutor
//     *
//     * @return ThreadPoolTaskExecutor
//     */
///    @Bean(name = "channelTaskExecutor")
//    public ThreadPoolTaskExecutor channelTaskExecutor() {
//        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();
//        threadPoolTaskExecutor.setCorePoolSize(corePoolSize);
//        threadPoolTaskExecutor.setMaxPoolSize(maxPoolSize);
//        threadPoolTaskExecutor.setQueueCapacity(queueCapacity);
//        threadPoolTaskExecutor.setKeepAliveSeconds(keepAliveSeconds);
//        threadPoolTaskExecutor.setThreadNamePrefix(threadNamePrefix);
//        threadPoolTaskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
//        threadPoolTaskExecutor.initialize();
//        return threadPoolTaskExecutor;
//    }

}

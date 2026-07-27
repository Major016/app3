package cn.caijiajia.aresplus.application.config;

import com.google.common.eventbus.AsyncEventBus;
import com.google.common.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * EventBusConfig
 *
 * @author shijianpeng
 */
@Configuration
@Slf4j
public class EventBusConfig {

    /**
     * 通用的AsyncEventBus，如果QPS大，业务较重要，需要做线程隔离，自行评估是否需要建立独立的AsyncEventBus
     *
     * @param taskExecutor taskExecutor
     * @return AsyncEventBus
     */
    @Bean("commonAsyncEventBus")
    @Lazy
    public AsyncEventBus createAsyncEventBus(@Qualifier("taskExecutor") ThreadPoolTaskExecutor taskExecutor) {
        return new AsyncEventBus(taskExecutor);
    }

}

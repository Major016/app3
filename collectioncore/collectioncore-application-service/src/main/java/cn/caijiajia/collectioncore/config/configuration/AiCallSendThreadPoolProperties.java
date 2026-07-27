package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 线程池
 * @author wdy
 * @date 2022-09-20
 */
@Data
@ConfigurationProperties(prefix = AiCallSendThreadPoolProperties.PREFIX)
public class AiCallSendThreadPoolProperties {

    public static final String PREFIX = "caijiajia.aicall.task.executor";

    private Integer corePoolSize = 40;

    private Integer maxPoolSize = 40;

    private Integer queueCapacity = 3000;

    private Integer keepAliveSeconds = 60;
}

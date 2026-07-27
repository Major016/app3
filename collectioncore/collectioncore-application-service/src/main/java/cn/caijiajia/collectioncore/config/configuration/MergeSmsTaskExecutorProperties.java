package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 短信合并任务线程池配置
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/15
 */
@Data
@ConfigurationProperties(prefix = MergeSmsTaskExecutorProperties.PREFIX)
public class MergeSmsTaskExecutorProperties {

    public static final String PREFIX = "caijiajia.merge.sms.task.executor";

    private Integer corePoolSize = 10;

    private Integer maxPoolSize = 50;

    private Integer queueCapacity = 1000;

    private Integer keepAliveSeconds = 300;
}

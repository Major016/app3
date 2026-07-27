package cn.caijiajia.collectionengine.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = TaskExecutorProperties.PREFIX)
public class TaskExecutorProperties {

    public static final String PREFIX = "caijiajia.task.executor";

    private Integer corePoolSize = 50;

    private Integer maxPoolSize = 100;

    private Integer queueCapacity = 1000;

    private Integer keepAliveSeconds = 300;
}
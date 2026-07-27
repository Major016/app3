package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
/**
 * 线程池配置
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/15
 */
@Data
@ConfigurationProperties(prefix = WorkPhoneTaskExecutorProperties.PREFIX)
public class WorkPhoneTaskExecutorProperties {

    public static final String PREFIX = "caijiajia.work.phone.task.executor";

    private Integer corePoolSize = 50;

    private Integer maxPoolSize = 100;

    private Integer queueCapacity = 1000;

    private Integer keepAliveSeconds = 300;
}

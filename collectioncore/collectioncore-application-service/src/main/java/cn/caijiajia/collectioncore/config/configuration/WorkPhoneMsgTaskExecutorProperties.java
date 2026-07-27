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
@ConfigurationProperties(prefix = WorkPhoneMsgTaskExecutorProperties.PREFIX)
public class WorkPhoneMsgTaskExecutorProperties{
    public static final String PREFIX = "caijiajia.work.phone.msg.task.executor";

    private Integer corePoolSize = 10;

    private Integer maxPoolSize = 50;

    private Integer queueCapacity = 100;

    private Integer keepAliveSeconds = 60;
}

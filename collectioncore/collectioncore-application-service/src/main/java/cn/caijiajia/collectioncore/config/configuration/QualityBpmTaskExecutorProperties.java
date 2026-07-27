package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
/**
 * 线程池配置
 * @author wdy
 * @date 2022-07-27
 */
@Data
@ConfigurationProperties(prefix = QualityBpmTaskExecutorProperties.PREFIX)
public class QualityBpmTaskExecutorProperties {

    public static final String PREFIX = "caijiajia.quality.bpm.task.executor";

    private Integer corePoolSize = 5;

    private Integer maxPoolSize = 50;

    private Integer queueCapacity = 100;

    private Integer keepAliveSeconds = 60;
}
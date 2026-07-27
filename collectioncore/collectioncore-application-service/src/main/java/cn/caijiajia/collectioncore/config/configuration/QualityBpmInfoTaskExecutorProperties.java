package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 线程池配置
 * @author wdy
 * @date 2022-07-27
 */
@Data
@ConfigurationProperties(prefix = QualityBpmInfoTaskExecutorProperties.PREFIX)
public class QualityBpmInfoTaskExecutorProperties {

    public static final String PREFIX = "caijiajia.quality.bpm.info.task.executor";

    private Integer corePoolSize = 5;

    private Integer maxPoolSize = 5;

    private Integer queueCapacity = 0;

    private Integer keepAliveSeconds = 60;
}

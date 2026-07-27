package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 质检结果任务线程池配置
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/15
 */
@Data
@Component
@ConfigurationProperties(prefix = ObtainQualityResultExecutorProperties.PREFIX)
public class ObtainQualityResultExecutorProperties {

    public static final String PREFIX = "caijiajia.obtain.quality.result.executor";

    private Integer corePoolSize = 30;

    private Integer maxPoolSize = 60;

    private Integer queueCapacity = 1000;

    private Integer keepAliveSeconds = 300;
}

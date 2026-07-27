package cn.caijiajia.collectionengine.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


/**
 * @author xiongzixuan.
 * @date 2021/5/11.
 */
@Data
@ConfigurationProperties(prefix = MigrateDataTaskExecutorProperties.PREFIX)
public class MigrateDataTaskExecutorProperties {

    public static final String PREFIX = "caijiajia.migrate.executor";

    private Integer corePoolSize = 50;

    private Integer maxPoolSize = 100;

    private Integer queueCapacity = 1000;

    private Integer keepAliveSeconds = 300;
}

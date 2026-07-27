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
@ConfigurationProperties(prefix = SyncOrgAndStaffTaskExecutorProperties.PREFIX)
public class SyncOrgAndStaffTaskExecutorProperties {

    public static final String PREFIX = "caijiajia.sync.orgstaff.task.executor";

    private Integer corePoolSize = 10;

    private Integer maxPoolSize = 20;

    private Integer queueCapacity = 500;

    private Integer keepAliveSeconds = 300;
}

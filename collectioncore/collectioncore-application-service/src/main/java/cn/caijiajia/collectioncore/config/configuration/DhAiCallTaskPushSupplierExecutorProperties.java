package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 贷后ai外呼任务推送动作流量削峰监听
 * @author liuxiang2640
 * @date 2024/10/9
 */
@Data
@Component
@ConfigurationProperties(prefix = DhAiCallTaskPushSupplierExecutorProperties.PREFIX)
public class DhAiCallTaskPushSupplierExecutorProperties {

    public static final String PREFIX = "caijiajia.dhaicalltask.pushsupplier.executor";

    private Integer corePoolSize = 40;

    private Integer maxPoolSize = 40;

    private Integer queueCapacity = 0;

    private Integer keepAliveSeconds = 60;
}

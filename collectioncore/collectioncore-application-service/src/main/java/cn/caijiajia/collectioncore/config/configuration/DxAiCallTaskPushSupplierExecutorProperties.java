package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 电销ai外呼任务推送动作流量削峰监听
 * @author liuxiang2640
 * @date 2024/10/9
 */
@Data
@Component
@ConfigurationProperties(prefix = DxAiCallTaskPushSupplierExecutorProperties.PREFIX)
public class DxAiCallTaskPushSupplierExecutorProperties {

    public static final String PREFIX = "caijiajia.dxaicalltask.pushjietong.executor";

    private Integer corePoolSize = 10;

    private Integer maxPoolSize = 10;

    private Integer queueCapacity = 0;

    private Integer keepAliveSeconds = 60;
}

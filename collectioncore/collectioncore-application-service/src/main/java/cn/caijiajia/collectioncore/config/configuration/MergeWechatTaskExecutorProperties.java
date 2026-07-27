package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 微信合并任务线程池配置
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/15
 */
@Data
@ConfigurationProperties(prefix = MergeWechatTaskExecutorProperties.PREFIX)
public class MergeWechatTaskExecutorProperties {

    public static final String PREFIX = "caijiajia.merge.wechat.task.executor";

    private Integer corePoolSize = 10;

    private Integer maxPoolSize = 50;

    private Integer queueCapacity = 1000;

    private Integer keepAliveSeconds = 300;
}

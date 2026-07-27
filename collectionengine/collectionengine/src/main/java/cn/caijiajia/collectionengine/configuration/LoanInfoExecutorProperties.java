package cn.caijiajia.collectionengine.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


@Data
@ConfigurationProperties(prefix = LoanInfoExecutorProperties.PREFIX)
public class LoanInfoExecutorProperties {

    public static final String PREFIX = "caijiajia.loaninfo.executor";

    private Integer corePoolSize = 20;

    private Integer maxPoolSize = 40;

    private Integer queueCapacity = 1000;

    private Integer keepAliveSeconds = 300;
}

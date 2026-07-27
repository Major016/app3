package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;


/**
 * 调解案件策略结案配置
 *
 * @author shijianpeng
 */
@Data
public class CaseStrategyResolvedConfig implements Serializable {
    private static final long serialVersionUID = -814346701425749810L;
    /**
     * 业务流水号
     */
    private String bizFlowKey;
    /**
     * 当前轮次最大重试次数
     */
    private Integer retryTimes;
    /**
     * 当前轮次重试间隔(单位:S)
     */
    private Integer retryInterval;
    /**
     * 失败阀值
     */
    private Integer failThreshold;

    /**
     * 默认配置
     *
     * @return CaseStrategyResolvedConfig
     */
    public static CaseStrategyResolvedConfig defaultConfig() {
        CaseStrategyResolvedConfig config = new CaseStrategyResolvedConfig();
        config.setBizFlowKey("PF-collectionSys-2025-01-061736157324529");
        config.setRetryTimes(3);
        config.setRetryInterval(3);
        config.setFailThreshold(0);
        return config;
    }

}
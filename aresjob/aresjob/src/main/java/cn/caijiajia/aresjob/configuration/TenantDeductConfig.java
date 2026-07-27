package cn.caijiajia.aresjob.configuration;

import lombok.Data;

import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
public class TenantDeductConfig implements Serializable {
    private static final long serialVersionUID = -1138112606128757463L;
    /**
     * 扣款结果查询最大范围，单位：小时
     */
    private Integer deductResultQueryIntervalHour;

    /**
     * 默认值
     *
     * @return TenantDeductConfig
     */
    public static TenantDeductConfig defaultConfig() {
        TenantDeductConfig config = new TenantDeductConfig();
        config.setDeductResultQueryIntervalHour(24);
        return config;
    }
}

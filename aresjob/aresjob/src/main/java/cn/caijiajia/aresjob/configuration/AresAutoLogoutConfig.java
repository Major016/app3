package cn.caijiajia.aresjob.configuration;

import lombok.Data;

import java.io.Serializable;

/**
 * Ares自动登出配置
 *
 * @author shijianpeng
 */
@Data
public class AresAutoLogoutConfig implements Serializable {
    private static final long serialVersionUID = -4402076685247679236L;
    /**
     * 执行窗口-开始时间(小时)
     */
    private Integer windowStartHour;
    /**
     * 执行窗口-结束时间(小时)
     */
    private Integer windowEndHour;

    /**
     * 默认值
     *
     * @return AresAutoLogoutConfig
     */
    public static AresAutoLogoutConfig defaultConfig() {
        AresAutoLogoutConfig aresAutoLogoutConfig = new AresAutoLogoutConfig();
        aresAutoLogoutConfig.setWindowStartHour(22);
        aresAutoLogoutConfig.setWindowEndHour(23);
        return aresAutoLogoutConfig;
    }
}

package cn.caijiajia.themis.domain.config;

import cn.caijiajia.themis.domain.enums.RedisCacheConfig;
import lombok.Data;

import java.io.Serializable;
import java.util.concurrent.TimeUnit;

/**
 * 登录配置
 *
 * @author shijianpeng
 */
@Data
public class LoginConfig implements Serializable {
    private static final long serialVersionUID = 9110798689825168511L;
    /**
     * 登录状态保持时间
     */
    private Long sessionTimeout;
    /**
     * 登录状态保持时间单位
     */
    private TimeUnit sessionTimeoutUnit;

    /**
     * defaultConfig
     *
     * @return LoginConfig
     */
    public static LoginConfig defaultConfig() {
        LoginConfig loginConfig = new LoginConfig();
        loginConfig.setSessionTimeout(RedisCacheConfig.USER_LOGIN_INFO.getExpire());
        loginConfig.setSessionTimeoutUnit(RedisCacheConfig.USER_LOGIN_INFO.getTimeUnit());
        return loginConfig;
    }
}

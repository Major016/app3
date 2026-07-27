package cn.caijiajia.aresplus.domain.bo.config;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录配置
 *
 * @author shijianpeng
 */
@Data
public class LoginConfig implements Serializable {
    private static final long serialVersionUID = 9110798689825168511L;
    /**
     * 密码最大尝试次数
     */
    private Long passwdAttemptMaximum;

    /**
     * defaultConfig
     *
     * @return LoginConfig
     */
    public static LoginConfig defaultConfig() {
        LoginConfig loginConfig = new LoginConfig();
        loginConfig.setPasswdAttemptMaximum(5L);
        return loginConfig;
    }
}

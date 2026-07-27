package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * SecretKeyConfig
 *
 * @author shijianpeng
 */
@Data
public class SecretKeyConfig implements Serializable {
    private static final long serialVersionUID = 9110798689825168511L;
    /**
     * 文件Id
     */
    private String fileIdKey;
    /**
     * 通用key
     */
    private String commonKey;

    /**
     * defaultConfig
     *
     * @return SecretKeyConfig
     */
    public static SecretKeyConfig defaultConfig() {
        SecretKeyConfig secretKeyConfig = new SecretKeyConfig();
        secretKeyConfig.setFileIdKey("themis_file_id");
        secretKeyConfig.setCommonKey("themis_common");
        return secretKeyConfig;
    }
}
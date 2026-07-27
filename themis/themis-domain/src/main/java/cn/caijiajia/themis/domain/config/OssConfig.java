package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * OssConfig
 *
 * @author shijianpeng
 */
@Data
public class OssConfig implements Serializable {
    private static final long serialVersionUID = 6671249733544900793L;
    /**
     * 还呗BucketName
     */
    private String huanbeiBucketName;

    /**
     * default
     *
     * @return OssConfig
     */
    public static OssConfig defaultConfig() {
        OssConfig ossConfig = new OssConfig();
        ossConfig.setHuanbeiBucketName("lattebank-themis-dev");
        return ossConfig;
    }

}

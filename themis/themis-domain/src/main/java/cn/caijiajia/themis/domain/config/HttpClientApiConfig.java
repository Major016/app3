package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * HttpClientApiConfig
 *
 * @author shijianpeng
 */
@Data
public class HttpClientApiConfig implements Serializable {
    private static final long serialVersionUID = 798017564704627053L;
    /**
     * connectTimeout
     */
    private Integer connectTimeout;
    /**
     * readTimeout
     */
    private Integer readTimeout;

    /**
     * 默认值
     *
     * @return HttpClientApiConfigDTO
     */
    public static HttpClientApiConfig defaultConfig() {
        HttpClientApiConfig httpClientApiConfig = new HttpClientApiConfig();
        httpClientApiConfig.setConnectTimeout(1500);
        httpClientApiConfig.setReadTimeout(1500);
        return httpClientApiConfig;
    }
}

package cn.caijiajia.collectionchannel.infrastructure.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * HttpClientApiConfigDTO
 *
 * @author shijianpeng
 */
@Data
public class HttpClientApiConfigDTO implements Serializable {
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
    public static HttpClientApiConfigDTO defaultConfig() {
        HttpClientApiConfigDTO httpClientApiConfigDTO = new HttpClientApiConfigDTO();
        httpClientApiConfigDTO.setConnectTimeout(5000);
        httpClientApiConfigDTO.setReadTimeout(3000);
        return httpClientApiConfigDTO;
    }
}

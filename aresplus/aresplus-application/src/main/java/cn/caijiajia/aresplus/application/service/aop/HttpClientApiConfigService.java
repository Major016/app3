package cn.caijiajia.aresplus.application.service.aop;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.domain.bo.config.HttpClientApiConfigDTO;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * HttpClientApiConfigService
 *
 * @author shijianpeng
 */
@Component
public class HttpClientApiConfigService {
    @Resource
    private Configs configs;

    /**
     * 获取HttpClientApi配置
     *
     * @param httpClientApiKey httpClientApiKey
     * @return HttpClientApiConfigDTO
     */
    public HttpClientApiConfigDTO getHttpClientApiConfigDTO(String httpClientApiKey) {
        final Map<String, HttpClientApiConfigDTO> httpClientApiConfigMap = configs.getHttpClientApiConfigMap();
        if (httpClientApiConfigMap == null) {
            return HttpClientApiConfigDTO.defaultConfig();
        }
        return httpClientApiConfigMap.getOrDefault(httpClientApiKey, HttpClientApiConfigDTO.defaultConfig());
    }

}

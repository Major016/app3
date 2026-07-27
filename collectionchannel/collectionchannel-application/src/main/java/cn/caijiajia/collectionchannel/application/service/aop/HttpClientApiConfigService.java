package cn.caijiajia.collectionchannel.application.service.aop;

import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.dto.HttpClientApiConfigDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private Configs configs;

    /**
     * getHttpClientApiConfigDTO
     *
     * @param httpClientApiKey httpClientApiKey
     * @return HttpClientApiConfigDTO
     */
    public HttpClientApiConfigDTO getHttpClientApiConfigDTO(String httpClientApiKey) {
        final Map<String, HttpClientApiConfigDTO> httpClientApiConfigMap = configs.getHttpClientApiConfigMap();
        if (httpClientApiConfigMap == null) {
            return HttpClientApiConfigDTO.defaultConfig();
        }
        return httpClientApiConfigMap.get(httpClientApiKey);
    }
}

package cn.caijiajia.themis.application.service.aop;

import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.domain.config.HttpClientApiConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * HttpClientApiConfigService
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class HttpClientApiConfigService {
    @Resource
    private Configs configs;

    /**
     * getHttpClientApiConfig
     *
     * @param httpClientApiKey httpClientApiKey
     * @return HttpClientApiConfigDTO
     */
    public HttpClientApiConfig getHttpClientApiConfig(String httpClientApiKey) {
        // 获取配置
        final Map<String, HttpClientApiConfig> httpClientApiConfigMap = configs.getHttpClientApiConfigMap();
        if (httpClientApiConfigMap == null) {
            // 如果配置为空，则返回默认配置
            return HttpClientApiConfig.defaultConfig();
        }
        // 获取配置
        return httpClientApiConfigMap.get(httpClientApiKey);
    }
}

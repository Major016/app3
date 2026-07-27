package cn.caijiajia.aresjob.config;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.manager.OssManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OssConfig
 *
 * @author shijianpeng
 */
@Configuration
public class OssConfig {

    /**
     * Oss统一处理服务
     *
     * @param ossService 阿里云Oss服务
     * @return OssManager
     */
    @Bean
    public OssManager ossManager(OssService ossService) {
        OssManager ossManager = new OssManager();
        ossManager.setOssService(ossService);
        return ossManager;
    }

}

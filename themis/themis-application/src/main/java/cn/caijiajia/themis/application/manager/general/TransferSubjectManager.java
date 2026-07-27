package cn.caijiajia.themis.application.manager.general;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.domain.constant.RedisCacheKey;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.domain.config.TransferSubjectConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 债权主体
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class TransferSubjectManager {
    @Resource
    private Configs configs;

    /**
     * 获取债权主体
     *
     * @return Map<String, String> code-desc
     */
    @Cacheable(cacheNames = RedisCacheKey.TRANSFER_SUBJECT_LIST, unless = "#result == null")
    public Map<String, String> getTransferSubjectMap() {
        // 获取配置
        Map<String, TransferSubjectConfig> transferSubjectInfoConfigMap = configs.getTransferSubjectInfoConfigMap();
        if (transferSubjectInfoConfigMap == null) {
            log.error("债权主体信息配置缺失");
            throw new CjjClientException(ResponseCode.TRANSFER_SUBJECT_CONFIG_EMPTY.getCode(), ResponseCode.TRANSFER_SUBJECT_CONFIG_EMPTY.getMsg());
        }
        Map<String, String> codeDescMap = new HashMap<>();
        transferSubjectInfoConfigMap.forEach((code, transferSubject) -> codeDescMap.put(code, transferSubject.getDesc()));
        return codeDescMap;
    }

    /**
     * 根据债权主体，获取债权主体配置
     *
     * @param transferSubject 债权主体
     * @return List<SmsTemplateConfig>
     */
    @Cacheable(cacheNames = RedisCacheKey.TRANSFER_SUBJECT_LIST, key = "#transferSubject", unless = "#result == null")
    public TransferSubjectConfig getTransferSubjectConfigByTransferSubject(String transferSubject) {
        Map<String, TransferSubjectConfig> transferSubjectInfoConfigMap = configs.getTransferSubjectInfoConfigMap();
        if (transferSubjectInfoConfigMap == null) {
            log.error("债权主体信息配置缺失,transferSubject:{}", transferSubject);
            throw new CjjClientException(ResponseCode.TRANSFER_SUBJECT_CONFIG_EMPTY.getCode(), ResponseCode.TRANSFER_SUBJECT_CONFIG_EMPTY.getMsg());
        }
        TransferSubjectConfig transferSubjectConfig = transferSubjectInfoConfigMap.get(transferSubject);
        if (transferSubjectConfig == null) {
            log.error("债权主体信息配置缺失,config:{},transferSubject:{}", transferSubjectInfoConfigMap, transferSubject);
            throw new CjjClientException(ResponseCode.TRANSFER_SUBJECT_CONFIG_EMPTY.getCode(), ResponseCode.TRANSFER_SUBJECT_CONFIG_EMPTY.getMsg());
        }
        return transferSubjectConfig;
    }

}

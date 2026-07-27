package cn.caijiajia.aresplus.application.service;


import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 灰度
 *
 * @author shijianpeng
 */
@Service
public class AresGrayService {
    @Resource
    private Configs configs;

    /**
     * 是否是Es查询灰度用户
     *
     * @param userId 用户Id
     * @return boolean true 是 false
     */
    public boolean isEsGrayUser(Long userId) {
        String uid = ParameterThreadLocal.getUid();
        boolean result;
        try {
            ParameterThreadLocal.setUid(String.valueOf(userId));
            result = cn.caijiajia.collectionbase.enums.CommonFlag.YES.name().equals(configs.getEsGrayConfig());
        } finally {
            ParameterThreadLocal.setUid(uid);
        }
        return result;
    }

}

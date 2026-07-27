package cn.fintecher.fplms.service.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.service.config.Configs;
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
     * 是否是灰度用户-inbound查询
     *
     * @param userId 用户Id
     * @return boolean true 是 false
     */
    public boolean isInoundSearchGrayUser(Long userId) {
        String uid = ParameterThreadLocal.getUid();
        boolean result;
        try {
            ParameterThreadLocal.setUid(String.valueOf(userId));
            result = CommonFlag.YES.name().equals(configs.getInboundSearchConfig());
        } finally {
            ParameterThreadLocal.setUid(uid);
        }
        return result;
    }

    /**
     * 是否是灰度用户-联系人
     * @param userId 用户Id
     * @return boolean true 是 false
     */
    public boolean isPersonalGrayUser(Long userId) {
        String uid = ParameterThreadLocal.getUid();
        boolean result;
        try {
            ParameterThreadLocal.setUid(String.valueOf(userId));
            result = CommonFlag.YES.name().equals(configs.getTelGrayConfig());
        } finally {
            ParameterThreadLocal.setUid(uid);
        }
        return result;
    }

}

package cn.caijiajia.textengine.service;

import cn.caijiajia.textengine.common.domain.AccessorInfo;
import cn.caijiajia.textengine.common.domain.AccessorRobotAuthInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 认证服务
 */
@Slf4j
@Service
public class AuthService {

    @Resource
    private CacheService cacheService;


    /**
     * 根据 API Key 认证
     *
     * @param accessorCode 接入方 code
     * @param apiKey       accessorCode
     * @return 返回校验结果
     */
    public boolean authenticateByApiKey(String accessorCode, String apiKey) {
        long startTime = System.currentTimeMillis();
        if (log.isDebugEnabled()) {
            log.debug("[AuthService][authenticateByApiKey] START, accessorCode = {}, apiKey = {}", accessorCode, apiKey);
        }

        if (StringUtils.isBlank(accessorCode) || StringUtils.isEmpty(apiKey)) {
            log.warn("[AuthService][authenticateByApiKey] 接入方 code 或 apiKey 为空，耗时={}ms", System.currentTimeMillis() - startTime);
            return false;
        }

        //获取接入方信息
        AccessorInfo fromAccessorCache = cacheService.getAccessorCache(accessorCode);

        if (Objects.isNull(fromAccessorCache)) {
            log.warn("[AuthService][authenticateByApiKey] 接入方信息不存在或者未生效，accessorCode = {}, 耗时={}ms",
                    accessorCode, System.currentTimeMillis() - startTime);
            return false;
        }

        boolean result = apiKey.equals(fromAccessorCache.getApiKey());
        log.info("[AuthService][authenticateByApiKey] END, result={}, accessorCode={}, 耗时={}ms",
                result, accessorCode, System.currentTimeMillis() - startTime);
        return result;
    }

    /**
     * 检查模型授权
     *
     * @param accessorCode accessorCode
     * @param robotUuid    robotUuid
     * @return 返回校验结果
     */
    public boolean checkModelAuth(String accessorCode, String robotUuid) {
        long startTime = System.currentTimeMillis();
        if (log.isDebugEnabled()) {
            log.debug("[AuthService][checkModelAuth] START, accessorCode = {}, robotUuid = {}", accessorCode, robotUuid);
        }

        if (StringUtils.isBlank(accessorCode) || StringUtils.isBlank(robotUuid)) {
            log.warn("[AuthService][checkModelAuth] 接入方 code 或 robotUuid 为空，耗时={}ms", System.currentTimeMillis() - startTime);
            return false;
        }

        //缓存获取
        AccessorRobotAuthInfo accessorAuthCache = cacheService.getAccessorAuthCache(accessorCode, robotUuid);
        boolean result = Objects.nonNull(accessorAuthCache);

        log.info("[AuthService][checkModelAuth] END, result={}, accessorCode={}, robotUuid={}, 耗时={}ms",
                result, accessorCode, robotUuid, System.currentTimeMillis() - startTime);
        return result;
    }


}

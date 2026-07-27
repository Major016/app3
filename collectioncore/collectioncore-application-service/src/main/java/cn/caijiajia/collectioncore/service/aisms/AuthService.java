package cn.caijiajia.collectioncore.service.aisms;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.TenantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq;
import cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo;
import cn.caijiajia.idaas.feignclient.api.DataAuthorizationApiFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * 权限service
 * @author liuxiang2640
 * @date 2024/5/8
 */
@Service
@Slf4j
public class AuthService {
    @Resource
    private Configs configs;
    @Autowired
    private DataAuthorizationApiFeignClient dataAuthorizationApiFeignClient;

    /**
     * 我申请的租户信息查询
     * @param resourceTypeCode 资源树code
     * @param httpServletRequest  httpServletRequest
     * @return 已申请租户列表
     */
    public List<TenantInfo> myApplyTenants(String resourceTypeCode, HttpServletRequest httpServletRequest) {
        String tenantDataResourceTypeCode = configs.getTenantDataResourceTypeCode();
        List<TenantInfo> tenantList = new ArrayList<>();
        if (StringUtils.isBlank(tenantDataResourceTypeCode)) {
            log.warn("缺少配置，无法查询租户信息");
            return tenantList;
        }

        ParameterThreadLocal.setTenantCode("shuhe");
        String uid = ParameterThreadLocal.getUid();
        DataAuthorizationCheckReq dataAuthorizationCheckReq = DataAuthorizationCheckReq.builder()
                .applicationCode("collectioncore")
                .dataResourceTypeCode(tenantDataResourceTypeCode)
                .userId(uid)
                .build();
        List<DataAuthorizationVo> effectiveDataAuth = new ArrayList<>();
        try {
            effectiveDataAuth.addAll(dataAuthorizationApiFeignClient.findEffectiveDataAuth(dataAuthorizationCheckReq));
        } catch (Exception e) {
            log.error("dataAuthorizationApiFeignClient findEffectiveDataAuth error", e);
        }
        if (CollectionUtils.isNotEmpty(effectiveDataAuth)) {
            Set<String> existedCodeSet = new HashSet<>();
            Map<String, TenantInfo> tenantInfoConfigMap = configs.getTenantMappings();
            effectiveDataAuth.forEach(item -> {
                TenantInfo tenantInfoConfig = tenantInfoConfigMap.get(item.getResourceOuterCode());
                if (Objects.nonNull(tenantInfoConfig)) {
                    if (!existedCodeSet.contains(tenantInfoConfig.getTenantCode())) {
                        tenantList.add(tenantInfoConfig);
                        existedCodeSet.add(tenantInfoConfig.getTenantCode());
                    }
                }
            });
        }
        return tenantList;
    }
}

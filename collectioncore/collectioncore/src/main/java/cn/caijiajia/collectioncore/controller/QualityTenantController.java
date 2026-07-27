package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.resp.*;
import cn.caijiajia.collectioncore.common.vo.QualityProcessKeyVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.AuthDataSourceConfig;
import cn.caijiajia.collectioncore.domain.bo.TenantInfoConfig;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq;
import cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo;
import cn.caijiajia.idaas.feignclient.api.DataAuthorizationApiFeignClient;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 质检租户控制
 *
 * @author sukailiang
 * @date 2025/08/26
 */
@Slf4j
@Api(tags = "质检租户服务")
@RequestMapping("/quality/tenant")
@RestController
public class QualityTenantController {

    @Autowired
    private DataAuthorizationApiFeignClient dataAuthorizationApiFeignClient;

    @Autowired
    private Configs configs;

    @GetMapping("/tenant_info")
    @ApiOperation("质检租户信息")
    public ResultDto<List<QualityTenantResp>> getItemBindIllegalItem() {
        List<QualityTenantResp> result = new ArrayList<>();
        Map<String, AuthDataSourceConfig> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfig qualityConfig = authDataSourceMap.get("quality");
        if (Objects.isNull(qualityConfig)) {
            log.warn("缺少配置，无法查询租户信息");
            return ResultDto.success(result);
        }
        ParameterThreadLocal.setTenantCode("shuhe");
        String uid = ParameterThreadLocal.getUid();
        DataAuthorizationCheckReq dataAuthorizationCheckReq = DataAuthorizationCheckReq.builder()
                .applicationCode("collectioncore")
                .dataResourceTypeCode(qualityConfig.getDataResourceTypeCode())
                .userId(uid)
                .build();
        List<DataAuthorizationVo> effectiveDataAuth = new ArrayList<>();
        try {
            effectiveDataAuth.addAll(dataAuthorizationApiFeignClient.findEffectiveDataAuth(dataAuthorizationCheckReq));
        } catch (Exception e) {
            log.error("dataAuthorizationApiFeignClient findEffectiveDataAuth error", e);
        }
        if (CollectionUtils.isNotEmpty(effectiveDataAuth)) {
            Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
            Map<String, QualityProcessKeyVo> qualityBpmProcessKeyConfig = configs.getQualityBpmProcessKeyConfig();
            effectiveDataAuth.forEach(item -> {
                TenantInfoConfig tenantInfoConfig = tenantInfoConfigMap.get(item.getResourceOuterCode());
                if (Objects.nonNull(tenantInfoConfig)) {
                    QualityTenantResp qualityTenantResp = QualityTenantResp.builder()
                            .tenantCode(tenantInfoConfig.getTenantCode())
                            .tenantName(tenantInfoConfig.getTenantName())
                            .build();

                    Map<String, String> bpmMap = new HashMap<>();
                    List<String> bpmKeys = tenantInfoConfig.getBpmKeys();
                    bpmKeys.forEach(key -> bpmMap.put(key, qualityBpmProcessKeyConfig.get(key) == null ? "" : qualityBpmProcessKeyConfig.get(key).getProcessName()));
                    qualityTenantResp.setBpmKeys(bpmMap);
                    result.add(qualityTenantResp);
                }
            });
        }
        return ResultDto.success(result);
    }

}

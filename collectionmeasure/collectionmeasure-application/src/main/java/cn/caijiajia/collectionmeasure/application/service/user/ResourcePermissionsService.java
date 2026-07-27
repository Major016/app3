package cn.caijiajia.collectionmeasure.application.service.user;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.job.perform.config.AuthDataSourceConfigDTO;
import cn.caijiajia.collectionmeasure.application.job.perform.config.TenantInfoConfigDTO;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.dto.resp.SelectElementResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq;
import cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo;
import cn.caijiajia.idaas.feignclient.api.DataAuthorizationApiFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 资源权限服务
 *
 * <p>负责用户资源权限校验和租户信息管理，主要功能包括：</p>
 * <ul>
 *   <li>查询当前用户可访问的租户列表</li>
 *   <li>校验用户对特定租户的访问权限</li>
 *   <li>与IDaaS系统集成进行数据权限鉴权</li>
 * </ul>
 *
 * <p>权限控制基于IDaaS的数据授权模型，通过dataResourceTypeCode关联业务线权限配置</p>
 *
 * @author collectionmeasure
 * @since 1.0.0
 */
@Slf4j
@Service
public class ResourcePermissionsService {

    @Resource
    private Configs configs;

    @Resource
    private DataAuthorizationApiFeignClient dataAuthorizationApiFeignClient;

    /**
     * 获取当前用户有权限访问的租户信息列表
     *
     * <p>查询流程：</p>
     * <ol>
     *   <li>从配置中获取quality数据源配置</li>
     *   <li>设置租户上下文为shuhe（数禾）</li>
     *   <li>调用IDaaS数据授权API查询用户在collectionmeasure应用下的有效数据权限</li>
     *   <li>根据返回的resourceOuterCode从租户配置映射表中匹配租户信息</li>
     * </ol>
     *
     * @return 租户下拉列表，包含租户名称和租户编码，如果配置缺失或查询失败则返回空列表
     */
    public List<SelectElementResp> getUserTenantCode() {
        List<SelectElementResp> result = new ArrayList<>();
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
        if (Objects.isNull(qualityConfig)) {
            log.warn("缺少配置，无法查询租户信息");
            return result;
        }
        ParameterThreadLocal.setTenantCode("shuhe");
        String uid = ParameterThreadLocal.getUid();
        DataAuthorizationCheckReq dataAuthorizationCheckReq = DataAuthorizationCheckReq.builder()
                .applicationCode("collectionmeasure")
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
            Map<String, TenantInfoConfigDTO> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
            effectiveDataAuth.forEach(item -> {
                TenantInfoConfigDTO tenantInfoConfig = tenantInfoConfigMap.get(item.getResourceOuterCode());
                if (Objects.nonNull(tenantInfoConfig)) {
                    SelectElementResp selectElementResp = new SelectElementResp();
                    selectElementResp.setName(tenantInfoConfig.getTenantName());
                    selectElementResp.setValue(tenantInfoConfig.getTenantCode());
                    result.add(selectElementResp);
                }
            });
        }
        return result;
    }

    /**
     * 获取当前用户有权限访问的租户编码列表
     *
     * <p>基于{@link #getUserTenantCode()}方法的结果，提取租户编码集合</p>
     *
     * @return 租户编码列表，如果用户无任何租户权限则返回null
     */
    public List<String> getUserTenantCodeList() {
        List<SelectElementResp> userTenantCode = getUserTenantCode();
        if (CollectionUtils.isEmpty(userTenantCode)) {
            return null;
        }
        return userTenantCode.stream().map(SelectElementResp::getValue).collect(Collectors.toList());
    }

    /**
     * 校验当前用户是否有权限访问指定租户
     *
     * <p>通过查询用户的租户权限列表，判断指定租户编码是否在其中</p>
     *
     * @param tenantCode 待校验的租户编码
     * @return true-有权限访问该租户，false-无权限或用户无任何租户权限
     */
    public boolean checkUserTenantCode(String tenantCode) {
        List<String> userTenantCodeList = getUserTenantCodeList();
        if (CollectionUtils.isEmpty(userTenantCodeList)) {
            return false;
        }
        return userTenantCodeList.contains(tenantCode);
    }

    /**
     * 获取并校验用户租户权限列表
     *
     * <p>业务逻辑：</p>
     * <ul>
     *   <li>如果tenantCode为空：返回用户所有有权限的租户编码列表</li>
     *   <li>如果tenantCode不为空：校验用户是否有该租户权限，有则返回空列表（表示通过校验），无则返回空列表（表示无权限）</li>
     * </ul>
     *
     * <p>注意：返回空列表可能表示两种情况：</p>
     * <ol>
     *   <li>用户无任何租户权限（无权限访问）</li>
     *   <li>指定了tenantCode但用户无该租户权限（无权限访问）</li>
     * </ol>
     *
     * @param tenantCode 指定租户编码，可为空。为空时返回用户所有租户权限；不为空时进行权限校验
     * @return 租户编码列表，空列表表示无权限
     */
    public List<String> getAndCheckUserTenantCodeList(String tenantCode) {
        List<String> list = new ArrayList<>();
        if (StringUtils.isEmpty(tenantCode)) {
            List<String> userTenantCodeList = getUserTenantCodeList();
            if (CollectionUtils.isEmpty(userTenantCodeList)) {
                //说明没有业务线 无权限
                return list;
            }
            list.addAll(userTenantCodeList);
        } else {
            if (!checkUserTenantCode(tenantCode)) {
                //说明没有业务线 无权限
                return list;
            } else {
                list.add(tenantCode);
            }
        }
        return list;
    }
}

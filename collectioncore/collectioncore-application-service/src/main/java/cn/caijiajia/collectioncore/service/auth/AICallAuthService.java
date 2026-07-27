package cn.caijiajia.collectioncore.service.auth;

import cn.caijiajia.aibotengine.common.bo.AuthConfigBo;
import cn.caijiajia.aibotengine.common.enums.AuthCodeRoleEnum;
import cn.caijiajia.aibotengine.common.resp.deepspeaker.AiTaskAuthCodeResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.req.authenticate.CheckRoleReq;
import cn.caijiajia.idaas.common.resp.authenticate.CheckRoleResp;
import cn.caijiajia.idaas.feignclient.api.IdaasAuthApiFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.curator.shaded.com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 身份验证服务 - 统一处理
 *
 * @author wangtianqi
 * @date 2025/06/03
 */
@Slf4j
@Service
public class AICallAuthService {

    @Autowired
    private IdaasAuthApiFeignClient idaasAuthApiFeignClient;

    @Autowired
    private AppInfo appInfo;

    @Autowired
    private Configs configs;

    /**
     * 获取角色code
     * @return 角色code
     */
    public Map<String, List<AiTaskAuthCodeResp>> getAuthCode() {
        ParameterThreadLocal.setTenantCode("shuhe");
        CheckRoleReq checkRoleReq = new CheckRoleReq();
        checkRoleReq.setUserIdList(Lists.newArrayList(ParameterThreadLocal.getUid()));
        List<CheckRoleResp> checkRoleResps = idaasAuthApiFeignClient.checkRolePermission(checkRoleReq);
        if(CollectionUtils.isEmpty(checkRoleResps)) {
            return Maps.newHashMap();
        }
        Map<String, List<AiTaskAuthCodeResp>> results = Maps.newHashMap();
        /*for (CheckRoleResp checkRoleResp : checkRoleResps) {
            for (AuthConfigBo authConfigBo : configs.getAuthConfigBos()) {
                if(authConfigBo.getCode().equals(checkRoleResp.getRoleCode())) {
                   if (results.containsKey(authConfigBo.getTenant())) {
                       results.get(authConfigBo.getTenant()).add(AiTaskAuthCodeResp.builder()
                               .code(authConfigBo.getCode())
                               .role(AuthCodeRoleEnum.getByCode(authConfigBo.getRole()))
                               .tenant(authConfigBo.getTenant())
                               .build());
                   } else {
                       results.put(authConfigBo.getTenant(), Lists.newArrayList(AiTaskAuthCodeResp.builder()
                               .code(authConfigBo.getCode())
                               .role(AuthCodeRoleEnum.getByCode(authConfigBo.getRole()))
                               .tenant(authConfigBo.getTenant())
                               .build()));
                   }
                }
            }
        }*/
        return results;
    }
}

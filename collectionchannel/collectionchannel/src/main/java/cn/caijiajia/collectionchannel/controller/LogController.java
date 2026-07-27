package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.aop.TenantCode;
import cn.caijiajia.collectionchannel.application.service.log.LogStrategy;
import cn.caijiajia.collectionchannel.dto.req.log.LoginLogPageReq;
import cn.caijiajia.collectionchannel.dto.resp.log.LoginLogPageResp;
import cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * 日志
 *
 * @author shijianpeng
 */
@RestController
public class LogController {
    @Resource
    private List<LogStrategy> logStrategyList;

    /**
     * 登陆日志查询
     *
     * @param loginLogPageReq req
     * @return LoginLogPageResp resp
     */
    @TenantCode
    @GetMapping("/log/login/list")
    public LoginLogPageResp getLoginLogList(@Valid LoginLogPageReq loginLogPageReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return LoginLogPageResp.notSupport(new LoginLogPageResp());
        }
        Optional<LogStrategy> strategyOptional = logStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            LogStrategy strategy = strategyOptional.get();
            return strategy.getLoginLogList(loginLogPageReq);
        }
        return LoginLogPageResp.notSupport(new LoginLogPageResp());
    }

}

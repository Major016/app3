package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.aop.TenantCode;
import cn.caijiajia.collectionchannel.application.service.person.PersonStrategy;
import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * 客户信息
 *
 * @author shijianpeng
 */
@RestController
public class PersonController {

    @Resource
    private List<PersonStrategy> personStrategyList;

    /**
     * 客户信息查询
     *
     * @param personReq req
     * @return PersonResp resp
     */
    @TenantCode
    @GetMapping("/person/get")
    public PersonResp getPerson(@Valid PersonReq personReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return PersonResp.notSupport(new PersonResp());
        }
        Optional<PersonStrategy> strategyOptional = personStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            PersonStrategy strategy = strategyOptional.get();
            return strategy.getPerson(personReq);
        }
        return PersonResp.notSupport(new PersonResp());
    }

    /**
     * 客户信息查询
     *
     * @param personReq req
     * @return PersonResp resp
     */
    @TenantCode
    @PostMapping("/person/get")
    public PersonResp getPersonV2(@Valid @RequestBody PersonReq personReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return PersonResp.notSupport(new PersonResp());
        }
        Optional<PersonStrategy> strategyOptional = personStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            PersonStrategy strategy = strategyOptional.get();
            return strategy.getPerson(personReq);
        }
        return PersonResp.notSupport(new PersonResp());
    }

}

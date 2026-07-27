package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.aop.TenantCode;
import cn.caijiajia.collectionchannel.application.service.caseinfo.CaseInfoStrategy;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseLabelInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseLabelInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.PlcOutsourceCustomerInfoResp;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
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
 * 案件信息
 *
 * @author shijianpeng
 */
@RestController
public class CaseInfoController {

    @Resource
    private List<CaseInfoStrategy> caseInfoStrategyList;
    @Resource
    private Configs configs;

    /**
     * 获取案件信息
     *
     * @param caseInfoReq req
     * @return CaseInfoResp resp
     */
    @TenantCode
    @PostMapping("/caseInfo/get")
    public CaseInfoResp getCaseInfo(@Valid @RequestBody CaseInfoReq caseInfoReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return CaseInfoResp.notSupport(new CaseInfoResp());
        }
        Optional<CaseInfoStrategy> strategyOptional = caseInfoStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            CaseInfoStrategy strategy = strategyOptional.get();
            return strategy.getCaseInfo(caseInfoReq);
        }
        return CaseInfoResp.notSupport(new CaseInfoResp());
    }

    /**
     * 获取案件信息
     *
     * @param caseInfoReq req
     * @return PlcOutsourceCustomerInfoResp resp
     */
    @TenantCode
    @GetMapping("/caseInfo/getForOutsource")
    public PlcOutsourceCustomerInfoResp getCaseInfoForOutsource(@Valid CaseInfoReq caseInfoReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return PlcOutsourceCustomerInfoResp.notSupport(PlcOutsourceCustomerInfoResp.builder().build());
        }
        Optional<CaseInfoStrategy> strategyOptional = caseInfoStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            CaseInfoStrategy strategy = strategyOptional.get();
            return strategy.getCaseInfoForOutsource(caseInfoReq);
        }
        return PlcOutsourceCustomerInfoResp.notSupport(PlcOutsourceCustomerInfoResp.builder().build());
    }

    /**
     * 获取案件标签信息
     *
     * @param req req
     * @return CaseLabelInfoResp resp
     */
    @TenantCode
    @GetMapping("/caseInfo/label/get")
    public CaseLabelInfoResp getCaseLabel(@Valid CaseLabelInfoReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return CaseLabelInfoResp.notSupport(new CaseLabelInfoResp());
        }
        Optional<CaseInfoStrategy> strategyOptional = caseInfoStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            CaseInfoStrategy strategy = strategyOptional.get();
            return strategy.getCaseLabel(req);
        }
        return CaseLabelInfoResp.notSupport(new CaseLabelInfoResp());
    }

}

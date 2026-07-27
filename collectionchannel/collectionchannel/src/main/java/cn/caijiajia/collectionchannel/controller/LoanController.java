package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.aop.TenantCode;
import cn.caijiajia.collectionchannel.application.service.loan.LoanStrategy;
import cn.caijiajia.collectionchannel.dto.req.loan.*;
import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanPageResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * 订单
 *
 * @author shijianpeng
 */
@RestController
public class LoanController {

    @Resource
    private List<LoanStrategy> loanStrategyList;
    @Resource
    private Configs configs;

    /**
     * 获取订单List
     *
     * @param loanReq req
     * @return LoanResp resp
     */
    @TenantCode
    @PostMapping("/loan/list")
    public LoanResp getLoanList(@Valid @RequestBody LoanReq loanReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return LoanResp.notSupport(new LoanResp());
        }
        Optional<LoanStrategy> strategyOptional = loanStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            LoanStrategy strategy = strategyOptional.get();
            return strategy.getLoanList(loanReq);
        }
        return LoanResp.notSupport(new LoanResp());
    }

    /**
     * 获取订单List
     *
     * @param req req
     * @return LoanResp resp
     */
    @TenantCode
    @PostMapping("/loan/page/list")
    public LoanPageResp getLoanListPage(@Valid @RequestBody LoanPageReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return LoanPageResp.notSupport(new LoanPageResp());
        }
        Optional<LoanStrategy> strategyOptional = loanStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            LoanStrategy strategy = strategyOptional.get();
            return strategy.getLoanListPage(req);
        }
        return LoanPageResp.notSupport(new LoanPageResp());
    }

    /**
     * 获取订单明细List
     *
     * @param req req
     * @return LoanResp resp
     */
    @TenantCode
    @PostMapping("/loan/detail/list")
    public LoanResp getLoanDetailList(@RequestBody LoanDetailReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return LoanResp.notSupport(new LoanResp());
        }
        Optional<LoanStrategy> strategyOptional = loanStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            LoanStrategy strategy = strategyOptional.get();
            return strategy.getLoanDetailList(req);
        }
        return LoanResp.notSupport(new LoanResp());
    }

    /**
     * 获取订单分期
     *
     * @param loanStageReq req
     * @return LoanStageResp resp
     */
    @TenantCode
    @GetMapping("/loan/stage/get")
    public LoanStageResp getLoanStage(@Valid LoanStageReq loanStageReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return BaseResp.notSupport(new LoanStageResp());
        }
        Optional<LoanStrategy> strategyOptional = loanStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            LoanStrategy strategy = strategyOptional.get();
            return strategy.getLoanStage(loanStageReq);
        }
        return BaseResp.notSupport(new LoanStageResp());
    }

    /**
     * 获取订单分期
     *
     * @param loanStageReq req
     * @return LoanStageResp resp
     */
    @TenantCode
    @PostMapping("/loan/stage/get")
    public LoanStageResp getLoanStageV2(@Valid @RequestBody LoanStageReq loanStageReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return BaseResp.notSupport(new LoanStageResp());
        }
        Optional<LoanStrategy> strategyOptional = loanStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            LoanStrategy strategy = strategyOptional.get();
            return strategy.getLoanStage(loanStageReq);
        }
        return BaseResp.notSupport(new LoanStageResp());
    }

    /**
     * Gets bill info.
     *
     * @param billInfoReq the bill info req
     * @return the bill info
     */
    @TenantCode
    @PostMapping("/loan/stage/getBillInfo")
    public TnqBillRespFeignV2 getBillInfo(@RequestBody @Valid BillInfoReq billInfoReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return null;
        }
        Optional<LoanStrategy> strategyOptional = loanStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            LoanStrategy strategy = strategyOptional.get();
            return strategy.getBillInfo(billInfoReq);
        }
        return null;
    }

    /**
     * Gets bill info by condition.
     *
     * @param billInfoByConditionReq the bill info by condition req
     * @return the bill info by condition
     */
    @TenantCode
    @PostMapping("/loan/getBillInfoByCondition")
    public TnqBillRespFeignV2 getBillInfoByCondition(@RequestBody BillInfoByConditionReq billInfoByConditionReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return null;
        }
        Optional<LoanStrategy> strategyOptional = loanStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            LoanStrategy strategy = strategyOptional.get();
            return strategy.getBillInfoByCondition(billInfoByConditionReq);
        }
        return null;
    }

}

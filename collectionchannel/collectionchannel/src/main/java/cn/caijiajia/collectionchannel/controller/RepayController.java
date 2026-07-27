package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.aop.TenantCode;
import cn.caijiajia.collectionchannel.application.service.repay.RepayStrategy;
import cn.caijiajia.collectionchannel.dto.req.repay.DeductBillReq;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.repay.DeductBillResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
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
 * 还款
 *
 * @author shijianpeng
 */
@RestController
public class RepayController {

    @Resource
    private List<RepayStrategy> repayStrategyList;

    /**
     * 还款交易查询
     *
     * @param repayPageReq req
     * @return RepayPageResp resp
     */
    @TenantCode
    @GetMapping("/repay/list")
    public RepayPageResp getRepayList(@Valid RepayPageReq repayPageReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return RepayPageResp.notSupport(new RepayPageResp());
        }
        Optional<RepayStrategy> strategyOptional = repayStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            RepayStrategy strategy = strategyOptional.get();
            return strategy.getRepayList(repayPageReq);
        }
        return RepayPageResp.notSupport(new RepayPageResp());
    }

    /**
     * 还款交易查询
     *
     * @param repayPageReq req
     * @return RepayPageResp resp
     */
    @TenantCode
    @PostMapping("/repay/list")
    public RepayPageResp getRepayListV2(@Valid @RequestBody RepayPageReq repayPageReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return RepayPageResp.notSupport(new RepayPageResp());
        }
        Optional<RepayStrategy> strategyOptional = repayStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            RepayStrategy strategy = strategyOptional.get();
            return strategy.getRepayList(repayPageReq);
        }
        return RepayPageResp.notSupport(new RepayPageResp());
    }

    /**
     * 还款交易明细查询
     *
     * @param deductBillReq req
     * @return RepayPageResp resp
     */
    @TenantCode
    @PostMapping("/repay/deductBill")
    public DeductBillResp getDeductBill(@Valid @RequestBody DeductBillReq deductBillReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return DeductBillResp.notSupport(new DeductBillResp());
        }
        Optional<RepayStrategy> strategyOptional = repayStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (strategyOptional.isPresent()) {
            RepayStrategy strategy = strategyOptional.get();
            return strategy.getDeductBill(deductBillReq);
        }
        return DeductBillResp.notSupport(new DeductBillResp());
    }
}

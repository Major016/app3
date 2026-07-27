package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.aop.TenantCode;
import cn.caijiajia.collectionchannel.application.service.deduct.DeductStrategy;
import cn.caijiajia.collectionchannel.dto.req.deduct.*;
import cn.caijiajia.collectionchannel.dto.resp.deduct.*;
import cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * 扣款
 *
 * @author shijianpeng
 */
@Api(value = "扣款")
@RestController
public class DeductController {
    @Resource
    private List<DeductStrategy> strategyList;

    /**
     * 人工单个用户扣款-前置数据查询
     *
     * @param req req
     * @return DeductSingleManualFrontDataResp resp
     */
    @TenantCode
    @PostMapping(value = "/deduct/manual/single/front/data")
    public DeductSingleManualFrontDataResp getDeductManualSingleFrontData(@Valid @RequestBody DeductSingleManualFrontDataReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig != null) {
            Optional<DeductStrategy> strategyOptional = strategyList.stream()
                    .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                    .findFirst();
            if (strategyOptional.isPresent()) {
                DeductStrategy strategy = strategyOptional.get();
                return strategy.getDeductManualSingleFrontData(req);
            }
        }
        return DeductSingleManualFrontDataResp.notSupport(new DeductSingleManualFrontDataResp());
    }

    /**
     * 人工单个用户扣款-扣款试算
     *
     * @param req req
     * @return DeductSingleManualTrialResp resp
     */
    @TenantCode
    @PostMapping(value = "/deduct/manual/single/trial")
    public DeductSingleManualTrialResp deductTrialBySingleManual(@Valid @RequestBody DeductSingleManualTrialReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig != null) {
            Optional<DeductStrategy> strategyOptional = strategyList.stream()
                    .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                    .findFirst();
            if (strategyOptional.isPresent()) {
                DeductStrategy strategy = strategyOptional.get();
                return strategy.deductTrialBySingleManual(req);
            }
        }
        return DeductSingleManualTrialResp.notSupport(new DeductSingleManualTrialResp());
    }

    /**
     * 人工单个用户扣款-扣款提交
     *
     * @param req req
     * @return DeductSingleManualResp resp
     */
    @TenantCode
    @PostMapping(value = "/deduct/manual/single")
    public DeductSingleManualResp deductBySingleManual(@Valid @RequestBody DeductSingleManualReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig != null) {
            Optional<DeductStrategy> strategyOptional = strategyList.stream()
                    .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                    .findFirst();
            if (strategyOptional.isPresent()) {
                DeductStrategy strategy = strategyOptional.get();
                return strategy.deductBySingleManual(req);
            }
        }
        return DeductSingleManualResp.notSupport(new DeductSingleManualResp());
    }

    /**
     * 扣款查询列表
     *
     * @param req req
     * @return DeductRecordListResp resp
     */
    @TenantCode
    @PostMapping("/deduct/record/list")
    public DeductRecordListResp getDeductRecordList(@RequestBody DeductRecordListReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig != null) {
            Optional<DeductStrategy> strategyOptional = strategyList.stream()
                    .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                    .findFirst();
            if (strategyOptional.isPresent()) {
                DeductStrategy strategy = strategyOptional.get();
                return strategy.getDeductRecordList(req);
            }
        }
        return DeductRecordListResp.notSupport(new DeductRecordListResp());
    }

    /**
     * 扣款结果查询
     *
     * @param req req
     * @return DeductResultResp resp
     */
    @TenantCode
    @PostMapping("/deduct/result")
    public DeductResultResp getDeductResult(@RequestBody DeductResultReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig != null) {
            Optional<DeductStrategy> strategyOptional = strategyList.stream()
                    .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                    .findFirst();
            if (strategyOptional.isPresent()) {
                DeductStrategy strategy = strategyOptional.get();
                return strategy.getDeductResult(req);
            }
        }
        return DeductResultResp.notSupport(new DeductResultResp());
    }

}

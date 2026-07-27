package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.bo.LendOrderVo;
import cn.caijiajia.collection.bo.LoanCountBo;
import cn.caijiajia.collection.bo.Page;
import cn.caijiajia.collection.common.req.LendingsReq;
import cn.caijiajia.collection.common.resp.DictEntryResp;
import cn.caijiajia.collection.common.vo.LendStagePlanVo;
import cn.caijiajia.collection.common.vo.OrderComprehensiveInfoVo;
import cn.caijiajia.collection.common.vo.RepayTradeInfoVo;
import cn.caijiajia.collection.constant.StageOrderStatusEnum;
import cn.caijiajia.collection.dto.OrderDetailDTO;
import cn.caijiajia.collection.service.TradeService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.RepayType;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * 从riskoperation迁移
 *
 * @author shijianpeng
 */
@Api(tags = "信息分类-交易信息")
@RestController
@RequestMapping(value = "/trade")
@Slf4j
public class TradeInfoController {
    @Resource
    private TradeService tradeService;

    @ApiOperation(value = "根据条件查询放款交易数据")
    @RequestMapping(value = "/lendings", method = RequestMethod.POST)
    public List<LendOrderVo> getDataPage_LendingOrder(@RequestBody LendingsReq lendingsReq) {
        return tradeService.getDataPage_LendingOrder(lendingsReq);
    }

    @ApiOperation(value = "获得资产类型")
    @RequestMapping(value = "/lend/asset_types", method = RequestMethod.GET)
    public List<DictEntryResp> getAssetTypes() {
        return tradeService.getAssetTypes();
    }

    @ApiOperation(value = "获得还款申请交易信息")
    @RequestMapping(value = "/repay/apply_info", method = RequestMethod.GET)
    public Page<RepayTradeInfoVo> getTradeInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "stageOrderNo", value = "stageOrderNo") @RequestParam(value = "stageOrderNo", required = false) String stageOrderNo,
            @ApiParam(name = "repayStatus", value = "还款结果") @RequestParam(value = "repayStatus", required = false) String repayStatus,
            @ApiParam(name = "startTime", value = "起始时间") @RequestParam(value = "startTime", required = false) Long startTime,
            @ApiParam(name = "endTime", value = "结束时间") @RequestParam(value = "endTime", required = false) Long endTime,
            @ApiParam(name = "pageNum", value = "页数") @RequestParam("pageNum") Integer pageNo,
            @ApiParam(name = "pageSize", value = "页面大小") @RequestParam("pageSize") Integer pageSize
    ) {
        if (StringUtils.isBlank(uid)) {
            return new Page<>(0, Lists.newArrayList());
        }

        return tradeService.getRepayInfo(uid, stageOrderNo, repayStatus, RepayType.BY_STAGE_PLAN, startTime, endTime, pageNo, pageSize);
    }

    @ApiOperation(value = "获得客户借款金额信息")
    @RequestMapping(value = "/loan/count", method = RequestMethod.GET)
    public LoanCountBo getLoanCount(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid) {
        return tradeService.getLoanCount(uid);
    }

    @ApiOperation(value = "查询指定订单的分期交易信息")
    @RequestMapping(value = "/lendings/{orderNo}/stagePlans", method = RequestMethod.GET)
    public List<LendStagePlanVo> getStagePlans_Lending(
            @ApiParam(name = "uid", value = "客户uid") @RequestParam(value = "uid", required = false) String uid,
            @ApiParam(name = "orderNo", value = "放款订单号") @PathVariable("orderNo") String orderNo,
            @ApiParam(name = "bank", value = "放款机构") @RequestParam(value = "bank", required = false) String bank
    ) {
        try {
            Preconditions.checkArgument(StringUtils.isNotBlank(uid), "“客户uid不能为空");

            OrdersInfo ordersInfo = this.queryOrderInfo(uid, orderNo).orElse(null);
            if (ordersInfo == null) {
                return Lists.newArrayList();
            }
            if (tradeService.isEnabled("[样例数据]查看指定订单数据")) {
                log.info("[样例数据]查看指定订单数据", ordersInfo);
            }

            return tradeService.getLendStagePlanDetail(ordersInfo);
        } catch (Exception e) {
            log.warn("查询指定订单的分期交易信息 - 异常 - {}", e.getMessage(), e);
            return Lists.newArrayList();
        }
    }

    @ApiOperation(value = "根据条件查询订单合计数据")
    @RequestMapping(value = "/lend/orders", method = RequestMethod.POST)
    public OrderComprehensiveInfoVo getOrderInfo(@RequestBody LendingsReq lendingsReq) {
        ArrayList<Predicate<OrderDetailDTO>> conditions = tradeService.getPredicates(lendingsReq);
        try {
            // 发送查询请求
            List<String> orderStatusList = lendingsReq.getOrderStatus();
            // 构造查询请求
            StageOrdersReq orderRequest = StageOrdersReq.builder().uid(lendingsReq.getUid()).includePlan(true).build();
            if (CollectionUtils.isNotEmpty(orderStatusList)) {
                orderRequest.setStatuses(orderStatusList);
            }
            List<OrderDetailDTO> boList = tradeService.getDataList_LendOrderDto(orderRequest);
            Preconditions.checkState(boList != null, "查询放款订单返回为null");
            String samplingKey = "[样例数据]tradeService.getDataList_LendOrderDto";
            if (tradeService.isEnabled(samplingKey)) {
                if (!boList.isEmpty()) {
                    log.info("根据条件查询放款交易数据 - " + samplingKey, boList.get(0));
                }
            }

            Predicate<OrderDetailDTO> criteria = bo -> true;
            for (Predicate<OrderDetailDTO> each : conditions) {
                criteria = criteria.and(each);
            }

            // 手续费合计
            Integer allFee = 0;
            // 担保费合计
            Integer allWarrantyFee = 0;
            // 资产管理咨询费合计
            Integer allAmcFee = 0;
            // 未还本金
            Integer leftPrincipal = 0;
            // 未还手续费
            Integer leftFee = 0;
            // 未还担保费
            Integer leftWarrantyFee = 0;
            // 未还违约金
            Integer leftLateFee = 0;
            // 未还资产管理咨询费
            Integer leftAmcFee = 0;
            // 未还罚息
            Integer leftInterest = 0;
            // 未还复利
            Integer leftCompoundInterest = 0;
            // 未还总额
            Integer leftAmount = 0;
            // 已还本金
            Integer paidPrincipal = 0;
            // 已还手续费
            Integer paidFee = 0;
            // 已还担保费
            Integer paidWarrentyFee = 0;
            // 已还违约金
            Integer paidLateFee = 0;
            // 已还资产管理咨询费
            Integer paidAmcFee = 0;
            // 已还罚息
            Integer paidInterest = 0;
            // 已还复利
            Integer paidCompoundInterest = 0;
            // 已还总额
            Integer paidAmount = 0;
            // 应返现总金额
            Integer schdTotRebatePrinAmtTotal = 0;
            // 已返现总金额
            Integer rebatedPrinAmtTotal = 0;
            // 未返现总金额
            Integer leftRebatePrinAmtTotal = 0;
            // 订单数据过滤
            for (OrderDetailDTO orderDetail : boList) {
                if (!criteria.test(orderDetail)) {
                    continue;
                }

                allFee = tradeService.safeAddition(allFee, orderDetail.getAllFee());
                allWarrantyFee = tradeService.safeAddition(allWarrantyFee, orderDetail.getAllWarrantyFee());
                // 资产管理咨询费合计
                allAmcFee = tradeService.safeAddition(allAmcFee, orderDetail.getAllAmcFee());

                leftPrincipal = tradeService.safeAddition(leftPrincipal, orderDetail.getLeftPrincipal());
                leftFee = tradeService.safeAddition(leftFee, orderDetail.getLeftFee());
                leftWarrantyFee = tradeService.safeAddition(leftWarrantyFee, orderDetail.getLeftWarrantyFee());
                leftLateFee = tradeService.safeAddition(leftLateFee, orderDetail.getLeftLateFee());
                // 未还资产咨询费合计
                leftAmcFee = tradeService.safeAddition(leftAmcFee, orderDetail.getLeftAmcFee());
                leftInterest = tradeService.safeAddition(leftInterest, orderDetail.getLeftInterest());
                leftCompoundInterest = tradeService.safeAddition(leftCompoundInterest, orderDetail.getLeftCompoundInterest());
                leftAmount = tradeService.safeAddition(leftAmount, orderDetail.getLeftAmount());
                String status = StageOrderStatusEnum.fromValue(orderDetail.getStatus()) != null ? StageOrderStatusEnum.getTransLabel(orderDetail.getStatus(), orderDetail.getExceedDay()) : orderDetail.getStatus();
                if (!StringUtils.equalsIgnoreCase(status, "借款失败")) {
                    paidPrincipal = tradeService.safeAddition(paidPrincipal, orderDetail.getPaidPrincipal());
                }
                paidFee = tradeService.safeAddition(paidFee, orderDetail.getPaidFee());
                paidWarrentyFee = tradeService.safeAddition(paidWarrentyFee, orderDetail.getPaidWarrentyFee());
                paidLateFee = tradeService.safeAddition(paidLateFee, orderDetail.getPaidLateFee());
                // 已还资产咨询费合计
                paidAmcFee = tradeService.safeAddition(paidAmcFee, orderDetail.getPaidAmcFee());
                paidInterest = tradeService.safeAddition(paidInterest, orderDetail.getPaidInterest());
                paidAmount = tradeService.safeAddition(paidAmount, orderDetail.getPaidAmount());
                paidCompoundInterest = tradeService.safeAddition(paidCompoundInterest, orderDetail.getPaidCompoundInterest());
                schdTotRebatePrinAmtTotal = tradeService.safeAddition(schdTotRebatePrinAmtTotal, orderDetail.getSchdTotRebatePrinAmt());
                rebatedPrinAmtTotal = tradeService.safeAddition(rebatedPrinAmtTotal, orderDetail.getRebatedPrinAmt());
                leftRebatePrinAmtTotal = tradeService.safeAddition(leftRebatePrinAmtTotal, orderDetail.getLeftRebatePrinAmt());

            }

            return OrderComprehensiveInfoVo.builder()
                    .allFee(allFee)
                    .allWarrantyFee(allWarrantyFee)
                    .allAmcFee(allAmcFee)
                    .leftAmount(leftAmount)
                    .leftFee(leftFee)
                    .leftPrincipal(leftPrincipal)
                    .leftInterest(leftInterest)
                    .leftLateFee(leftLateFee)
                    .leftAmcFee(leftAmcFee)
                    .leftCompoundInterest(leftCompoundInterest)
                    .leftWarrantyFee(leftWarrantyFee)
                    .paidAmount(paidAmount)
                    .paidFee(paidFee)
                    .paidPrincipal(paidPrincipal)
                    .paidInterest(paidInterest)
                    .paidLateFee(paidLateFee)
                    .paidAmcFee(paidAmcFee)
                    .paidCompoundInterest(paidCompoundInterest)
                    .paidWarrentyFee(paidWarrentyFee)
                    .schdTotRebatePrinAmtTotal(schdTotRebatePrinAmtTotal)
                    .rebatedPrinAmtTotal(rebatedPrinAmtTotal)
                    .leftRebatePrinAmtTotal(leftRebatePrinAmtTotal)
                    .build();
        } catch (Exception e) {
            throw new CjjClientException(1, "根据条件查询放款交易数据 - 异常 - " + e.getMessage(), lendingsReq.getUid(), e);
        }
    }

    /**
     * 获取指定订单的详情信息
     *
     * @param uid
     * @param orderNo
     * @return
     */
    private Optional<OrdersInfo> queryOrderInfo(String uid, String orderNo) {
        StageOrdersReq orderRequest = StageOrdersReq.builder()
                .uid(uid)
                .orderNo(Lists.newArrayList(orderNo))
                .includePlan(Boolean.TRUE)
                .build();
        List<OrdersInfo> boList = tradeService.getOrdersInfo(orderRequest);
        if (CollectionUtils.isEmpty(boList)) {
            return Optional.empty();
        }

        if (boList.size() > 1) {
            log.error("同一个单号存在多条数据 - uid:{} - orderNo:{}", uid, orderNo);
        }

        return Optional.ofNullable(boList.get(0));
    }
}

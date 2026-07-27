package cn.caijiajia.collectionchannel.application.service.deduct.shuhe;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresHisQueryReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresSubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresTrailReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionAresSubmitResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionAresTrailResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionHisQueryResp;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.collectionchannel.application.service.deduct.DeductStrategy;
import cn.caijiajia.collectionchannel.application.util.ExceptionUtil;
import cn.caijiajia.collectionchannel.application.util.INameConvertEnumUtils;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductResponseCode;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductType;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductWay;
import cn.caijiajia.collectionchannel.dto.req.deduct.*;
import cn.caijiajia.collectionchannel.dto.resp.deduct.*;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordDetailVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordListVO;
import cn.caijiajia.collectionchannel.infrastructure.constant.BaseConstants;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.enums.CommonFlag;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.SocketTimeoutException;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 扣款
 *
 * @author shijianpeng
 */
@Service
public class ShuHeDeductStrategy extends DeductStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private ShuHeDeductApiProxy shuHeDeductApiProxy;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SHU_HE;
    }

    @Override
    public DeductSingleManualFrontDataResp getDeductManualSingleFrontData(DeductSingleManualFrontDataReq req) {
        String uid = req.getUid();
        String caseNumber = req.getCaseNumber();
        // 检查扣款次数
        Integer deductNumberLimit = req.getDeductNumberLimit();
        // 获取并校验客户剩余扣款次数
        int deductLimitLeftCount = this.getAndCheckDeductCount(deductNumberLimit, caseNumber);
        // 发起试算
        DeductSingleManualFrontDataResp resp = DeductSingleManualFrontDataResp.success(new DeductSingleManualFrontDataResp());
        ManualDeductionAresTrailReq manualDeductionAresTrailReq = new ManualDeductionAresTrailReq();
        manualDeductionAresTrailReq.setUid(uid);
        manualDeductionAresTrailReq.setOperator(req.getOSystemUserName());
        // 扣款类型转化，并设置默认值
        DeductTagEnum deductTagEnum = this.transformDeductType(req.getDeductType());
        manualDeductionAresTrailReq.setDeductTagEnum(Optional.ofNullable(deductTagEnum).orElse(DeductTagEnum.O));
        ManualDeductionAresTrailResp manualDeductionAresTrailResp = shuHeDeductApiProxy.manualDeductAresTrail(manualDeductionAresTrailReq);
        // 组装返回
        if (manualDeductionAresTrailResp == null) {
            return resp;
        }
        resp.setOrderDeductAmountMin(BigDecimalUtils.transformRmb(manualDeductionAresTrailResp.getMinOrderAmount()));
        resp.setOrderDeductAmountMax(BigDecimalUtils.transformRmb(manualDeductionAresTrailResp.getMaxOrderAmount()));
        resp.setBillDeductAmountMin(BigDecimalUtils.transformRmb(manualDeductionAresTrailResp.getMinBillAmount()));
        resp.setBillDeductAmountMax(BigDecimalUtils.transformRmb(manualDeductionAresTrailResp.getMaxBillAmount()));
        resp.setDeductLimitLeftCount(deductLimitLeftCount);
        return resp;
    }

    @Override
    public DeductSingleManualTrialResp deductTrialBySingleManual(DeductSingleManualTrialReq req) {
        return null;
    }

    @Override
    public DeductSingleManualResp deductBySingleManual(DeductSingleManualReq req) {
        Integer deductNumberLimit = req.getDeductNumberLimit();
        String uid = req.getUid();
        String caseNumber = req.getCaseNumber();
        // 获取并校验客户剩余扣款次数
        this.getAndCheckDeductCount(deductNumberLimit, caseNumber);
        // 发起扣款
        ManualDeductionAresSubmitReq manualDeductionAresSubmitReq = new ManualDeductionAresSubmitReq();
        manualDeductionAresSubmitReq.setUid(uid);
        manualDeductionAresSubmitReq.setOrderAmount(BigDecimalUtils.transformRmb(req.getOrderDeductAmount()));
        manualDeductionAresSubmitReq.setBillAmount(BigDecimalUtils.transformRmb(req.getBillDeductAmount()));
        manualDeductionAresSubmitReq.setOperator(req.getOSystemUserName());
        manualDeductionAresSubmitReq.setExtraOperator(req.getOperatorName());
        manualDeductionAresSubmitReq.setIsRequired(CommonFlag.YES.name().equals(req.getCustomerRequirement()) ?
                CommonFlag.Y.name() : CommonFlag.N.name());
        // 扣款类型转化，并设置默认值
        DeductTagEnum deductTagEnum = this.transformDeductType(req.getDeductType());
        manualDeductionAresSubmitReq.setDeductTagEnum(Optional.ofNullable(deductTagEnum).orElse(DeductTagEnum.O));
        ManualDeductionAresSubmitResp manualDeductionAresSubmitResp;
        try {
            manualDeductionAresSubmitResp = shuHeDeductApiProxy.manualDeductAresSubmit(manualDeductionAresSubmitReq);
        } catch (CjjException | HttpClientException e) {
            if (e.getCause() != null && e.getCause() instanceof SocketTimeoutException) {
                logger.warn("timeout", e);
                return DeductSingleManualResp.success(new DeductSingleManualResp());
            }
            // 处理熔断异常
            ExceptionUtil.dealSentinelException(e);
            throw e;
        }
        // 组装返回
        if (manualDeductionAresSubmitResp == null) {
            logger.info("manualDeductionAresSubmitResp is null,uid:{}", uid);
            return DeductSingleManualResp.resp(new DeductSingleManualResp(),
                    DeductResponseCode.DEDUCT_UNKNOWN_RESULT.getCode(),
                    DeductResponseCode.DEDUCT_UNKNOWN_RESULT.getMsg());
        }
        List<ManualDeductionAresSubmitResp.OrderSubmitDetail> orderSubmitDetails =
                Optional.ofNullable(manualDeductionAresSubmitResp.getOrderSubmitDetails()).orElse(Collections.emptyList());
        boolean isOrderSubmitOneSuc = orderSubmitDetails.stream().anyMatch(ManualDeductionAresSubmitResp.OrderSubmitDetail::isResult);
        List<ManualDeductionAresSubmitResp.BillSubmitDetail> billSubmitDetails =
                Optional.ofNullable(manualDeductionAresSubmitResp.getBillSubmitDetails()).orElse(Collections.emptyList());
        boolean isBillSubmitOneSuc = billSubmitDetails.stream().anyMatch(ManualDeductionAresSubmitResp.BillSubmitDetail::isResult);
        boolean isSuccess = manualDeductionAresSubmitResp.isResult() || isOrderSubmitOneSuc || isBillSubmitOneSuc;
        // 是否扣款成功
        if (isSuccess) {
            return DeductSingleManualResp.success(new DeductSingleManualResp());
        }
        // 获取失败原因
        String errorMsg = this.getSingleManualDeductErrorMsg(manualDeductionAresSubmitResp);
        return DeductSingleManualResp.customMsg(new DeductSingleManualResp(), errorMsg);
    }

    @Override
    public DeductRecordListResp getDeductRecordList(DeductRecordListReq req) {
        DeductRecordListResp resp = DeductRecordListResp.success(new DeductRecordListResp());
        List<String> caseNumbers = req.getCaseNumbers();
        String customerName = req.getCustomerName();
        if (StringUtils.isNotBlank(customerName) && CollectionUtils.isEmpty(caseNumbers)) {
            throw new CjjClientException(DeductResponseCode.CASE_NUMBER_IS_NULL.getCode(),
                    DeductResponseCode.CASE_NUMBER_IS_NULL.getMsg());
        }
        // 组装扣款查询
        ManualDeductionAresHisQueryReq manualDeductionAresHisQueryReq = new ManualDeductionAresHisQueryReq();
        manualDeductionAresHisQueryReq.setCustomerNoList(caseNumbers);
        manualDeductionAresHisQueryReq.setUserName(customerName);
        manualDeductionAresHisQueryReq.setOperatorIdList(req.getOSystemUserNames());
        manualDeductionAresHisQueryReq.setExtraOperatorList(req.getOperatorNames());
        manualDeductionAresHisQueryReq.setDeductType(req.getDeductWay());
        manualDeductionAresHisQueryReq.setDeductDateStart(req.getDeductDateStart());
        manualDeductionAresHisQueryReq.setDeductDateEnd(req.getDeductDateEnd());
        manualDeductionAresHisQueryReq.setCurrentPage(req.getPageNum());
        manualDeductionAresHisQueryReq.setPageSize(req.getPageSize());
        ManualDeductionHisQueryResp manualDeductionHisQueryResp;
        manualDeductionHisQueryResp = shuHeDeductApiProxy.manualDeductAresHistory(manualDeductionAresHisQueryReq);
        if (manualDeductionHisQueryResp == null) {
            resp.initEmptyPage();
            return resp;
        }
        resp.setTotal(manualDeductionHisQueryResp.getTotalCount());
        resp.setPageNum(req.getPageNum());
        resp.setPageSize(req.getPageSize());
        resp.setData(this.assembleDeductRecordListVO(manualDeductionHisQueryResp.getManualDeductionQueryBoList()));
        resp.calculateTotalPage();
        return resp;
    }

    @Override
    public DeductResultResp getDeductResult(DeductResultReq req) {
        return null;
    }

    /**
     * 获取并校验客户剩余扣款次数
     *
     * @param deductNumberLimit 扣款次数限制
     * @param caseNumber        客户号
     * @return int 客户剩余扣款次数
     */
    private int getAndCheckDeductCount(Integer deductNumberLimit, String caseNumber) {
        // 检查扣款次数
        if (deductNumberLimit == null) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_NUMBER_LIMIT.getCode(), DeductResponseCode.DEDUCT_NUMBER_LIMIT.getMsg());
        }
        // 客户当日扣款次数
        Date today = new Date();
        ManualDeductionAresHisQueryReq manualDeductionAresHisQueryReq = new ManualDeductionAresHisQueryReq();
        manualDeductionAresHisQueryReq.setCustomerNoList(Collections.singletonList(caseNumber));
        manualDeductionAresHisQueryReq.setDeductType(DeductWay.MANUAL_DEDUCT.name());
        manualDeductionAresHisQueryReq.setDeductDateStart(DateUtils.getTimeAtStartOfDay(today));
        manualDeductionAresHisQueryReq.setDeductDateEnd(DateUtils.getTimeAtEndOfDay(today));
        manualDeductionAresHisQueryReq.setCurrentPage(1);
        manualDeductionAresHisQueryReq.setPageSize(Integer.MAX_VALUE);
        // 查询列表
        ManualDeductionHisQueryResp manualDeductionHisQueryResp = shuHeDeductApiProxy.manualDeductAresHistory(manualDeductionAresHisQueryReq);
        int deductNum = 0;
        if (manualDeductionHisQueryResp != null) {
            // 明细
            List<ManualDeductionHisQueryResp.ManualDeductionQueryBo> manualDeductionQueryBoList = manualDeductionHisQueryResp.getManualDeductionQueryBoList();
            if (CollectionUtils.isNotEmpty(manualDeductionQueryBoList)) {
                // 金额为0的认为扣款失败，累计次数
                deductNum = (int) manualDeductionQueryBoList.stream()
                        .filter(manualDeductionQueryBo -> manualDeductionQueryBo.getDeductSucessAmt() == null || manualDeductionQueryBo.getDeductSucessAmt() == 0)
                        .count();
            }
        }
        // 客户剩余扣款次数
        int deductLimitLeftCount = Math.max(deductNumberLimit - deductNum, 0);
        if (deductLimitLeftCount == 0) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_NUMBER_LIMIT.getCode(), DeductResponseCode.DEDUCT_NUMBER_LIMIT.getMsg());
        }
        return deductLimitLeftCount;
    }

    /**
     * 组装扣款记录
     *
     * @param manualDeductionQueryBoList manualDeductionQueryBoList
     * @return List<DeductRecordListVO>
     */
    private List<DeductRecordListVO> assembleDeductRecordListVO(List<ManualDeductionHisQueryResp.ManualDeductionQueryBo> manualDeductionQueryBoList) {
        return manualDeductionQueryBoList.stream().map(manualDeductionQueryBo -> {
            DeductRecordListVO deductRecordListVO = new DeductRecordListVO();
            List<ManualDeductionHisQueryResp.OrderInfo> orderInfoList = manualDeductionQueryBo.getOrderInfoList();
            if (CollectionUtils.isNotEmpty(orderInfoList)) {
                ManualDeductionHisQueryResp.OrderInfo orderInfo = orderInfoList.get(0);
                deductRecordListVO.setDeductDate(orderInfo.getCreatedAt());
            }
            deductRecordListVO.setCaseNumber(manualDeductionQueryBo.getCustomerNo());
            deductRecordListVO.setCustomerName(manualDeductionQueryBo.getUserName());
            deductRecordListVO.setDeductExpectedAmount(BigDecimalUtils.transformRmb(manualDeductionQueryBo.getDeductAmount()));
            deductRecordListVO.setDeductSuccessAmount(BigDecimalUtils.transformRmb(manualDeductionQueryBo.getDeductSucessAmt()));
            deductRecordListVO.setDeductWay(manualDeductionQueryBo.getDeductType());
            deductRecordListVO.setOperatorName(manualDeductionQueryBo.getExtraOperator());
            deductRecordListVO.setDetails(this.assembleDeductDetails(manualDeductionQueryBo.getOrderInfoList()));
            return deductRecordListVO;
        }).collect(Collectors.toList());
    }

    /**
     * 组装扣款明细
     *
     * @param orderInfoList orderInfoList
     * @return List<DeductRecordVO>
     */
    private List<DeductRecordDetailVO> assembleDeductDetails(List<ManualDeductionHisQueryResp.OrderInfo> orderInfoList) {
        if (CollectionUtils.isEmpty(orderInfoList)) {
            return Collections.emptyList();
        }
        return orderInfoList.stream()
                .map(orderInfo -> {
                    DeductRecordDetailVO deductRecordVO = new DeductRecordDetailVO();
                    deductRecordVO.setDeductNo(orderInfo.getBizSerial());
                    deductRecordVO.setLoanNo(orderInfo.getOrderNo());
                    deductRecordVO.setAssetBank(orderInfo.getBankName());
                    deductRecordVO.setCardNo(orderInfo.getDeductCardNo());
                    deductRecordVO.setBank(orderInfo.getDeductCardBank());
                    deductRecordVO.setChannel(orderInfo.getDeductChannel());
                    deductRecordVO.setDeductExpectedAmount(BigDecimalUtils.transformRmb(orderInfo.getDeductAmount()));
                    deductRecordVO.setDeductSuccessAmount(BigDecimalUtils.transformRmb(orderInfo.getDeductSuccessAmt()));
                    deductRecordVO.setBookedTime(orderInfo.getIncomeDate());
                    deductRecordVO.setDeductTime(orderInfo.getCreatedAt());
                    deductRecordVO.setDeductStatus(orderInfo.getStatus());
                    return deductRecordVO;
                }).collect(Collectors.toList());
    }

    /**
     * 获取扣款错误信息
     *
     * @param manualDeductionAresSubmitResp manualDeductionAresSubmitResp
     * @return String
     */
    private String getSingleManualDeductErrorMsg(ManualDeductionAresSubmitResp manualDeductionAresSubmitResp) {
        StringBuilder stringBuilder = new StringBuilder();
        List<ManualDeductionAresSubmitResp.OrderSubmitDetail> orderSubmitDetails = manualDeductionAresSubmitResp.getOrderSubmitDetails();
        if (CollectionUtils.isNotEmpty(orderSubmitDetails)) {
            String orderErrorMsg = orderSubmitDetails.stream()
                    .filter(orderSubmitDetail -> !orderSubmitDetail.isResult())
                    .map(orderSubmitDetail -> {
                        String orderNo = Optional.ofNullable(orderSubmitDetail.getOrderNo()).orElse(StringUtils.EMPTY);
                        String msg = Optional.ofNullable(orderSubmitDetail.getMsg()).orElse(StringUtils.EMPTY);
                        if (msg.contains(orderNo)) {
                            return msg;
                        }
                        return orderNo.concat(BaseConstants.COLON_CN).concat(msg);
                    })
                    .collect(Collectors.joining(BaseConstants.COMMA_CN));
            stringBuilder.append(orderErrorMsg);
        }
        List<ManualDeductionAresSubmitResp.BillSubmitDetail> billSubmitDetails = manualDeductionAresSubmitResp.getBillSubmitDetails();
        if (CollectionUtils.isNotEmpty(billSubmitDetails)) {
            String billErrorMsg = billSubmitDetails.stream()
                    .filter(billSubmitDetail -> !billSubmitDetail.isResult())
                    .map(billSubmitDetail -> {
                        String stmtNo = Optional.ofNullable(billSubmitDetail.getStmtNo()).orElse(StringUtils.EMPTY);
                        String msg = Optional.ofNullable(billSubmitDetail.getMsg()).orElse(StringUtils.EMPTY);
                        if (msg.contains(stmtNo)) {
                            return msg;
                        }
                        return stmtNo.concat(BaseConstants.COLON_CN).concat(msg);
                    })
                    .collect(Collectors.joining(BaseConstants.COMMA_CN));
            stringBuilder.append(billErrorMsg);
        }
        return stringBuilder.toString();
    }

    /**
     * 转化扣款类型
     *
     * @param deductTypeStr 统一扣款类型
     * @return DeductTagEnum 渠道方扣款类型
     */
    private DeductTagEnum transformDeductType(String deductTypeStr) {
        DeductType deductType = INameConvertEnumUtils.convertToEnum(DeductType.class, deductTypeStr);
        if (deductType == null) {
            return null;
        }
        switch (deductType) {
            case OVERDUE_DEDUCT:
                return DeductTagEnum.O;
            case PAID_OFF_DEDUCT:
                return DeductTagEnum.A;
            default:
                throw new CjjClientException(DeductResponseCode.LOAN_UN_SUPPORT_EMPTY.getCode(),
                        DeductResponseCode.LOAN_UN_SUPPORT_EMPTY.getMsg());
        }
    }
}

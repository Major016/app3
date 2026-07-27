package cn.caijiajia.collectionchannel.application.service.deduct.zhongxin;

import cn.caijiajia.collectionchannel.application.converter.DeductRecordConverter;
import cn.caijiajia.collectionchannel.application.converter.SingleManualDeductConverter;
import cn.caijiajia.collectionchannel.application.service.deduct.DeductStrategy;
import cn.caijiajia.collectionchannel.application.util.ZhongxinUtil;
import cn.caijiajia.collectionchannel.domain.deduct.DeductRecordList;
import cn.caijiajia.collectionchannel.domain.deduct.DeductRecordListQuery;
import cn.caijiajia.collectionchannel.domain.deduct.SingleManualDeduct;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductResponseCode;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductStatus;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductType;
import cn.caijiajia.collectionchannel.dto.req.deduct.*;
import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.resp.deduct.*;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductCardVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductLoanVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordDetailVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordListVO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantCaseExtInfoDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantDeductApplyDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantDeductApplyRecordDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.enums.CommonFlag;
import cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin.CardDefault;
import cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin.OrderStatus;
import cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin.ZhongxinRespCode;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantDeductApplyExample;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantDeductApplyRecord;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.guaranteefront.common.dto.LoanInfoDto;
import cn.caijiajia.guaranteefront.common.dto.card.Card;
import cn.caijiajia.guaranteefront.common.dto.repay.RepayDetail;
import cn.caijiajia.guaranteefront.common.dto.repay.RepayResult;
import cn.caijiajia.guaranteefront.common.dto.repay.TrialInfo;
import cn.caijiajia.guaranteefront.common.enums.RepayStatusEnum;
import cn.caijiajia.guaranteefront.common.enums.RepayTypeEnum;
import cn.caijiajia.guaranteefront.common.req.QueryLoanInfoReq;
import cn.caijiajia.guaranteefront.common.req.RepayTrialReq;
import cn.caijiajia.guaranteefront.common.req.WithholdReq;
import cn.caijiajia.guaranteefront.common.resp.GuaranteeFrontCommonResp;
import cn.caijiajia.guaranteefront.common.resp.QueryLoanInfoResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 中信扣款
 *
 * @author shijianpeng
 */
@Service
public class ZhongxinDeductStrategy extends DeductStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private ZhongxinApiProxy zhongxinApiProxy;
    @Resource
    private DeductRecordConverter deductRecordConverter;
    @Resource
    private SingleManualDeductConverter singleManualDeductConverter;
    @Resource
    private ZhongxinDeductService zhongxinDeductService;
    @Resource
    private TenantPersonalDAO tenantPersonalDAO;
    @Resource
    private TenantCaseExtInfoDAO tenantCaseExtInfoDAO;
    @Resource
    private TenantDeductApplyDAO tenantDeductApplyDAO;
    @Resource
    private TenantDeductApplyRecordDAO tenantDeductApplyRecordDAO;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.ZHONG_XIN;
    }

    @Override
    public DeductSingleManualFrontDataResp getDeductManualSingleFrontData(DeductSingleManualFrontDataReq req) {
        String uid = req.getUid();
        List<DeductLoanReq> loans = req.getLoans();
        if (CollectionUtils.isEmpty(loans)) {
            throw new CjjClientException(DeductResponseCode.LOAN_IS_EMPTY.getCode(), DeductResponseCode.LOAN_IS_EMPTY.getMsg());
        }
        // 扣款次数限制
        Integer deductNumberLimit = req.getDeductNumberLimit();
        String tenantCode = req.getTenantCode();
        // 客户剩余扣款次数
        int deductLimitLeftCount = this.getAndCheckDeductCount(deductNumberLimit, uid, tenantCode);
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(req.getTenantCode(), uid);
        if (StringUtils.isBlank(channelCustNo)) {
            logger.info("channelCustNo is blank,uid:{}", uid);
            throw new CjjClientException(BaseResp.ResponseCode.CHANNEL_CUST_NO_ERROR.getCode(), BaseResp.ResponseCode.CHANNEL_CUST_NO_ERROR.getMsg());
        }
        String partnerOrg = super.getPartnerOrg();
        CompletableFuture<List<DeductLoanVO>> loanVoListCompletableFuture = CompletableFuture.supplyAsync(() -> this.getDeductLoanTrialForFrontData(partnerOrg, channelCustNo, req));
        CompletableFuture<List<DeductCardVO>> cardVoListCompletableFuture = CompletableFuture.supplyAsync(() -> this.getDeductCards(partnerOrg, channelCustNo));
        List<DeductLoanVO> loanVOList = null;
        List<DeductCardVO> cardVOList = null;
        try {
            loanVOList = loanVoListCompletableFuture.get();
            cardVOList = cardVoListCompletableFuture.get();
        } catch (Exception e) {
            if (e.getCause() instanceof CjjException) {
                CjjException cjjException = (CjjException) e.getCause();
                throw new CjjClientException(cjjException.getCode(), cjjException.getMessage(), cjjException.getDeveloperMessage());
            }
            if (e.getCause() instanceof HttpClientException) {
                ErrorResponse errorResponse = ((HttpClientException) e.getCause()).getErrorResponse();
                if (errorResponse != null) {
                    throw new CjjClientException(errorResponse.getCode(), errorResponse.getMessage(), errorResponse.getDeveloperMessage());
                }
            }
            logger.error("error", e);
        }
        if (CollectionUtils.isEmpty(loanVOList)) {
            throw new CjjClientException(DeductResponseCode.LOAN_IS_EMPTY.getCode(), DeductResponseCode.LOAN_IS_EMPTY.getMsg());
        }
        if (CollectionUtils.isEmpty(cardVOList)) {
            throw new CjjClientException(DeductResponseCode.CARD_IS_EMPTY.getCode(), DeductResponseCode.CARD_IS_EMPTY.getMsg());
        }
        // 组装
        DeductSingleManualFrontDataResp resp = DeductSingleManualFrontDataResp.success(new DeductSingleManualFrontDataResp());
        resp.setExternalCaseNumber(channelCustNo);
        resp.setLoans(loanVOList);
        resp.setCards(cardVOList);
        resp.setDeductLimitLeftCount(deductLimitLeftCount);
        return resp;
    }

    @Override
    public DeductSingleManualTrialResp deductTrialBySingleManual(DeductSingleManualTrialReq req) {
        List<DeductLoanReq> loans = req.getLoans();
        if (CollectionUtils.isEmpty(loans)) {
            throw new CjjClientException(DeductResponseCode.LOAN_IS_NULL.getCode(), DeductResponseCode.LOAN_IS_NULL.getMsg());
        }
        String uid = req.getUid();
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(req.getTenantCode(), uid);
        if (StringUtils.isBlank(channelCustNo)) {
            throw new CjjClientException(BaseResp.ResponseCode.CHANNEL_CUST_NO_ERROR.getCode(), BaseResp.ResponseCode.CHANNEL_CUST_NO_ERROR.getMsg());
        }
        String partnerOrg = super.getPartnerOrg();
        List<DeductLoanVO> loanVOList = this.getDeductLoanTrial(partnerOrg, channelCustNo, req);
        DeductSingleManualTrialResp deductSingleManualTrialResp = DeductSingleManualTrialResp.success(new DeductSingleManualTrialResp());
        deductSingleManualTrialResp.setLoans(loanVOList);
        return deductSingleManualTrialResp;
    }

    @Override
    public DeductSingleManualResp deductBySingleManual(DeductSingleManualReq req) {
        this.checkBeforeDeductBySingleManual(req);
        SingleManualDeduct singleManualDeduct = this.buildSingleManualDeduct(req);
        zhongxinDeductService.addDeductApplyRecord(singleManualDeduct);
        GuaranteeFrontCommonResp<RepayResult> resp = this.deductBySingleManual(req, singleManualDeduct);
        this.updateDeductApplyRecord(resp, singleManualDeduct.getDeductNo());
        return DeductSingleManualResp.success(new DeductSingleManualResp());
    }

    @Override
    public DeductRecordListResp getDeductRecordList(DeductRecordListReq req) {
        DeductRecordListResp deductRecordListResp = DeductRecordListResp.success(new DeductRecordListResp());
        Integer pageNum = req.getPageNum();
        Integer pageSize = req.getPageSize();
        DeductRecordListQuery deductListQuery = deductRecordConverter.as(req);
        try (Page<DeductRecordList> pageInfo = PageHelper.startPage(pageNum, pageSize)) {
            List<DeductRecordList> lists = tenantDeductApplyDAO.selectDeductList(deductListQuery);
            deductRecordListResp.setTotal(pageInfo.getTotal());
            deductRecordListResp.setTotalPage(pageInfo.getPages());
            deductRecordListResp.setPageNum(pageInfo.getPageNum());
            deductRecordListResp.setPageSize(pageInfo.getPageSize());
            deductRecordListResp.setData(CollectionUtils.isEmpty(lists) ? Collections.emptyList() : this.getDeductApplyList(lists));
            return deductRecordListResp;
        } catch (Exception e) {
            logger.error("error", e);
            deductRecordListResp.initEmptyPage();
            return deductRecordListResp;
        }
    }

    @Override
    public DeductResultResp getDeductResult(DeductResultReq req) {
        String deductNo = req.getDeductNo();
        List<TenantDeductApplyRecord> tenantDeductApplyRecordList = tenantDeductApplyRecordDAO.selectByDeductNo(deductNo);
        if (CollectionUtils.isEmpty(tenantDeductApplyRecordList)) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_NO_NOT_EXIST.getCode(), DeductResponseCode.DEDUCT_NO_NOT_EXIST.getMsg());
        }
        TenantDeductApplyRecord tenantDeductApplyRecord = tenantDeductApplyRecordList.get(0);
        DeductRecordDetailVO deductRecordDetailVO = new DeductRecordDetailVO();
        deductRecordDetailVO.setDeductNo(tenantDeductApplyRecord.getDeductNo());
        deductRecordDetailVO.setLoanNo(tenantDeductApplyRecord.getLoanNo());
        DeductResultResp deductResultResp = DeductResultResp.success(new DeductResultResp());
        deductResultResp.setDetails(Collections.singletonList(deductRecordDetailVO));
        String loanNo = tenantDeductApplyRecord.getLoanNo();
        GuaranteeFrontCommonResp<RepayResult> resp = zhongxinApiProxy.statusQry(ZhongxinUtil.getBizSerial(), super.getPartnerOrg(), deductNo, loanNo);
        if (resp == null) {
            return deductResultResp;
        }
        Integer respCode = resp.getRespCode();
        String respMsg = resp.getRespMsg();
        if (ZhongxinRespCode.DEDUCT_NOT_EXISTS.getCode().equals(respCode)) {
            deductRecordDetailVO.setDeductStatus(DeductStatus.FAILURE.name());
            deductRecordDetailVO.setDeductResult(respMsg);
            return deductResultResp;
        }
        RepayResult result = resp.getData();
        if (result == null) {
            return deductResultResp;
        }
        RepayStatusEnum status = result.getStatus();
        String msg = StringUtils.isBlank(result.getMsg()) ? respMsg : result.getMsg();
        Integer repayedAmt = result.getRepayedAmt();
        deductRecordDetailVO.setDeductStatus(this.transformDeductStatus(status));
        deductRecordDetailVO.setDeductResult(msg);
        deductRecordDetailVO.setDeductSuccessAmount(BigDecimalUtils.transformRmb(repayedAmt));
        deductResultResp.setDeductSuccessAmount(BigDecimalUtils.transformRmb(repayedAmt));
        return deductResultResp;
    }

    /**
     * 构建人工扣款所需参数
     *
     * @param req req
     * @return SingleManualDeduct
     */
    private SingleManualDeduct buildSingleManualDeduct(DeductSingleManualReq req) {
        String uid = req.getUid();
        String cardId = req.getCardId();
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(req.getTenantCode(), uid);
        if (StringUtils.isBlank(channelCustNo)) {
            throw new CjjClientException(BaseResp.ResponseCode.CHANNEL_CUST_NO_ERROR.getCode(), BaseResp.ResponseCode.CHANNEL_CUST_NO_ERROR.getMsg());
        }
        String partnerOrg = super.getPartnerOrg();
        CompletableFuture<List<DeductLoanVO>> deductLoanVoFuture = CompletableFuture.supplyAsync(() -> this.getDeductLoanTrial(partnerOrg, channelCustNo, req));
        CompletableFuture<Card> cardCompletableFuture = CompletableFuture.supplyAsync(() -> this.getDeductCardByCardId(partnerOrg, channelCustNo, cardId));
        SingleManualDeduct singleManualDeduct = singleManualDeductConverter.of(req);
        singleManualDeduct.setDeductNo(ZhongxinUtil.getDeductNo());
        singleManualDeduct.setChannelCustNo(channelCustNo);
        List<DeductLoanVO> loanVOList = null;
        try {
            CompletableFuture.allOf(deductLoanVoFuture, cardCompletableFuture).join();
            Optional.ofNullable(cardCompletableFuture.get())
                    .ifPresent(card -> {
                        singleManualDeduct.setCardNo(card.getCardNo());
                        singleManualDeduct.setBankName(card.getBankName());
                    });
            loanVOList = deductLoanVoFuture.get();
        } catch (Exception e) {
            if (e.getCause() instanceof CjjException) {
                CjjException cjjException = (CjjException) e.getCause();
                throw new CjjClientException(cjjException.getCode(), cjjException.getMessage(), cjjException.getDeveloperMessage());
            }
            if (e.getCause() instanceof HttpClientException) {
                ErrorResponse errorResponse = ((HttpClientException) e.getCause()).getErrorResponse();
                if (errorResponse != null) {
                    throw new CjjClientException(errorResponse.getCode(), errorResponse.getMessage(), errorResponse.getDeveloperMessage());
                }
            }
            logger.error("error", e);
        }
        if (CollectionUtils.isEmpty(loanVOList)) {
            throw new CjjClientException(DeductResponseCode.LOAN_UN_SUPPORT_EMPTY.getCode(), DeductResponseCode.LOAN_UN_SUPPORT_EMPTY.getMsg());
        }
        DeductLoanReq deductLoanReq = req.getLoans().get(0);
        DeductLoanVO deductLoanVO = loanVOList.get(0);
        singleManualDeduct.setIsPartDeduct(this.isPartDeduct(deductLoanReq, deductLoanVO));
        singleManualDeduct.setDeductType(deductLoanVO.getDeductType());
        return singleManualDeduct;
    }

    /**
     * 获取中信扣款银行卡
     *
     * @param partnerOrg    商户
     * @param channelCustNo 渠道客户号
     * @return List<DeductCardVO>
     */
    private List<DeductCardVO> getDeductCards(String partnerOrg, String channelCustNo) {
        List<Card> cardList = this.getCards(partnerOrg, channelCustNo);
        if (CollectionUtils.isEmpty(cardList)) {
            return null;
        }
        return cardList.stream().map(card -> {
            DeductCardVO deductCardVO = new DeductCardVO();
            deductCardVO.setCardId(card.getAcctBankId());
            deductCardVO.setCardNo(card.getCardNo());
            deductCardVO.setBankName(card.getBankName());
            deductCardVO.setCardDefault(CardDefault.DEFAULT.getCode().equals(card.getCardDefault()) ? CommonFlag.YES.name() : CommonFlag.NO.name());
            return deductCardVO;
        }).collect(Collectors.toList());
    }

    /**
     * 获取中信扣款银行卡
     *
     * @param partnerOrg    商户
     * @param channelCustNo 渠道客户号
     * @param cardId        cardId
     * @return Card
     */
    private Card getDeductCardByCardId(String partnerOrg, String channelCustNo, String cardId) {
        List<Card> cardList = this.getCards(partnerOrg, channelCustNo);
        if (CollectionUtils.isEmpty(cardList)) {
            throw new CjjClientException(DeductResponseCode.CARD_IS_EMPTY.getCode(), DeductResponseCode.CARD_IS_EMPTY.getMsg());
        }
        return cardList.stream()
                .filter(card -> cardId.equals(card.getAcctBankId()))
                .findFirst()
                .orElseThrow(() -> new CjjClientException(DeductResponseCode.CARD_IS_EMPTY.getCode(), DeductResponseCode.CARD_IS_EMPTY.getMsg()));
    }

    /**
     * 获取中信扣款银行卡
     *
     * @param partnerOrg    商户
     * @param channelCustNo 渠道客户号
     * @return List<Card>
     */
    private List<Card> getCards(String partnerOrg, String channelCustNo) {
        GuaranteeFrontCommonResp<List<Card>> cardResp = zhongxinApiProxy.queryCardList(ZhongxinUtil.getBizSerial(),
                partnerOrg,
                channelCustNo);
        if (cardResp == null) {
            return null;
        }
        List<Card> cardList = cardResp.getData();
        if (CollectionUtils.isEmpty(cardList)) {
            return null;
        }
        return cardList;
    }

    /**
     * 扣款订单试算
     *
     * @param partnerOrg    商户
     * @param channelCustNo 渠道客户号
     * @param req           req
     * @return List<DeductLoanVO>
     */
    private List<DeductLoanVO> getDeductLoanTrialForFrontData(String partnerOrg, String channelCustNo, DeductSingleManualTrialReq req) {
        List<LoanInfoDto> loanInfoDtoList = this.filterCanDeductLoan(partnerOrg, channelCustNo, req);
        if (CollectionUtils.isEmpty(loanInfoDtoList)) {
            return null;
        }
        LoanInfoDto firstLoanInfoDto = loanInfoDtoList.get(0);
        loanInfoDtoList.remove(firstLoanInfoDto);
        List<DeductLoanVO> loanVOList = loanInfoDtoList.stream().map(loanInfoDto -> {
            DeductLoanVO deductLoanVO = new DeductLoanVO();
            deductLoanVO.setLoanNo(loanInfoDto.getOrderNo());
            deductLoanVO.setDeductType(this.transformOrderStatus2DeductType(loanInfoDto.getOrderStatus()));
            return deductLoanVO;
        }).collect(Collectors.toList());
        DeductLoanVO firstDeductLoanVO = this.tryTrial(partnerOrg, req, firstLoanInfoDto);
        loanVOList.add(firstDeductLoanVO);
        return loanVOList;
    }

    /**
     * 试算
     *
     * @param partnerOrg       商户
     * @param req              req
     * @param firstLoanInfoDto firstLoanInfoDto
     * @return DeductLoanVO
     */
    private DeductLoanVO tryTrial(String partnerOrg, DeductSingleManualTrialReq req, LoanInfoDto firstLoanInfoDto) {
        String loanNo = firstLoanInfoDto.getOrderNo();
        DeductLoanVO firstDeductLoanVO = new DeductLoanVO();
        firstDeductLoanVO.setLoanNo(loanNo);
        firstDeductLoanVO.setIsDefaultSelect(CommonFlag.YES.name());
        firstDeductLoanVO.setDeductType(this.transformOrderStatus2DeductType(firstLoanInfoDto.getOrderStatus()));
        // trail
        RepayTrialReq repayTrialReq = new RepayTrialReq();
        repayTrialReq.setBizSerial(ZhongxinUtil.getBizSerial());
        repayTrialReq.setRequestDate(new Date());
        repayTrialReq.setPartnerOrg(partnerOrg);
        repayTrialReq.setLoanNo(loanNo);
        repayTrialReq.setRepayDate(req.getDeductDate());
        repayTrialReq.setRepayType(this.transformOrderStatus2RepayType(firstLoanInfoDto.getOrderStatus()));
        repayTrialReq.setPeriod(firstLoanInfoDto.getTotalStage());
        GuaranteeFrontCommonResp<TrialInfo> trialResp = null;
        try {
            trialResp = zhongxinApiProxy.repayTrial(repayTrialReq);
        } catch (CjjException | HttpClientException e) {
            logger.info("fail", e);
        } catch (Exception e) {
            logger.error("error", e);
        }
        if (trialResp == null) {
            return firstDeductLoanVO;
        }
        TrialInfo trialInfo = trialResp.getData();
        if (trialInfo == null) {
            return firstDeductLoanVO;
        }
        Integer repayTotalAmt = trialInfo.getRepayTotalAmt();
        Integer repayMinAmt = trialInfo.getRepayMinAmt();
        if (repayTotalAmt == null || repayMinAmt == null) {
            return firstDeductLoanVO;
        }
        if (repayTotalAmt.compareTo(repayMinAmt) < 0) {
            return firstDeductLoanVO;
        }
        firstDeductLoanVO.setOrderDeductAmountMin(BigDecimalUtils.transformRmb(repayMinAmt));
        firstDeductLoanVO.setOrderDeductAmountMax(BigDecimalUtils.transformRmb(repayTotalAmt));
        return firstDeductLoanVO;
    }

    /**
     * 扣款订单试算
     *
     * @param partnerOrg    商户
     * @param channelCustNo 渠道客户号
     * @param req           req
     * @return List<DeductLoanVO>
     */
    private List<DeductLoanVO> getDeductLoanTrial(String partnerOrg, String channelCustNo, DeductSingleManualTrialReq req) {
        List<LoanInfoDto> loanInfoDtoList = this.filterCanDeductLoan(partnerOrg, channelCustNo, req);
        if (CollectionUtils.isEmpty(loanInfoDtoList)) {
            throw new CjjClientException(DeductResponseCode.LOAN_UN_SUPPORT_EMPTY.getCode(), DeductResponseCode.LOAN_UN_SUPPORT_EMPTY.getMsg());
        }
        LoanInfoDto firstLoanInfoDto = loanInfoDtoList.get(0);
        loanInfoDtoList.remove(firstLoanInfoDto);
        DeductLoanVO firstDeductLoanVO = this.trial(partnerOrg, req, firstLoanInfoDto);
        List<DeductLoanVO> loanVOList = loanInfoDtoList.stream().map(item -> {
            DeductLoanVO deductLoanVO = new DeductLoanVO();
            deductLoanVO.setLoanNo(item.getOrderNo());
            deductLoanVO.setDeductType(this.transformOrderStatus2DeductType(item.getOrderStatus()));
            return deductLoanVO;
        }).collect(Collectors.toList());
        loanVOList.add(firstDeductLoanVO);
        return loanVOList;
    }

    /**
     * 试算
     *
     * @param partnerOrg       商户
     * @param req              req
     * @param firstLoanInfoDto firstLoanInfoDto
     * @return DeductLoanVO
     */
    private DeductLoanVO trial(String partnerOrg, DeductSingleManualTrialReq req, LoanInfoDto firstLoanInfoDto) {
        String loanNo = firstLoanInfoDto.getOrderNo();
        // trail
        RepayTrialReq repayTrialReq = new RepayTrialReq();
        repayTrialReq.setBizSerial(ZhongxinUtil.getBizSerial());
        repayTrialReq.setRequestDate(new Date());
        repayTrialReq.setPartnerOrg(partnerOrg);
        repayTrialReq.setLoanNo(loanNo);
        repayTrialReq.setRepayDate(req.getDeductDate());
        repayTrialReq.setRepayType(this.transformOrderStatus2RepayType(firstLoanInfoDto.getOrderStatus()));
        repayTrialReq.setPeriod(firstLoanInfoDto.getTotalStage());
        GuaranteeFrontCommonResp<TrialInfo> trialResp = zhongxinApiProxy.repayTrial(repayTrialReq);
        if (trialResp == null) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_TRIAL_ERROR.getCode(), DeductResponseCode.DEDUCT_TRIAL_ERROR.getMsg());
        }
        TrialInfo trialInfo = trialResp.getData();
        if (trialInfo == null) {
            String respMsg = trialResp.getRespMsg();
            throw new CjjClientException(DeductResponseCode.DEDUCT_TRIAL_ERROR.getCode(), StringUtils.isBlank(respMsg) ? DeductResponseCode.DEDUCT_TRIAL_ERROR.getMsg() : respMsg);
        }
        Integer repayTotalAmt = trialInfo.getRepayTotalAmt();
        Integer repayMinAmt = trialInfo.getRepayMinAmt();
        if (repayTotalAmt == null || repayMinAmt == null) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_TRIAL_ERROR.getCode(), DeductResponseCode.DEDUCT_TRIAL_ERROR.getMsg());
        }
        if (repayTotalAmt.compareTo(repayMinAmt) < 0) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_TRIAL_ERROR.getCode(), DeductResponseCode.DEDUCT_TRIAL_ERROR.getMsg());
        }
        DeductLoanVO firstDeductLoanVO = new DeductLoanVO();
        firstDeductLoanVO.setLoanNo(loanNo);
        firstDeductLoanVO.setOrderDeductAmountMin(BigDecimalUtils.transformRmb(repayMinAmt));
        firstDeductLoanVO.setOrderDeductAmountMax(BigDecimalUtils.transformRmb(repayTotalAmt));
        firstDeductLoanVO.setIsDefaultSelect(CommonFlag.YES.name());
        firstDeductLoanVO.setDeductType(this.transformOrderStatus2DeductType(firstLoanInfoDto.getOrderStatus()));
        return firstDeductLoanVO;
    }

    /**
     * 组装扣款申请记录
     *
     * @param deductRecordLists deductRecordLists
     * @return List<DeductRecordListVO>
     */
    private List<DeductRecordListVO> getDeductApplyList(List<DeductRecordList> deductRecordLists) {
        List<String> deductNos = deductRecordLists.stream().map(DeductRecordList::getDeductNo).collect(Collectors.toList());
        List<TenantDeductApplyRecord> allTenantDeductApplyRecordList = tenantDeductApplyRecordDAO.selectByDeductNos(deductNos);
        Map<String, List<TenantDeductApplyRecord>> tenantDeductApplyRecordListMap = Optional.ofNullable(allTenantDeductApplyRecordList)
                .orElse(Collections.emptyList())
                .stream()
                .collect(Collectors.groupingBy(TenantDeductApplyRecord::getDeductNo));
        return deductRecordLists
                .stream()
                .map(deductRecordList -> {
                    DeductRecordListVO deductRecordListVO = deductRecordConverter.of(deductRecordList);
                    deductRecordListVO.setDeductExpectedAmount(BigDecimalUtils.transformPoints2Yuan(deductRecordListVO.getDeductExpectedAmount()));
                    deductRecordListVO.setDeductSuccessAmount(BigDecimalUtils.transformPoints2Yuan(deductRecordListVO.getDeductSuccessAmount()));
                    Optional.ofNullable(tenantDeductApplyRecordListMap.get(deductRecordList.getDeductNo()))
                            .ifPresent(tenantDeductApplyRecordList -> deductRecordListVO.setDetails(this.getDeductApplyRecordList(deductRecordList, tenantDeductApplyRecordList)));
                    return deductRecordListVO;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取扣款申请明细
     *
     * @param deductRecordList            扣款申请
     * @param tenantDeductApplyRecordList 扣款申请明细
     * @return List<DeductRecordDetailVO>
     */
    private List<DeductRecordDetailVO> getDeductApplyRecordList(DeductRecordList deductRecordList, List<TenantDeductApplyRecord> tenantDeductApplyRecordList) {
        if (CollectionUtils.isEmpty(tenantDeductApplyRecordList)) {
            return Collections.emptyList();
        }
        return tenantDeductApplyRecordList
                .stream()
                .map(tenantDeductApplyRecord -> {
                    DeductRecordDetailVO detailVO = deductRecordConverter.of(tenantDeductApplyRecord);
                    detailVO.setDeductTime(deductRecordList.getDeductDate());
                    detailVO.setDeductExpectedAmount(BigDecimalUtils.transformPoints2Yuan(detailVO.getDeductExpectedAmount()));
                    detailVO.setDeductSuccessAmount(BigDecimalUtils.transformPoints2Yuan(detailVO.getDeductSuccessAmount()));
                    return detailVO;
                })
                .collect(Collectors.toList());
    }

    /**
     * 过滤可以进行试算的订单
     *
     * @param partnerOrg    商户
     * @param channelCustNo 渠道客户号
     * @param req           req
     * @return List<LoanInfoDto>
     */
    private List<LoanInfoDto> filterCanDeductLoan(String partnerOrg, String channelCustNo, DeductSingleManualTrialReq req) {
        String uid = req.getUid();
        List<DeductLoanReq> loans = req.getLoans();
        String specialCode = tenantCaseExtInfoDAO.selectSpecialCodeByTenantCodeAndUid(req.getTenantCode(), uid);
        if (StringUtils.isBlank(specialCode)) {
            throw new CjjClientException(BaseResp.ResponseCode.SPECIAL_CODE_ERROR.getCode(), BaseResp.ResponseCode.SPECIAL_CODE_ERROR.getMsg());
        }
        return loans.stream()
                .map(loan -> {
                    QueryLoanInfoReq queryLoanInfoReq = new QueryLoanInfoReq();
                    queryLoanInfoReq.setBizSerial(UUID.randomUUID().toString());
                    queryLoanInfoReq.setRequestDate(new Date());
                    queryLoanInfoReq.setUid(channelCustNo);
                    queryLoanInfoReq.setSpecialChannel(specialCode);
                    queryLoanInfoReq.setPartnerOrg(partnerOrg);
                    queryLoanInfoReq.setOrderNo(loan.getLoanNo());
                    QueryLoanInfoResp queryLoanInfoResp = zhongxinApiProxy.queryLoanInfo(queryLoanInfoReq);
                    if (queryLoanInfoResp == null) {
                        return null;
                    }
                    LoanInfoDto loanInfo = queryLoanInfoResp.getLoanInfo();
                    if (loanInfo == null) {
                        return null;
                    }
                    String orderStatus = loanInfo.getOrderStatus();
                    if (OrderStatus.SETTLEMENT_OF.getCode().equals(orderStatus)) {
                        return null;
                    }
                    return loanInfo;
                }).filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 人工扣款校验
     *
     * @param req req
     */
    private void checkBeforeDeductBySingleManual(DeductSingleManualReq req) {
        List<DeductLoanReq> loans = req.getLoans();
        if (CollectionUtils.isEmpty(loans)) {
            throw new CjjClientException(DeductResponseCode.LOAN_IS_NULL.getCode(), DeductResponseCode.LOAN_IS_NULL.getMsg());
        }
        Optional<DeductLoanReq> deductLoanReqOptional = loans.stream().filter(loan -> loan.getOrderDeductAmount() == null).findFirst();
        if (deductLoanReqOptional.isPresent()) {
            throw new CjjClientException(DeductResponseCode.LOAN_DEDUCT_AMOUNT_IS_NULL.getCode(), DeductResponseCode.LOAN_DEDUCT_AMOUNT_IS_NULL.getMsg());
        }
        String uid = req.getUid();
        Integer deductNumberLimit = req.getDeductNumberLimit();
        String tenantCode = req.getTenantCode();
        // 获取并校验客户剩余扣款次数
        this.getAndCheckDeductCount(deductNumberLimit, uid, tenantCode);
    }

    /**
     * 获取并校验客户剩余扣款次数
     *
     * @param deductNumberLimit 扣款次数限制
     * @param uid               uid
     * @param tenantCode        租户Code
     * @return int 客户剩余扣款次数
     */
    private int getAndCheckDeductCount(Integer deductNumberLimit, String uid, String tenantCode) {
        // 校验扣款次数
        if (null == deductNumberLimit) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_NUMBER_LIMIT.getCode(), DeductResponseCode.DEDUCT_NUMBER_LIMIT.getMsg());
        }
        // 获取扣款记录次数
        int deductNum = this.getDeductCount(uid, tenantCode);
        // 客户剩余扣款次数
        int deductLimitLeftCount = Math.max(deductNumberLimit - deductNum, 0);
        // 校验扣款次数
        if (deductLimitLeftCount == 0) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_NUMBER_LIMIT.getCode(), DeductResponseCode.DEDUCT_NUMBER_LIMIT.getMsg());
        }
        return deductLimitLeftCount;
    }

    /**
     * 获取扣款记录次数
     *
     * @param uid        uid
     * @param tenantCode 租户Code
     * @return int
     */
    private int getDeductCount(String uid, String tenantCode) {
        TenantDeductApplyExample tenantDeductApplyExample = new TenantDeductApplyExample();
        Date date = new Date();
        tenantDeductApplyExample.createCriteria().andUidEqualTo(uid)
                .andDeductDateBetween(DateUtils.getTimeAtStartOfDay(date), DateUtils.getTimeAtEndOfDay(date))
                .andTenantCodeEqualTo(tenantCode);
        return tenantDeductApplyDAO.countByExample(tenantDeductApplyExample);
    }

    /**
     * 人工扣款-提交
     *
     * @param req                req
     * @param singleManualDeduct singleManualDeduct
     * @return GuaranteeFrontCommonResp<RepayResult>
     */
    private GuaranteeFrontCommonResp<RepayResult> deductBySingleManual(DeductSingleManualReq req, SingleManualDeduct singleManualDeduct) {
        Date deductDate = req.getDeductDate();
        String cardId = req.getCardId();
        List<DeductLoanReq> loans = req.getLoans();
        List<RepayDetail> repayDetailList = loans.stream().map(loan -> {
            RepayDetail repayDetail = new RepayDetail();
            repayDetail.setLoanNo(loan.getLoanNo());
            repayDetail.setRepayment(BigDecimalUtils.transformRmb(loan.getOrderDeductAmount()));
            return repayDetail;
        }).collect(Collectors.toList());
        WithholdReq withholdReq = new WithholdReq();
        withholdReq.setBizSerial(ZhongxinUtil.getBizSerial());
        withholdReq.setRequestDate(new Date());
        withholdReq.setPartnerOrg(super.getPartnerOrg());
        withholdReq.setRepaySerial(singleManualDeduct.getDeductNo());
        withholdReq.setAcctBankId(cardId);
        withholdReq.setRepayDate(deductDate);
        withholdReq.setRepayType(this.getRepayTypeForDeduct(singleManualDeduct));
        withholdReq.setTotalRepayment(repayDetailList.stream().mapToInt(RepayDetail::getRepayment).sum());
        withholdReq.setRepayDetailList(repayDetailList);
        return zhongxinApiProxy.repayWithhold(withholdReq);
    }

    /**
     * 是否部分扣款
     *
     * @param deductLoanReq deductLoanReq
     * @param deductLoanVO  deductLoanVO
     * @return boolean
     */
    private boolean isPartDeduct(DeductLoanReq deductLoanReq, DeductLoanVO deductLoanVO) {
        BigDecimal orderDeductAmount = deductLoanReq.getOrderDeductAmount();
        BigDecimal orderDeductAmountMax = deductLoanVO.getOrderDeductAmountMax();
        return orderDeductAmount.compareTo(orderDeductAmountMax) != 0;
    }

    /**
     * 更新扣款申请流水
     *
     * @param resp     resp
     * @param deductNo 扣款流水号
     */
    private void updateDeductApplyRecord(GuaranteeFrontCommonResp<RepayResult> resp, String deductNo) {
        if (resp == null) {
            logger.info("resp is null,deductNo:{}", deductNo);
            return;
        }
        Integer respCode = resp.getRespCode();
        String respMsg = resp.getRespMsg();
        RepayResult result = resp.getData();
        if (result == null) {
            logger.info("result is null,deductNo:{}", deductNo);
            if (HttpStatus.SC_OK != respCode && StringUtils.isNotBlank(respMsg)) {
                zhongxinDeductService.updateDeductApplyFailure(deductNo, respMsg);
                throw new CjjClientException(DeductResponseCode.DEDUCT_ERROR.getCode(), DeductResponseCode.DEDUCT_ERROR.getMsg());
            }
            return;
        }
        RepayStatusEnum status = result.getStatus();
        String deductResult = StringUtils.isBlank(result.getMsg()) ? respMsg : result.getMsg();
        if (RepayStatusEnum.FAIL.equals(status)) {
            zhongxinDeductService.updateDeductApplyFailure(deductNo, deductResult);
            throw new CjjClientException(DeductResponseCode.DEDUCT_ERROR.getCode(), DeductResponseCode.DEDUCT_ERROR.getMsg());
        }
    }

    /**
     * 转化扣款状态
     *
     * @param status status
     * @return String
     */
    private String transformDeductStatus(RepayStatusEnum status) {
        if (RepayStatusEnum.PROCESS.equals(status)) {
            return DeductStatus.PROCESSING.name();
        }
        if (RepayStatusEnum.FAIL.equals(status)) {
            return DeductStatus.FAILURE.name();
        }
        if (RepayStatusEnum.SUCCESS.equals(status)) {
            return DeductStatus.SUCCESS.name();
        }
        return null;
    }

    /**
     * 转化订单状态为扣款类型
     *
     * @param orderStatus 订单状态
     * @return String 扣款类型
     */
    private String transformOrderStatus2DeductType(String orderStatus) {
        if (OrderStatus.OVERDUE.getCode().equals(orderStatus)
                || OrderStatus.CONSUMED.getCode().equals(orderStatus)) {
            return DeductType.OVERDUE_DEDUCT.name();
        }
        if (OrderStatus.OUTSTANDING.getCode().equals(orderStatus)) {
            return DeductType.PAID_OFF_DEDUCT.name();
        }
        return null;
    }

    /**
     * 转化订单状态为还款类型
     *
     * @param orderStatus 订单状态
     * @return String 还款类型
     */
    private RepayTypeEnum transformOrderStatus2RepayType(String orderStatus) {
        if (OrderStatus.OVERDUE.getCode().equals(orderStatus)
                || OrderStatus.CONSUMED.getCode().equals(orderStatus)) {
            return RepayTypeEnum.OVERDUE_REPAY;
        }
        if (OrderStatus.OUTSTANDING.getCode().equals(orderStatus)) {
            return RepayTypeEnum.EARLY_SETTLE;
        }
        throw new CjjClientException(DeductResponseCode.LOAN_UN_SUPPORT_EMPTY.getCode(), DeductResponseCode.LOAN_UN_SUPPORT_EMPTY.getMsg());
    }

    /**
     * 获取还款类型
     *
     * @param singleManualDeduct singleManualDeduct
     * @return RepayTypeEnum
     */
    private RepayTypeEnum getRepayTypeForDeduct(SingleManualDeduct singleManualDeduct) {
        String deductType = singleManualDeduct.getDeductType();
        if (DeductType.OVERDUE_DEDUCT.name().equals(deductType)) {
            return singleManualDeduct.getIsPartDeduct() ? RepayTypeEnum.PART_OVERDUE_REPAY : RepayTypeEnum.OVERDUE_REPAY;
        }
        if (DeductType.PAID_OFF_DEDUCT.name().equals(deductType)) {
            return RepayTypeEnum.EARLY_SETTLE;
        }
        throw new CjjClientException(DeductResponseCode.DEDUCT_ERROR.getCode(), DeductResponseCode.DEDUCT_ERROR.getMsg());
    }

}

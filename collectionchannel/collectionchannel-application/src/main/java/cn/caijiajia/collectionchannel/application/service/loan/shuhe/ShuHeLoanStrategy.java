package cn.caijiajia.collectionchannel.application.service.loan.shuhe;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.collectionchannel.application.converter.LoanStageConverter;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.service.loan.LoanStrategy;
import cn.caijiajia.collectionchannel.application.service.loan.shuhe.feginclient.ChannelCoreFeignClient;
import cn.caijiajia.collectionchannel.application.service.loan.shuhe.feginclient.resp.ChannelInfoResp;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.CollectionFeignClient;
import cn.caijiajia.collectionchannel.application.util.INameConvertEnumUtils;
import cn.caijiajia.collectionchannel.dto.constant.loan.LoanSort;
import cn.caijiajia.collectionchannel.dto.req.loan.*;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanPageResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanStageVO;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO;
import cn.caijiajia.collectionchannel.dto.vo.loan.TagVO;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.dto.OrderTagTypeFilterConfig;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Iterables;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 订单-数禾
 *
 * @author shijianpeng
 */
@Service
@Slf4j
public class ShuHeLoanStrategy extends LoanStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private CollectionFeignClient collectionFeignClient;
    @Resource
    private TnqBillClientV2 tnqBillClientV2;
    @Resource
    private ChannelCoreFeignClient channelCoreFeignClient;
    @Resource
    private LoanStageConverter loanStageConverter;
    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Resource
    private Configs configs;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SHU_HE;
    }

    @Override
    public LoanResp getLoanList(LoanReq loanReq) {
        String uid = loanReq.getUid();
        List<String> loanNoList = loanReq.getLoanNoList();
        Map<String, LoanVO> loanVoMap = new HashMap<>(loanNoList.size());
        CompletableFuture<TnqBillRespFeignV2> tnqBillRespFeignV2Future = CompletableFuture.supplyAsync(() -> this.getTnqBillRespFeignV2(loanNoList));
        CompletableFuture<Map<String, ChannelInfoResp>> channelInfoRespFuture = CompletableFuture.supplyAsync(() -> this.getChannelInfoResp(uid, loanNoList));
        CompletableFuture.allOf(tnqBillRespFeignV2Future, channelInfoRespFuture).join();
        this.assembleTnqBillResp(loanVoMap, tnqBillRespFeignV2Future);
        this.assembleChannelInfoResp(loanVoMap, channelInfoRespFuture);
        LoanResp loanResp = LoanResp.success(new LoanResp());
        loanResp.setLoanVOList(new ArrayList<>(loanVoMap.values()));
        return loanResp;
    }

    @HttpClientApiConfig(key = HttpClientApiKey.GET_LOAN_LIST_PAGE)
    @Override
    public LoanPageResp getLoanListPage(LoanPageReq req) {
        String uid = req.getUid();
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange("T");
        tnqBillReqFeign.setStatuses(Arrays.asList(LoanStatusEnum.N.getLoanStatus(), LoanStatusEnum.O.getLoanStatus(),
                LoanStatusEnum.T.getLoanStatus(), LoanStatusEnum.E.getLoanStatus()));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        LoanPageResp resp = LoanPageResp.success(new LoanPageResp());
        if (tnqBillRespFeignV2 == null) {
            logger.info("tnqBillRespFeignV2 is null");
            return resp;
        }
        List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanList)) {
            logger.info("loanList is empty");
            return resp;
        }
        // sort
        if (LoanSort.overdueStatus.getCode().equals(req.getSortField())) {
            if ("DESC".equalsIgnoreCase(req.getSortOrder())) {
                loanList.sort(Comparator.comparing(LoanInfoNewItemFeignV2::getExceedStatus, Comparator.nullsLast(String::compareTo)).reversed());
            } else {
                loanList.sort(Comparator.comparing(LoanInfoNewItemFeignV2::getExceedStatus, Comparator.nullsLast(String::compareTo)));
            }
        }
        // page
        List<List<LoanInfoNewItemFeignV2>> pageList = IterableUtils.toList(Iterables.partition(loanList, req.getPageSize()));
        Integer pageNum = req.getPageNum();
        if (pageList.size() < pageNum) {
            return resp;
        }
        List<LoanInfoNewItemFeignV2> page = pageList.get(pageNum - 1);
        resp.setData(this.assembleTnqBillResp(uid, page));
        resp.setTotal((long) loanList.size());
        return resp;
    }

    @Override
    public LoanResp getLoanDetailList(LoanDetailReq req) {
        List<String> loanNoList = req.getLoanNoList();
        TnqBillRespFeignV2 tnqBillRespFeignV2 = this.getTnqBillRespFeignV2(loanNoList);
        if (tnqBillRespFeignV2 == null) {
            return null;
        }
        List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanList)) {
            return null;
        }
        LoanResp loanResp = LoanResp.success(new LoanResp());
        List<LoanVO> loanVOList = loanList.stream()
                .map(loan -> {
                    LoanVO loanVO = new LoanVO();
                    loanVO.setLoanNo(loan.getBillNo());
                    loanVO.setOverdueStatus(loan.getExceedStatus());
                    loanVO.setOverdueDays(loan.getOverDueDays());
                    List<LoanTermNewItemFeignV2> termList = loan.getTermList();
                    if (CollectionUtils.isNotEmpty(termList)) {
                        List<LoanStageVO> loanStageVOList = termList.stream()
                                .map(term -> {
                                    LoanStageVO loanStageVO = new LoanStageVO();
                                    loanStageVO.setStageNo(term.getTermNo());
                                    TermStatus termStatus = term.getTermStatus();
                                    if (termStatus != null) {
                                        loanStageVO.setTermStatus(termStatus.name());
                                    }
                                    loanStageVO.setOverDueStatus(term.getExceedStatus());
                                    return loanStageVO;
                                })
                                .collect(Collectors.toList());
                        loanVO.setLoanStageVOList(loanStageVOList);
                    }
                    return loanVO;
                })
                .collect(Collectors.toList());
        loanResp.setLoanVOList(loanVOList);
        return loanResp;
    }

    @Override
    public LoanStageResp getLoanStage(LoanStageReq loanStageReq) {
        LoanStageResp loanStageResp = LoanStageResp.success(new LoanStageResp());
        Optional.ofNullable(collectionFeignClient.getStagePlanLending(loanStageReq.getUid(), loanStageReq.getLoanNo(), null))
                .ifPresent(lendStagePlanVOList -> {
                    List<LoanStageVO> loanStageVOList =
                            loanStageConverter.lendStageVoListToLoanStageVoList(lendStagePlanVOList);
                    loanStageResp.setLoanStageVOList(loanStageVOList);
                });
        return loanStageResp;
    }

    /**
     * 订单
     *
     * @param loanVoMap                loanVoMap
     * @param tnqBillRespFeignV2Future future
     */
    private void assembleTnqBillResp(Map<String, LoanVO> loanVoMap, CompletableFuture<TnqBillRespFeignV2> tnqBillRespFeignV2Future) {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
        try {
            tnqBillRespFeignV2 = tnqBillRespFeignV2Future.get();
        } catch (Exception e) {
            logger.error("error", e);
        }
        if (tnqBillRespFeignV2 == null) {
            logger.info("tnqBillRespFeignV2 is null");
            return;
        }
        List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanList)) {
            logger.info("loanList is empty");
            return;
        }
        loanList.forEach(loan -> {
            String billNo = loan.getBillNo();
            LoanVO loanVO = loanVoMap.getOrDefault(billNo, new LoanVO());
            loanVO.setLoanNo(billNo);
            loanVO.setOrderStatus(loan.getLendStatus());
            StageOrderStatus stageOrderStatus = INameConvertEnumUtils.convertToEnum(StageOrderStatus.class, loan.getLendStatus());
            if (stageOrderStatus != null) {
                loanVO.setOrderStatusDesc(StageOrderStatus.EXCEED.equals(stageOrderStatus) ? "逾期" : stageOrderStatus.getDescribe());
            }
            loanVO.setCrtTime(loan.getWithdrawDate());
            this.assembleOrderAmt(loan, loanVO);
            loanVO.setOrderType(loan.getProductName());
            String bankKey = loan.getBank() + "-" + loan.getAssetId();
            FundsPartner fundsPartner = configs.getFundsPartner().get(bankKey);
            if (fundsPartner != null) {
                String bankName = fundsPartner.getAssetName();
                loanVO.setFundChannel(bankName);
            }
            loanVoMap.put(billNo, loanVO);
        });
    }

    /**
     * 订单
     *
     * @param uid      uid
     * @param loanList loanList
     * @return List<LoanVO>
     */
    private List<LoanVO> assembleTnqBillResp(String uid, List<LoanInfoNewItemFeignV2> loanList) {
        return loanList.stream().map(loan -> {
            String billNo = loan.getBillNo();
            LoanVO loanVO = new LoanVO();
            loanVO.setLoanNo(billNo);
            loanVO.setOrderStatus(loan.getLendStatus());
            StageOrderStatus stageOrderStatus = INameConvertEnumUtils.convertToEnum(StageOrderStatus.class, loan.getLendStatus());
            if (stageOrderStatus != null) {
                loanVO.setOrderStatusDesc(StageOrderStatus.EXCEED.equals(stageOrderStatus) ? "逾期" : stageOrderStatus.getDescribe());
            }
            loanVO.setOrderType(loan.getProductName());
            loanVO.setOrderChannel(loan.getChannel());
            loanVO.setCrtTime(loan.getWithdrawDate());
            loanVO.setOrderAmount(BigDecimalUtils.transformRmb(loan.getWithdrawAmt()));
            String bankCardId = loan.getBankCardId();
            if (StringUtils.isNotBlank(bankCardId)) {
                try {
                    CardWrapper cardWrapper = customerCardFeignClientProxy.getCardByCardId(uid, bankCardId);
                    if (cardWrapper != null) {
                        CardVo cardVo = cardWrapper.getCard();
                        if (cardVo != null) {
                            loanVO.setLoanCardBank(cardVo.getBankName());
                            loanVO.setLoanCardNo(cardVo.getCardNo());
                        }
                    }
                } catch (Exception e) {
                    log.error("get card error,loanNo:{}", billNo, e);
                }
            }
            loanVO.setDueDate(loan.getOverDueDate());
            loanVO.setOverdueStatus(loan.getExceedStatus());
            loanVO.setOverdueDays(loan.getOverDueDays());
            loanVO.setTotalStage(loan.getLoanTerm());
            this.assembleOrderAmt(loan, loanVO);
            String bankKey = loan.getBank() + "-" + loan.getAssetId();
            FundsPartner fundsPartner = configs.getFundsPartner().get(bankKey);
            if (fundsPartner != null) {
                String bankName = fundsPartner.getAssetName();
                loanVO.setFundChannel(bankName);
            }
            loanVO.setTags(this.assembleTag(loan));
            return loanVO;
        }).collect(Collectors.toList());
    }

    /**
     * 获取标签
     *
     * @param loan loan
     * @return List<TagVO>
     */
    private List<TagVO> assembleTag(LoanInfoNewItemFeignV2 loan) {
        List<TagVO> tags = new ArrayList<>();
        OrderTagTypeFilterConfig tagTypeConfig = configs.getTagTypeConfig();
        String handleTagType = loan.getHandleTagType();
        if (StringUtils.isNotBlank(handleTagType)) {
            Map<String, String> handleTagTypeDesc = tagTypeConfig.getHandleTagTypeCodeDesc();
            String desc = handleTagTypeDesc == null ? null : handleTagTypeDesc.get(handleTagType);
            if (StringUtils.isNotBlank(desc)) {
                TagVO tagVO = new TagVO();
                tagVO.setTagsKey(handleTagType);
                tagVO.setTagsName(desc);
                tags.add(tagVO);
                return tags;
            }
            return tags;
        }
        String processTagType = loan.getProcessTagType();
        if (StringUtils.isNotBlank(processTagType)) {
            Map<String, String> processTagTypeDesc = tagTypeConfig.getProcessTagTypeCodeDesc();
            String desc = processTagTypeDesc == null ? null : processTagTypeDesc.get(processTagType);
            if (StringUtils.isNotBlank(desc)) {
                TagVO tagVO = new TagVO();
                tagVO.setTagsKey(processTagType);
                tagVO.setTagsName(desc);
                tags.add(tagVO);
            }
        }
        return tags;
    }

    /**
     * 组装订单金额
     *
     * @param loan   loan
     * @param loanVO loanVO
     */
    private void assembleOrderAmt(LoanInfoNewItemFeignV2 loan, LoanVO loanVO) {
        Optional.ofNullable(loan.getOverDueAmt()).ifPresent(overDueAmt -> loanVO.setArrears(BigDecimalUtils.transformRmb(overDueAmt)));
        Optional.ofNullable(loan.getTermList()).ifPresent(termList -> {
            // 本金
            AtomicInteger principalSchdTotAmt = new AtomicInteger(), principalUnpaidAmt = new AtomicInteger(), principalOverdueAmt = new AtomicInteger();
            // 罚息
            AtomicInteger feeSchdTotAmt = new AtomicInteger(), feeUnpaidAmt = new AtomicInteger(), feeOverdueAmt = new AtomicInteger();
            // 利息
            AtomicInteger interestSchdTotAmt = new AtomicInteger(), interestUnpaidAmt = new AtomicInteger(), interestOverdueAmt = new AtomicInteger();
            // 违约金
            AtomicInteger lateFeeSchdTotAmt = new AtomicInteger(), lateFeeUnpaidAmt = new AtomicInteger(), lateFeeOverdueAmt = new AtomicInteger();
            // 资产管理咨询费
            AtomicInteger amcFeeSchdTotAmt = new AtomicInteger(), amcFeeUnpaidAmt = new AtomicInteger(), amcFeeOverdueAmt = new AtomicInteger();
            // 担保费
            AtomicInteger warrantySchdTotAmt = new AtomicInteger(), warrantyUnpaidAmt = new AtomicInteger(), warrantyOverdueAmt = new AtomicInteger();
            // all
            AtomicInteger schdTotAmt = new AtomicInteger(), unpaidAmt = new AtomicInteger();
            termList.stream()
                    .filter(term -> CollectionUtils.isNotEmpty(term.getBnpList()))
                    .forEach(term -> term.getBnpList()
                            .forEach(bnp -> {
                                schdTotAmt.addAndGet(bnp.getSchdTotAmt());
                                unpaidAmt.addAndGet(bnp.getUnpaidAmt());
                                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(bnp.getBnpType());
                                switch (bnpTypeEnum) {
                                    case PRINCIPAL:
                                        principalSchdTotAmt.addAndGet(bnp.getSchdTotAmt());
                                        principalUnpaidAmt.addAndGet(bnp.getUnpaidAmt());
                                        if (TermStatus.O.equals(term.getTermStatus())) {
                                            principalOverdueAmt.addAndGet(bnp.getUnpaidAmt());
                                        }
                                        break;
                                    case PENALTY:
                                        feeSchdTotAmt.addAndGet(bnp.getSchdTotAmt());
                                        feeUnpaidAmt.addAndGet(bnp.getUnpaidAmt());
                                        if (TermStatus.O.equals(term.getTermStatus())) {
                                            feeOverdueAmt.addAndGet(bnp.getUnpaidAmt());
                                        }
                                        break;
                                    case INTEREST:
                                        interestSchdTotAmt.addAndGet(bnp.getSchdTotAmt());
                                        interestUnpaidAmt.addAndGet(bnp.getUnpaidAmt());
                                        if (TermStatus.O.equals(term.getTermStatus())) {
                                            interestOverdueAmt.addAndGet(bnp.getUnpaidAmt());
                                        }
                                        break;
                                    case LATE_FEE:
                                        lateFeeSchdTotAmt.addAndGet(bnp.getSchdTotAmt());
                                        lateFeeUnpaidAmt.addAndGet(bnp.getUnpaidAmt());
                                        if (TermStatus.O.equals(term.getTermStatus())) {
                                            lateFeeOverdueAmt.addAndGet(bnp.getUnpaidAmt());
                                        }
                                        break;
                                    case AMC_FEE:
                                        // 资产管理咨询费
                                        amcFeeSchdTotAmt.addAndGet(bnp.getSchdTotAmt());
                                        amcFeeUnpaidAmt.addAndGet(bnp.getUnpaidAmt());
                                        // 是否逾期
                                        if (TermStatus.O.equals(term.getTermStatus())) {
                                            amcFeeOverdueAmt.addAndGet(bnp.getUnpaidAmt());
                                        }
                                        break;
                                    case GUARANTEE_FEE:
                                        warrantySchdTotAmt.addAndGet(bnp.getSchdTotAmt());
                                        warrantyUnpaidAmt.addAndGet(bnp.getUnpaidAmt());
                                        if (TermStatus.O.equals(term.getTermStatus())) {
                                            warrantyOverdueAmt.addAndGet(bnp.getUnpaidAmt());
                                        }
                                        break;
                                    default:
                                        break;
                                }
                            }));
            // 本金
            loanVO.setPrincipalSchdTotAmt(BigDecimalUtils.transformRmb(principalSchdTotAmt.get()));
            loanVO.setPrincipalUnpaidAmt(BigDecimalUtils.transformRmb(principalUnpaidAmt.get()));
            loanVO.setPrincipal(BigDecimalUtils.transformRmb(principalOverdueAmt.get()));
            // 罚息
            loanVO.setFeeSchdTotAmt(BigDecimalUtils.transformRmb(feeSchdTotAmt.get()));
            loanVO.setFeeUnpaidAmt(BigDecimalUtils.transformRmb(feeUnpaidAmt.get()));
            loanVO.setFee(BigDecimalUtils.transformRmb(feeOverdueAmt.get()));
            // 利息
            loanVO.setInterestSchdTotAmt(BigDecimalUtils.transformRmb(interestSchdTotAmt.get()));
            loanVO.setInterestUnpaidAmt(BigDecimalUtils.transformRmb(interestUnpaidAmt.get()));
            loanVO.setInterest(BigDecimalUtils.transformRmb(interestOverdueAmt.get()));
            // 违约金
            loanVO.setLateFeeSchdTotAmt(BigDecimalUtils.transformRmb(lateFeeSchdTotAmt.get()));
            loanVO.setLateFeeUnpaidAmt(BigDecimalUtils.transformRmb(lateFeeUnpaidAmt.get()));
            loanVO.setLateFee(BigDecimalUtils.transformRmb(lateFeeOverdueAmt.get()));
            // 资产管理咨询费
            loanVO.setAmcFeeSchdTotAmt(BigDecimalUtils.transformRmb(amcFeeSchdTotAmt.get()));
            loanVO.setAmcFeeUnpaidAmt(BigDecimalUtils.transformRmb(amcFeeUnpaidAmt.get()));
            loanVO.setAmcFee(BigDecimalUtils.transformRmb(amcFeeOverdueAmt.get()));
            // 担保费
            loanVO.setWarrantySchdTotAmt(BigDecimalUtils.transformRmb(warrantySchdTotAmt.get()));
            loanVO.setWarrantyUnpaidAmt(BigDecimalUtils.transformRmb(warrantyUnpaidAmt.get()));
            loanVO.setWarrentyFee(BigDecimalUtils.transformRmb(warrantyOverdueAmt.get()));
            // all
            loanVO.setSchdTotAmt(BigDecimalUtils.transformRmb(schdTotAmt.get()));
            loanVO.setLeftAmount(BigDecimalUtils.transformRmb(unpaidAmt.get()));
        });
    }

    /**
     * 通道
     *
     * @param loanVoMap             loanVoMap
     * @param channelInfoRespFuture future
     */
    private void assembleChannelInfoResp(Map<String, LoanVO> loanVoMap, CompletableFuture<Map<String, ChannelInfoResp>> channelInfoRespFuture) {
        Map<String, ChannelInfoResp> channelInfoRespMap = null;
        try {
            channelInfoRespMap = channelInfoRespFuture.get();
        } catch (Exception e) {
            logger.error("error", e);
        }
        if (MapUtils.isEmpty(channelInfoRespMap)) {
            logger.info("channelInfoRespMap is empty");
            return;
        }
        channelInfoRespMap.forEach((loanNo, channelInfoResp) -> {
            boolean isSuccess = null != channelInfoResp && String.valueOf(HttpStatus.SC_OK).equals(channelInfoResp.getReasonCode()) && Objects.equals(channelInfoResp.getResult(),
                    "S");
            if (isSuccess) {
                String orderChannel = channelInfoResp.getChannelLv1() + "-" + channelInfoResp.getChannelLv2()
                        + "(" + channelInfoResp.getChannelLv2Name() + ")";
                LoanVO loanVO = loanVoMap.getOrDefault(loanNo, new LoanVO());
                loanVO.setLoanNo(loanNo);
                loanVO.setOrderChannel(orderChannel);
                loanVoMap.put(loanNo, loanVO);
            }
        });
    }

    /**
     * 获取通道信息
     *
     * @param uid        uid
     * @param loanNoList loanNoList
     * @return Map<String, ChannelInfoResp>
     */
    private Map<String, ChannelInfoResp> getChannelInfoResp(String uid, List<String> loanNoList) {
        return loanNoList.stream().collect(Collectors.toMap(loanNo -> loanNo, loanNo -> this.getChannelInfoResp(uid, loanNo), (v1, v2) -> v2));
    }

    /**
     * 获取通道信息
     *
     * @param uid    uid
     * @param loanNo loanNo
     * @return ChannelInfoResp
     */
    private ChannelInfoResp getChannelInfoResp(String uid, String loanNo) {
        return channelCoreFeignClient.getChannelInfo(uid, loanNo);
    }

    /**
     * tnqBill订单查询
     *
     * @param loanNoList loanNoList
     * @return TnqBillRespFeignV2
     */
    private TnqBillRespFeignV2 getTnqBillRespFeignV2(List<String> loanNoList) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(loanNoList);
        tnqBillReqFeign.setRange("T");
        return tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
    }

    @Override
    public TnqBillRespFeignV2 getBillInfo(BillInfoReq billInfoReq) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(billInfoReq.getLoanNos());
        tnqBillReqFeign.setRange("T");
        tnqBillReqFeign.setStatuses(Arrays.asList(LoanStatusEnum.N.getLoanStatus(), LoanStatusEnum.O.getLoanStatus(),
                LoanStatusEnum.T.getLoanStatus()));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
        try {
            tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        } catch (Exception e) {
            log.error("error,loanNoList:{}", billInfoReq.getLoanNos(), e);
        }
        return tnqBillRespFeignV2;
    }

    @Override
    public TnqBillRespFeignV2 getBillInfoByCondition(BillInfoByConditionReq billInfoByConditionReq) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(billInfoByConditionReq.getUid());
        tnqBillReqFeign.setBillNos(billInfoByConditionReq.getLoanNos());
        tnqBillReqFeign.setRange(billInfoByConditionReq.getRange());
        tnqBillReqFeign.setStatuses(billInfoByConditionReq.getStatus());
        TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
        try {
            tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        } catch (Exception e) {
            log.error("error,uid:{}, loanNoList:{}", billInfoByConditionReq.getUid(), billInfoByConditionReq.getLoanNos(), e);
        }
        return tnqBillRespFeignV2;
    }

}

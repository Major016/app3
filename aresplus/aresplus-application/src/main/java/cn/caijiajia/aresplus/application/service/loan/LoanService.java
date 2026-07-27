package cn.caijiajia.aresplus.application.service.loan;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.loan.LoanConverter;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.application.utils.PriceFormatUtils;
import cn.caijiajia.aresplus.application.utils.PrivacyUtil;
import cn.caijiajia.aresplus.domain.bo.config.FundBackConfig;
import cn.caijiajia.aresplus.domain.bo.config.OrderTagTypeFilterConfig;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.OverduePeriodStatus;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.aresplus.dto.enums.loan.CollectionStatus;
import cn.caijiajia.aresplus.dto.enums.loan.LoanSort;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.loan.LoanRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.vo.loan.LoanBnpVO;
import cn.caijiajia.aresplus.dto.vo.loan.LoanVO;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoExtMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcLoanInfoMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcLoanInfo;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoReq;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanPageReq;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanReq;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanPageResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 借款服务
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class LoanService {
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcLoanInfoMapper plcLoanInfoMapper;
    @Resource
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Resource
    private FundCoreService fundCoreService;
    @Resource
    private Configs configs;
    @Resource
    private LoanConverter loanConverter;

    /**
     * 获取核心订单
     *
     * @param orderNo 订单号
     * @return LoanInfoNewItemFeignV2
     */
    public LoanInfoNewItemFeignV2 getLoanInfoNewItemFeignV2(String orderNo) {
        BillInfoReq billInfoReq = new BillInfoReq();
        billInfoReq.setLoanNos(Collections.singletonList(orderNo));
        billInfoReq.setTenantCode(Tenant.SHUHE.getCode());
        TnqBillRespFeignV2 tnqBillRespFeignV2 = collectionChannelFeignClient.getBillInfo(billInfoReq);
        if (tnqBillRespFeignV2 == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取订单失败，请稍后重试！");
        }
        List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取订单失败，请稍后重试！");
        }
        return loanList.get(0);
    }

    /**
     * 订单-入催
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<PageResponse < LoanVO>>
     */
    public CommonResult<PageResponse<LoanVO>> getInLoanList(LoanRequest req, UserModel userModel) {
        String uid = req.getUid();
        String caseNumber = plcCaseInfoMapper.selectCaseNumberByUid(uid, userModel.getSelectTenantCode());
        if (StringUtils.isBlank(caseNumber)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        // condition
        Condition<PlcLoanInfo> condition = new Condition<>(PlcLoanInfo.class);
        condition.and()
                .andEqual(PlcLoanInfo::getCaseNumber, caseNumber)
                .andEqual(PlcLoanInfo::getCollectionStatus, CollectionStatus.IN.getDesc());
        // 过滤资处
        OrderTagTypeFilterConfig orderTagTypeFilterConfig = configs.getOrderTagTypeFilterConfig();
        if (CollectionUtils.isNotEmpty(orderTagTypeFilterConfig.getDataTagList())) {
            condition.and().andNotIn(PlcLoanInfo::getDataTag, orderTagTypeFilterConfig.getDataTagList())
                    .orIsNull(PlcLoanInfo::getDataTag);
        }
        // sort
        Hints<PlcLoanInfo> hints = this.assembleLoanHints(req.getSorts(), true);
        PageResponse<LoanVO> pageResponse;
        List<PlcLoanInfo> plcLoanInfoList;
        try (Page<PlcLoanInfo> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            plcLoanInfoList = plcLoanInfoMapper.findAllByConditionHints(condition, hints);
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        }
        // extra
        List<String> singlePageLoanNoList = plcLoanInfoList.stream().map(PlcLoanInfo::getLoanNo).collect(Collectors.toList());
        Map<String, cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO> extraLoanByLoanNoMap = this.getExtraLoanMap(userModel, uid, caseNumber, singlePageLoanNoList);
        // assemble
        List<LoanVO> loanVOList = plcLoanInfoList.stream().map(mainLoan -> {
                    String loanNo = mainLoan.getLoanNo();
                    cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO extraLoan = extraLoanByLoanNoMap.get(loanNo);
                    return this.assembleInLoanInfo(uid, mainLoan, extraLoan);
                })
                .collect(Collectors.toList());
        pageResponse.setContent(loanVOList);
        return CommonResultUtil.success(pageResponse);
    }

    /**
     * 订单-全部
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<PageResponse < LoanVO>>
     */
    public CommonResult<PageResponse<LoanVO>> getAllLoanList(LoanRequest req, UserModel userModel) {
        String uid = req.getUid();
        String caseNumber = plcCaseInfoMapper.selectCaseNumberByUid(uid, userModel.getSelectTenantCode());
        if (StringUtils.isBlank(caseNumber)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        // not tob
        if (Tenant.isNotTobTenant(userModel.getSelectTenantCode())) {
            return this.getAllLoanListNotTob(req, caseNumber, userModel);
        }
        return this.getAllLoanListTob(req, caseNumber, userModel);
    }

    /**
     * 订单-全部-tob
     *
     * @param req        req
     * @param userModel  userModel
     * @param caseNumber caseNumber
     * @return CommonResult<PageResponse < LoanVO>>
     */
    private CommonResult<PageResponse<LoanVO>> getAllLoanListTob(LoanRequest req, String caseNumber, UserModel userModel) {
        String uid = req.getUid();
        // condition
        Condition<PlcLoanInfo> condition = new Condition<>(PlcLoanInfo.class);
        condition.and().andEqual(PlcLoanInfo::getCaseNumber, caseNumber);
        // sort
        Hints<?> hints = this.assembleLoanHints(req.getSorts(), false);
        PageResponse<LoanVO> pageResponse;
        List<PlcLoanInfo> plcLoanInfoList;
        try (Page<PlcLoanInfo> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            plcLoanInfoList = plcLoanInfoMapper.findAllByConditionHints(condition, hints);
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        }
        // extra
        List<String> singlePageLoanNoList = plcLoanInfoList.stream().map(PlcLoanInfo::getLoanNo).collect(Collectors.toList());
        Map<String, cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO> extraLoanByLoanNoMap = this.getExtraLoanMap(userModel, uid, caseNumber, singlePageLoanNoList);
        // assemble
        List<LoanVO> loanVOList = plcLoanInfoList.stream().map(mainLoan -> {
                    String loanNo = mainLoan.getLoanNo();
                    cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO extraLoan = extraLoanByLoanNoMap.get(loanNo);
                    return this.assembleAllLoanInfoTob(uid, mainLoan, extraLoan);
                })
                .collect(Collectors.toList());
        pageResponse.setContent(loanVOList);
        return CommonResultUtil.success(pageResponse);
    }

    /**
     * 订单-全部-not tob
     *
     * @param req        req
     * @param caseNumber 客户号
     * @param userModel  userModel
     * @return CommonResult<PageResponse < LoanVO>>
     */
    private CommonResult<PageResponse<LoanVO>> getAllLoanListNotTob(LoanRequest req, String caseNumber, UserModel userModel) {
        String uid = req.getUid();
        LoanPageReq loanPageReq = new LoanPageReq();
        loanPageReq.setUid(uid);
        loanPageReq.setTenantCode(userModel.getSelectTenantCode());
        loanPageReq.setPageNum(req.getPage());
        loanPageReq.setPageSize(req.getSize());
        // sort
        List<String> sortList = req.getSorts();
        if (CollectionUtils.isNotEmpty(sortList)) {
            for (String sort : sortList) {
                String[] sortArray = sort.split(Constants.COMMA_EN);
                LoanSort loanSort = INameConvertEnumUtils.convertToEnum(LoanSort.class, sortArray[0]);
                if (loanSort != null) {
                    loanPageReq.setSortField(loanSort.name());
                    loanPageReq.setSortOrder(Direction.DESC.name().equalsIgnoreCase(sortArray[1]) ? Direction.DESC.name() : Direction.ASC.name());
                }
            }
        }
        // 查询客户唯一标识
        String channelCustNo = plcCaseInfoExtMapper.selectChannelCustNoByCaseNumber(caseNumber);
        loanPageReq.setChannelCustNo(channelCustNo);
        LoanPageResp loanPageResp = collectionChannelFeignClient.getLoanListPage(loanPageReq);
        if (loanPageResp == null) {
            return CommonResultUtil.success(PageResponse.empty());
        }
        List<cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO> loanList = loanPageResp.getData();
        if (CollectionUtils.isEmpty(loanList)) {
            return CommonResultUtil.success(PageResponse.empty());
        }
        // extra
        List<String> singlePageLoanNoList = loanList.stream().map(cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO::getLoanNo).collect(Collectors.toList());
        Condition<PlcLoanInfo> condition = new Condition<>(PlcLoanInfo.class);
        condition.and().andIn(PlcLoanInfo::getLoanNo, singlePageLoanNoList);
        List<PlcLoanInfo> extraLoanList = plcLoanInfoMapper.findAllByCondition(condition);
        Map<String, PlcLoanInfo> extraLoanByLoanNoMap = extraLoanList.stream()
                .collect(Collectors.toMap(PlcLoanInfo::getLoanNo, plcLoanInfo -> plcLoanInfo, (k1, k2) -> k2));
        // assemble
        List<LoanVO> loanVOList = loanList.stream().map(loan -> {
                    String loanNo = loan.getLoanNo();
                    PlcLoanInfo extraPlcLoanInfo = extraLoanByLoanNoMap.get(loanNo);
                    return this.assembleAllLoanInfoNotTob(loan, extraPlcLoanInfo);
                })
                .collect(Collectors.toList());
        PageResponse<LoanVO> pageResponse = PageResponse.of(loanVOList, loanPageResp.getTotal(), loanPageResp.getTotalPage());
        return CommonResultUtil.success(pageResponse);
    }

    /**
     * 组装额外的
     *
     * @param userModel  userModel
     * @param uid        uid
     * @param caseNumber caseNumber
     * @param loanNoList loanNoList
     * @return Map<String, cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO>
     */
    private Map<String, cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO> getExtraLoanMap(UserModel userModel, String uid,
                                                                                           String caseNumber, List<String> loanNoList) {
        List<cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO> extraLoanList = this.getExtraLoanList(userModel, uid, caseNumber, loanNoList);
        return extraLoanList.stream()
                .collect(Collectors.toMap(cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO::getLoanNo, loanVO -> loanVO,
                        (k1, k2) -> k2));
    }

    /**
     * 组装额外的
     *
     * @param userModel  userModel
     * @param uid        uid
     * @param caseNumber caseNumber
     * @param loanNoList loanNoList
     * @return List<cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO>
     */
    private List<cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO> getExtraLoanList(UserModel userModel, String uid,
                                                                                     String caseNumber, List<String> loanNoList) {
        if (CollectionUtils.isEmpty(loanNoList)) {
            return Collections.emptyList();
        }
        LoanResp loanResp = null;
        try {
            // 查询客户唯一标识
            String channelCustNo = plcCaseInfoExtMapper.selectChannelCustNoByCaseNumber(caseNumber);
            LoanReq loanReq = new LoanReq();
            loanReq.setUid(uid);
            loanReq.setLoanNoList(loanNoList);
            loanReq.setTenantCode(userModel.getSelectTenantCode());
            loanReq.setChannelCustNo(channelCustNo);
            loanResp = collectionChannelFeignClient.getLoanList(loanReq);
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        if (loanResp == null) {
            return Collections.emptyList();
        }
        return loanResp.getLoanVOList();
    }

    /**
     * 回购提示信息
     *
     * @param uid         uid
     * @param loanNo      loanNo
     * @param fundChannel fundChannel
     * @return String
     */
    private String tryGetFundBackMsg(String uid, String loanNo, String fundChannel) {
        if (StringUtils.isBlank(fundChannel)) {
            return null;
        }
        try {
            int i = fundChannel.indexOf("(");
            if (i > 0) {
                fundChannel = fundChannel.substring(0, i);
            }
            log.info("订单{}返回结果：{}", loanNo, fundChannel);
            Map<String, FundBackConfig> aresPreStatusFunds = configs.getAresPreStatusFunds();
            FundBackConfig fundBackConfig = aresPreStatusFunds.get(fundChannel);
            if (fundBackConfig == null) {
                return null;
            }
            // 调用获取回购标签
            GetStageOrderReq fundCoreStageOrderReq = GetStageOrderReq.builder().orderNo(loanNo).uid(uid).bank(fundChannel).build();
            BankStageOrderBo stageOrder = fundCoreService.getStageOrder(fundCoreStageOrderReq);
            log.info("fundCore返回结果：{}", stageOrder);
            if (stageOrder == null || CollectionUtils.isEmpty(stageOrder.getStagePlans())) {
                return null;
            }
            // FundPreStatus判定
            List<BankStagePlanBo> stagePlans = stageOrder.getStagePlans();
            List<BankStagePlanBo> stagePlansList = stagePlans.stream().filter(a -> StringUtils.equals(a.getFundPreStatus(), "1")).collect(Collectors.toList());
            // 资金包过滤
            List<String> assetIds = fundBackConfig.getAssetId();
            String assetId = stageOrder.getAssetId();
            boolean assetIdChecked = (org.springframework.util.CollectionUtils.isEmpty(assetIds) || assetIds.contains(assetId)) && org.springframework.util.CollectionUtils.isEmpty(stagePlansList);
            if (assetIdChecked) {
                return fundBackConfig.getFundBackMsg();
            }
        } catch (HttpClientException e) {
            if (null != e.getCause() && e.getCause() instanceof CjjClientException) {
                log.warn("getStageOrder error", e);
                return null;
            }
            log.error("error", e);
        } catch (Exception e) {
            log.error("error", e);
        }
        return null;
    }

    /**
     * 组装订单信息
     *
     * @param uid       uid
     * @param mainLoan  mainLoan
     * @param extraLoan extraLoan
     * @return LoanVO LoanVO
     */
    private LoanVO assembleInLoanInfo(String uid, PlcLoanInfo mainLoan, cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO extraLoan) {
        LoanVO target = loanConverter.toLoanVo(mainLoan);
        target.setLoanCardNo(PrivacyUtil.encryptBankAcct(target.getLoanCardNo()));
        target.setOrderAmount(PriceFormatUtils.transformRmbByBigDecimal(target.getOrderAmount()));
        String extraOverdueStatus = null;
        if (extraLoan != null) {
            String orderStatus = extraLoan.getOrderStatus();
            if (StringUtils.isNotBlank(orderStatus)) {
                target.setOrderStatus(orderStatus);
            }
            String orderStatusDesc = extraLoan.getOrderStatusDesc();
            if (StringUtils.isNotBlank(orderStatusDesc)) {
                target.setOrderStatusDesc(orderStatusDesc);
            }
            String fundBackMsg = this.tryGetFundBackMsg(uid, target.getLoanNo(), target.getFundChannel());
            if (StringUtils.isNotBlank(fundBackMsg)) {
                target.setFundBackMsg(fundBackMsg);
            }
            String orderType = extraLoan.getOrderType();
            if (StringUtils.isNotBlank(orderType)) {
                target.setOrderType(orderType);
            }
            String orderChannel = extraLoan.getOrderChannel();
            if (StringUtils.isNotBlank(orderChannel)) {
                target.setOrderChannel(orderChannel);
            }
            if (extraLoan.getCrtTime() != null) {
                target.setCrtTime(extraLoan.getCrtTime());
            }
            Optional.ofNullable(extraLoan.getOverdueDays()).ifPresent(target::setOverdueDays);
            target.setPrincipal(LoanBnpVO.builder().schdTotAmt(extraLoan.getPrincipalSchdTotAmt()).unpaidAmt(extraLoan.getPrincipalUnpaidAmt()).overdueAmt(extraLoan.getPrincipal()).build());
            target.setInterest(LoanBnpVO.builder().schdTotAmt(extraLoan.getInterestSchdTotAmt()).unpaidAmt(extraLoan.getInterestUnpaidAmt()).overdueAmt(extraLoan.getInterest()).build());
            target.setWarrantyFee(LoanBnpVO.builder().schdTotAmt(extraLoan.getWarrantySchdTotAmt()).unpaidAmt(extraLoan.getWarrantyUnpaidAmt()).overdueAmt(extraLoan.getWarrentyFee()).build());
            target.setLateFee(LoanBnpVO.builder().schdTotAmt(extraLoan.getLateFeeSchdTotAmt()).unpaidAmt(extraLoan.getLateFeeUnpaidAmt()).overdueAmt(extraLoan.getLateFee()).build());
            // 资产管理咨询费
            target.setAmcFee(LoanBnpVO.builder().schdTotAmt(extraLoan.getAmcFeeSchdTotAmt()).unpaidAmt(extraLoan.getAmcFeeUnpaidAmt()).overdueAmt(extraLoan.getAmcFee()).build());
            target.setFee(LoanBnpVO.builder().schdTotAmt(extraLoan.getFeeSchdTotAmt()).unpaidAmt(extraLoan.getFeeUnpaidAmt()).overdueAmt(extraLoan.getFee()).build());
            target.setLeftAmount(LoanBnpVO.builder().schdTotAmt(extraLoan.getSchdTotAmt()).unpaidAmt(extraLoan.getLeftAmount()).overdueAmt(extraLoan.getArrears()).build());
            Optional.ofNullable(extraLoan.getLastRepaymentTime()).ifPresent(target::setLastRepaymentTime);
            extraOverdueStatus = extraLoan.getOverdueStatus();
            if (StringUtils.isNotBlank(extraOverdueStatus)) {
                target.setOverdueStatus(extraOverdueStatus);
            }
            String fundChannel = extraLoan.getFundChannel();
            if (StringUtils.isNotBlank(fundChannel)) {
                target.setFundChannel(fundChannel);
            }
            target.setApplyId(extraLoan.getApplyId());
            target.setCorporateAccountInfo(extraLoan.getCorporateAccountInfo());
            // collectionchannel 放款金额
            BigDecimal orderAmount = extraLoan.getOrderAmount();
            if (orderAmount != null) {
                target.setOrderAmount(orderAmount);
            }
            // collectionchannel 订单总期数
            Integer totalStage = extraLoan.getTotalStage();
            if (totalStage != null) {
                target.setTotalStage(totalStage);
            }
            // collectionchannel 入逾期数
            Integer minOverdueStage = extraLoan.getMinOverdueStage();
            if (minOverdueStage != null) {
                target.setMinOverdueStage(minOverdueStage > 0 ? minOverdueStage : null);
            }
        }
        if (StringUtils.isBlank(extraOverdueStatus)) {
            target.setOverdueStatus(this.assembleOverdueStatus(target.getOverdueStatus()));
        }
        // 翻译
        String orderChannel = constantConfigRepository.findParamNameByCode(target.getOrderChannel());
        if (StringUtils.isNotBlank(orderChannel)) {
            target.setOrderChannel(orderChannel);
        }
        return target;
    }

    /**
     * 组装订单信息-全部-tob
     *
     * @param uid       uid
     * @param mainLoan  mainLoan
     * @param extraLoan extraLoan
     * @return LoanVO loanVO
     */
    private LoanVO assembleAllLoanInfoTob(String uid, PlcLoanInfo mainLoan, cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO extraLoan) {
        LoanVO target = loanConverter.toLoanVo(mainLoan);
        target.setLoanCardNo(PrivacyUtil.encryptBankAcct(target.getLoanCardNo()));
        target.setOrderAmount(PriceFormatUtils.transformRmbByBigDecimal(target.getOrderAmount()));
        String extraOverdueStatus = null;
        if (extraLoan != null) {
            String orderStatus = extraLoan.getOrderStatus();
            if (StringUtils.isNotBlank(orderStatus)) {
                target.setOrderStatus(orderStatus);
            }
            String orderStatusDesc = extraLoan.getOrderStatusDesc();
            if (StringUtils.isNotBlank(orderStatusDesc)) {
                target.setOrderStatusDesc(orderStatusDesc);
            }
            String fundBackMsg = this.tryGetFundBackMsg(uid, target.getLoanNo(), target.getFundChannel());
            if (StringUtils.isNotBlank(fundBackMsg)) {
                target.setFundBackMsg(fundBackMsg);
            }
            String orderType = extraLoan.getOrderType();
            if (StringUtils.isNotBlank(orderType)) {
                target.setOrderType(orderType);
            }
            String orderChannel = extraLoan.getOrderChannel();
            if (StringUtils.isNotBlank(orderChannel)) {
                target.setOrderChannel(orderChannel);
            }
            if (extraLoan.getCrtTime() != null) {
                target.setCrtTime(extraLoan.getCrtTime());
            }
            Optional.ofNullable(extraLoan.getOverdueDays()).ifPresent(target::setOverdueDays);
            target.setPrincipal(LoanBnpVO.builder().schdTotAmt(extraLoan.getPrincipalSchdTotAmt()).unpaidAmt(extraLoan.getPrincipalUnpaidAmt()).overdueAmt(extraLoan.getPrincipal()).build());
            target.setInterest(LoanBnpVO.builder().schdTotAmt(extraLoan.getInterestSchdTotAmt()).unpaidAmt(extraLoan.getInterestUnpaidAmt()).overdueAmt(extraLoan.getInterest()).build());
            target.setWarrantyFee(LoanBnpVO.builder().schdTotAmt(extraLoan.getWarrantySchdTotAmt()).unpaidAmt(extraLoan.getWarrantyUnpaidAmt()).overdueAmt(extraLoan.getWarrentyFee()).build());
            target.setLateFee(LoanBnpVO.builder().schdTotAmt(extraLoan.getLateFeeSchdTotAmt()).unpaidAmt(extraLoan.getLateFeeUnpaidAmt()).overdueAmt(extraLoan.getLateFee()).build());
            // 资产咨询费
            target.setAmcFee(LoanBnpVO.builder().schdTotAmt(extraLoan.getAmcFeeSchdTotAmt()).unpaidAmt(extraLoan.getAmcFeeUnpaidAmt()).overdueAmt(extraLoan.getAmcFee()).build());
            target.setFee(LoanBnpVO.builder().schdTotAmt(extraLoan.getFeeSchdTotAmt()).unpaidAmt(extraLoan.getFeeUnpaidAmt()).overdueAmt(extraLoan.getFee()).build());
            target.setLeftAmount(LoanBnpVO.builder().schdTotAmt(extraLoan.getSchdTotAmt()).unpaidAmt(extraLoan.getLeftAmount()).overdueAmt(extraLoan.getArrears()).build());
            Optional.ofNullable(extraLoan.getLastRepaymentTime()).ifPresent(target::setLastRepaymentTime);
            extraOverdueStatus = extraLoan.getOverdueStatus();
            if (StringUtils.isNotBlank(extraOverdueStatus)) {
                target.setOverdueStatus(extraOverdueStatus);
            }
            String fundChannel = extraLoan.getFundChannel();
            if (StringUtils.isNotBlank(fundChannel)) {
                target.setFundChannel(fundChannel);
            }
            target.setApplyId(extraLoan.getApplyId());
            target.setCorporateAccountInfo(extraLoan.getCorporateAccountInfo());
            // collectionchannel 放款金额
            BigDecimal orderAmount = extraLoan.getOrderAmount();
            if (orderAmount != null) {
                target.setOrderAmount(orderAmount);
            }
            // collectionchannel 订单总期数
            Integer totalStage = extraLoan.getTotalStage();
            if (totalStage != null) {
                target.setTotalStage(totalStage);
            }
            // collectionchannel 入逾期数
            Integer minOverdueStage = extraLoan.getMinOverdueStage();
            if (minOverdueStage != null) {
                target.setMinOverdueStage(minOverdueStage > 0 ? minOverdueStage : null);
            }
        }
        if (StringUtils.isBlank(extraOverdueStatus)) {
            target.setOverdueStatus(this.assembleOverdueStatus(target.getOverdueStatus()));
        }
        // 翻译
        String orderChannel = constantConfigRepository.findParamNameByCode(target.getOrderChannel());
        if (StringUtils.isNotBlank(orderChannel)) {
            target.setOrderChannel(orderChannel);
        }
        return target;
    }

    /**
     * 组装订单信息-非Tob-全部
     *
     * @param source           source
     * @param extraPlcLoanInfo extraPlcLoanInfo
     */
    private LoanVO assembleAllLoanInfoNotTob(cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO source, PlcLoanInfo extraPlcLoanInfo) {
        String loanNo = source.getLoanNo();
        LoanVO target = loanConverter.toLoanVo(source);
        target.setLoanNo(loanNo);
        target.setLoanCardNo(PrivacyUtil.encryptBankAcct(target.getLoanCardNo()));
        target.setPrincipal(LoanBnpVO.builder().schdTotAmt(source.getPrincipalSchdTotAmt()).unpaidAmt(source.getPrincipalUnpaidAmt()).overdueAmt(source.getPrincipal()).build());
        target.setInterest(LoanBnpVO.builder().schdTotAmt(source.getInterestSchdTotAmt()).unpaidAmt(source.getInterestUnpaidAmt()).overdueAmt(source.getInterest()).build());
        target.setWarrantyFee(LoanBnpVO.builder().schdTotAmt(source.getWarrantySchdTotAmt()).unpaidAmt(source.getWarrantyUnpaidAmt()).overdueAmt(source.getWarrentyFee()).build());
        target.setLateFee(LoanBnpVO.builder().schdTotAmt(source.getLateFeeSchdTotAmt()).unpaidAmt(source.getLateFeeUnpaidAmt()).overdueAmt(source.getLateFee()).build());
        // 资产管理咨询费
        target.setAmcFee(LoanBnpVO.builder().schdTotAmt(source.getAmcFeeSchdTotAmt()).unpaidAmt(source.getAmcFeeUnpaidAmt()).overdueAmt(source.getAmcFee()).build());
        target.setFee(LoanBnpVO.builder().schdTotAmt(source.getFeeSchdTotAmt()).unpaidAmt(source.getFeeUnpaidAmt()).overdueAmt(source.getFee()).build());
        target.setLeftAmount(LoanBnpVO.builder().schdTotAmt(source.getSchdTotAmt()).unpaidAmt(source.getLeftAmount()).overdueAmt(source.getArrears()).build());
        Optional.ofNullable(source.getLastRepaymentTime()).ifPresent(target::setLastRepaymentTime);
        Date dueDate = source.getDueDate();
        if (dueDate != null) {
            target.setDueDate(DateUtils.format(dueDate, DateUtils.YMD2));
        }
        // 翻译
        String orderChannel = constantConfigRepository.findParamNameByCode(target.getOrderChannel());
        if (StringUtils.isNotBlank(orderChannel)) {
            target.setOrderChannel(orderChannel);
        }
        List<cn.caijiajia.collectionchannel.dto.vo.loan.TagVO> tags = source.getTags();
        target.setAssertTag(loanConverter.toTag(tags));
        // extra
        if (extraPlcLoanInfo != null) {
            target.setLastRepaymentTime(extraPlcLoanInfo.getLastRepaymentTime());
            target.setMinOverdueStage(extraPlcLoanInfo.getMinOverdueStage() == null ? null : extraPlcLoanInfo.getMinOverdueStage().intValue());
        }
        return target;
    }

    /**
     * 处理逾期阶段展示
     *
     * @param overdueStatus 逾期状态
     * @return String
     */
    private String assembleOverdueStatus(String overdueStatus) {
        if (StringUtils.isBlank(overdueStatus)) {
            return overdueStatus;
        }
        int overdueStatusNum = Integer.parseInt(overdueStatus);
        // 历史规则
        if (overdueStatusNum < OverduePeriodStatus.M7.getCode()) {
            OverduePeriodStatus overduePeriodStatus = OverduePeriodStatus.getByCode(overdueStatusNum);
            if (overduePeriodStatus == null) {
                return overdueStatus;
            }
            return overduePeriodStatus.getDesc();
        }
        return "M6+";
    }

    /**
     * 组装排序
     *
     * @param sortList    sortList
     * @param needDefault needDefault
     * @return Hints<PlcLoanInfo>
     */
    private Hints<PlcLoanInfo> assembleLoanHints(List<String> sortList, boolean needDefault) {
        Hints<PlcLoanInfo> hints = new Hints<>();
        if (CollectionUtils.isEmpty(sortList)) {
            if (needDefault) {
                // default sort
                hints = hints.addSort(LoanSort.overdueStatus.getColumn(), Direction.DESC);
            }
            return hints;
        }
        for (String sort : sortList) {
            String[] sortArray = sort.split(Constants.COMMA_EN);
            LoanSort loanSort = INameConvertEnumUtils.convertToEnum(LoanSort.class, sortArray[0]);
            if (loanSort != null) {
                hints = hints.addSort(loanSort.getColumn(), Direction.DESC.name().equalsIgnoreCase(sortArray[1]) ? Direction.DESC : Direction.ASC);
            }
        }
        return hints;
    }

}

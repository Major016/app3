package cn.caijiajia.aresplus.application.service.notary;

import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.req.tag.TagOrderReq;
import cn.caijiajia.accountingoperation.feignclient.MarkTagFeignClient;
import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRepository;
import cn.caijiajia.aresplus.application.repository.loaninfo.LoanInfoRepository;
import cn.caijiajia.aresplus.application.repository.notary.NotaryRepository;
import cn.caijiajia.aresplus.application.repository.stopcollection.StopCollectionRepository;
import cn.caijiajia.aresplus.application.service.loan.FundCoreService;
import cn.caijiajia.aresplus.application.utils.*;
import cn.caijiajia.aresplus.domain.bo.config.ContractWhiteConfig;
import cn.caijiajia.aresplus.domain.bo.notary.CompensationVoucherContractBo;
import cn.caijiajia.aresplus.domain.bo.notary.RepayPlanDetailContractBo;
import cn.caijiajia.aresplus.domain.bo.notary.TransactionFlowContractBo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.enums.negotiate.ContractTermStatus;
import cn.caijiajia.aresplus.dto.enums.negotiate.NegotiateRepaymentStatus;
import cn.caijiajia.aresplus.dto.enums.notary.NotaryApplyCallBackEnum;
import cn.caijiajia.aresplus.dto.enums.notary.NotaryExecuteCallBackEnum;
import cn.caijiajia.aresplus.dto.model.*;
import cn.caijiajia.aresplus.dto.model.event.*;
import cn.caijiajia.aresplus.dto.req.notary.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.notary.*;
import cn.caijiajia.aresplus.dto.resp.reduction.ReductionApplyInfoRes;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoByConditionReq;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.contract.common.req.ContractCreatedReq;
import cn.caijiajia.contract.common.req.ContractInfoQueryReqV2;
import cn.caijiajia.contract.common.req.ContractReconReq;
import cn.caijiajia.contract.common.req.ContractReconSubmitReq;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.common.resp.ContractReconResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.esign.common.bo.CreateSnapshotReq;
import cn.caijiajia.esign.common.bo.CreateSnapshotResp;
import cn.caijiajia.esign.common.bo.QuerySnapshotsReq;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.fundopr.common.req.CertQueryReq;
import cn.caijiajia.fundopr.common.resp.CertQueryResp;
import cn.caijiajia.fundopr.feignclient.CertQueryFeignClient;
import cn.caijiajia.imagedata.common.req.GeneralQueryImgInfo;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.magicquery.constant.FeatureIdTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.req.QueryDeductBillReq;
import cn.caijiajia.repayengine.common.req.QueryRepayApplyReq;
import cn.caijiajia.repayengine.common.req.base.BasePagingReq;
import cn.caijiajia.repayengine.common.resp.QueryDeductBillResp;
import cn.caijiajia.repayengine.common.resp.QueryRepayApplyResp;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.StrFormatter;
import cn.hutool.core.util.IdUtil;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.eventbus.AsyncEventBus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static cn.caijiajia.aresplus.dto.common.ErrorResponseConstant.*;

/**
 *公证处理
 * @author liuyafei
 */
@Slf4j
@Service
public class NotaryService {

    @Autowired
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Autowired
    private LoanInfoRepository loanInfoRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Resource
    private EsignFeignDelegator esignFeignDelegator;
    @Autowired
    private StopCollectionRepository stopCollectionRepository;
    @Autowired
    private ImagedataFeignClient imagedataFeignClient;
    @Autowired
    private OssService ossService;

    @Value("${aresplus.person.excel.file.bucketName}")
    private String bucketName;

    @Autowired
    private NotaryGwService notaryGwService;

    @Autowired
    private NotaryRepository notaryRepository;
    @Autowired
    private Configs configs;

    @Resource
    private ModelMapper modelMapper;
    @Resource
    private ContractFeignClient contractFeignClient;
    @Resource
    private CertQueryFeignClient certQueryFeignClient;

    @Autowired
    private FeatureStoreService featureStoreService;

    @Autowired
    private PlcNegotiateRepaymentMapper plcNegotiateRepaymentMapper;
    @Autowired
    private PlcNegotiateRepaymentPlanMapper plcNegotiateRepaymentPlanMapper;

    @Resource(name = "commonAsyncEventBus")
    private AsyncEventBus asyncEventBus;

    @Resource(name = "notaryUploadFileExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private NotaryHandle notaryHandle;
    @Resource
    private PlcReductionApplyMapper reductionApplyMapper;
    @Resource
    private PlcReductionOrderMapper reductionOrderMapper;
    @Resource
    private MarkTagFeignClient markTagFeignClient;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    /**
     * 银行卡信息
     */
    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    /**
     * 还款信息
     */
    @Autowired
    private RepayFeignClient repayFeignClient;

    /**
     * 资方信息
     */
    @Autowired
    private FundCoreService fundCoreService;


    final List<String> bnpTypes = Arrays.asList(BnpTypeEnum.PENALTY.getBnpType(),
            BnpTypeEnum.PRINCIPAL.getBnpType(),
            BnpTypeEnum.GUARANTEE_FEE.getBnpType(),
            BnpTypeEnum.INTEREST.getBnpType(),
            BnpTypeEnum.LATE_FEE.getBnpType(),
            BnpTypeEnum.ADV_SETTLE_FEE.getBnpType());
    /**
     * 根据客户号来获取可发起公证的订单
     * @param caseNumber
     * @return
     */
    public List<NotaryOrderInfoResponse> queryNotaryByCaseNumber(String caseNumber){
        List<String> orderNos = loanInfoRepository.findDeductOrderByCaseNumberList(Arrays.asList(caseNumber));
        if(orderNos.size()==0){
            throw new CjjClientException(NOTARY_NO_ORDER_ERROR_CODE, NOTARY_NO_ORDER_ERROR_MSG);
        }
        //根据客户号来获取uid
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        if(caseInfo==null|| !CustomFollowType.IN.getValue().equals(caseInfo.getCollectionStatus())){
            throw new CjjClientException(NOTARY_NO_ORDER_ERROR_CODE, NOTARY_NO_ORDER_ERROR_MSG);
        }
        List<NotaryOrderInfoResponse> list = new ArrayList<NotaryOrderInfoResponse>();


        TnqBillRespFeignV2 tnqBillRespFeignV2=getBillInfo(orderNos,caseInfo.getTenantCode());
        if(tnqBillRespFeignV2==null){
            throw new CjjClientException(NOTARY_NO_ORDER_ERROR_CODE, NOTARY_NO_ORDER_ERROR_MSG);
        }

        tnqBillRespFeignV2.getLoanList().stream().filter(loanVO -> (loanVO.getOverDueDays()!=null && loanVO.getOverDueDays()>0)).forEach(loanVO ->{

            NotaryOrderInfoResponse response = notaryOrderInfoConverter(loanVO);
            if(response==null){
                return;

            }

            //判断是否在申请中
            PlcNotaryInfo pni = notaryRepository.getPlcNotaryInfoByOrderNOAndStatus(loanVO.getBillNo(),Arrays.asList(
                    NotaryStatusEnum.FAIL.getCode(),
                    NotaryStatusEnum.CANCEL.getCode(),NotaryStatusEnum.CASE_CLOSED.getCode()));
            if(pni!=null){
               return;
            }
            String mode = getFeaturehubValue(configs.getNotaryOrderNoLableKey(), loanVO.getBillNo());
            log.info("notary-mode:{}",mode);
            if(StringUtils.isBlank(mode)){
                return;
            }
            if("1".equals(mode)){
                response.setBusinessMode(NotaryBusinessModeEnum.LOAN.getCode());
                list.add(response);
            }else if("2".equals(mode)){
                response.setBusinessMode(NotaryBusinessModeEnum.GUARANTEE.getCode());
                list.add(response);
            }
        });
        if(CollectionUtils.isEmpty(list)){
            throw new CjjClientException(NOTARY_NO_ORDER_ERROR_CODE, NOTARY_NO_ORDER_ERROR_MSG);
        }
        return list.stream().sorted(Comparator.comparing(NotaryOrderInfoResponse::getUnpaidAmount,Comparator.reverseOrder()).thenComparing(NotaryOrderInfoResponse::getOverdueDays,Comparator.reverseOrder())).collect(Collectors.toList());
    }

    public String getFeaturehubValue(String key, String orderNo){
        // key未配置保护
        if (StringUtils.isBlank(key)) {
            return StringUtils.EMPTY;
        }
        // 获取输入项值
        Map<String, String> value = featureStoreService.fetchFeatureValues(Collections.singletonList(key),
                orderNo,
                FeatureIdTypeEnum.STG_ORD_NO.name());

        return value.get(key);
    }

    /**
     * 是否是赋强公证订单-使用【赋强公证】离线特征
     *
     * @param orderNo 订单号
     * @return boolean true
     */
    public boolean isNotaryOrder(String orderNo) {
        String featureValue = this.getFeaturehubValue(configs.getNotaryOrderNoLableKey(), orderNo);
        return NotaryBusinessModeEnum.LOAN.getFeatureValue().equals(featureValue) ||
                NotaryBusinessModeEnum.GUARANTEE.getFeatureValue().equals(featureValue);
    }

    /**
     * 是否是赋强公证订单-使用【赋强公证-贷中】离线特征
     *
     * @param orderNo 订单号
     * @return boolean true
     */
    public boolean isNotaryOrderUseLoaningOrderLabel(String orderNo) {
        String featureValue = this.getNotaryLoaningOrderNoLabelValue(orderNo);
        return NotaryBusinessModeEnum.LOAN.getFeatureValue().equals(featureValue) ||
                NotaryBusinessModeEnum.GUARANTEE.getFeatureValue().equals(featureValue);
    }

    /**
     * 获取赋强公证订单-使用【赋强公证-贷中】离线特征
     *
     * @param orderNo 订单号
     * @return String
     */
    public String getNotaryLoaningOrderNoLabelValue(String orderNo) {
        return this.getFeaturehubValue(configs.getNotaryLoaningOrderNoLabelKey(), orderNo);
    }

    public NotaryOrderInfoResponse notaryOrderInfoConverter(LoanInfoNewItemFeignV2 loanVO){





        // 总金额
        AtomicInteger unpaidAmount = new AtomicInteger(0);
        // 本金
        AtomicInteger unpaidPrincipal = new AtomicInteger(0);
        // 利息
        AtomicInteger interest = new AtomicInteger(0);
        // 罚息
        AtomicInteger fee = new AtomicInteger(0);
        // 违约金
        AtomicInteger lateFee = new AtomicInteger(0);
        // 担保费
        AtomicInteger warrentyFee = new AtomicInteger(0);
        // 提前结清手续费
        AtomicInteger prepaymentFee = new AtomicInteger(0);
        // 其他费用
        AtomicInteger otherFee = new AtomicInteger(0);
        //逾期天数
        AtomicInteger overDueDays = new AtomicInteger(0);


        loanVO.getTermList().forEach(term -> {
            if(term.getOverDueDays()!=null&&term.getOverDueDays()>0&&term.getOverDueDays()>overDueDays.get()){
                overDueDays.set(term.getOverDueDays());
            }
            Optional.ofNullable(term.getBnpList()).ifPresent(bnpList -> {
                bnpList.stream()
                        .filter(bnp -> bnpTypes.contains(bnp.getBnpType()))
                        .forEach(bnp -> {
                            if (BnpTypeEnum.PRINCIPAL.getBnpType().equals(bnp.getBnpType())) {
                                                unpaidPrincipal.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                            }else if (BnpTypeEnum.INTEREST.getBnpType().equals(bnp.getBnpType())) {
                                                interest.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                            }else if (BnpTypeEnum.PENALTY.getBnpType().equals(bnp.getBnpType())) {
                                                fee.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                            }else if (BnpTypeEnum.LATE_FEE.getBnpType().equals(bnp.getBnpType())) {
                                lateFee.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                            }else if (BnpTypeEnum.GUARANTEE_FEE.getBnpType().equals(bnp.getBnpType())) {
                                warrentyFee.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                                otherFee.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());

                            }else if (BnpTypeEnum.ADV_SETTLE_FEE.getBnpType().equals(bnp.getBnpType())) {
                                prepaymentFee.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                                otherFee.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                            }

                            unpaidAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                        });
            });
        });

        NotaryOrderInfoResponse response = new NotaryOrderInfoResponse();
        response.setOrderNo(loanVO.getBillNo());
        response.setOverdueDays(overDueDays.get());
        response.setUnpaidPrincipal(PriceFormatUtils.transformRmb(unpaidPrincipal.get()));
        response.setInterest(PriceFormatUtils.transformRmb(interest.get()));
        response.setFee(PriceFormatUtils.transformRmb(fee.get()));
        response.setLateFee(PriceFormatUtils.transformRmb(lateFee.get()));
        response.setWarrentyFee(PriceFormatUtils.transformRmb(warrentyFee.get()));
        response.setPrepaymentFee(PriceFormatUtils.transformRmb(prepaymentFee.get()));
        response.setOtherFee(PriceFormatUtils.transformRmb(otherFee.get()));
        response.setUnpaidAmount(PriceFormatUtils.transformRmb(unpaidAmount.get()));
        return response;
    }

    public List<NotaryContractResponse> queryContractByOrderNo(String orderNo,String uid,String businessMode){

        QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid(uid);
        querySnapshotsReq.setBizSerial(orderNo);
        querySnapshotsReq.setTemplateCodes(new ArrayList<String>());
        List<SnapshotResponse> list = esignFeignDelegator.querySnapshotsInfo(querySnapshotsReq);
        List<NotaryContractResponse> notaryContractResponses = new ArrayList<>();
        if(CollectionUtils.isEmpty(list)){
            return notaryContractResponses;
        }
        List<String> protocolTypes =new ArrayList<>();
        protocolTypes.add(Constants.NotaryProtocolTypes.LOAN_NAME);
        if(NotaryBusinessModeEnum.GUARANTEE.getCode().equals(businessMode)){
            protocolTypes.add(Constants.NotaryProtocolTypes.GUARANTEE_NAME);
        }
        list.stream().filter(esign->protocolTypes.contains(esign.getProtocolType())).forEach(esign->{
            NotaryContractResponse notaryContractResponse = new NotaryContractResponse();
            notaryContractResponse.setContractName(esign.getName());
            notaryContractResponse.setContractCode(esign.getTemplateCode());
            if(Constants.NotaryProtocolTypes.LOAN_NAME.equals(esign.getProtocolType())){
                notaryContractResponse.setContractType(NotaryBusinessModeEnum.LOAN.getCode());
            }else{
                notaryContractResponse.setContractType(NotaryBusinessModeEnum.GUARANTEE.getCode());
            }
            Map<String, String> params = JSONObject.parseObject(esign.getParams(), Map.class);
            String contractNo = StringUtils.isNotBlank(getContractNoNew(params)) ?
                    getContractNoNew(params) : esign.getSnapshotId().toString();
            String signDay = getSignDay(JSON.parseObject(esign.getParams(),new TypeReference<HashMap<String, String>>() {}));
            if(StringUtils.isNotBlank(signDay)){
                notaryContractResponse.setContractNo(contractNo);
                notaryContractResponse.setAgreementDate(DateUtil.parseDate(signDay).toJdkDate());
                notaryContractResponses.add(notaryContractResponse);
            }
        });

        return notaryContractResponses.stream().sorted(Comparator.comparing(NotaryContractResponse::getAgreementDate).reversed()).collect(Collectors.toList());
    }

    public String getSignDay(Map<String,String> param){
        String signDay = DateUtils.getDateByYmd(param.get("signDay"));
        if(StringUtils.isBlank(signDay)){
            signDay = DateUtils.getDateByYmd(param.get("signDate"));
        }
        return signDay;
    }

    public ReconContractResponse reconContract(ReconContractRequest reconContractRequest){
        ContractReconSubmitReq contractReconSubmitReq = new ContractReconSubmitReq();
        contractReconSubmitReq.setTemplateCodes(Arrays.asList(reconContractRequest.getContractCode()));
        contractReconSubmitReq.setUid(reconContractRequest.getUid());
        contractReconSubmitReq.setBizSerial(reconContractRequest.getOrderNo());
        contractReconSubmitReq.setEmail("xxx@lattebank.com");
        contractReconSubmitReq.setSystemSource("ares");
        contractReconSubmitReq.setDirectRecon(true);
        contractReconSubmitReq.setOperator(reconContractRequest.getOperator());
        contractReconSubmitReq.setBatchNo(IdUtil.fastSimpleUUID());
        ContractReconResp contractReconResp = contractFeignClient.contractReconSubmit(contractReconSubmitReq);
        ReconContractResponse reconContractResponse = new ReconContractResponse();
        reconContractResponse.setReconDesc(contractReconResp.getReconInfo().get(0).getReconDesc());
        reconContractResponse.setReconStatus(contractReconResp.getReconInfo().get(0).getReconStatus());
        reconContractResponse.setTemplateCode(contractReconResp.getReconInfo().get(0).getTemplateCode());
        return reconContractResponse;
    }

    public List<RepayPlantResponse> createRepayPlant(RepayPlantRequest repayPlantRequest){
        TnqBillRespFeignV2 tnqBillRespFeignV2=getBillInfo(Arrays.asList(repayPlantRequest.getOrderNo()),repayPlantRequest.getTenantCode());
        if (tnqBillRespFeignV2 == null) {
            return null;
        }
        List<LoanInfoNewItemFeignV2> loanInfoNewItemFeignV2List = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanInfoNewItemFeignV2List)) {
            return null;
        }
        if(repayPlantRequest.getStopCallDay().intValue()>configs.getMaxNotaryStopDay().intValue()){
            throw new CjjClientException(NOTARY_NO_MAX_STOP_DAY, StrFormatter.format(NOTARY_NO_MAX_STOP_DAY_MSG,configs.getMaxNotaryStopDay()));
        }
        List<RepayPlantResponse> repayPlantResponses = new ArrayList<>();
        Map<String,Integer> mapRepay = new TreeMap();
        //获取当前年月日然后计算停催后的日期
        DateTime dateTime = DateUtil.offsetDay(new Date(),repayPlantRequest.getStopCallDay());
        Date stopDate = DateUtil.beginOfDay(dateTime);
        loanInfoNewItemFeignV2List.forEach(loanInfoNewItemFeignV2 -> {
            Optional.ofNullable(loanInfoNewItemFeignV2.getTermList())
                    .ifPresent(termList -> {
                        termList.forEach(term -> {
                            // 总金额
                            AtomicInteger unpaidAmount = new AtomicInteger(0);

                            Optional.ofNullable(term.getBnpList()).ifPresent(bnpList -> {
                                bnpList.stream()
                                        .filter(bnp -> Arrays.asList("PENALTY","PRINCIPAL","INTEREST","GUARANTEE_FEE").contains(bnp.getBnpType()))
                                        .forEach(bnp -> {
                                            unpaidAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                                        });
                            });
                            if(unpaidAmount.get()>0){
                                String key = DateUtil.formatDate(term.getPmtDueDate());
                                if(stopDate.after(term.getPmtDueDate())){
                                    key = DateUtil.formatDate(stopDate);
                                }
                                Integer amount = mapRepay.get(key);
                                if(amount==null){
                                    amount=0;
                                }
                                amount=amount+unpaidAmount.get();
                                mapRepay.put(key,amount);
                            }

                        });
                    });
        });
        for (Map.Entry<String, Integer> entry : mapRepay.entrySet()) {

            RepayPlantResponse response = new RepayPlantResponse();
            response.setRepayAmount(PriceFormatUtils.transformRmb(entry.getValue()));
            response.setRepayDate(entry.getKey());
            response.setSerialNo(repayPlantResponses.size()+1);
            repayPlantResponses.add(response);
        }


        return repayPlantResponses;
    }


    public TnqBillRespFeignV2 getBillInfo(List<String> loanNos,String tenantCode){
        BillInfoReq billInfoReq = new BillInfoReq();
        billInfoReq.setTenantCode(tenantCode);
        billInfoReq.setLoanNos(loanNos);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = collectionChannelFeignClient.getBillInfo(billInfoReq);
        return tnqBillRespFeignV2;
    }

    public CommonResult apply(NotaryApplyRequest notaryApplyRequest){

        CommonResult commonResult = validApply(notaryApplyRequest);
        if(commonResult!=null){
            return commonResult;
        }

        if(notaryApplyRequest.getStopCallInfo().getStopCallDay().intValue()>configs.getMaxNotaryStopDay().intValue()){
            throw new CjjClientException(NOTARY_NO_MAX_STOP_DAY, StrFormatter.format(NOTARY_NO_MAX_STOP_DAY_MSG,configs.getMaxNotaryStopDay()));
        }

        PlcNotaryInfo pni = notaryRepository.getPlcNotaryInfoByOrderNOAndStatus(notaryApplyRequest.getOrderInfo().getOrderNo(),Arrays.asList(
                NotaryStatusEnum.FAIL.getCode(),
                NotaryStatusEnum.CANCEL.getCode(),NotaryStatusEnum.CASE_CLOSED.getCode()));
        if(pni!=null){
            throw new CjjClientException(NOTARY_NO_ORDER_ERROR_CODE, NOTARY_NO_ORDER_ERROR_MSG);

        }


        String businessNo = IdGenerator.createBusinessNo();
        //判断欠款总额是否变化
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(notaryApplyRequest.getCaseNumber());

        TnqBillRespFeignV2 tnqBillRespFeignV2=getBillInfo(Arrays.asList(notaryApplyRequest.getOrderInfo().getOrderNo()),caseInfo.getTenantCode());


        NotaryOrderInfoResponse notaryOrderInfoResponse = notaryOrderInfoConverter(tnqBillRespFeignV2.getLoanList().get(0));
        if(notaryOrderInfoResponse.getUnpaidAmount().compareTo(notaryApplyRequest.getOrderInfo().getUnpaidAmount())!=0){
            return new CommonResult(false, 422, "发起的内容中，订单信息不符合要求，请重新调整后发起！");
        }
        //校验是否停催- 不校验
//        boolean boolStop = stopCollectionRepository.checkStopCollection(notaryApplyRequest.getCaseNumber());
//        if(!boolStop){
//            return new CommonResult(false, 422, "该案件已在停催中，不能停催");
//        }

        //上传身份证信息
        Map<String,String> idcardMap = uploadIdCard(caseInfo.getUid(),businessNo,notaryApplyRequest.getOperId());

        //获取协议
        Map<String, NotaryContractInfo> esignMap = uploadEsign(businessNo,notaryApplyRequest,caseInfo.getUid(),notaryApplyRequest.getOperId().toString());
        //落数据
        //保存停催信息
        saveNotaryStopCall(businessNo,notaryApplyRequest.getStopCallInfo());
        //保存订单信息
        NotaryOrderModel orderInfo = notaryApplyRequest.getOrderInfo();
        orderInfo.setLateFee(BigDecimal.ZERO);
        orderInfo.setWarrentyFee(BigDecimal.ZERO);
        orderInfo.setPrepaymentFee(BigDecimal.ZERO);
        BigDecimal amount = orderInfo.getUnpaidPrincipal().add(orderInfo.getInterest()).add(orderInfo.getFee()).add(orderInfo.getWarrentyFee());
        orderInfo.setUnpaidAmount(amount);
        saveNotaryOrderInfo(businessNo,orderInfo);
        //保存还款计划
        saveNotaryRepayPlant(businessNo,notaryApplyRequest.getOrderInfo().getOrderNo(),notaryApplyRequest.getRepaymentList());

        //保存时间
        saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_EVENT,"",notaryApplyRequest.getOperId(),NotaryShowPageEnum.NO);
        //保存公证信息
        saveNotaryInfo(businessNo,notaryApplyRequest.getOperId(),notaryApplyRequest,null);

        try{
            NotaryCreateReq notaryCreateReq = buildNotaryCreate(notaryApplyRequest,idcardMap,esignMap,caseInfo, tnqBillRespFeignV2.getLoanList().get(0));
            //发起公证申请
            NotaryCreateResponse notaryCreateResponse = notaryGwService.notaryCreate(notaryCreateReq);
            log.info("notaryCreateResponse:{}",notaryCreateResponse);
            if(Constants.SUCCESS_CODE.equals(notaryCreateResponse.getCode())){
                PlcNotaryInfo update = new PlcNotaryInfo();
                update.setApplyBusId(notaryCreateResponse.getBusId());
                notaryRepository.updateNotaryInfoByBusinessNo(update,businessNo);
                saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_SUCCESS_EVENT,Constants.NotaryTimeLineMsg.SUCCESS,notaryApplyRequest.getOperId(),NotaryShowPageEnum.NO);
                //锁单
                saveNotaryCollectionLock(businessNo,caseInfo.getCaseNumber(),NotaryBusinessTypeEnum.valueOf(notaryApplyRequest.getBusinessScene()));

                return new CommonResult(true, 200, "成功");

            }else{
                PlcNotaryInfo update = new PlcNotaryInfo();
                update.setStatus(NotaryStatusEnum.FAIL.getCode());
                update.setRemark(notaryCreateResponse.getMsg());
                notaryRepository.updateNotaryInfoByBusinessNo(update,businessNo);
                saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_FAIL_EVENT,notaryCreateResponse.getMsg(),notaryApplyRequest.getOperId(),NotaryShowPageEnum.NO);

                return new CommonResult(false, 422, notaryCreateResponse.getMsg());

            }
        }catch (Exception e){
            PlcNotaryInfo update = new PlcNotaryInfo();
            update.setStatus(NotaryStatusEnum.FAIL.getCode());
            update.setRemark(Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG);
            notaryRepository.updateNotaryInfoByBusinessNo(update,businessNo);
            saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_FAIL_EVENT,Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG,notaryApplyRequest.getOperId(),NotaryShowPageEnum.NO);

            log.error("apply:{},error:{}",notaryApplyRequest,e);
            return new CommonResult(false, 422, "发起失败异常请重新再试");
        }
    }
    public CommonResult validApply(NotaryApplyRequest notaryApplyRequest){
        if(notaryApplyRequest==null){
            return new CommonResult(false, 422, "发起的内容中，所有字段不符合要求，请重新调整后发起！");
        }
        if(StringUtils.isBlank(notaryApplyRequest.getBusinessScene())){
            return new CommonResult(false, 422, "发起的内容中，业务场景不符合要求，请重新调整后发起！");
        }
        if(StringUtils.isBlank(notaryApplyRequest.getBusinessMode())){
            return new CommonResult(false, 422, "发起的内容中，业务模式不符合要求，请重新调整后发起！");
        }
        if(StringUtils.isBlank(notaryApplyRequest.getCaseNumber())){
            return new CommonResult(false, 422, "发起的内容中，客户编号不符合要求，请重新调整后发起！");
        }
        if(notaryApplyRequest.getOrderInfo()==null){
            return new CommonResult(false, 422, "发起的内容中，订单信息不符合要求，请重新调整后发起！");
        }
        if(notaryApplyRequest.getStopCallInfo()==null||
                StringUtils.isBlank(notaryApplyRequest.getStopCallInfo().getStopCallReason())||
                notaryApplyRequest.getStopCallInfo().getStopCallDay()==null){
            return new CommonResult(false, 422, "发起的内容中，停催信息不符合要求，请重新调整后发起！");
        }
        if(CollectionUtils.isEmpty(notaryApplyRequest.getContractList())){
            return new CommonResult(false, 422, "发起的内容中，合同文件不符合要求，请重新调整后发起！");
        }
        if(NotaryBusinessModeEnum.GUARANTEE.getCode().equals(notaryApplyRequest.getBusinessMode())){
            Optional<NotaryContractModel> optional = notaryApplyRequest.getContractList().stream().filter(contract->NotaryBusinessModeEnum.GUARANTEE.getCode().equals(contract.getContractType())).findFirst();
            if(!optional.isPresent()){
                return new CommonResult(false, 422, "发起的内容中，合同文件不符合要求，请重新调整后发起！");
            }
        }

        Optional<NotaryContractModel> optional = notaryApplyRequest.getContractList().stream().filter(contract->NotaryBusinessModeEnum.LOAN.getCode().equals(contract.getContractType())).findFirst();
        if(!optional.isPresent()){
            return new CommonResult(false, 422, "发起的内容中，合同文件不符合要求，请重新调整后发起！");
        }

        if(CollectionUtils.isEmpty(notaryApplyRequest.getRepaymentList())){
            return new CommonResult(false, 422, "发起的内容中，合同文件不符合要求，请重新调整后发起！");
        }

        if(StringUtils.isBlank(notaryApplyRequest.getRemark())||notaryApplyRequest.getRemark().length()>20){
            return new CommonResult(false, 422, "发起的内容中，发起理由不符合要求，请重新调整后发起！");
        }

        if(notaryApplyRequest.getOperId()==null){
            return new CommonResult(false, 422, "发起的内容中，操作人不符合要求，请重新调整后发起！");
        }
        return null;




    }

    public Map<String,String> uploadIdCard(String uid,String businessNo,Long operatorId){
        try{
            GeneralQueryImgInfo generalQueryImgInfo = new GeneralQueryImgInfo();
            generalQueryImgInfo.setBizImgType("idcard");
            generalQueryImgInfo.setQueryBase64(true);
            generalQueryImgInfo.setQueryLatestPhoto(true);
            generalQueryImgInfo.setUid(uid);
            Map<String,String> imageMap = new HashMap<>();
            List<QueryImageInfoResp> list = imagedataFeignClient.generalQueryImgInfo(generalQueryImgInfo);
            list.stream().forEach(imagebo->{
                imageMap.put(imagebo.getImgType(),ImageUtil.base64ToJpg(Constants.TMP_ZIP_FOLDER,imagebo.getImgBase64()));
            });
            File idcardFront = new File(imageMap.get(IdCardImgEnum.IDCARD_FRONT.getCode()));
            //上传赋强公证 身份证正面
            imageMap.put(IdCardImgEnum.IDCARD_FRONT.getCode(), saveNotaryFileInfo(idcardFront,businessNo,IdCardImgEnum.IDCARD_FRONT.getDesc(),StageEnum.APPLY,FileTypeEnum.CUSTOMER));


            File idcardBack = new File(imageMap.get(IdCardImgEnum.IDCARD_BACK.getCode()));
            //上传赋强公证 身份证反面
            imageMap.put(IdCardImgEnum.IDCARD_BACK.getCode(), saveNotaryFileInfo(idcardBack,businessNo,IdCardImgEnum.IDCARD_BACK.getDesc(),StageEnum.APPLY,FileTypeEnum.CUSTOMER));

            //上传oss 身份证正面
            boolean bool = ossService.uploadFile(bucketName,Constants.SUYUAN_FOLDER_NAME,idcardFront);
            if(!bool){
                throw new CjjClientException(UPLOAD_FILE_ERROR_CODE, UPLOAD_FILE_ERROR_MSG);
            }
            saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.UPLOAD_IDCARD_FRONT,"",operatorId,NotaryShowPageEnum.NO);
            //上传oss 身份证反面
            boolean ossbool = ossService.uploadFile(bucketName,Constants.SUYUAN_FOLDER_NAME,idcardBack);
            if(!ossbool){
                throw new CjjClientException(UPLOAD_FILE_ERROR_CODE, UPLOAD_FILE_ERROR_MSG);
            }
            saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.UPLOAD_IDCARD_BACK,"",operatorId,NotaryShowPageEnum.NO);
            return imageMap;
        }catch (Exception e){
            log.error("uploadIdCard:{}",e);
            throw new CjjClientException(UPLOAD_FILE_ERROR_CODE, UPLOAD_FILE_ERROR_MSG);
        }

    }

    public Map<String, NotaryContractInfo> uploadEsign(String businessNo, NotaryApplyRequest notaryApplyRequest, String uid, String userId){
        Map<String, NotaryContractInfo> contract = new HashMap<>();

        //获取小贷协议
        Optional<NotaryContractModel> optLoan = notaryApplyRequest.getContractList().stream().
                filter(ncm->NotaryBusinessModeEnum.LOAN.getCode().equals(ncm.getContractType())).findFirst();
        if(!optLoan.isPresent()){
            throw new CjjClientException(LOAN_CONTRACT_ERROR_CODE, LOAN_CONTRACT_ERROR_MSG);
        }
        ContractReconReq reconReq = new ContractReconReq();
        reconReq.setUid(uid);
        reconReq.setBizSerial(notaryApplyRequest.getOrderInfo().getOrderNo());
        reconReq.setTemplateCodes(Arrays.asList(optLoan.get().getContractCode()));
        ContractReconResp loanReconResp = contractFeignClient.contractReconQuery(reconReq);
        QuerySnapshotsReq loanSnapshotsReq = new QuerySnapshotsReq();
        loanSnapshotsReq.setUid(uid);
        loanSnapshotsReq.setBizSerial(notaryApplyRequest.getOrderInfo().getOrderNo());
        loanSnapshotsReq.setTemplateCodes(Arrays.asList(optLoan.get().getContractCode()));
        List<SnapshotResponse> loanSnapshotRes = esignFeignDelegator.querySnapshotsInfo(loanSnapshotsReq);
        Long snapshotId = null;
        if (CollectionUtils.isNotEmpty(loanSnapshotRes)) {
            SnapshotResponse snapshotResponse = loanSnapshotRes.get(0);
            snapshotId = snapshotResponse.getSnapshotId();
        }
        if(loanReconResp==null||CollectionUtils.isEmpty(loanReconResp.getReconInfo())||!"S".equals(loanReconResp.getReconInfo().get(0).getReconStatus())){
            throw new CjjClientException(LOAN_CONTRACT_ERROR_CODE, LOAN_CONTRACT_ERROR_MSG);
        }
        saveEsignToSuyuan(loanReconResp,businessNo,optLoan.get(),contract,userId, snapshotId);

        //判断是否融担
        if(NotaryBusinessModeEnum.GUARANTEE.getCode().equals(notaryApplyRequest.getBusinessMode())){
            Optional<NotaryContractModel> optGurantee = notaryApplyRequest.getContractList().stream().
                    filter(ncm->NotaryBusinessModeEnum.GUARANTEE.getCode().equals(ncm.getContractType())).findFirst();
            if(!optGurantee.isPresent()){
                throw new CjjClientException(GUARANTEE_CONTRACT_ERROR_CODE, GUARANTEE_CONTRACT_ERROR_MSG);
            }
            ContractReconReq guaranteeReq = new ContractReconReq();
            guaranteeReq.setUid(uid);
            guaranteeReq.setBizSerial(notaryApplyRequest.getOrderInfo().getOrderNo());
            guaranteeReq.setTemplateCodes(Arrays.asList(optGurantee.get().getContractCode()));
            ContractReconResp guteReconResp = contractFeignClient.contractReconQuery(guaranteeReq);

            QuerySnapshotsReq guaranteeSnapshotsReq = new QuerySnapshotsReq();
            guaranteeSnapshotsReq.setUid(uid);
            guaranteeSnapshotsReq.setBizSerial(notaryApplyRequest.getOrderInfo().getOrderNo());
            guaranteeSnapshotsReq.setTemplateCodes(Arrays.asList(optLoan.get().getContractCode()));
            List<SnapshotResponse> guaranteeList = esignFeignDelegator.querySnapshotsInfo(guaranteeSnapshotsReq);
            Long guaranteeSnapshotsId = null;
            if (CollectionUtils.isNotEmpty(guaranteeList)) {
                SnapshotResponse snapshotResponse = guaranteeList.get(0);
                guaranteeSnapshotsId = snapshotResponse.getSnapshotId();
            }
            if(guteReconResp==null||CollectionUtils.isEmpty(guteReconResp.getReconInfo())||!"S".equals(guteReconResp.getReconInfo().get(0).getReconStatus())){
                throw new CjjClientException(GUARANTEE_CONTRACT_ERROR_CODE, GUARANTEE_CONTRACT_ERROR_MSG);
            }
            saveEsignToSuyuan(guteReconResp,businessNo,optGurantee.get(),contract,userId, guaranteeSnapshotsId);
        }

        return contract;
    }

    public void saveEsignToSuyuan(ContractReconResp loanReconResp,String businessNo,NotaryContractModel notaryContractModel,Map<String, NotaryContractInfo> contract,String userId, Long snapshotId){
        //进行上传
        ContractReconResp.ReconInfo reconInfo = loanReconResp.getReconInfo().get(0);
        NotaryContractInfo notaryContractInfo = new NotaryContractInfo();
        Map<String, String> params = reconInfo.getParams();
        params.put(Constants.SNAPSHOT_ID, snapshotId.toString());
        notaryContractInfo.setParam(params);
        notaryContractInfo.setFileName(reconInfo.getFileName());
        notaryContractInfo.setContractType(reconInfo.getTemplateCode());
        String pathName = Constants.TMP_ZIP_FOLDER+"/"+IdUtil.fastSimpleUUID()+reconInfo.getFileName();
        File file = new File(pathName);
        try{
            FileUtils.copyInputStreamToFile(ossService.downloadFile(configs.getContractReconBucketName(),reconInfo.getFilePath()),file);
            //上传
            ossService.uploadFile(bucketName,Constants.SUYUAN_FOLDER_NAME,file);
            FileTypeEnum fileTypeEnum = FileTypeEnum.LOAN;
            if(NotaryBusinessModeEnum.GUARANTEE.getCode().equals(notaryContractModel.getContractType())){
                fileTypeEnum=FileTypeEnum.GUARANTEE;
            }
            notaryContractInfo.setFileId(saveNotaryFileInfo(file,businessNo,reconInfo.getFileName(),StageEnum.APPLY,fileTypeEnum));
            log.info("contractReconResp:{}", JSON.toJSONString(notaryContractInfo));

            PlcNotaryEsignInfo esignInfo = new PlcNotaryEsignInfo();
            esignInfo.setBusinessNo(businessNo);
            esignInfo.setTemplateCode(notaryContractModel.getContractCode());
            esignInfo.setEsignType(notaryContractModel.getContractType());
            notaryRepository.savePlcNotaryEsign(esignInfo);
            saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,NotaryBusinessModeEnum.valueOf(notaryContractModel.getContractType()).getDesc()+"协议","",Long.valueOf(userId),NotaryShowPageEnum.NO);

        }catch (Exception e){
            log.error("contractReconResp:{}", e);
            throw new CjjClientException(UPLOAD_FILE_ERROR_CODE, UPLOAD_FILE_ERROR_MSG);
        }
        contract.put(notaryContractModel.getContractType(),notaryContractInfo);
    }


    public String saveNotaryFileInfo(File file,String businessNo,String fileName,StageEnum stageEnum,FileTypeEnum fileTypeEnum) {
        NotaryFileUrlResponse notaryFileUrlResponse = notaryGwService.queryFileUrl(file);
        String contentMd5 =null;
        try{
            byte[] bytes = NotaryApiService.encryptMD5(FileUtils.readFileToByteArray(new File(notaryFileUrlResponse.getZipPath())));
            contentMd5 = Base64.getEncoder().encodeToString(bytes);
        }catch (Exception e){
            log.error("saveNotaryFileInfo:{}",e);
            throw new CjjClientException(NOTARY_FILE_UPLOAD_ERROR_CODE,
                    NOTARY_FILE_UPLOAD_ERROR_MSG);

        }
        NotaryUploadFileResponse notaryModel = notaryGwService.uploadFile(notaryFileUrlResponse.getUploadUrl(), contentMd5, notaryFileUrlResponse.getZipPath());
        if(notaryModel==null||StringUtils.isBlank(notaryModel.getFileId())){
            throw new CjjClientException(NOTARY_FILE_UPLOAD_ERROR_CODE,
                    NOTARY_FILE_UPLOAD_ERROR_MSG);
        }
        log.info("notaryModel:{}",JSON.toJSON(notaryModel));
        String fileId =notaryFileUrlResponse.getFileId();



        PlcNotaryFileInfo plcNotaryFileInfo = new PlcNotaryFileInfo();
        plcNotaryFileInfo.setBusinessNo(businessNo);
        plcNotaryFileInfo.setStage(stageEnum.getCode());
        plcNotaryFileInfo.setFileType(fileTypeEnum.getCode());
        plcNotaryFileInfo.setFileName(fileName);
        plcNotaryFileInfo.setFileBucket(bucketName);
        plcNotaryFileInfo.setFilePath(Constants.SUYUAN_FOLDER_NAME+"/"+file.getName());
        plcNotaryFileInfo.setFileId(fileId);

        notaryRepository.saveNotaryFileInfo(plcNotaryFileInfo);
        return fileId;
    }


    public String saveNotaryFileRecord(String ossName,String businessNo,String name,StageEnum stageEnum,FileTypeEnum fileTypeEnum) {
        String fileId = "";
        PlcNotaryFileInfo plcNotaryFileInfo = new PlcNotaryFileInfo();
        plcNotaryFileInfo.setBusinessNo(businessNo);
        plcNotaryFileInfo.setStage(stageEnum.getCode());
        plcNotaryFileInfo.setFileType(fileTypeEnum.getCode());
        plcNotaryFileInfo.setFileName(name);
        plcNotaryFileInfo.setFileBucket(bucketName);
        plcNotaryFileInfo.setFilePath(ossName);
        plcNotaryFileInfo.setFileId(fileId);
        notaryRepository.saveNotaryFileInfo(plcNotaryFileInfo);
        return fileId;
    }



    public void saveNotaryCollectionLock(String businessNo, String caseNumber,NotaryBusinessTypeEnum notaryBusinessTypeEnum){
        PlcCollectionLock plcCollectionLock = new PlcCollectionLock();
        plcCollectionLock.setBusinessNo(businessNo);
        plcCollectionLock.setBusinessType(notaryBusinessTypeEnum.getCode());
        plcCollectionLock.setStatus(CollectionLockStatusEnum.LOCK.getCode());
        plcCollectionLock.setCaseNumber(caseNumber);
        plcCollectionLock.setExpireDate(getLoclDate());
        plcCollectionLock.setRemark("公证");
        notaryRepository.saveNotaryCollectionLock(plcCollectionLock);
    }

    public Date getLoclDate(){
        return DateUtil.beginOfDay(DateUtil.offsetDay(new Date(),configs.getCollectionLockDay()).toJdkDate()).toJdkDate();
    }


    public void saveNotaryStopCall(String businessNo,NotaryStopCallModel stopCallInfo){
        PlcNotaryStopCall plcNotaryStopCall = new PlcNotaryStopCall();
        plcNotaryStopCall.setBusinessNo(businessNo);
        plcNotaryStopCall.setStopCallDay(stopCallInfo.getStopCallDay());
        plcNotaryStopCall.setStopCallReason(stopCallInfo.getStopCallReason());
        notaryRepository.saveNotaryStopCall(plcNotaryStopCall);
    }

    public void saveNotaryOrderInfo(String businessNo, NotaryOrderModel notaryOrderModel){
        PlcNotaryOrderInfo plcNotaryOrderInfo = new PlcNotaryOrderInfo();
        plcNotaryOrderInfo.setBusinessNo(businessNo);
        plcNotaryOrderInfo.setOrderNo(notaryOrderModel.getOrderNo());
        plcNotaryOrderInfo.setOverdueDays(notaryOrderModel.getOverdueDays());
        plcNotaryOrderInfo.setUnpaidPrincipal(notaryOrderModel.getUnpaidPrincipal());
        plcNotaryOrderInfo.setInterest(notaryOrderModel.getInterest());
        plcNotaryOrderInfo.setFee(notaryOrderModel.getFee());
        plcNotaryOrderInfo.setLateFee(notaryOrderModel.getLateFee());
        plcNotaryOrderInfo.setWarrentyFee(notaryOrderModel.getWarrentyFee());
        plcNotaryOrderInfo.setPrepaymentFee(notaryOrderModel.getPrepaymentFee());
        plcNotaryOrderInfo.setOtherFee(notaryOrderModel.getOtherFee());
        plcNotaryOrderInfo.setUnpaidAmount(notaryOrderModel.getUnpaidAmount());
        notaryRepository.saveNotaryOrderInfo(plcNotaryOrderInfo);
    }

    public void saveNotaryRepayPlant(String businessNo,String orderNo,List<RepayPlantResponse> repaymentList){
        Type type = new TypeToken<List<PlcNotaryRepayPlant>>() {
        }.getType();
        List<PlcNotaryRepayPlant> plcNotaryRepayPlants =modelMapper.map(repaymentList,type);
        plcNotaryRepayPlants.stream().forEach(repay->{
            repay.setBusinessNo(businessNo);
            repay.setOrderNo(orderNo);
        });
        notaryRepository.saveNotaryRepayPlant(plcNotaryRepayPlants);
    }

    public void saveNotaryTimeline(String businessNo,NotarySourceEnum notarySourceEnum,String event,String description,Long operatorId,NotaryShowPageEnum notaryShowPageEnum){
        PlcNotaryTimeline plcNotaryTimeline = new PlcNotaryTimeline();
        plcNotaryTimeline.setBusinessNo(businessNo);
        plcNotaryTimeline.setEvent(event);
        plcNotaryTimeline.setDescription(description);
        plcNotaryTimeline.setSource(notarySourceEnum.getType());
        plcNotaryTimeline.setOperatorId(operatorId);
        plcNotaryTimeline.setShowPage(notaryShowPageEnum.getType());
        notaryRepository.saveNotaryTimeline(plcNotaryTimeline);
    }

    public void saveNotaryInfo(String businessNo,Long userId,NotaryApplyRequest notaryApplyRequest,String applyBusId){
        PlcNotaryInfo plcNotaryInfo = new PlcNotaryInfo();
        plcNotaryInfo.setBusinessNo(businessNo);
        plcNotaryInfo.setCaseNumber(notaryApplyRequest.getCaseNumber());
        plcNotaryInfo.setOrderNo(notaryApplyRequest.getOrderInfo().getOrderNo());
        plcNotaryInfo.setBusinessMode(notaryApplyRequest.getBusinessMode());
        plcNotaryInfo.setBusinessScene(notaryApplyRequest.getBusinessScene());
        plcNotaryInfo.setApplyAt(new Date());
        plcNotaryInfo.setApplyBusId(applyBusId);
        plcNotaryInfo.setStatus(NotaryStatusEnum.APPLY_NOT_COMPLETED.getCode());
        plcNotaryInfo.setApplyExpireAt(getLoclDate());
        plcNotaryInfo.setApplyReason(notaryApplyRequest.getRemark());
        plcNotaryInfo.setOperatorId(userId);
        notaryRepository.saveNotaryInfo(plcNotaryInfo);
    }

    public String  getNotaryProductId(String productCode){
        String productId = configs.getNotaryProductConfig().get(productCode);
        if(StringUtils.isBlank(productId)){
            productId = configs.getNotaryConfigInfo().getProdcut();
        }
        return productId;
    }

    public NotaryCreateReq buildNotaryCreate(NotaryApplyRequest notaryApplyRequest,Map<String,String> idcardMap,Map<String, NotaryContractInfo> esignMap,CaseInfo caseInfo, LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2){


        NotaryCreateReq notaryCreateReq = new NotaryCreateReq();
        notaryCreateReq.setIouid(notaryApplyRequest.getOrderInfo().getOrderNo());
        notaryCreateReq.setProdcut(getNotaryProductId(loanInfoNewItemFeignV2.getProductCd()));
        notaryCreateReq.setFqgzsx("3");
        if(NotaryBusinessModeEnum.LOAN.getCode().equals(notaryApplyRequest.getBusinessMode())){
            notaryCreateReq.setCszqrmc(configs.getNotaryConfigInfo().getLoanName());
            notaryCreateReq.setFqzqrid(configs.getNotaryConfigInfo().getLoanId());
        }else{
            notaryCreateReq.setCszqrmc(configs.getNotaryConfigInfo().getGuaranteeName());
            notaryCreateReq.setFqzqrid(configs.getNotaryConfigInfo().getGuaranteeId());
        }

        NotaryCreateReq.Borrower borrower = new NotaryCreateReq.Borrower();
        borrower.setFrontFid(idcardMap.get(IdCardImgEnum.IDCARD_FRONT.getCode()));
        borrower.setReverseFid(idcardMap.get(IdCardImgEnum.IDCARD_BACK.getCode()));

        NotaryContractInfo loanInfo = esignMap.get(NotaryBusinessModeEnum.LOAN.getCode());
        PersonResp personResp = collectionChannelFeignClient.getPerson(caseInfo.getUid(),caseInfo.getTenantCode());
        borrower.setName(personResp.getName());
        borrower.setCardNo(personResp.getIdCard());
        borrower.setMobile(personResp.getMobile());
        borrower.setNation(personResp.getCustomerNation());
        borrower.setAddr(personResp.getIdCardAddress());
        notaryCreateReq.setBorrower(borrower);
        NotaryCreateReq.MeterialId  meterialId = new NotaryCreateReq.MeterialId();
        meterialId.setBorrowFid(Arrays.asList(loanInfo.getFileId()));

        NotaryContractInfo guaranteeInfo = esignMap.get(NotaryBusinessModeEnum.GUARANTEE.getCode());

        if(NotaryBusinessModeEnum.GUARANTEE.getCode().equals(notaryApplyRequest.getBusinessMode())){
            meterialId.setEnsureFid(Arrays.asList(guaranteeInfo.getFileId()));
        }

        notaryCreateReq.setMeterialIds(meterialId);

        notaryCreateReq.setApplyFormAutoFlag("1");

        NotaryCreateReq.BorrowerContract borrowerContract = new NotaryCreateReq.BorrowerContract();
        borrowerContract.setZqwsmc("还款协议");
        //清贷利息
        BigDecimal interest = null;
        //其它费用
        BigDecimal warrentyFee = null;
        //违约金
        BigDecimal fateFee = null;
        if (notaryApplyRequest.getBusinessScene().equals(NotaryBusinessTypeEnum.NEGOTIATE_REPAYMENT.getCode())) {
            interest = notaryApplyRequest.getOrderInfo().getInterest();
            warrentyFee = notaryApplyRequest.getOrderInfo().getOtherFee().setScale(2,RoundingMode.HALF_UP);
            fateFee= notaryApplyRequest.getOrderInfo().getLateFee().setScale(2,RoundingMode.HALF_UP);
        } else {
            interest = notaryApplyRequest.getOrderInfo().getInterest().add(notaryApplyRequest.getOrderInfo().getFee());
            warrentyFee = notaryApplyRequest.getOrderInfo().getWarrentyFee();
            fateFee=BigDecimal.ZERO;
        }
         
        //欠款金额
        String unpaidAmount = getUnpaidAmount(notaryApplyRequest);
        borrowerContract.setHkxyljqkze(unpaidAmount);
        borrowerContract.setHkxybj(notaryApplyRequest.getOrderInfo().getUnpaidPrincipal().toString());
        borrowerContract.setHkxylx(interest.toString());
        borrowerContract.setHkxywyj(fateFee.toString());
        borrowerContract.setHkxyqtfy(warrentyFee.toString());
        borrowerContract.setDkll(loanInfoNewItemFeignV2.getInterestRate().toString());
        borrowerContract.setHkxyFlag("1");
        borrowerContract.setHkxyhkze(unpaidAmount);
        // 还款协议的签订日期
        borrowerContract.setZqwsqsrq(DateUtils.convert2Str(new Date(), DateUtils.YMD2));
        borrowerContract.setYdbjze(PriceFormatUtils.getStringFormatValue(loanInfoNewItemFeignV2.getLoanPrin()).toString());
        borrowerContract.setZqwsbh(loanInfoNewItemFeignV2.getBillNo());
        if(NotaryBusinessModeEnum.LOAN.getCode().equals(notaryApplyRequest.getBusinessMode())){
            borrowerContract.setHkxyyhtmc(configs.getNotaryConfigInfo().getLoanContractName());
        }else{
            borrowerContract.setHkxyyhtmc(configs.getNotaryConfigInfo().getGuaranteeContractName());
        }

        List<NotaryCreateReq.Hkjh> hkjhs = new ArrayList<>();
        notaryApplyRequest.getRepaymentList().stream().forEach(repay->{
            NotaryCreateReq.Hkjh hkjh = new NotaryCreateReq.Hkjh();
            hkjh.setQs(repay.getSerialNo().toString());
            hkjh.setHkrq(repay.getRepayDate());
            hkjh.setMqhkje(repay.getRepayAmount().toString());
            hkjhs.add(hkjh);
        });
        borrowerContract.setHkjh(hkjhs);
        notaryCreateReq.setBorrowerContract(borrowerContract);
        notaryCreateReq.setSendAcceptSM("1");
        return notaryCreateReq;
    }


    public NotaryCreateReq buildReductionNotaryCreate(String orderNo,NotaryApplyRequest notaryApplyRequest,Map<String,String> idcardMap,Map<String, NotaryContractInfo> esignMap,CaseInfo caseInfo){
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = notaryApplyRequest.getLoanInfoNewItemFeignV2();
        NotaryCreateReq notaryCreateReq = new NotaryCreateReq();
        notaryCreateReq.setIouid(orderNo);
        notaryCreateReq.setProdcut(getNotaryProductId(loanInfoNewItemFeignV2.getProductCd()));
        if(NotaryBusinessModeEnum.LOAN.getCode().equals(notaryApplyRequest.getBusinessMode())){
            notaryCreateReq.setCszqrmc(configs.getNotaryConfigInfo().getLoanName());
            notaryCreateReq.setFqzqrid(configs.getNotaryConfigInfo().getLoanId());
            notaryCreateReq.setFqgzsx("0");
        }else{
            notaryCreateReq.setCszqrmc(configs.getNotaryConfigInfo().getGuaranteeName());
            notaryCreateReq.setFqzqrid(configs.getNotaryConfigInfo().getGuaranteeId());
            notaryCreateReq.setFqgzsx("1");
        }

        NotaryCreateReq.Borrower borrower = new NotaryCreateReq.Borrower();
        borrower.setFrontFid(idcardMap.get(IdCardImgEnum.IDCARD_FRONT.getCode()));
        borrower.setReverseFid(idcardMap.get(IdCardImgEnum.IDCARD_BACK.getCode()));

        NotaryContractInfo loanInfo = esignMap.get(NotaryBusinessModeEnum.LOAN.getCode());
        PersonResp personResp = collectionChannelFeignClient.getPerson(caseInfo.getUid(),caseInfo.getTenantCode());
        borrower.setName(personResp.getName());
        borrower.setCardNo(personResp.getIdCard());
        borrower.setMobile(personResp.getMobile());
        borrower.setNation(personResp.getCustomerNation());
        borrower.setAddr(personResp.getIdCardAddress());
        notaryCreateReq.setBorrower(borrower);
        NotaryCreateReq.MeterialId  meterialId = new NotaryCreateReq.MeterialId();
        meterialId.setBorrowFid(Arrays.asList(loanInfo.getFileId()));

        NotaryContractInfo guaranteeInfo = esignMap.get(NotaryBusinessModeEnum.GUARANTEE.getCode());

        if(NotaryBusinessModeEnum.GUARANTEE.getCode().equals(notaryApplyRequest.getBusinessMode())){
            meterialId.setEnsureFid(Arrays.asList(guaranteeInfo.getFileId()));
        }

        notaryCreateReq.setMeterialIds(meterialId);

        notaryCreateReq.setApplyFormAutoFlag("1");

        NotaryCreateReq.BorrowerContract borrowerContract = new NotaryCreateReq.BorrowerContract();
        //欠款金额
        borrowerContract.setDkll(loanInfoNewItemFeignV2.getInterestRate().toString());
        borrowerContract.setHkxyFlag("0");
        borrowerContract.setZqwsbh(orderNo);
        borrowerContract.setYdbjze(PriceFormatUtils.getStringFormatValue(loanInfoNewItemFeignV2.getLoanPrin()).toString());
        if(NotaryBusinessModeEnum.LOAN.getCode().equals(notaryApplyRequest.getBusinessMode())){
            borrowerContract.setZqwsmc(configs.getNotaryConfigInfo().getLoanContractName());
            // 还款协议的签订日期
            borrowerContract.setZqwsqsrq(getZqwsqsrq(NotaryBusinessTypeEnum.REDUCE.getCode(),loanInfo));
        }else{
            borrowerContract.setZqwsmc(configs.getNotaryConfigInfo().getGuaranteeContractName());
            borrowerContract.setZqwsqsrq(getZqwsqsrq(NotaryBusinessTypeEnum.REDUCE.getCode(),guaranteeInfo));
        }

        notaryCreateReq.setBorrowerContract(borrowerContract);
        notaryCreateReq.setApplyFormAutoFlag("1");
        return notaryCreateReq;
    }

    private String getContractNoNew(Map<String, String> loanInfo) {
        if (StringUtils.isNotBlank(loanInfo.get("contractNoNew"))) {
            return loanInfo.get("contractNoNew");
        }
        if (StringUtils.isNotBlank(loanInfo.get("contractNo"))) {
            return loanInfo.get("contractNo");
        }
        return loanInfo.get(Constants.SNAPSHOT_ID);
    }

    private String getUnpaidAmount(NotaryApplyRequest notaryApplyRequest) {
        NotaryBusinessTypeEnum notaryBusinessTypeEnum = NotaryBusinessTypeEnum.valueOf(notaryApplyRequest.getBusinessScene());
        switch (notaryBusinessTypeEnum) {
            case STOP_CALL:
                //停催
                BigDecimal interest = notaryApplyRequest.getOrderInfo().getInterest().add(notaryApplyRequest.getOrderInfo().getFee());
                BigDecimal warrentyFee = notaryApplyRequest.getOrderInfo().getWarrentyFee();
                BigDecimal amount = notaryApplyRequest.getOrderInfo().getUnpaidPrincipal().add(interest).add(warrentyFee);
                return amount.toString();
            case NEGOTIATE_REPAYMENT:
                //协商还款
                return notaryApplyRequest.getNegotiateAmount().toString();
            default:
                return null;
        }
    }

    private String getZqwsqsrq(String businessScene, NotaryContractInfo loanInfo) {
        NotaryBusinessTypeEnum notaryBusinessTypeEnum = NotaryBusinessTypeEnum.valueOf(businessScene);
        switch (notaryBusinessTypeEnum) {
            case STOP_CALL:
            case REDUCE:
                //停催 减免
                return getSignDay(loanInfo.getParam());
            case NEGOTIATE_REPAYMENT:
                //协商还款
                return DateUtils.convert2Str(new Date(), DateUtils.YMD2);
            default:
                return null;
        }
    }

    public NotaryOverdueAmountResponse queryOverdueAmount(String businessNo, String isExecute) {
        PlcNotaryInfo plcNotaryInfo = notaryRepository.getPlcNotaryInfoByBusinessNo(businessNo);
        if (plcNotaryInfo == null) {
            throw new CjjClientException(NOTARY_BUSINESS_NO_NOT_EXISTS_ERROR_CODE, NOTARY_BUSINESS_NO_NOT_EXISTS_ERROR_MSG);
        }
        if (StringUtils.isNotBlank(isExecute)) {
            if (!(plcNotaryInfo.getStatus().equals(NotaryStatusEnum.NOTARY_HAS_BEEN_ISSUED.getCode())||plcNotaryInfo.getStatus().equals(NotaryStatusEnum.EXECUTE_AUDIT_FAIL.getCode()))) {
                throw new CjjClientException(NOTARY_EXECUTE_STATUS_ERROR_CODE, NOTARY_EXECUTE_STATUS_ERROR_MSG);
            }
        }
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(plcNotaryInfo.getCaseNumber());
        NotaryOverdueAmountResponse notaryOverdueAmountResponse = new NotaryOverdueAmountResponse();

        NotaryBusinessTypeEnum notaryBusinessTypeEnum = NotaryBusinessTypeEnum.valueOf(plcNotaryInfo.getBusinessScene());
        switch (notaryBusinessTypeEnum) {
            case STOP_CALL:
                //停催
                PlcNotaryStopCall plcNotaryStopCall = notaryRepository.getPlcNotaryStopCallByBusinessNo(businessNo);
                notaryOverdueAmountResponse.setStopCallInfo(JSON.parseObject(JSON.toJSONString(plcNotaryStopCall), NotaryStopCallModel.class));
                break;
            case NEGOTIATE_REPAYMENT:
                //协商还款
                PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNotaryNegotiateNo(plcNotaryInfo.getBusinessNo());
                if (plcNegotiateRepayment != null) {
                    NotaryNegotiateRepaymentModel repaymentModel = NotaryNegotiateRepaymentModel.builder()
                            .negotiateAmount(plcNegotiateRepayment.getNegotiateAmount())
                            .negotiateStage(plcNegotiateRepayment.getStageNo())
                            .deductAmount(plcNegotiateRepayment.getDeductAmount())
                            .firstRepaymentDate(plcNegotiateRepayment.getFirstRepaymentDate())
                            .build();
                    notaryOverdueAmountResponse.setNegotiateRepayment(repaymentModel);
                }
                break;
            case REDUCE:
                //减免信息
                NotaryReductionModel notaryReductionModel = queryReductionInfo(plcNotaryInfo.getBusinessNo());
                notaryOverdueAmountResponse.setNotaryReductionModel(notaryReductionModel);
                break;
            default:
                break;
        }
        notaryOverdueAmountResponse.setRemark(plcNotaryInfo.getApplyReason());
        notaryOverdueAmountResponse.setBusinessScene(plcNotaryInfo.getBusinessScene());
        PlcNotaryOrderInfo plcNotaryOrderInfo = notaryRepository.getPlcNotaryOrderInfoByBusinessNo(businessNo);
        notaryOverdueAmountResponse.setNotaryOrderModel(JSON.parseObject(JSON.toJSONString(plcNotaryOrderInfo), NotaryOrderModel.class));
        TnqBillRespFeignV2 tnqBill = getBillInfo(Arrays.asList(plcNotaryInfo.getOrderNo()), caseInfo.getTenantCode());
        //减免还款计划查询核心接口
        if (plcNotaryInfo.getBusinessScene().equals(NotaryBusinessTypeEnum.REDUCE.getCode())) {
            if (Optional.ofNullable(tnqBill).isPresent()) {
                notaryOverdueAmountResponse.setRepaymentList(queryRepayPlant(tnqBill));
            } else {
                notaryOverdueAmountResponse.setRepaymentList(Lists.newArrayList());
            }
        } else {
            List<PlcNotaryRepayPlant> repayPlants = notaryRepository.getPlcNotaryRepayPlantByBusinessNo(businessNo);
            notaryOverdueAmountResponse.setRepaymentList(JSON.parseArray(JSON.toJSONString(repayPlants), RepayPlantResponse.class));
        }
        notaryOverdueAmountResponse.setDueDate(getBillFirstOverdueDate(tnqBill.getLoanList().get(0)));
        NotaryOrderInfoResponse response = notaryOrderInfoConverter(tnqBill.getLoanList().get(0));
        notaryOverdueAmountResponse.setAmount(response.getUnpaidPrincipal());
        return notaryOverdueAmountResponse;
    }

    private List<RepayPlantResponse> queryRepayPlant(TnqBillRespFeignV2 tnqBill){
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBill.getLoanList().get(0);
        List<RepayPlantResponse> plantResponseList =new ArrayList<>();
        loanInfoNewItemFeignV2.getTermList().forEach(term->{
            RepayPlantResponse plantResponse =new RepayPlantResponse();
            plantResponse.setSerialNo(Integer.valueOf(term.getTermNo()));
            plantResponse.setRepayDate(DateUtils.convert2Str(term.getPmtDueDate(),DateUtils.YMD2));
            //还款总金额
            plantResponse.setRepayAmount(queryRepayAmount(term.getBnpList()));
            plantResponseList.add(plantResponse);
        });
        return plantResponseList;
    }

    private BigDecimal queryRepayAmount(List<LoanBnpNewItemFeignV2> bnpList) {
        // 总金额
        AtomicInteger unpaidAmount = new AtomicInteger(0);
        Optional.ofNullable(bnpList).ifPresent(bnpNewItemFeignV2List -> {
            bnpNewItemFeignV2List.stream()
                    .filter(bnp -> bnpTypes.contains(bnp.getBnpType()))
                    .forEach(bnp -> {
                        unpaidAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                    });
        });
        return PriceFormatUtils.transformRmb(unpaidAmount.get());
    }

    private NotaryReductionModel queryReductionInfo(String businessNo) {
       NotaryReductionModel reductionModel =new NotaryReductionModel();
       PlcReductionOrder reductionOrder=reductionOrderMapper.selectByNotaryNo(businessNo);
       if(!Objects.isNull(reductionOrder)){
           reductionModel.setAdjustAmount(PriceFormatUtils.transformRmb(reductionOrder.getAdjustAmount()));
           PlcReductionApply plcReductionApply = reductionApplyMapper.findByPrimaryKey(reductionOrder.getApplyId());
           if(!Objects.isNull(plcReductionApply)){
               reductionModel.setAdjustReason(plcReductionApply.getAdjustReason());
               reductionModel.setAdjustType(plcReductionApply.getAdjustType());
               reductionModel.setAdjustExceed(AdjustExceedEnum.valueOf(plcReductionApply.getAdjustExceed()).getDesc());
           }
       }
       return reductionModel;
    }

    public CommonResult execute(NotaryExecuteApiReq notaryExecuteApiReq){
        CommonResult commonResult = validExecute(notaryExecuteApiReq);
        if(commonResult!=null){
            return commonResult;
        }

        PlcNotaryInfo plcNotaryInfo = notaryRepository.getPlcNotaryInfoByBusinessNo(notaryExecuteApiReq.getBusinessNo());
        if(plcNotaryInfo==null){
            throw new CjjClientException(NOTARY_BUSINESS_NO_NOT_EXISTS_ERROR_CODE, NOTARY_BUSINESS_NO_NOT_EXISTS_ERROR_MSG);
        }
        if(!(plcNotaryInfo.getStatus().equals(NotaryStatusEnum.NOTARY_HAS_BEEN_ISSUED.getCode())||plcNotaryInfo.getStatus().equals(NotaryStatusEnum.EXECUTE_AUDIT_FAIL.getCode()))){
            throw new CjjClientException(NOTARY_EXECUTE_STATUS_ERROR_CODE, NOTARY_EXECUTE_STATUS_ERROR_MSG);
        }
        //判断金额是否对的上
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(plcNotaryInfo.getCaseNumber());

        TnqBillRespFeignV2 tnqBill = getBillInfo(Arrays.asList(plcNotaryInfo.getOrderNo()),caseInfo.getTenantCode());
        NotaryOrderInfoResponse response = notaryOrderInfoConverter(tnqBill.getLoanList().get(0));
        BigDecimal unpaid = response.getUnpaidPrincipal();
        if(unpaid.compareTo(notaryExecuteApiReq.getAmount())!=0){
            return new CommonResult(false, 422, "执行的内容中，本金发生变化，请重新调整后发起！");
        }

        validRepayPlanDetailContract(tnqBill, notaryExecuteApiReq);

        //更新订单信息
        PlcNotaryOrderInfo plcNotaryOrderInfo = notaryRepository.getPlcNotaryOrderInfoByBusinessNo(notaryExecuteApiReq.getBusinessNo());
        PlcNotaryOrderInfo orderInfo = new PlcNotaryOrderInfo();
        orderInfo.setId(plcNotaryOrderInfo.getId());
        orderInfo.setExecuteAmount(notaryExecuteApiReq.getAmount());
        orderInfo.setExecuteOverdueDate(notaryExecuteApiReq.getDueDate());
        notaryRepository.updatePlcNotaryOrderInfoByPrimaryKey(orderInfo);
        //创建协议
        String ebillId = createNotaryEbill(caseInfo,plcNotaryInfo,notaryExecuteApiReq, tnqBill);
        // 代偿凭证
        List<String> dzzdFidList = new ArrayList<>();
        dzzdFidList.add(ebillId);
        NotaryExecuteReq executeReq = new NotaryExecuteReq();
        executeReq.setFqBusId(plcNotaryInfo.getApplyBusId());
        executeReq.setFysqzxrFlag("0");


        dzzdFidList.addAll(createNotaryContract(caseInfo,plcNotaryInfo,notaryExecuteApiReq, tnqBill));

        String bankCode = tnqBill.getLoanList().get(0).getBank();

        String loanCertId = saveCert(plcNotaryInfo.getOrderNo(),caseInfo.getUid(),bankCode,CertEnum.LOAN,
                notaryExecuteApiReq.getOperId().toString(),plcNotaryInfo.getBusinessNo());
        String guatCertId = null;
        if(NotaryBusinessModeEnum.LOAN.getCode().equals(plcNotaryInfo.getBusinessMode())){
            executeReq.setZxzszqrId(configs.getNotaryConfigInfo().getLoanId());
        }else{
            executeReq.setZxzszqrId(configs.getNotaryConfigInfo().getGuaranteeId());
            guatCertId = saveCert(plcNotaryInfo.getOrderNo(),caseInfo.getUid(),bankCode,CertEnum.COMPENSATION,
                    notaryExecuteApiReq.getOperId().toString(),plcNotaryInfo.getBusinessNo());
        }
        if(StringUtils.isNotBlank(loanCertId)){
            executeReq.setFkpzFid(Arrays.asList(loanCertId));
        }
        if(StringUtils.isNotBlank(guatCertId)){
            dzzdFidList.add(guatCertId);
        }

        executeReq.setYqrq(notaryExecuteApiReq.getDueDate());
        executeReq.setSqzxzsqk(notaryExecuteApiReq.getAmount().toString());
        executeReq.setSqzxzsbj(notaryExecuteApiReq.getAmount().toString());
        executeReq.setSqzxzslx("0.00");
        executeReq.setSqzxzswyj("0.00");
        executeReq.setSqzxzsqtfy("0.00");
        executeReq.setSqzxzsqkzjrq(DateUtils.convert2Str(new Date(), DateUtils.YMD2));
        executeReq.setApplyFormAutoFlag("1");
        executeReq.setDzzdFid(dzzdFidList);

        saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.EXECUTE_EVENT,"", notaryExecuteApiReq.getOperId(), NotaryShowPageEnum.NO);

        NotaryCreateResponse notaryCreateResponse = notaryGwService.notaryExecute(executeReq);
        if("200".equals(notaryCreateResponse.getCode())){

            PlcNotaryInfo plcNotaryInfo1 = new PlcNotaryInfo();
            plcNotaryInfo1.setId(plcNotaryInfo.getId());
            plcNotaryInfo1.setExecuteAt(new Date());
            plcNotaryInfo1.setExecuteBusId(notaryCreateResponse.getBusId());
            plcNotaryInfo1.setStatus(NotaryStatusEnum.TO_BE_VERIFIED.getCode());
            plcNotaryInfo1.setExecuteExpireAt(DateUtil.beginOfDay(DateUtil.offsetMonth(new Date(),configs.getNotaryExecuteExpireMonth())));
            notaryRepository.updateNotaryInfoByPrimaryKey(plcNotaryInfo1);
            saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.EXECUTE_SUCCESS_EVENT,"", notaryExecuteApiReq.getOperId(), NotaryShowPageEnum.NO);

            return new CommonResult(true, 200, "执行发起成功");

        }else{
            saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.EXECUTE_FAIL_EVENT,notaryCreateResponse.getMsg(), notaryExecuteApiReq.getOperId(), NotaryShowPageEnum.NO);
        }
        return new CommonResult(false, 422, "「公证业务发起」接口调用失败，请联系管理人员！");
    }

    public CommonResult validExecute(NotaryExecuteApiReq notaryExecuteApiReq){
        if(notaryExecuteApiReq==null){
            return new CommonResult(false, 422, "执行的内容中，所有字段不符合要求，请重新调整后发起！");
        }
        if(StringUtils.isBlank(notaryExecuteApiReq.getBusinessNo())){
            return new CommonResult(false, 422, "执行的内容中，业务编号不符合要求，请重新调整后发起！");
        }
        if(notaryExecuteApiReq.getOperId()==null){
            return new CommonResult(false, 422, "执行的内容中，操作人不符合要求，请重新调整后发起！");
        }
        if(notaryExecuteApiReq.getAmount()==null||!(notaryExecuteApiReq.getAmount().compareTo(BigDecimal.ZERO)>0)){
            return new CommonResult(false, 422, "执行的内容中，执行本金余额不符合要求，请重新调整后发起！");
        }
        if(StringUtils.isBlank(notaryExecuteApiReq.getDueDate())){
            return new CommonResult(false, 422, "执行的内容中，逾期日期合要求，请重新调整后发起！");
        }
        return null;
    }


    public String createNotaryEbill(CaseInfo caseInfo,PlcNotaryInfo plcNotaryInfo,NotaryExecuteApiReq notaryExecuteApiReq, TnqBillRespFeignV2 tnqBill){
        Map<String,String> params = new HashMap<>();
        PlcNotaryEsignInfo esignInfo = notaryRepository.getPlcNotaryEsignByType(notaryExecuteApiReq.getBusinessNo(),NotaryBusinessModeEnum.LOAN.getCode());
        QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid(caseInfo.getUid());
        querySnapshotsReq.setBizSerial(plcNotaryInfo.getOrderNo());
        querySnapshotsReq.setTemplateCodes(Arrays.asList(esignInfo.getTemplateCode()));
        List<SnapshotResponse> list = esignFeignDelegator.querySnapshotsInfo(querySnapshotsReq);
        String templateCode=configs.getEbillZdTempcode();
        Map<String, String> loanInfo = JSONObject.parseObject(list.get(0).getParams(), Map.class);

        PersonResp personResp = collectionChannelFeignClient.getPerson(caseInfo.getUid(),caseInfo.getTenantCode());
        params.put("userName",personResp.getName());
        params.put("mobile",personResp.getMobile());
        params.put("idNo",personResp.getIdCard());
        params.put("generateDate",DateUtil.formatDate(new Date()));
        params.put("contractNoNew",StringUtils.isNotBlank(getContractNoNew(loanInfo)) ?
                getContractNoNew(loanInfo) : list.get(0).getSnapshotId().toString());

        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBill.getLoanList().get(0);
        params.put("loanStartDate", DateUtils.convert2Str(loanInfoNewItemFeignV2.getWithdrawDate(), DateUtils.YMD2));
        params.put("stage",loanInfoNewItemFeignV2.getLoanTerm().toString());
        long sucNum = loanInfoNewItemFeignV2.getTermList().stream().filter(terms-> (terms.getTermStatus().equals(TermStatus.S)||terms.getTermStatus().equals(TermStatus.A))).count();

        params.put("principle",PriceFormatUtils.getStringFormatValue(loanInfoNewItemFeignV2.getLoanPrin()).toString());
        params.put("paidInstrNo",sucNum+"");
        params.put("unpaidInstrNo",(loanInfoNewItemFeignV2.getLoanTerm()-Integer.valueOf(sucNum+""))+"");
        params.put("overdueDate",getBillFirstOverdueDate(loanInfoNewItemFeignV2));
        params.put("unpaidPrinciple",notaryExecuteApiReq.getAmount().toString());
        params.put("unpaidTotalAmt",notaryExecuteApiReq.getAmount().toString());
        // 融担
        if (NotaryBusinessModeEnum.GUARANTEE.getCode().equals(plcNotaryInfo.getBusinessMode())) {
            Map<String, String> notaryExecuteSpecial = configs.getNotaryExecuteSpecial();
            String orderNo = plcNotaryInfo.getOrderNo();
            params.put("guaranteeContractNo", notaryExecuteSpecial.getOrDefault(orderNo, orderNo));
            templateCode = configs.getEbillRdTempcode();
        }
        CreateSnapshotReq req = CreateSnapshotReq.builder()
                .bizSerial(IdUtil.fastSimpleUUID())
                .borrowerUid(caseInfo.getUid())
                .repair("true")
                .param(params)
                .templateCode(templateCode)
                .build();
        CreateSnapshotResp snapshot=null;
        try {
            snapshot = esignFeignDelegator.createSnapshot(req);
        } catch (Exception e) {
            log.error("createNotaryEbill:{}",e);
            throw new CjjClientException(NOTARY_CREATE_EBILE_FAIL_CODE, NOTARY_CREATE_EBILE_FAIL_MSG);
        }
        //下载凭证
        String pathName = Constants.TMP_ZIP_FOLDER+"/"+IdUtil.fastSimpleUUID()+".pdf";
        File file = new File(pathName);
        try{
            FileUtils.copyInputStreamToFile(ossService.downloadFile(configs.getContractBucketName(),snapshot.getContractPath()),file);
            saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.CREATE_EBILL,"",notaryExecuteApiReq.getOperId(),NotaryShowPageEnum.NO);
            ossService.uploadFile(bucketName,Constants.SUYUAN_FOLDER_NAME,file);
            return saveNotaryFileInfo(file,notaryExecuteApiReq.getBusinessNo(),Constants.NotaryTimeLineMsg.EBILL_MSG,StageEnum.EXECUTE,FileTypeEnum.OTHER);
        }catch (Exception e){
            log.error("createNotaryEbill:{}",e);
            throw new CjjClientException(NOTARY_CREATE_EBILE_FAIL_CODE, NOTARY_CREATE_EBILE_FAIL_MSG);
        }
    }

    /**
     * 创建公证合同
     *
     * @param caseInfo 案件信息，包含案件的详细信息。
     * @param plcNotaryInfo 公证信息，包含公证的相关信息。
     * @param notaryExecuteApiReq 公证执行API请求参数，封装了向公证执行API发送的请求信息。
     * @param tnqBill 公证账单信息，包含公证的费用等账单信息。
     * @return 返回一个包含公证合同信息的字符串列表。
     */
   public List<String> createNotaryContract(CaseInfo caseInfo,PlcNotaryInfo plcNotaryInfo,NotaryExecuteApiReq notaryExecuteApiReq, TnqBillRespFeignV2 tnqBill){
       Map<String, Object> map = new HashMap<>();
       String scenePer = "FQGZ_EXECUTE";
       int size = 2;
       if("GUARANTEE".equals(plcNotaryInfo.getBusinessMode())){
           List<CompensationVoucherContractBo> compensationVoucherContractBoList = bulidCompensationVoucherContract(caseInfo,plcNotaryInfo,notaryExecuteApiReq,tnqBill);
           map.put("compensationVouchers",JSON.toJSONString(compensationVoucherContractBoList));
           scenePer="FQGZ_EXECUTE_RD";
           size=3;
       }
       List<RepayPlanDetailContractBo> repayPlanDetailContractBoList =  bulidRepayPlanDetailContract(caseInfo,plcNotaryInfo,notaryExecuteApiReq,tnqBill);
       List<TransactionFlowContractBo> transactionFlowContractBoList = bulidTransactionFlowContract(caseInfo,plcNotaryInfo,notaryExecuteApiReq,tnqBill);
       ContractCreatedReq contractCreatedReq = new ContractCreatedReq();
        String reqSerial = IdUtil.fastSimpleUUID();
        String bizSerial = IdUtil.fastSimpleUUID();
       contractCreatedReq.setReqSerial(reqSerial);
       contractCreatedReq.setBizSerial(bizSerial);
       contractCreatedReq.setSignDate(new Date());
       contractCreatedReq.setUid(caseInfo.getUid());
       contractCreatedReq.setSceneType("COLLECT_STEP");
       List<String> scenePeriods = new ArrayList<>();
       scenePeriods.add(scenePer);
       contractCreatedReq.setScenePeriods(scenePeriods);

       map.put("repayPlanDetails",JSON.toJSONString(repayPlanDetailContractBoList));
       map.put("transactionFlows",JSON.toJSONString(transactionFlowContractBoList));
       map.put("signDay",new Date());

       contractCreatedReq.setSceneParamMap(map);
       ContractCreatedRespV2 contractCreatedRespV2 = contractFeignClient.commonContract(contractCreatedReq);
       try{
           Thread.sleep(2000);
       }catch (Exception e){
           log.error("createNotaryContract:{}",e);
       }

       ContractInfoQueryReqV2 contractInfoQueryReqV2 = new ContractInfoQueryReqV2();
       contractInfoQueryReqV2.setUid(caseInfo.getUid());
       contractInfoQueryReqV2.setReqSerial(reqSerial);
       contractInfoQueryReqV2.setSceneType("COLLECT_STEP");
       contractInfoQueryReqV2.setScenePeriods(scenePeriods);
       ContractCreatedRespV2 createdRespV2 = contractFeignClient.querySnapshotsInfo(contractInfoQueryReqV2);
       List<String> contractIds = new ArrayList<>();
        //下载凭证
       createdRespV2.getSnapshotRespList().forEach(snapshot -> {
           String pathName = Constants.TMP_ZIP_FOLDER+"/"+IdUtil.fastSimpleUUID()+".pdf";
           File file = new File(pathName);
           try{
               String fileName ="文件";
               if("repay_plan_detail".equals(snapshot.getTemplateCode())){
                   fileName="还款计划明细";
               }else if("transaction_flow".equals(snapshot.getTemplateCode())){
                   fileName="交易流水";
               }else if("compensation_voucher_SHUHE".equals(snapshot.getTemplateCode())&&"GUARANTEE".equals(plcNotaryInfo.getBusinessMode())){
                   fileName="代偿凭证";
               }
               if(!"文件".equals(fileName)){
                   FileUtils.copyInputStreamToFile(ossService.downloadFile(configs.getContractBucketName(),snapshot.getContractPath()),file);
                   saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.CREATE_EBILL,"",notaryExecuteApiReq.getOperId(),NotaryShowPageEnum.NO);
                   ossService.uploadFile(bucketName,Constants.SUYUAN_FOLDER_NAME,file);
                   contractIds.add( saveNotaryFileInfo(file,notaryExecuteApiReq.getBusinessNo(),fileName,StageEnum.EXECUTE,FileTypeEnum.OTHER));
               }
           }catch (Exception e){
               log.error("createNotaryContract:{}",e);
               throw new CjjClientException(NOTARY_CREATE_EBILE_FAIL_CODE, NOTARY_CREATE_CONTRACT_FAIL_MSG);
           }
        });

       if(CollectionUtils.isEmpty(contractIds)||contractIds.size()!=size){
           throw new CjjClientException(NOTARY_CREATE_EBILE_FAIL_CODE, NOTARY_CREATE_CONTRACT_FAIL_MSG);
       }
       return contractIds;



    }


    /**
     * 构建还款计划详情合约信息
     *
     * @param caseInfo 案件信息，包含案件的基本信息。
     * @param plcNotaryInfo 平台公证信息，提供与公证平台相关的认证与合约信息。
     * @param notaryExecuteApiReq 公证执行API请求，封装了向公证平台发送的执行请求参数。
     * @param tnqBill 公证账单响应，来自公证平台的账单信息响应。
     * @return 返回一个还款计划详情合约信息的列表，每个列表项包含还款计划的详细合约信息。
     */
    public List<RepayPlanDetailContractBo>  bulidRepayPlanDetailContract(CaseInfo caseInfo,PlcNotaryInfo plcNotaryInfo,NotaryExecuteApiReq notaryExecuteApiReq, TnqBillRespFeignV2 tnqBill){

        List<RepayPlanDetailContractBo> repayPlanDetailContractBoList = new ArrayList<>();
        tnqBill.getLoanList().get(0).getTermList().forEach(termInfo->{
            RepayPlanDetailContractBo repayPlanDetailContractBo = new RepayPlanDetailContractBo();
            repayPlanDetailContractBo.setCustomerNo(plcNotaryInfo.getCaseNumber());
            repayPlanDetailContractBo.setBillNo(plcNotaryInfo.getOrderNo());
            repayPlanDetailContractBo.setTermNo(termInfo.getTermNo());
            repayPlanDetailContractBo.setPmtDueDate(DateUtil.format(termInfo.getPmtDueDate(),"yyyy/MM/dd"));
            repayPlanDetailContractBo.setTermStatus(ContractTermStatus.getByCode(termInfo.getTermStatus().name()).getDesc());

            // 当期应还金额
            AtomicInteger schdTotAmt = new AtomicInteger(0);
            // 当期实还金额
            AtomicInteger paidAmt = new AtomicInteger(0);
            // 应还本金
            AtomicInteger schdPrinAmt = new AtomicInteger(0);
            // 应还利息
            AtomicInteger schdInterestAmt = new AtomicInteger(0);
            // 应还罚息
            AtomicInteger schdPenaltyAmt = new AtomicInteger(0);



            termInfo.getBnpList().stream().forEach(bnp->{
                schdTotAmt.updateAndGet(v -> v + bnp.getSchdTotAmt());
                paidAmt.updateAndGet(v -> v + bnp.getPaidAmt());
                if(BnpTypeEnum.PRINCIPAL.getBnpType().equals(bnp.getBnpType())){
                    schdPrinAmt.updateAndGet(v -> v + bnp.getSchdTotAmt());
                }else if(BnpTypeEnum.INTEREST.getBnpType().equals(bnp.getBnpType())||BnpTypeEnum.GUARANTEE_FEE.getBnpType().equals(bnp.getBnpType())){
                    schdInterestAmt.updateAndGet(v -> v + bnp.getSchdTotAmt());
                }else if(BnpTypeEnum.PENALTY.getBnpType().equals(bnp.getBnpType())){
                    schdPenaltyAmt.updateAndGet(v -> v + bnp.getSchdTotAmt());
                }
            });

            repayPlanDetailContractBo.setSchdTotAmt(PriceFormatUtils.transformRmb(schdTotAmt.get()).toString());
            repayPlanDetailContractBo.setPaidAmt(PriceFormatUtils.transformRmb(paidAmt.get()).toString());
            repayPlanDetailContractBo.setSchdPrinAmt(PriceFormatUtils.transformRmb(schdPrinAmt.get()).toString());
            repayPlanDetailContractBo.setSchdInterestAmt(PriceFormatUtils.transformRmb(schdInterestAmt.get()).toString());
            repayPlanDetailContractBo.setSchdPenaltyAmt(PriceFormatUtils.transformRmb(schdPenaltyAmt.get()).toString());
            repayPlanDetailContractBo.setSchdFeeAmt("0.00");
            repayPlanDetailContractBoList.add(repayPlanDetailContractBo);
        });
        return repayPlanDetailContractBoList;


    }


    /**
     * 验证还款计划明细合同
     * @param tnqBill
     * @param notaryExecuteApiReq
     */
    public void  validRepayPlanDetailContract(TnqBillRespFeignV2 tnqBill,NotaryExecuteApiReq notaryExecuteApiReq){
        if("1".equals(notaryExecuteApiReq.getIsContinued())){
            return;
        }
        tnqBill.getLoanList().get(0).getTermList().forEach(termInfo->{
            // 当期应还金额
            AtomicInteger schdTotAmt = new AtomicInteger(0);
            // 当期实还金额
            AtomicInteger paidAmt = new AtomicInteger(0);
            // 应还本金
            AtomicInteger schdPrinAmt = new AtomicInteger(0);
            // 应还利息
            AtomicInteger schdInterestAmt = new AtomicInteger(0);
            // 应还罚息
            AtomicInteger schdPenaltyAmt = new AtomicInteger(0);

            termInfo.getBnpList().stream().forEach(bnp->{
                schdTotAmt.updateAndGet(v -> v + bnp.getSchdTotAmt());
                paidAmt.updateAndGet(v -> v + bnp.getPaidAmt());
                if(BnpTypeEnum.PRINCIPAL.getBnpType().equals(bnp.getBnpType())){
                    schdPrinAmt.updateAndGet(v -> v + bnp.getSchdTotAmt());
                }else if(BnpTypeEnum.INTEREST.getBnpType().equals(bnp.getBnpType())||BnpTypeEnum.GUARANTEE_FEE.getBnpType().equals(bnp.getBnpType())){
                    schdInterestAmt.updateAndGet(v -> v + bnp.getSchdTotAmt());
                }else if(BnpTypeEnum.PENALTY.getBnpType().equals(bnp.getBnpType())){
                    schdPenaltyAmt.updateAndGet(v -> v + bnp.getSchdTotAmt());
                }
            });



            if(termInfo.getTermStatus().name().equals("S")){
                if(schdTotAmt.get()!=paidAmt.get()){
                    throw new CjjClientException(NOTARY_EXECUTE_CONTRACT_FAIL_CODE ,NOTARY_EXECUTE_CONTRACT_FAIL_MSG);
                }
            }else{
                if(schdTotAmt.get()!=schdPrinAmt.get()+schdInterestAmt.get()+schdPenaltyAmt.get()){
                    throw new CjjClientException(NOTARY_EXECUTE_CONTRACT_FAIL_CODE ,NOTARY_EXECUTE_CONTRACT_FAIL_MSG1);
                }
            }


        });


    }


    /**
     * 构建交易流程合约信息
     * @param caseInfo 案件信息，包含案件的基本信息和相关诉讼当事人等
     * @param plcNotaryInfo 电子公证信息，记录了公证的相关信息
     * @param notaryExecuteApiReq 公证执行API请求参数，封装了向公证执行服务发送的请求信息
     * @param tnqBill 交易账单响应数据，包含了交易的详细账单信息
     * @return 返回交易流程合约信息的列表，每个元素代表一个交易流程中的合约信息
     */
    public List<TransactionFlowContractBo> bulidTransactionFlowContract(CaseInfo caseInfo,PlcNotaryInfo plcNotaryInfo,NotaryExecuteApiReq notaryExecuteApiReq, TnqBillRespFeignV2 tnqBill){
        String uid = caseInfo.getUid();
        PersonResp personResp = collectionChannelFeignClient.getPerson(uid,caseInfo.getTenantCode());
        //身份证号
        String idCard = personResp.getIdCard();
        //姓名
        String name = personResp.getName();
        String bankCardId = tnqBill.getLoanList().get(0).getBankCardId();
        CardWrapper cw = customerCardFeignClientProxy.getCardByCardId(uid, bankCardId);
        String bankCardNo = cw.getCard().getCardNo();

        TransactionFlowContractBo loanInfo = new TransactionFlowContractBo();
        loanInfo.setBillNo(plcNotaryInfo.getOrderNo());
        loanInfo.setIdNo(idCard);
        loanInfo.setName(name);
        loanInfo.setBankCardNo(bankCardNo);
        loanInfo.setSerialId(tnqBill.getLoanList().get(0).getExBizOrderId());
        loanInfo.setAmount("+"+PriceFormatUtils.transformRmb(tnqBill.getLoanList().get(0).getWithdrawAmt()));
        loanInfo.setTranDate(DateUtil.format(tnqBill.getLoanList().get(0).getWithdrawDate(),"yyyy/MM/dd HH:mm"));
        List<TransactionFlowContractBo> transactionFlowContractBoList = new ArrayList<>();
        transactionFlowContractBoList.add(loanInfo);

        QueryRepayApplyReq queryRepayApplyReq = new QueryRepayApplyReq();
        queryRepayApplyReq.setUid(caseInfo.getUid());
        queryRepayApplyReq.setRepayStatusList(Arrays.asList(RepayStatus.PART_SUCCESS,RepayStatus.SUCCESS));
        queryRepayApplyReq.setPageNum(1);
        queryRepayApplyReq.setPageSize(2000);
        queryRepayApplyReq.setStageOrderNo(plcNotaryInfo.getOrderNo());
        queryRepayApplyReq.setOrder(BasePagingReq.Order.ASC);
        queryRepayApplyReq.setOrderParam("update_at");
        QueryRepayApplyResp queryRepayApplyResp = repayFeignClient.queryRepayApplyForDataManage(queryRepayApplyReq);

        queryRepayApplyResp.getRepayApplyVoList().stream().forEach(repayApplyVo->{
            TransactionFlowContractBo repayInfo = new TransactionFlowContractBo();
            repayInfo.setBillNo(plcNotaryInfo.getOrderNo());
            repayInfo.setIdNo(idCard);
            repayInfo.setName(name);

            QueryDeductBillReq queryDeductBillReq = new QueryDeductBillReq();
            queryDeductBillReq.setRepayApplyNo(repayApplyVo.getRepayApplyNo());
            queryDeductBillReq.setPageNum(1);
            queryDeductBillReq.setPageSize(2);
            QueryDeductBillResp queryDeductBillResp = repayFeignClient.queryDeductBillForDataManage(queryDeductBillReq);

            repayInfo.setBankCardNo(queryDeductBillResp.getDeductBillVoList().get(0).getPayInstrumentNo());
            repayInfo.setSerialId(repayApplyVo.getRepayApplyNo());
            repayInfo.setAmount("-"+PriceFormatUtils.transformRmb(repayApplyVo.getRepaySuccessAmount()));
            repayInfo.setTranDate(DateUtil.format(repayApplyVo.getUpdateAt(),"yyyy/MM/dd HH:mm"));
            transactionFlowContractBoList.add(repayInfo);
        });
        return transactionFlowContractBoList;



    }

    /**
     * 构建补偿凭证合约信息
     *
     * @param caseInfo 案件信息，包含案件的基本信息和相关细节。
     * @param plcNotaryInfo 物联网公证信息，提供与公证相关的数据。
     * @param notaryExecuteApiReq 公证执行API请求参数，用于向公证机构发送执行请求。
     * @param tnqBill 公证账单响应数据，包含公证费用等相关信息。
     * @return 返回一个补偿凭证合约信息的列表，每个合约信息包含关于补偿的详细条款。
     */
    public List<CompensationVoucherContractBo> bulidCompensationVoucherContract(CaseInfo caseInfo,PlcNotaryInfo plcNotaryInfo,NotaryExecuteApiReq notaryExecuteApiReq, TnqBillRespFeignV2 tnqBill){

        GetStageOrderReq fundCoreStageOrderReq = GetStageOrderReq.builder().orderNo(plcNotaryInfo.getOrderNo()).uid(caseInfo.getUid()).bank(tnqBill.getLoanList().get(0).getBank()).build();
        BankStageOrderBo stageOrder = fundCoreService.getStageOrder(fundCoreStageOrderReq);

        List<CompensationVoucherContractBo> contractBoList = new ArrayList<>();

        PersonResp personResp = collectionChannelFeignClient.getPerson(caseInfo.getUid(),caseInfo.getTenantCode());
        //身份证号
        String idCard = personResp.getIdCard();
        //姓名
        String name = personResp.getName();

        PlcNotaryEsignInfo esignInfo = notaryRepository.getPlcNotaryEsignByType(notaryExecuteApiReq.getBusinessNo(),NotaryBusinessModeEnum.LOAN.getCode());
        QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid(caseInfo.getUid());
        querySnapshotsReq.setBizSerial(plcNotaryInfo.getOrderNo());
        querySnapshotsReq.setTemplateCodes(Arrays.asList(esignInfo.getTemplateCode()));
        List<SnapshotResponse> list = esignFeignDelegator.querySnapshotsInfo(querySnapshotsReq);
        Map<String, String> loanInfo = JSONObject.parseObject(list.get(0).getParams(), Map.class);

        String contractNoNew = StringUtils.isNotBlank(getContractNoNew(loanInfo)) ?
                getContractNoNew(loanInfo) : list.get(0).getSnapshotId().toString();


        stageOrder.getStagePlans().stream().filter(stagePlan -> stagePlan.getIsClaim()!=null && stagePlan.getIsClaim()).sorted(Comparator.comparing(BankStagePlanBo::getFundRepayTime).reversed()).forEach(stagePlan -> {
            CompensationVoucherContractBo contractBo = new CompensationVoucherContractBo();
            contractBo.setName(name);
            contractBo.setIdNo(idCard);
            contractBo.setContractNo(contractNoNew);
            contractBo.setBillNo(plcNotaryInfo.getOrderNo());
            contractBo.setDrawDate(DateUtil.format(tnqBill.getLoanList().get(0).getWithdrawDate(),"yyyy/MM/dd"));
            contractBo.setDrawAmt(PriceFormatUtils.transformRmb(tnqBill.getLoanList().get(0).getWithdrawAmt()).toString());
            contractBo.setPrincipalAmt(PriceFormatUtils.transformRmb(stagePlan.getRealComponents().stream().filter(realComponent -> realComponent.getType().equals("PRINCIPAL")).mapToInt(BankStagePlanBo.BalanceItem::getAmount).sum()).toString());
            contractBo.setInterestAmt(PriceFormatUtils.transformRmb(stagePlan.getRealComponents().stream().filter(realComponent -> realComponent.getType().equals("INTEREST")||realComponent.getType().equals("FEE")).mapToInt(BankStagePlanBo.BalanceItem::getAmount).sum()).toString());
            contractBo.setAllFeeAmt(PriceFormatUtils.transformRmb(stagePlan.getRealComponents().stream().filter(realComponent -> realComponent.getType().equals("PRINCIPAL")||realComponent.getType().equals("INTEREST")||realComponent.getType().equals("FEE")).mapToInt(BankStagePlanBo.BalanceItem::getAmount).sum()).toString());
            contractBo.setClaimDate(DateUtil.format(stagePlan.getFundRepayTime(),"yyyy/MM/dd"));
            contractBoList.add(contractBo);
        });
        return contractBoList;

    }





        public void notaryCallBack(NotaryServiceStatusCallbackReq notarySignStatusCallbackReq){
        //判断是申请还是执行
        PlcNotaryInfo applyNotary = notaryRepository.getPlcNotaryInfoByApplyId(notarySignStatusCallbackReq.getBusId());
        if(applyNotary!=null){
            notaryApplyCallBack(notarySignStatusCallbackReq,applyNotary);
            return;
        }
        PlcNotaryInfo executeNotary = notaryRepository.getPlcNotaryInfoByExecuteId(notarySignStatusCallbackReq.getBusId());
        if(executeNotary!=null){
            notaryExecuteCallBack(notarySignStatusCallbackReq,executeNotary);
        }



    }

    public void notaryApplyCallBack(NotaryServiceStatusCallbackReq notarySignStatusCallbackReq,PlcNotaryInfo plcNotaryInfo){
//        if("104025".equals(notarySignStatusCallbackReq.getBusStatus())){
        if(NotaryApplyCallBackEnum.NOTARY_TO_BE_ISSUED.getCode().equals(notarySignStatusCallbackReq.getBusStatus())){
            if(plcNotaryInfo.getStatus().equals(NotaryStatusEnum.APPLY_NOT_COMPLETED.getCode())){
                PlcNotaryInfo plcNotaryInfo1 = new PlcNotaryInfo();
                plcNotaryInfo1.setId(plcNotaryInfo.getId());
                plcNotaryInfo1.setStatus(NotaryStatusEnum.NOTARY_TO_BE_ISSUED.getCode());
                notaryRepository.updateNotaryInfoByPrimaryKey(plcNotaryInfo1);
                saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_EVENT,"公证回调："+NotaryStatusEnum.NOTARY_TO_BE_ISSUED.getDesc(), 0L, NotaryShowPageEnum.NO);
                NotaryBusinessTypeEnum notaryBusinessTypeEnum = NotaryBusinessTypeEnum.valueOf(plcNotaryInfo.getBusinessScene());
                switch (notaryBusinessTypeEnum) {
                    case NEGOTIATE_REPAYMENT:
                        // 协商还款
                        NotaryCallBackEvent notaryCallBackEvent = new NotaryCallBackEvent();
                        notaryCallBackEvent.setNotaryNegotiateNo(plcNotaryInfo.getBusinessNo());
                        notaryCallBackEvent.setStatus(Constants.SUCCESS);
                        notaryCallBackEvent.setBizSerialNo(IdGenerator.createBusinessNo());
                        // 发送事件
                        asyncEventBus.post(notaryCallBackEvent);
                        break;
                    default:
                        break;
                }
            }
//        }else if("104035".equals(notarySignStatusCallbackReq.getBusStatus())){
        }else if(NotaryApplyCallBackEnum.NOTARY_HAS_BEEN_ISSUED.getCode().equals(notarySignStatusCallbackReq.getBusStatus())){
            if(plcNotaryInfo.getStatus().equals(NotaryStatusEnum.NOTARY_TO_BE_ISSUED.getCode())){
                PlcNotaryInfo plcNotaryInfo1 = new PlcNotaryInfo();
                plcNotaryInfo1.setId(plcNotaryInfo.getId());
                plcNotaryInfo1.setStatus(NotaryStatusEnum.NOTARY_HAS_BEEN_ISSUED.getCode());
                notaryRepository.updateNotaryInfoByPrimaryKey(plcNotaryInfo1);
                saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_EVENT,"公证回调："+NotaryStatusEnum.NOTARY_HAS_BEEN_ISSUED.getDesc(), 0L, NotaryShowPageEnum.NO);
                //下载文件
                List<NotaryFileModel> fileModels=downNotaryFile(notarySignStatusCallbackReq.getNotarizationUrl());
                log.info("文件下载fileModels:{}",JSON.toJSONString(fileModels));
                if(CollectionUtils.isNotEmpty(fileModels)){
                    fileModels.forEach(info->{
                        saveNotaryFileRecord(info.getOssName(),plcNotaryInfo.getBusinessNo(),info.getFileName(),StageEnum.APPLY,FileTypeEnum.APPLY);
                    });
                }

                NotaryBusinessTypeEnum notaryBusinessTypeEnum = NotaryBusinessTypeEnum.valueOf(plcNotaryInfo.getBusinessScene());
                switch (notaryBusinessTypeEnum) {
                    case STOP_CALL:
                        //停催
                        stopCollectionRepository.aiAndPredictStopCAll(plcNotaryInfo.getCaseNumber());
                        break;
                    case NEGOTIATE_REPAYMENT:
                        negotiateTagOrder(plcNotaryInfo,TagTypeEnum.FPN_NEGOTIATE);
                        break;
                    case REDUCE:
                        //减免打标
                        tagOrder(plcNotaryInfo,TagTypeEnum.FPN_ADJUST);
                        break;
                    default:
                        break;
                }
            }
//        }else if("104040".equals(notarySignStatusCallbackReq.getBusStatus())){
        }else if(NotaryApplyCallBackEnum.CANCEL.getCode().equals(notarySignStatusCallbackReq.getBusStatus())){
            PlcNotaryInfo plcNotaryInfo1 = new PlcNotaryInfo();
            plcNotaryInfo1.setId(plcNotaryInfo.getId());
            plcNotaryInfo1.setStatus(NotaryStatusEnum.CANCEL.getCode());
            plcNotaryInfo1.setRemark("申请取消");
            notaryRepository.updateNotaryInfoByPrimaryKey(plcNotaryInfo1);
            saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_EVENT,"公证回调："+NotaryStatusEnum.CANCEL.getDesc(), 0L, NotaryShowPageEnum.NO);
            NotaryBusinessTypeEnum notaryBusinessTypeEnum = NotaryBusinessTypeEnum.valueOf(plcNotaryInfo.getBusinessScene());
            switch (notaryBusinessTypeEnum) {
                case STOP_CALL:
                    //停催
                    //关闭锁单
                    notaryRepository.unlockNotaryCollection(plcNotaryInfo.getBusinessNo());
                    //停催打标
                    tagStopCall(plcNotaryInfo);
                    break;
                case NEGOTIATE_REPAYMENT:
                    //协商还款
                    NotaryCallBackEvent notaryCallBackEvent = new NotaryCallBackEvent();
                    notaryCallBackEvent.setNotaryNegotiateNo(plcNotaryInfo.getBusinessNo());
                    notaryCallBackEvent.setStatus(Constants.FAIL);
                    notaryCallBackEvent.setBizSerialNo(IdGenerator.createBusinessNo());
                    notaryCallBackEvent.setDescription("申请取消");
                    //发送事件
                    asyncEventBus.post(notaryCallBackEvent);
                    //打标
                    negotiateTagOrder(plcNotaryInfo,TagTypeEnum.FPN_NEGOTIATE_REVERT);
                    break;
                case REDUCE:
                    //减免打标
                    tagOrder(plcNotaryInfo,TagTypeEnum.FPN_ADJUST_REVERT);
                    break;
                default:
                    break;
            }
        }
    }

    private void tagStopCall(PlcNotaryInfo plcNotaryInfo) {
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(plcNotaryInfo.getCaseNumber());
        //停催成功打标
        if (caseInfo.getStopCollectionStatus().equals("YES")) {
            TagOrderReq tagOrderReq = new TagOrderReq();
            tagOrderReq.setOrderNo(plcNotaryInfo.getOrderNo());
            tagOrderReq.setTagDate(new Date());
            tagOrderReq.setTagType(TagTypeEnum.FPN_NO_URGE_REVERT);
            tagOrderReq.setBizSerial(UUID.randomUUID().toString());
            try {
                markTagFeignClient.tagOrder(tagOrderReq);
            } catch (Exception e) {
                log.warn("赋强公证停催标异常", e);
            }
        }
    }

    private void negotiateTagOrder(PlcNotaryInfo plcNotaryInfo, TagTypeEnum tagTypeEnum) {
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNotaryNegotiateNo(plcNotaryInfo.getBusinessNo());
        if (!Objects.isNull(plcNegotiateRepayment)) {
            if (plcNegotiateRepayment.getStatus().equals(NegotiateRepaymentStatus.NEGOTIATE_SUCCESS.getCode())) {
                TagOrderReq tagOrderReq = new TagOrderReq();
                tagOrderReq.setOrderNo(plcNegotiateRepayment.getOrderNo());
                tagOrderReq.setTagDate(new Date());
                tagOrderReq.setTagType(tagTypeEnum);
                tagOrderReq.setBizSerial(UUID.randomUUID().toString());
                try {
                    markTagFeignClient.tagOrder(tagOrderReq);
                } catch (Exception e) {
                    log.warn("赋强公证协商还款撤销标异常", e);
                }
            }
        }
    }

    private void tagOrder(PlcNotaryInfo plcNotaryInfo, TagTypeEnum tag) {
        PlcReductionOrder reductionOrder = reductionOrderMapper.selectByNotaryNo(plcNotaryInfo.getBusinessNo());
        if (!Objects.isNull(reductionOrder)) {
            PlcReductionApply plcReductionApply = reductionApplyMapper.findByPrimaryKey(reductionOrder.getApplyId());
            if (!Objects.isNull(plcReductionApply)) {
                //减免成功 部分成功打标
                if (plcReductionApply.getStatus().equals(ReductionStatusEnum.SUCCESS.getCode()) || plcReductionApply.getStatus().equals(ReductionStatusEnum.PART_SUCCESS.getCode())) {
                    TagOrderReq tagOrderReq = new TagOrderReq();
                    tagOrderReq.setOrderNo(reductionOrder.getOrderNo());
                    tagOrderReq.setTagDate(new Date());
                    tagOrderReq.setTagType(tag);
                    tagOrderReq.setBizSerial(UUID.randomUUID().toString());
                    try {
                        markTagFeignClient.tagOrder(tagOrderReq);
                    } catch (Exception e) {
                        log.warn("赋强公证调整撤销标异常", e);
                    }
                }
            }
        }
    }


    public void notaryExecuteCallBack(NotaryServiceStatusCallbackReq notarySignStatusCallbackReq,PlcNotaryInfo plcNotaryInfo){
        //待审核核查异议
//        if("104011".equals(notarySignStatusCallbackReq.getBusStatus())){
        if(NotaryExecuteCallBackEnum.AWAIT_CHECK_OBJECTION.getCode().equals(notarySignStatusCallbackReq.getBusStatus())){
            if(plcNotaryInfo.getStatus().equals(NotaryStatusEnum.TO_BE_VERIFIED.getCode())){
                PlcNotaryInfo plcNotaryInfo1 = new PlcNotaryInfo();
                plcNotaryInfo1.setId(plcNotaryInfo.getId());
                plcNotaryInfo1.setStatus(NotaryStatusEnum.AWAIT_CHECK_OBJECTION.getCode());
                notaryRepository.updateNotaryInfoByPrimaryKey(plcNotaryInfo1);
                saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.EXECUTE_EVENT,"公证回调："+NotaryStatusEnum.AWAIT_CHECK_OBJECTION.getDesc(), 0L, NotaryShowPageEnum.NO);

            }
//        }else if("104015".equals(notarySignStatusCallbackReq.getBusStatus())){
        }else if(NotaryExecuteCallBackEnum.FAIL.getCode().equals(notarySignStatusCallbackReq.getBusStatus())){
            if(plcNotaryInfo.getStatus().equals(NotaryStatusEnum.AWAIT_CHECK_OBJECTION.getCode())){
                PlcNotaryInfo plcNotaryInfo1 = new PlcNotaryInfo();
                plcNotaryInfo1.setId(plcNotaryInfo.getId());
                plcNotaryInfo1.setStatus(NotaryStatusEnum.EXECUTE_AUDIT_FAIL.getCode());
                plcNotaryInfo1.setRemark("审核不通过");
                notaryRepository.updateNotaryInfoByPrimaryKey(plcNotaryInfo1);
                saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.EXECUTE_EVENT,"公证回调：审核不通过", 0L, NotaryShowPageEnum.NO);

            }

//        }else if("104025".equals(notarySignStatusCallbackReq.getBusStatus())){
        }else if(NotaryExecuteCallBackEnum.EXECUTE_THE_PENDING_TESTIMONY.getCode().equals(notarySignStatusCallbackReq.getBusStatus())){
            if(plcNotaryInfo.getStatus().equals(NotaryStatusEnum.TO_BE_VERIFIED.getCode())||plcNotaryInfo.getStatus().equals(NotaryStatusEnum.AWAIT_CHECK_OBJECTION.getCode())) {
                PlcNotaryInfo plcNotaryInfo1 = new PlcNotaryInfo();
                plcNotaryInfo1.setId(plcNotaryInfo.getId());
                plcNotaryInfo1.setStatus(NotaryStatusEnum.EXECUTE_THE_PENDING_TESTIMONY.getCode());
                notaryRepository.updateNotaryInfoByPrimaryKey(plcNotaryInfo1);
                saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.EXECUTE_EVENT,"公证回调："+NotaryStatusEnum.EXECUTE_THE_PENDING_TESTIMONY.getDesc(), 0L, NotaryShowPageEnum.NO);

            }
//        }else if("104035".equals(notarySignStatusCallbackReq.getBusStatus())){
        }else if(NotaryExecuteCallBackEnum.EXECUTION_HAS_BEEN_CERTIFIED.getCode().equals(notarySignStatusCallbackReq.getBusStatus())){
            if(plcNotaryInfo.getStatus().equals(NotaryStatusEnum.EXECUTE_THE_PENDING_TESTIMONY.getCode())) {
                PlcNotaryInfo plcNotaryInfo1 = new PlcNotaryInfo();
                plcNotaryInfo1.setId(plcNotaryInfo.getId());
                plcNotaryInfo1.setStatus(NotaryStatusEnum.EXECUTION_HAS_BEEN_CERTIFIED.getCode());
                notaryRepository.updateNotaryInfoByPrimaryKey(plcNotaryInfo1);
                saveNotaryTimeline(plcNotaryInfo.getBusinessNo(),NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.EXECUTE_EVENT,"公证回调："+NotaryStatusEnum.EXECUTION_HAS_BEEN_CERTIFIED.getDesc(), 0L, NotaryShowPageEnum.NO);

                //下载文件
                List<NotaryFileModel> fileModels = downNotaryFile(notarySignStatusCallbackReq.getNotarizationUrl());
                if(CollectionUtils.isNotEmpty(fileModels)){
                    fileModels.forEach(info->{
                        saveNotaryFileRecord(info.getOssName(),plcNotaryInfo.getBusinessNo(),info.getFileName().equals(Constants.NotaryFile.NOTARY_APPLY_NAME)?"执行公证书":info.getFileName(),StageEnum.EXECUTE,FileTypeEnum.EXECUTE);
                    });
                }
            }
        }
    }

    public String getBillFirstOverdueDate(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2){
        Optional<Date> optionalDate = loanInfoNewItemFeignV2.getTermList().stream().filter(term -> !"M0".equals(term.getExceedStatus())).
                map(LoanTermNewItemFeignV2::getPmtDueDate).distinct().min(DateUtil::compare);
        if (optionalDate.isPresent()) {
            return DateUtil.formatDate(optionalDate.get());
        }
        return "";
    }


    public  List<NotaryFileModel>  downNotaryFile(String filePath){
        try{
            //文件下载
            String notarizationUrl=filePath;
            String domain=configs.getEgressHost().get("suyuan");
            String gatewayUrl=replaceDomainAndPort(domain,notarizationUrl);
            log.info("录音下载网关地址url:{}",gatewayUrl);
            String pathName = Constants.TMP_ZIP_FOLDER + "/";
            String fileName = IdUtil.fastSimpleUUID() + ".zip";
            HttpClientUtils.downloadFile(gatewayUrl, pathName, fileName);
            File file = new File(pathName + fileName);
            String path = Constants.TMP_ZIP_FOLDER+"/"+IdUtil.fastSimpleUUID();
            // 判断文件路径是否存在
            File zipPath = new File(path);
            if (!zipPath.exists()){
                zipPath.mkdirs();
            }
            Zip4jUtil.unZip(file,null,path);
            List<File> files = FileUtil.loopFiles(path);
            List<NotaryFileModel> fileModels =new ArrayList<>();
            files.forEach(fileInfo -> {
                log.info("文件名称name:{}",fileInfo.getName());
                if (fileInfo.getName().contains(Constants.NotaryFile.NOTARY_NAME)) {
                    NotaryFileModel notaryFileModel = new NotaryFileModel();
                    String ossName = downLoadFile(path, Constants.NotaryFile.NOTARY_NAME);
                    notaryFileModel.setFileName(Constants.NotaryFile.NOTARY_APPLY_NAME);
                    notaryFileModel.setOssName(ossName);
                    fileModels.add(notaryFileModel);
                } else if (fileInfo.getName().contains(Constants.NotaryFile.AGREEMENT_NAME)) {
                    NotaryFileModel notaryFileModel = new NotaryFileModel();
                    String ossName = downLoadFile(path, Constants.NotaryFile.AGREEMENT_NAME);
                    notaryFileModel.setFileName(Constants.NotaryFile.AGREEMENT_NAME);
                    notaryFileModel.setOssName(ossName);
                    fileModels.add(notaryFileModel);
                } else if (fileInfo.getName().contains(Constants.NotaryFile.PROMISE_NAME)) {
                    NotaryFileModel notaryFileModel = new NotaryFileModel();
                    String ossName = downLoadFile(path, Constants.NotaryFile.PROMISE_NAME);
                    notaryFileModel.setFileName(Constants.NotaryFile.PROMISE_NAME);
                    notaryFileModel.setOssName(ossName);
                    fileModels.add(notaryFileModel);
                }
            });
            FileUtil.del(file);
            return fileModels;
        }catch (Exception e){
            log.error("downNotaryFile:{}",e);
        }
        return Lists.newArrayList();

    }
    public static String replaceDomainAndPort(String domain,String url){
        String urlBak = "";
        StringBuffer url1=null;
        if(url.contains("//")){
            String[] splitTemp = url.split("//");
            urlBak = "http:"+"//"+domain;
            if(splitTemp.length >=1 && splitTemp[1].contains("/")){
                String[] urlTemp2 = splitTemp[1].split("/");
                url1=new StringBuffer(urlBak);
                if(urlTemp2.length > 1){
                    for(int i = 1;i < urlTemp2.length; i++){
                        StringBuffer bf=new StringBuffer();
                        bf.append("/") ;
                        bf.append(urlTemp2[i]);
                        url1.append(bf);
                    }
                }
            }
        }
        return url1.toString();
    }

    public String downLoadFile(String path,String name){
        String notaryName = path+"/"+name+".pdf";
        File notary = new File(notaryName);
        String ossName = Constants.SUYUAN_FOLDER_NAME+"/"+IdUtil.fastSimpleUUID()+".pdf";
        File ossFile = new File(ossName);
        FileUtil.copy(notary,ossFile,true);
        FileUtil.del(notary);
        ossService.uploadFile(bucketName,Constants.SUYUAN_FOLDER_NAME,ossFile);
        FileUtil.del(ossFile);
        return ossName;
    }

    public String saveCert(String orderNo,String uid,String bankCode,CertEnum certType,String updateBy,String businessNo){
        try{
            CertQueryReq certQueryReq = new CertQueryReq();
            certQueryReq.setRequestSource("01");
            certQueryReq.setCertType(certType.getCode());
            certQueryReq.setStageOrderNo(orderNo);
            certQueryReq.setUid(uid);
            certQueryReq.setBankCode(bankCode);
            certQueryReq.setUpdateBy(updateBy);
            CertQueryResp certQueryResp = certQueryFeignClient.transLogList(certQueryReq);
            //下载凭证
            if(certQueryResp==null||CollectionUtils.isEmpty(certQueryResp.getCertQueryRespList())){
                log.error("saveCert:certType:{} is null",certQueryReq);
                return null;
            }
            CertQueryResp.CertDataInfo certDataInfo = certQueryResp.getCertQueryRespList().get(0);
            String pathName = Constants.TMP_ZIP_FOLDER+"/"+IdUtil.fastSimpleUUID()+certDataInfo.getCertFileName();
            File file = new File(pathName);
            //上传
            FileUtils.copyInputStreamToFile(ossService.downloadFile(configs.getCertBucketName(),certDataInfo.getTargetOssUrl()),file);
            ossService.uploadFile(bucketName,Constants.SUYUAN_FOLDER_NAME,file);

            return saveNotaryFileInfo(file,businessNo,certType.getDesc()+"-"+certDataInfo.getCertFileName(),StageEnum.EXECUTE,FileTypeEnum.OTHER);
        }catch (Exception e){
            log.error("saveCert error:{}",e);
        }
        return null;

    }

    public void stopCall(){

        List<String> businessNoList =  notaryRepository.getBusinessNoByStopCall();

        businessNoList.stream().forEach(businessNo->{
            log.info("stopCall businessNo:{},start",businessNo);
            PlcNotaryInfo plcNotaryInfo = notaryRepository.getPlcNotaryInfoByBusinessNo(businessNo);
            boolean boolStop = stopCollectionRepository.checkStopCollection(plcNotaryInfo.getCaseNumber());
            if(boolStop){
                log.info("stopCall businessNo:{},stop",businessNo);
                PlcNotaryStopCall plcNotaryStopCall = notaryRepository.getPlcNotaryStopCallByBusinessNo(plcNotaryInfo.getBusinessNo());
                stopCollectionRepository.stopCollection(plcNotaryStopCall.getStopCallReason(),plcNotaryInfo.getCaseNumber(), DateUtil.beginOfDay(DateUtil.offsetDay(new Date(),plcNotaryStopCall.getStopCallDay()-1).toJdkDate()).toJdkDate(),plcNotaryInfo.getOperatorId());
                CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(plcNotaryInfo.getCaseNumber());
                //停催成功打标
                if(caseInfo.getStopCollectionStatus().equals("YES")){
                    TagOrderReq tagOrderReq =new TagOrderReq();
                    tagOrderReq.setOrderNo(plcNotaryInfo.getOrderNo());
                    tagOrderReq.setTagDate(new Date());
                    tagOrderReq.setTagType(TagTypeEnum.FPN_NO_URGE);
                    tagOrderReq.setBizSerial(UUID.randomUUID().toString());
                    markTagFeignClient.tagOrder(tagOrderReq);
                    //结案
                    if(plcNotaryInfo.getStatus().equals(NotaryStatusEnum.CASE_CLOSED.getCode())){
                        tagOrderReq.setOrderNo(plcNotaryInfo.getOrderNo());
                        tagOrderReq.setTagDate(new Date());
                        tagOrderReq.setTagType(TagTypeEnum.FPN_NO_URGE_REVERT);
                        tagOrderReq.setBizSerial(UUID.randomUUID().toString());
                        markTagFeignClient.tagOrder(tagOrderReq);
                    }
                }
            }
            //关闭锁单
            notaryRepository.unlockNotaryCollection(plcNotaryInfo.getBusinessNo());
            log.info("stopCall businessNo:{},unlock",businessNo);
        });
    }



    public void apply(NotaryApplyEvent event, UserModel userModel){
        String businessNo = IdGenerator.createBusinessNo();
        String negotiateNo = event.getNegotiateNo();
        PlcNotaryInfo update = new PlcNotaryInfo();
        //事件对象
        NotaryApplyResultEvent notaryApplyResultEvent = new NotaryApplyResultEvent();
        notaryApplyResultEvent.setBizSerialNo(event.getBizSerialNo());
        notaryApplyResultEvent.setNegotiateNo(negotiateNo);
        //校验
        NotaryApplyRequest notaryApplyRequest = checkApply(event, userModel, notaryApplyResultEvent);
        //保存申请信息
        Pair<Map<String, String>, Map<String, NotaryContractInfo>> applyInfo = saveApplyInfo(notaryApplyRequest, businessNo, notaryApplyResultEvent);
        Map<String, String> idcardMap = applyInfo.getLeft();
        Map<String, NotaryContractInfo> esignMap = applyInfo.getRight();
        try{
            CaseInfo caseInfo = CaseInfo.builder().uid(notaryApplyRequest.getUid()).tenantCode(notaryApplyRequest.getTenantCode()).build();
            NotaryCreateReq notaryCreateReq = buildNotaryCreate(notaryApplyRequest,idcardMap,esignMap,caseInfo,notaryApplyRequest.getLoanInfoNewItemFeignV2());
            log.info("赋强公证请求：{}", notaryCreateReq);
            //发起公证申请
            NotaryCreateResponse notaryCreateResponse = notaryGwService.notaryCreate(notaryCreateReq);
            log.info("赋强公证响应：{}", notaryCreateResponse);
            if(Constants.SUCCESS_CODE.equals(notaryCreateResponse.getCode())){
                //申请发起成功
                update.setApplyBusId(notaryCreateResponse.getBusId());
                notaryRepository.updateNotaryInfoByBusinessNo(update,businessNo);
                saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_SUCCESS_EVENT,Constants.NotaryTimeLineMsg.SUCCESS,notaryApplyRequest.getOperId(),NotaryShowPageEnum.NO);
                notaryApplyResultEvent.setStatus(Constants.SUCCESS);
                notaryApplyResultEvent.setNotaryNegotiateNo(businessNo);
            }else{
                //申请发起失败
                update.setStatus(NotaryStatusEnum.FAIL.getCode());
                update.setRemark(notaryCreateResponse.getMsg());
                notaryRepository.updateNotaryInfoByBusinessNo(update,businessNo);
                saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_FAIL_EVENT,notaryCreateResponse.getMsg(),notaryApplyRequest.getOperId(),NotaryShowPageEnum.NO);
                notaryApplyResultEvent.setStatus(Constants.FAIL);
                notaryApplyResultEvent.setDescription(notaryCreateResponse.getMsg());
            }
        }catch (Exception e){
            //申请异常
            log.error("协商还款赋强公证失败：negotiateNo:{}", negotiateNo, e);
            String errorMsg = NEGOTIATE_NOTARY_APPLY_ERROR_MSG;
            update.setStatus(NotaryStatusEnum.FAIL.getCode());
            update.setRemark(Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG);
            notaryRepository.updateNotaryInfoByBusinessNo(update,businessNo);
            saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,Constants.NotaryTimeLineEvent.APPLY_FAIL_EVENT,Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG,userModel.getUserId(),NotaryShowPageEnum.NO);
            if(e instanceof CjjException){
                errorMsg = e.getMessage();
            }else if(e instanceof HttpClientException){
                JSONObject jsonObject = JSONObject.parseObject(e.getMessage());
                errorMsg = jsonObject.getString("message");
            }else if(e.getCause() instanceof CjjException){
                errorMsg = e.getCause().getMessage();
            }
            notaryApplyResultEvent.setStatus(Constants.FAIL);
            notaryApplyResultEvent.setDescription(errorMsg);
            throw new CjjClientException(NEGOTIATE_NOTARY_APPLY_ERROR_MSG_CODE ,errorMsg);//外层异常
        }finally {
            asyncEventBus.post(notaryApplyResultEvent);
        }
    }


    private NotaryApplyRequest checkApply(NotaryApplyEvent event, UserModel userModel, NotaryApplyResultEvent notaryApplyResultEvent){
        String negotiateNo = event.getNegotiateNo();
        String errorMsg = null;
        NotaryApplyRequest notaryApplyRequest = null;
        try {
            //查询协商还款信息
            PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(event.getNegotiateNo());
            if(plcNegotiateRepayment == null){
                throw new CjjClientException(NEGOTIATE_REPAYMENT_IS_EXISTS_ERROR_CODE,
                        NEGOTIATE_REPAYMENT_IS_EXISTS_ERROR_MSG);//未查询到协商还款信息
            }
            //判断是否在申请中
            PlcNotaryInfo notaryInfo = notaryRepository.getPlcNotaryInfoByOrderNOAndStatus(plcNegotiateRepayment.getOrderNo(),Arrays.asList(
                    NotaryStatusEnum.FAIL.getCode(),
                    NotaryStatusEnum.CANCEL.getCode(),
                    NotaryStatusEnum.CASE_CLOSED.getCode()));
            if(notaryInfo != null){
                throw new CjjClientException(NEGOTIATE_NOTARY_APPLYED_ERROR_CODE,
                        NEGOTIATE_NOTARY_APPLYED_ERROR_MSG);//订单已在赋强公证流程中
            }
            NotaryBusinessModeEnum businessMode = null;
            //订单是否可以进行赋强公证
            String mode = getFeaturehubValue(configs.getNotaryOrderNoLableKey(), plcNegotiateRepayment.getOrderNo());
            log.info("orderNo:{}, mode:{}", plcNegotiateRepayment.getOrderNo(), mode);
            if(StringUtils.isBlank(mode)){
                throw new CjjClientException(NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_CODE,
                        NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_MSG);//订单不可进行赋强公证
            }
            if(NotaryBusinessModeEnum.LOAN.getFeatureValue().equals(mode)){
                businessMode = NotaryBusinessModeEnum.LOAN;
            }else if(NotaryBusinessModeEnum.GUARANTEE.getFeatureValue().equals(mode)){
                businessMode = NotaryBusinessModeEnum.GUARANTEE;
            }
            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(plcNegotiateRepayment.getCaseNumber());
            TnqBillRespFeignV2 tnqBillRespFeignV2=getBillInfo(Arrays.asList(plcNegotiateRepayment.getOrderNo()),caseInfo.getTenantCode());
            //判断欠款总额是否变化
            NotaryOrderInfoResponse notaryOrderInfoResponse = notaryOrderInfoConverter(tnqBillRespFeignV2.getLoanList().get(0));
            //构建请求对象
            notaryApplyRequest = buildNotaryApplyRequest(plcNegotiateRepayment, userModel, businessMode, notaryOrderInfoResponse.getOverdueDays(), caseInfo.getTenantCode(), tnqBillRespFeignV2.getLoanList().get(0));
            if(notaryOrderInfoResponse.getUnpaidAmount().compareTo(plcNegotiateRepayment.getLeftAmount())!=0){
                throw new CjjClientException(NEGOTIATE_REPAYMENT_UNPAID_AMOUNT_ERROR_CODE,
                        NEGOTIATE_REPAYMENT_UNPAID_AMOUNT_ERROR_MSG);//欠款总额是否变化
            }
        }catch (Exception e){
            //申请异常
            log.error("协商还款赋强公证失败：negotiateNo:{}", negotiateNo, e);
            errorMsg = NEGOTIATE_NOTARY_APPLY_ERROR_MSG;
            if(e instanceof CjjException){
                errorMsg = e.getMessage();
            }else if(e instanceof HttpClientException){
                JSONObject jsonObject = JSONObject.parseObject(e.getMessage());
                errorMsg = jsonObject.getString("message");
            }else if(e.getCause() instanceof CjjException){
                errorMsg = e.getCause().getMessage();
            }
            notaryApplyResultEvent.setStatus(Constants.FAIL);
            notaryApplyResultEvent.setDescription(errorMsg);
        }
        if (StringUtils.isNotBlank(errorMsg)) {
            asyncEventBus.post(notaryApplyResultEvent);
            throw new CjjClientException(NEGOTIATE_NOTARY_APPLY_ERROR_MSG_CODE ,errorMsg);//外层异常
        }
        return notaryApplyRequest;
    }

    private Pair<Map<String, String>, Map<String, NotaryContractInfo>> saveApplyInfo(NotaryApplyRequest notaryApplyRequest, String businessNo, NotaryApplyResultEvent notaryApplyResultEvent){
        String errorMsg = null;
        Map<String, String> idcardMap = null;
        Map<String, NotaryContractInfo> esignMap = null;
        try {
            //上传身份证
            Future<Map<String, String>> idcardMapFuture = threadPoolTaskExecutor.submit(() -> {
                return uploadIdCard(notaryApplyRequest.getUid(), businessNo, notaryApplyRequest.getOperId());
            });
            //上传协议
            Future<Map<String, NotaryContractInfo>> esignMapFuture = threadPoolTaskExecutor.submit(() -> {
                return uploadEsign(businessNo, notaryApplyRequest.getBusinessMode(), notaryApplyRequest.getOrderInfo().getOrderNo(), notaryApplyRequest.getUid(), notaryApplyRequest.getOperId());
            });
            notaryHandle.saveNotaryInfo(businessNo, notaryApplyRequest);
            idcardMap = idcardMapFuture.get();
            esignMap = esignMapFuture.get();
        }catch (Exception e){
            log.error("协商还款赋强公证保存信息失败", e);
            errorMsg = NEGOTIATE_NOTARY_APPLY_ERROR_MSG;
            if(e instanceof CjjException){
                errorMsg = e.getMessage();
            }else if(e instanceof HttpClientException){
                JSONObject jsonObject = JSONObject.parseObject(e.getMessage());
                errorMsg = jsonObject.getString("message");
            }else if(e.getCause() instanceof CjjException){
                errorMsg = e.getCause().getMessage();
            }
            PlcNotaryInfo update = new PlcNotaryInfo();
            update.setStatus(NotaryStatusEnum.FAIL.getCode());
            update.setRemark(errorMsg);
            notaryRepository.updateNotaryInfoByBusinessNo(update,businessNo);
            notaryApplyResultEvent.setStatus(Constants.FAIL);
            notaryApplyResultEvent.setDescription(errorMsg);
        }
        if (StringUtils.isNotBlank(errorMsg)) {
            asyncEventBus.post(notaryApplyResultEvent);
            throw new CjjClientException(NEGOTIATE_NOTARY_APPLY_ERROR_MSG_CODE ,errorMsg);//外层异常
        }
        return Pair.of(idcardMap, esignMap);
    }

    private ReductionApplyInfoRes saveReductionApplyInfo(NotaryApplyRequest notaryApplyRequest, String businessNo, ReductionNotaryApplyResultEvent notaryApplyResultEvent){
        String errorMsg = null;
        ReductionApplyInfoRes res =new ReductionApplyInfoRes();
        try {
            //上传身份证
            Future<Map<String, String>> idcardMapFuture = threadPoolTaskExecutor.submit(() -> {
                return uploadIdCard(notaryApplyRequest.getUid(), businessNo, notaryApplyRequest.getOperId());
            });
            //上传协议
            Future<Map<String, NotaryContractInfo>> esignMapFuture = threadPoolTaskExecutor.submit(() -> {
                return uploadEsign(businessNo, notaryApplyRequest.getBusinessMode(), notaryApplyRequest.getOrderInfo().getOrderNo(), notaryApplyRequest.getUid(), notaryApplyRequest.getOperId());
            });
            //上传意愿视频
            Future<Map<String, String>> intentionsFuture = threadPoolTaskExecutor.submit(() -> {
                return uploadIntentions(notaryApplyRequest.getUid(),notaryApplyResultEvent.getReductionNo(),businessNo, notaryApplyRequest.getOperId());
            });
            notaryHandle.saveNotaryInfo(businessNo, notaryApplyRequest);
            res.setIdcardMap(idcardMapFuture.get());
            try {
                res.setEsignMap(esignMapFuture.get());
            } catch (Exception e) {
                log.error("协议获取发生异常", e);
                errorMsg = NEGOTIATE_NOTARY_APPLY_ERROR_MSG;
                if (e instanceof CjjException) {
                    errorMsg = e.getMessage();
                } else if (e instanceof HttpClientException) {
                    JSONObject jsonObject = JSONObject.parseObject(e.getMessage());
                    errorMsg = jsonObject.getString("message");
                } else if (e.getCause() instanceof CjjException) {
                    errorMsg = e.getCause().getMessage();
                }
                PlcNotaryInfo update = new PlcNotaryInfo();
                update.setStatus(NotaryStatusEnum.FAIL.getCode());
                update.setRemark(errorMsg);
                notaryRepository.updateNotaryInfoByBusinessNo(update, businessNo);
                return res;
            }
            res.setIntentionMap(intentionsFuture.get());
        }catch (Exception e){
            log.error("减免赋强公证上传视频失败", e);
            errorMsg = NEGOTIATE_NOTARY_APPLY_ERROR_MSG;
            if(e instanceof CjjException){
                errorMsg = e.getMessage();
            }else if(e instanceof HttpClientException){
                JSONObject jsonObject = JSONObject.parseObject(e.getMessage());
                errorMsg = jsonObject.getString("message");
            }else if(e.getCause() instanceof CjjException){
                errorMsg = e.getCause().getMessage();
            }
            PlcNotaryInfo update = new PlcNotaryInfo();
            update.setStatus(NotaryStatusEnum.FAIL.getCode());
            update.setRemark(errorMsg);
            notaryRepository.updateNotaryInfoByBusinessNo(update,businessNo);
            notaryApplyResultEvent.setStatus(Constants.FAIL);
            notaryApplyResultEvent.setDescription(errorMsg);
        }
        if (StringUtils.isNotBlank(errorMsg)) {
            throw new CjjClientException(NEGOTIATE_NOTARY_APPLY_ERROR_MSG_CODE ,errorMsg);//外层异常
        }
        return res;
    }

    private Map<String, String> uploadIntentions(String uid, String reductionNo, String businessNo, Long operatorId) {
        try {
            GeneralQueryImgInfo generalQueryImgInfo = new GeneralQueryImgInfo();
            generalQueryImgInfo.setBizImgType("FACE01,LIVENESS_DATA");
            generalQueryImgInfo.setQueryBase64(true);
            generalQueryImgInfo.setQueryLatestPhoto(true);
            generalQueryImgInfo.setBizSerial(reductionNo);
            generalQueryImgInfo.setUid(uid);
            Map<String, String> imageMap = new HashMap<>();
            List<QueryImageInfoResp> list = imagedataFeignClient.generalQueryImgInfo(generalQueryImgInfo);
            list.stream().forEach(imagebo -> {
                imageMap.put(imagebo.getImgType(),imagebo.getImgType().equals(IdCardImgEnum.FACE.getCode())?ImageUtil.base64ToJpg(Constants.TMP_ZIP_FOLDER, imagebo.getImgBase64())
                        :ImageUtil.base64ToMp4(Constants.TMP_ZIP_FOLDER, imagebo.getImgBase64()));
            });
            File face = new File(imageMap.get(IdCardImgEnum.FACE.getCode()));
            //上传赋强公证 人脸
            imageMap.put(IdCardImgEnum.FACE.getCode(), saveNotaryFileInfo(face, businessNo, IdCardImgEnum.FACE.getDesc(), StageEnum.APPLY, FileTypeEnum.CUSTOMER));


            File intentions = new File(imageMap.get(IdCardImgEnum.LIVENESS_DATA.getCode()));
            //上传赋强公证 意愿视频
            imageMap.put(IdCardImgEnum.LIVENESS_DATA.getCode(), saveNotaryFileInfo(intentions, businessNo, IdCardImgEnum.LIVENESS_DATA.getDesc(), StageEnum.APPLY, FileTypeEnum.CUSTOMER));

            //上传oss 意愿人脸
            boolean bool = ossService.uploadFile(bucketName, Constants.SUYUAN_FOLDER_NAME, face);
            if (!bool) {
                throw new CjjClientException(UPLOAD_FILE_ERROR_CODE, UPLOAD_FILE_ERROR_MSG);
            }
            saveNotaryTimeline(businessNo, NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.UPLOAD_FACE, "", operatorId, NotaryShowPageEnum.NO);
            //上传oss 意愿视频
            boolean ossbool = ossService.uploadFile(bucketName, Constants.SUYUAN_FOLDER_NAME, intentions);
            if (!ossbool) {
                throw new CjjClientException(UPLOAD_FILE_ERROR_CODE, UPLOAD_FILE_ERROR_MSG);
            }
            saveNotaryTimeline(businessNo, NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.UPLOAD_LIVENESS_DATA, "", operatorId, NotaryShowPageEnum.NO);
            return imageMap;
        } catch (Exception e) {
            log.error("uploadIntentions:{}", e);
            throw new CjjClientException(UPLOAD_FILE_ERROR_CODE, UPLOAD_FILE_ERROR_MSG);
        }
    }

    private NotaryApplyRequest buildNotaryApplyRequest(PlcNegotiateRepayment plcNegotiateRepayment, UserModel userModel,
                                                       NotaryBusinessModeEnum businessMode, Integer overDueDays, String tenantCode,
                                                       LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        NotaryApplyRequest notaryApplyRequest = new NotaryApplyRequest();
        notaryApplyRequest.setBusinessScene(NotaryBusinessTypeEnum.NEGOTIATE_REPAYMENT.getCode());
        notaryApplyRequest.setBusinessMode(businessMode.getCode());
        notaryApplyRequest.setCaseNumber(plcNegotiateRepayment.getCaseNumber());
        //订单
        NotaryOrderModel notaryOrderModel = buildNotaryOrderModel(plcNegotiateRepayment,null,overDueDays);
        notaryApplyRequest.setOrderInfo(notaryOrderModel);
        //还款计划
        List<RepayPlantResponse> repayPlantList = buildRepayPlantList(plcNegotiateRepayment.getNegotiateNo());
        notaryApplyRequest.setRepaymentList(repayPlantList);
        notaryApplyRequest.setBusinessMode(businessMode.getCode());
        notaryApplyRequest.setRemark(plcNegotiateRepayment.getRemark());
        notaryApplyRequest.setOperId(userModel.getUserId());
        notaryApplyRequest.setNegotiateAmount(plcNegotiateRepayment.getNegotiateAmount());
        notaryApplyRequest.setUid(plcNegotiateRepayment.getUid());
        notaryApplyRequest.setTenantCode(tenantCode);
        notaryApplyRequest.setLoanInfoNewItemFeignV2(loanInfoNewItemFeignV2);
        return notaryApplyRequest;
    }

    private List<RepayPlantResponse> buildRepayPlantList(String negotiateNo) {
        //赋强公证还款计划
        List<PlcNegotiateRepaymentPlan> repaymentPlans = plcNegotiateRepaymentPlanMapper.selectByNegotiateNo(negotiateNo);
        if (CollectionUtils.isEmpty(repaymentPlans)) {
            throw new CjjClientException(NEGOTIATE_REPAYMENT_PLAN_IS_NOT_EXISTS_ERROR_CODE,
                    NEGOTIATE_REPAYMENT_PLAN_IS_NOT_EXISTS_ERROR_MSG);//未查询到还款计划
        }
        List<RepayPlantResponse> repayPlantList = new ArrayList<>(repaymentPlans.size());
        repaymentPlans.forEach(plan -> {
            RepayPlantResponse repayPlantResponse = new RepayPlantResponse();
            repayPlantResponse.setRepayAmount(plan.getTotalAmount());
            repayPlantResponse.setRepayDate(DateUtils.convert2Str(plan.getRepaymentDate(), DateUtils.YMD2));
            repayPlantResponse.setSerialNo(plan.getStageNo());
            repayPlantList.add(repayPlantResponse);
        });
        return repayPlantList;
    }

    public NotaryOrderModel buildNotaryOrderModel(PlcNegotiateRepayment plcNegotiateRepayment, PlcReductionOrder reductionOrder, Integer overdueDays) {
        //赋强公证订单信息
        //协商还款成分
        NotaryOrderModel notaryOrderModel = new NotaryOrderModel();
        notaryOrderModel.setOverdueDays(overdueDays);
        if(Optional.ofNullable(plcNegotiateRepayment).isPresent()){
            notaryOrderModel.setOrderNo(plcNegotiateRepayment.getOrderNo());
            //欠款总额
            notaryOrderModel.setUnpaidAmount(plcNegotiateRepayment.getNegotiateAmount());
            //本金
            notaryOrderModel.setUnpaidPrincipal(plcNegotiateRepayment.getPrincipal().setScale(2,RoundingMode.HALF_UP));
            //利息
            notaryOrderModel.setInterest(plcNegotiateRepayment.getInterest().add(plcNegotiateRepayment.getFee()).setScale(2,RoundingMode.HALF_UP));
            //罚息
            notaryOrderModel.setFee(BigDecimal.ZERO);
            //违约金
            notaryOrderModel.setLateFee(plcNegotiateRepayment.getLateFee());
            //担保费
            notaryOrderModel.setWarrentyFee(BigDecimal.ZERO);
            //提前结清手续费
            notaryOrderModel.setPrepaymentFee(BigDecimal.ZERO);
            //其它费用
            notaryOrderModel.setOtherFee(plcNegotiateRepayment.getOtherFee().add(plcNegotiateRepayment.getWarrantyFee()).add(plcNegotiateRepayment.getEarlySettleFee()).setScale(2,RoundingMode.HALF_UP));
            return notaryOrderModel;
        }
        //减免订单成分
        //订单
        notaryOrderModel.setOrderNo(reductionOrder.getOrderNo());
        //本金
        notaryOrderModel.setUnpaidPrincipal(PriceFormatUtils.transformRmbByBigDecimal(reductionOrder.getPrincipal()));
        //利息
        notaryOrderModel.setInterest(PriceFormatUtils.transformRmbByBigDecimal(reductionOrder.getInterest()));
        //罚息
        notaryOrderModel.setFee(PriceFormatUtils.transformRmbByBigDecimal(reductionOrder.getFee()));
        //违约金
        notaryOrderModel.setLateFee(PriceFormatUtils.transformRmbByBigDecimal(reductionOrder.getLateFee()));
        //担保费
        notaryOrderModel.setWarrentyFee(PriceFormatUtils.transformRmbByBigDecimal(reductionOrder.getWarrantyFee()));
        //提前结清手续费
        notaryOrderModel.setPrepaymentFee(PriceFormatUtils.transformRmbByBigDecimal(reductionOrder.getEarlySettleFee()));
        //其它费用
        notaryOrderModel.setOtherFee(PriceFormatUtils.transformRmbByBigDecimal(reductionOrder.getOtherFee()));
        //欠款总额
        notaryOrderModel.setUnpaidAmount(PriceFormatUtils.transformRmbByBigDecimal(reductionOrder.getUnpaidAmount()));
        return notaryOrderModel;
    }

    public Map<String, NotaryContractInfo> uploadEsign(String businessNo, String businessMode,String orderNo, String uid, Long userId){
        Map<String, NotaryContractInfo> contract = new HashMap<>();
        QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid(uid);
        querySnapshotsReq.setBizSerial(orderNo);
        querySnapshotsReq.setTemplateCodes(new ArrayList<>());
        List<SnapshotResponse> list = esignFeignDelegator.querySnapshotsInfo(querySnapshotsReq);
        if (CollectionUtils.isEmpty(list)) {
            //未查询到协议
            log.error("未查询到协议");
            throw new CjjClientException(NEGOTIATE_CONTRACT_IS_NOT_EXISTS_ERROR_CODE,
                    NEGOTIATE_CONTRACT_IS_NOT_EXISTS_ERROR_MSG);
        }
        List<String> protocolTypes = new ArrayList<>();
        protocolTypes.add(Constants.NotaryProtocolTypes.LOAN_NAME);
        if (NotaryBusinessModeEnum.GUARANTEE.getCode().equals(businessMode)) {
            protocolTypes.add(Constants.NotaryProtocolTypes.GUARANTEE_NAME);
        }
        //查询借款合同、融担合同  过滤异常标合同  按类型分组
        Map<String, List<SnapshotResponse>> collect = list.stream()
                .filter(esign -> protocolTypes.contains(esign.getProtocolType()) && CollectionUtils.isEmpty(esign.getTags()))
                .collect(Collectors.groupingBy(SnapshotResponse::getProtocolType));
        // 借款合同、融担合同(融担模式)正常协议拿不到
        boolean isNeedGetWhiteContract = CollectionUtils.isEmpty(collect.get(Constants.NotaryProtocolTypes.LOAN_NAME))
                || (NotaryBusinessModeEnum.GUARANTEE.getCode().equals(businessMode)
                && CollectionUtils.isEmpty(collect.get(Constants.NotaryProtocolTypes.GUARANTEE_NAME)));
        Map<String, List<SnapshotResponse>> whiteCollect = null;
        if (isNeedGetWhiteContract) {
            whiteCollect = this.tryGetTagContract(list, protocolTypes, uid, orderNo);
            log.info("whiteCollect:{}", JsonUtil.writeValueAsString(whiteCollect));
        }
        List<SnapshotResponse> loanSnapshot = collect.get(Constants.NotaryProtocolTypes.LOAN_NAME);
        loanSnapshot = CollectionUtils.isEmpty(loanSnapshot) && whiteCollect != null ?
                whiteCollect.get(Constants.NotaryProtocolTypes.LOAN_NAME) : loanSnapshot;
        if (CollectionUtils.isEmpty(loanSnapshot)) {
            //未查到借款协议
            log.error("未查到借款协议");
            throw new CjjClientException(NEGOTIATE_LOAN_IS_NOT_EXISTS_ERROR_CODE,
                    NEGOTIATE_LOAN_IS_NOT_EXISTS_ERROR_MSG);
        } else if (loanSnapshot.size() > 1) {
            //存在多份借款协议
            log.error("存在多份借款协议");
            throw new CjjClientException(NEGOTIATE_LOAN_IS_MORE_ERROR_CODE,
                    NEGOTIATE_LOAN_IS_MORE_ERROR_MSG);
        }
        //存oss 赋强公证上传
        saveEsignToSuyuan(loanSnapshot.get(0), businessNo, userId, NotaryBusinessModeEnum.LOAN.getCode(), contract);

        if (NotaryBusinessModeEnum.GUARANTEE.getCode().equals(businessMode)) {
            List<SnapshotResponse> guaranteeSnapshot = collect.get(Constants.NotaryProtocolTypes.GUARANTEE_NAME);
            guaranteeSnapshot = CollectionUtils.isEmpty(guaranteeSnapshot) && whiteCollect != null ?
                    whiteCollect.get(Constants.NotaryProtocolTypes.GUARANTEE_NAME) : guaranteeSnapshot;
            if (CollectionUtils.isEmpty(guaranteeSnapshot)) {
                //未查到融担协议
                log.error("未查到融担协议");
                throw new CjjClientException(NEGOTIATE_GUARANTEE_IS_NOT_EXISTS_ERROR_CODE,
                        NEGOTIATE_GUARANTEE_IS_NOT_EXISTS_ERROR_MSG);
            } else if (guaranteeSnapshot.size() > 1) {
                //存在多份融担协议
                log.error("存在多份融担协议");
                throw new CjjClientException(NEGOTIATE_GUARANTEE_IS_MORE_ERROR_CODE,
                        NEGOTIATE_GUARANTEE_IS_MORE_ERROR_MSG);
            }
            saveEsignToSuyuan(guaranteeSnapshot.get(0), businessNo, userId, NotaryBusinessModeEnum.GUARANTEE.getCode(), contract);
        }
        return contract;
    }

    /**
     * 尝试匹配协议白名单
     *
     * @param snapshotResponseList snapshotResponseList
     * @param protocolTypes        protocolTypes
     * @param uid                  uid
     * @param orderNo              orderNo
     * @return Map<String, List < SnapshotResponse>>
     */
    private Map<String, List<SnapshotResponse>> tryGetTagContract(List<SnapshotResponse> snapshotResponseList,
                                                                  List<String> protocolTypes,
                                                                  String uid, String orderNo) {
        NotaryConfigInfo notaryConfigInfo = configs.getNotaryConfigInfo();
        if (notaryConfigInfo == null) {
            log.info("config miss,uid:{},orderNo:{}", uid, orderNo);
            return null;
        }
        List<ContractWhiteConfig> contractWhiteConfigs = notaryConfigInfo.getContractWhiteConfigs();
        if (CollectionUtils.isEmpty(contractWhiteConfigs)) {
            log.info("config miss,uid:{},orderNo:{}", uid, orderNo);
            return null;
        }
        // 获取订单
        BillInfoByConditionReq req = new BillInfoByConditionReq();
        req.setLoanNos(Collections.singletonList(orderNo));
        req.setUid(uid);
        req.setRange("L");
        req.setTenantCode(Tenant.SHUHE.getCode());
        TnqBillRespFeignV2 tnqBillRespFeignV2 = collectionChannelFeignClient.getBillInfoByCondition(req);
        if (tnqBillRespFeignV2 == null) {
            log.info("tnqBillRespFeignV2 is null,uid:{},orderNo:{}", uid, orderNo);
            return null;
        }
        if (CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            log.info("loanList is null,uid:{},orderNo:{}", uid, orderNo);
            return null;
        }
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBillRespFeignV2.getLoanList().get(0);
        String bank = loanInfoNewItemFeignV2.getBank();
        Optional<ContractWhiteConfig> contractWhiteConfigOptional = contractWhiteConfigs.stream()
                .filter(contractWhiteConfig -> contractWhiteConfig.getBankCode().equals(bank))
                .findFirst();
        if (!contractWhiteConfigOptional.isPresent()) {
            log.info("bank miss,uid:{},orderNo:{},bank:{}", uid, orderNo, bank);
            return null;
        }
        ContractWhiteConfig contractWhiteConfig = contractWhiteConfigOptional.get();
        Map<String, List<String>> whiteProtocolTypeAndTagMap = contractWhiteConfig.getWhiteProtocolTypeAndTag();
        return snapshotResponseList.stream()
                .filter(esign -> {
                    // 目标协议
                    String protocolType = esign.getProtocolType();
                    if (!protocolTypes.contains(protocolType)) {
                        return false;
                    }
                    List<String> tags = esign.getTags();
                    if (CollectionUtils.isEmpty(tags)) {
                        return false;
                    }
                    // 是否在白名单里
                    List<String> whiteTags = whiteProtocolTypeAndTagMap.get(protocolType);
                    if (CollectionUtils.isEmpty(whiteTags)) {
                        return CollectionUtils.isEmpty(tags);
                    }
                    List<String> wrapperTags = new ArrayList<>(tags);
                    wrapperTags.removeAll(whiteTags);
                    return CollectionUtils.isEmpty(wrapperTags);
                })
                .collect(Collectors.groupingBy(SnapshotResponse::getProtocolType));
    }

    void saveEsignToSuyuan(SnapshotResponse snapshotResponse, String businessNo, Long userId, String businessMode,
                           Map<String, NotaryContractInfo> contract){
        //进行上传
        String fileName = snapshotResponse.getName() + Constants.PDF;
        NotaryContractInfo notaryContractInfo = new NotaryContractInfo();
        Map<String, String> params = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
        params.put(Constants.SNAPSHOT_ID, snapshotResponse.getSnapshotId().toString());
        notaryContractInfo.setParam(params);
        notaryContractInfo.setFileName(snapshotResponse.getName());
        notaryContractInfo.setContractType(snapshotResponse.getTemplateCode());
        String pathName = Constants.TMP_ZIP_FOLDER+"/"+IdUtil.fastSimpleUUID()+ fileName;
        File file = new File(pathName);
        try{
            FileUtils.copyInputStreamToFile(ossService.downloadFile(snapshotResponse.getBucketName(),snapshotResponse.getFilePath()),file);
            //上传赋强公证
            FileTypeEnum fileTypeEnum = FileTypeEnum.LOAN;
            if(NotaryBusinessModeEnum.GUARANTEE.getCode().equals(businessMode)){
                fileTypeEnum=FileTypeEnum.GUARANTEE;
            }
            notaryContractInfo.setFileId(saveNotaryFileInfo(file,businessNo,snapshotResponse.getName(),StageEnum.APPLY,fileTypeEnum));

            //上传oss
            ossService.uploadFile(bucketName,Constants.SUYUAN_FOLDER_NAME,file);
            log.info("contractReconResp:{}", JSON.toJSONString(notaryContractInfo));

            PlcNotaryEsignInfo esignInfo = new PlcNotaryEsignInfo();
            esignInfo.setBusinessNo(businessNo);
            esignInfo.setTemplateCode(snapshotResponse.getTemplateCode());
            esignInfo.setEsignType(businessMode);
            notaryRepository.savePlcNotaryEsign(esignInfo);
            saveNotaryTimeline(businessNo,NotarySourceEnum.SHUHE,NotaryBusinessModeEnum.valueOf(businessMode).getDesc()+"协议","", userId, NotaryShowPageEnum.NO);
        }catch (Exception e){
            log.error("协议上传失败", e);
        }
        contract.put(businessMode,notaryContractInfo);
    }


    public void reductionApply(ReductionNotaryApplyEvent event, UserModel userModel) {
        AtomicReference<String> businessNo = new AtomicReference<>();
        String reductionNo = event.getReductionNo();
        List<String> orderNos = event.getOrderNo();
        PlcNotaryInfo update = new PlcNotaryInfo();
        //事件对象
        ReductionNotaryApplyResultEvent notaryApplyResultEvent = new ReductionNotaryApplyResultEvent();
        notaryApplyResultEvent.setBizSerialNo(event.getBizSerialNo());
        notaryApplyResultEvent.setReductionNo(reductionNo);
        notaryApplyResultEvent.setStatus(Constants.SUCCESS);
        List<ReductionNotaryApplyOrderResultEvent> resultEvents = Lists.newArrayList();
        boolean isSendEvent=Boolean.TRUE;
        try {
            for (String orderNo : orderNos) {
                businessNo.set(IdGenerator.createBusinessNo());
                ReductionNotaryApplyOrderResultEvent reductionNotaryApplyOrderResultEvent = new ReductionNotaryApplyOrderResultEvent();
                reductionNotaryApplyOrderResultEvent.setOrderNo(orderNo);
                reductionNotaryApplyOrderResultEvent.setNotaryNo(businessNo.get());
                try {
                    ReductionApplyInfoRes res = reductionApplyByOrderNo(businessNo.get(), orderNo, event, userModel, notaryApplyResultEvent, reductionNotaryApplyOrderResultEvent);
                    if(res.getEsignMap()==null || res.getEsignMap().isEmpty()){
                        log.warn("协议异常或撤销失败跳出");
                        isSendEvent=Boolean.FALSE;
                        break;
                    }
                    resultEvents.add(reductionNotaryApplyOrderResultEvent);
                } catch (Exception e) {
                    //申请异常
                    log.error("减免赋强公证失败：reductionNo:{}", reductionNo, e);
                    String errorMsg = NEGOTIATE_NOTARY_APPLY_ERROR_MSG;
                    saveNotaryTimeline(businessNo.get(), NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.APPLY_FAIL_EVENT, Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG, userModel.getUserId(), NotaryShowPageEnum.NO);
                    if (e instanceof CjjException) {
                        errorMsg = e.getMessage();
                    } else if (e instanceof HttpClientException) {
                        JSONObject jsonObject = JSONObject.parseObject(e.getMessage());
                        errorMsg = jsonObject.getString("message");
                    } else if (e.getCause() instanceof CjjException) {
                        errorMsg = e.getCause().getMessage();
                    }
                    update.setStatus(NotaryStatusEnum.FAIL.getCode());
                    update.setRemark(Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG);
                    notaryRepository.updateNotaryInfoByBusinessNo(update, businessNo.get());
                    notaryApplyResultEvent.setStatus(Constants.FAIL);
                    notaryApplyResultEvent.setDescription(errorMsg);
                    reductionNotaryApplyOrderResultEvent.setDescription(errorMsg);
                    resultEvents.add(reductionNotaryApplyOrderResultEvent);
                    notaryApplyResultEvent.setOrders(resultEvents);
                    throw new CjjClientException(REDUCTION_NOTARY_APPLY_ERROR_MSG_CODE, errorMsg);//外层异常
                }
            }
            notaryApplyResultEvent.setOrders(resultEvents);
            if(isSendEvent){
                asyncEventBus.post(notaryApplyResultEvent);
            }
        } catch (Exception e) {
            //申请异常
            log.error("减免赋强公证失败：reductionNo:{}", reductionNo, e);
            String errorMsg = NEGOTIATE_NOTARY_APPLY_ERROR_MSG;
            saveNotaryTimeline(businessNo.get(), NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.APPLY_FAIL_EVENT, Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG, userModel.getUserId(), NotaryShowPageEnum.NO);
            if (e instanceof CjjException) {
                errorMsg = e.getMessage();
            } else if (e instanceof HttpClientException) {
                JSONObject jsonObject = JSONObject.parseObject(e.getMessage());
                errorMsg = jsonObject.getString("message");
            } else if (e.getCause() instanceof CjjException) {
                errorMsg = e.getCause().getMessage();
            }
            notaryApplyResultEvent.setStatus(Constants.FAIL);
            notaryApplyResultEvent.setDescription(errorMsg);
            update.setStatus(NotaryStatusEnum.FAIL.getCode());
            update.setRemark(Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG);
            notaryRepository.updateNotaryInfoByBusinessNo(update, businessNo.get());
            try {
                // 撤销
                revocation(notaryApplyResultEvent);
            } catch (Exception ex) {
                log.error("减免撤销失败", ex);
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("businessNo", businessNo.get());
                jsonMap.put("number", 1);
                MetricsLogger.logJson(Constants.ARESPLUS_NOTARY_CANCEL_KEY, jsonMap);
                return;
            }
            log.info("发送结果事件开始notaryApplyResultEvent{}",JSON.toJSONString(notaryApplyResultEvent));
            asyncEventBus.post(notaryApplyResultEvent);
            throw new CjjClientException(REDUCTION_NOTARY_APPLY_ERROR_MSG_CODE, errorMsg);//外层异常
        }
    }

    private NotaryApplyRequest checkReductionApply(ReductionNotaryApplyEvent event, String orderNo, ReductionNotaryApplyResultEvent notaryApplyResultEvent) {
        String reductionNo = event.getReductionNo();
        String errorMsg = null;
        NotaryApplyRequest notaryApplyRequest = new NotaryApplyRequest();
        try {
            NotaryBusinessModeEnum businessMode = null;
            //查询减免信息
            PlcReductionApply plcReductionApply = reductionApplyMapper.findByApplyNo(reductionNo);
            PlcReductionOrder reductionOrder = reductionOrderMapper.selectOrderByApplyIdAndOrderNo(plcReductionApply.getId(), orderNo);
            //订单是否可以进行赋强公证
            String featureValue = this.getFeaturehubValue(configs.getNotaryLoaningOrderNoLabelKey(), orderNo);
            log.info("orderNo:{}, featureValue:{}", orderNo, featureValue);
            if (StringUtils.isBlank(featureValue)) {
                throw new CjjClientException(NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_CODE,
                        NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_MSG);//订单不可进行赋强公证
            }
            if (NotaryBusinessModeEnum.LOAN.getFeatureValue().equals(featureValue)) {
                businessMode = NotaryBusinessModeEnum.LOAN;
            } else if (NotaryBusinessModeEnum.GUARANTEE.getFeatureValue().equals(featureValue)) {
                businessMode = NotaryBusinessModeEnum.GUARANTEE;
            }
            CaseInfo caseInfo = caseInfoRepository.findByCaseInfo(plcReductionApply.getUid());
            TnqBillRespFeignV2 tnqBillRespFeignV2 = getBillInfo(Arrays.asList(orderNo), caseInfo.getTenantCode());
            //构建请求对象
            notaryApplyRequest.setUid(plcReductionApply.getUid());
            notaryApplyRequest.setBusinessScene(NotaryBusinessTypeEnum.REDUCE.getCode());
            notaryApplyRequest.setBusinessMode(businessMode.getCode());
            notaryApplyRequest.setCaseNumber(caseInfo.getCaseNumber());
            notaryApplyRequest.setOperId(event.getUserId());
            notaryApplyRequest.setRemark(plcReductionApply.getAdjustReason());
            notaryApplyRequest.setTenantCode(caseInfo.getTenantCode());
            //订单
            notaryApplyRequest.setLoanInfoNewItemFeignV2(tnqBillRespFeignV2.getLoanList().get(0));
            //订单信息
            notaryApplyRequest.setOrderInfo(buildNotaryOrderModel(null, reductionOrder,tnqBillRespFeignV2.getLoanList().get(0).getOverDueDays()));
        } catch (Exception e) {
            //申请异常
            log.error("减免赋强公证失败：reductionNo:{}", reductionNo, e);
            errorMsg = NEGOTIATE_NOTARY_APPLY_ERROR_MSG;
            if (e instanceof CjjException) {
                errorMsg = e.getMessage();
            } else if (e instanceof HttpClientException) {
                JSONObject jsonObject = JSONObject.parseObject(e.getMessage());
                errorMsg = jsonObject.getString("message");
            } else if (e.getCause() instanceof CjjException) {
                errorMsg = e.getCause().getMessage();
            }
            notaryApplyResultEvent.setStatus(Constants.FAIL);
            notaryApplyResultEvent.setDescription(errorMsg);
            throw new CjjClientException(NEGOTIATE_NOTARY_APPLY_ERROR_MSG_CODE, errorMsg);//外层异常
        }
        return notaryApplyRequest;
    }


    public void revocation(ReductionNotaryApplyResultEvent notaryApplyResultEvent) {
        //撤销
        if (CollectionUtils.isNotEmpty(notaryApplyResultEvent.getOrders())) {
            for (ReductionNotaryApplyOrderResultEvent order : notaryApplyResultEvent.getOrders()) {
                if (StringUtils.isNotBlank(order.getNotaryNo())) {
                    PlcNotaryInfo notaryInfo = notaryRepository.getPlcNotaryInfoByBusinessNo(order.getNotaryNo());
                    log.info("撤销订单信息order:{}",JSON.toJSONString(notaryInfo));
                    if (!Objects.isNull(notaryInfo) && StringUtils.isNotBlank(notaryInfo.getApplyBusId())) {
                        NotaryServiceCancelResponse notaryServiceCancelResponse = notaryGwService.notaryServiceCancel(notaryInfo.getApplyBusId());
                        if (!Constants.SUCCESS_CODE.equals(notaryServiceCancelResponse.getCode())) {
                            //不成功 卡住流程人工介入
                            log.warn("撤销失败notaryNo:{}",order.getNotaryNo());
                            throw new CjjClientException(REDUCTION_NOTARY_APPLY_ERROR_MSG_CODE, notaryServiceCancelResponse.getMsg());
                        }
                    }
                }
            }
        }
    }


    public ReductionApplyInfoRes reductionApplyByOrderNo(String businessNo, String orderNo, ReductionNotaryApplyEvent event, UserModel userModel, ReductionNotaryApplyResultEvent notaryApplyResultEvent, ReductionNotaryApplyOrderResultEvent reductionNotaryApplyOrderResultEvent) {
        String reductionNo = event.getReductionNo();
        PlcNotaryInfo update = new PlcNotaryInfo();
        NotaryApplyRequest notaryApplyRequest = checkReductionApply(event, orderNo, notaryApplyResultEvent);
        //保存申请信息
        ReductionApplyInfoRes applyInfo = saveReductionApplyInfo(notaryApplyRequest, businessNo, notaryApplyResultEvent);
        Map<String, String> idcardMap = applyInfo.getIdcardMap();
        Map<String, NotaryContractInfo> esignMap =applyInfo.getEsignMap();
        log.info("获取协议信息esignMap:{}",JSON.toJSONString(esignMap));
        if (esignMap == null || esignMap.isEmpty()) {
            log.error("协议获取发生异常");
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("orderNo", notaryApplyRequest.getOrderInfo().getOrderNo());
            jsonMap.put("number", 1);
            MetricsLogger.logJson(Constants.ARESPLUS_UPLOAD_SIGN_KEY, jsonMap);
            //撤销
            try {
                // 撤销
                revocation(notaryApplyResultEvent);
            } catch (Exception ex) {
                log.error("减免撤销失败", ex);
                jsonMap.put("businessNo", businessNo);
                jsonMap.put("number", 1);
                MetricsLogger.logJson(Constants.ARESPLUS_NOTARY_CANCEL_KEY, jsonMap);
                return applyInfo;
            }
            return applyInfo;
        }
        try {
            CaseInfo caseInfo = CaseInfo.builder().uid(notaryApplyRequest.getUid()).tenantCode(notaryApplyRequest.getTenantCode()).build();
            NotaryCreateReq notaryCreateReq = buildReductionNotaryCreate(orderNo, notaryApplyRequest, idcardMap, esignMap, caseInfo);
            log.info("赋强公证请求：{}", notaryCreateReq);
            //发起公证申请
            NotaryCreateResponse notaryCreateResponse = notaryGwService.notaryCreate(notaryCreateReq);
            log.info("赋强公证响应：{}", notaryCreateResponse);
            if (Constants.SUCCESS_CODE.equals(notaryCreateResponse.getCode())) {
                //申请发起成功
                update.setApplyBusId(notaryCreateResponse.getBusId());
                notaryRepository.updateNotaryInfoByBusinessNo(update, businessNo);
                saveNotaryTimeline(businessNo, NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.APPLY_SUCCESS_EVENT, Constants.NotaryTimeLineMsg.SUCCESS, notaryApplyRequest.getOperId(), NotaryShowPageEnum.NO);
                Map<String, String> intentionMap = applyInfo.getIntentionMap();
                NotaryFaceConfirmReq faceConfirmReq = new NotaryFaceConfirmReq();
                faceConfirmReq.setBusId(notaryCreateResponse.getBusId());
                faceConfirmReq.setFaceFileId(intentionMap.get(IdCardImgEnum.FACE.getCode()));
                faceConfirmReq.setIntentionFileId(intentionMap.get(IdCardImgEnum.LIVENESS_DATA.getCode()));
                NotaryModel notaryModel = notaryGwService.notaryFaceConfirm(faceConfirmReq);
                if(Constants.SUCCESS_CODE.equals(notaryModel.getCode())){
                    //意愿视频校验成功
                    saveNotaryTimeline(businessNo, NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.APPLY_INTENTION_EVENT, Constants.NotaryTimeLineMsg.SUCCESS, notaryApplyRequest.getOperId(), NotaryShowPageEnum.NO);
                }else{
                    //意愿视频校验失败
                    update.setStatus(NotaryStatusEnum.FAIL.getCode());
                    update.setRemark(notaryModel.getMsg());
                    notaryRepository.updateNotaryInfoByBusinessNo(update, businessNo);
                    saveNotaryTimeline(businessNo, NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.APPLY_INTENTION_FAIL_EVENT, notaryCreateResponse.getMsg(), notaryApplyRequest.getOperId(), NotaryShowPageEnum.NO);
                    notaryApplyResultEvent.setStatus(Constants.FAIL);
                    notaryApplyResultEvent.setDescription(notaryModel.getMsg());
                    throw new CjjClientException(REDUCTION_NOTARY_APPLY_ERROR_MSG_CODE, notaryModel.getMsg());
                }
            } else {
                //申请发起失败
                update.setStatus(NotaryStatusEnum.FAIL.getCode());
                update.setRemark(notaryCreateResponse.getMsg());
                notaryRepository.updateNotaryInfoByBusinessNo(update, businessNo);
                saveNotaryTimeline(businessNo, NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.APPLY_FAIL_EVENT, notaryCreateResponse.getMsg(), notaryApplyRequest.getOperId(), NotaryShowPageEnum.NO);
                notaryApplyResultEvent.setStatus(Constants.FAIL);
                notaryApplyResultEvent.setDescription(notaryCreateResponse.getMsg());
                throw new CjjClientException(REDUCTION_NOTARY_APPLY_ERROR_MSG_CODE, notaryCreateResponse.getMsg());
            }
        } catch (Exception e) {
            //申请异常
            log.error("减免赋强公证失败：reductionNo:{}", reductionNo, e);
            String errorMsg = NEGOTIATE_NOTARY_APPLY_ERROR_MSG;
            update.setStatus(NotaryStatusEnum.FAIL.getCode());
            update.setRemark(Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG);
            notaryRepository.updateNotaryInfoByBusinessNo(update, businessNo);
            saveNotaryTimeline(businessNo, NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.APPLY_FAIL_EVENT, Constants.NotaryTimeLineMsg.APPLY_FAIL_MSG, userModel.getUserId(), NotaryShowPageEnum.NO);
            if (e instanceof CjjException) {
                errorMsg = e.getMessage();
            } else if (e instanceof HttpClientException) {
                JSONObject jsonObject = JSONObject.parseObject(e.getMessage());
                errorMsg = jsonObject.getString("message");
            } else if (e.getCause() instanceof CjjException) {
                errorMsg = e.getCause().getMessage();
            }
            notaryApplyResultEvent.setStatus(Constants.FAIL);
            notaryApplyResultEvent.setDescription(errorMsg);
            reductionNotaryApplyOrderResultEvent.setDescription(errorMsg);
            throw new CjjClientException(REDUCTION_NOTARY_APPLY_ERROR_MSG_CODE, errorMsg);//外层异常
        }
        return applyInfo;
    }
}

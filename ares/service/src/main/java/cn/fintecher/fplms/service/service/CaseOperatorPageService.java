package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.enums.negotiate.MedNegotiateRepaymentStatus;
import cn.caijiajia.aresplus.dto.req.call.FollowupRecordReq;
import cn.caijiajia.aresplus.dto.req.system.ConstantRequest;
import cn.caijiajia.aresplus.dto.resp.call.FollowupQueryResp;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.common.ConstantsConfig;
import cn.caijiajia.collectionbase.enums.MedCaseStatus;
import cn.caijiajia.collectionbase.resp.PageCommonResponse;
import cn.caijiajia.collectionbase.util.PrivacyUtil;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanReq;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanStageReq;
import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.req.repay.DeductBillReq;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.dto.resp.log.LoginLogPageResp;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.DeductBillResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanStageVO;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO;
import cn.caijiajia.collectionchannel.dto.vo.log.LoginLogVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.listhub.common.vo.DataTagBo;
import cn.caijiajia.listhub.common.vo.ListContentBo;
import cn.caijiajia.listhub.feignclient.ListhubApiFeignClient;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.FundCoreStageOrderReq;
import cn.fintecher.fplms.common.model.response.CaseStopRecordResponse;
import cn.fintecher.fplms.common.model.response.DebtCaseInfoResponse;
import cn.fintecher.fplms.common.model.response.KFInboundRecordResp;
import cn.fintecher.fplms.common.model.response.PersonalAddressResponse;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.SystemLoginLog;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.FundBackConfig;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.converter.CaseFollowupConverter;
import cn.fintecher.fplms.service.feign.CustomerSystemFeignClient;
import cn.fintecher.fplms.service.feign.FundCoreFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.PersonalInfoAttributeEnum;
import cn.fintecher.fplms.service.service.enums.RemarkTypeEnum;
import cn.fintecher.fplms.service.service.enums.StopActionEnum;
import cn.fintecher.fplms.service.utils.*;
import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @program: fplms-server
 * @description: 催收执行页操作service
 * @author: fan.cheng
 * @create: 2019/8/14 11:00
 */
@Slf4j
@Service("caseOperatorPageService")
public class CaseOperatorPageService {
//    @Autowired
//    private PlcCallRecordHistoryReposittory plcCallRecordHistoryReposittory;
//    @Autowired
//    private CaseFollowupRecordHistoryRepository caseFollowupRecordHistoryRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(CaseOperatorPageService.class);
    private static final String CASE_IS_NOT_EXIST = "账户不存在";
    private static final String LOST_CONTACT_PROCESSING = "PROCESSING";
    private static final String LOST_CONTACT_REPAIR_FLAG_Y = "Y";
    private static final String LOST_CONTACT_REPAIR_FLAG_N = "N";
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
//    @Autowired
//    private CaseTelRecordRepository caseTelRecordRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private PersonalAddressRepository personalAddressRepository;
    @Autowired
    private CaseRemarkRepository caseRemarkRepository;
    @Autowired
    private LoanInfoRepository loanInfoRepository;
    @Autowired
    private OutsourceSyncService outsourceSyncService;
    @Autowired
    private CaseActionRepository caseActionRepository;
//    @Autowired
//    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Autowired
    private ConstantConfigRepository constantConfigRepository;
    @Autowired
    private StopCollectionRecordRepository stopCollectionRecordRepository;

    @Autowired
    private CaseInfoService caseInfoService;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    @Autowired
    private Configs configs;

    //    参数校验器
    @Autowired
    private Validator validator;
    @Value("${shuhe.lawyerLetter}")
    private String shuheLawyerLetter;
    @Value("${shuhe.credit}")
    private String credit;
    @Autowired
    private LoanInfoService loanInfoService;
    @Autowired
    SystemLoginLogRepository systemLoginLogRepository;

//    @Autowired
//    private CaseFollowupAttributeRepository caseFollowupAttributeRepository;

    @Autowired
    private ListhubApiFeignClient listhubApiFeignClient;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private StopCollectionRepository stopCollectionRepository;
    @Autowired
    private FundCoreFeignClient fundCoreFeignClient;
    @Autowired
    private ConstantConfigService constantConfigService;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Autowired
    private MessageSource messageSource;

    @Autowired
    private CustomerSystemFeignClient customerSystemFeignClient;

    @Autowired
    private PlcRedAlertService plcRedAlertService;
    @Autowired
    private PlcLostContactDetailRepository plcLostContactDetailRepository;
    @Resource
    private CaseInfoExtRepository caseInfoExtRepository;
    @Resource
    private MedCaseInfoRepository medCaseInfoRepository;
//    @Resource
//    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

//    @Autowired
//    private AiSummaryService aiSummaryService;
    @Resource
    private CaseFollowupConverter caseFollowupConverter;


    /**
     * 查询个人基本信息
     * @param caseNumber 案件号
     * @param userModel 用登录信息
     * @return 结果
     */
    public CasePersonalResponse queryPersonalInfo(String caseNumber, UserModel userModel) {
        CaseInfo caseInfo = this.getCaseInfoByCaseNumber(caseNumber);
        CasePersonalResponse casePersonalResponse = new CasePersonalResponse();
        MyBeanUtils.copyProperties(caseInfo, casePersonalResponse);
        String tenantCode = userModel.getSelectTenantCode();
        // 查询客户唯一标识
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber);
        // 获取客户信息
        PersonReq personReq = new PersonReq();
        personReq.setUid(caseInfo.getUid());
        personReq.setTenantCode(tenantCode);
        personReq.setChannelCustNo(channelCustNo);
        // 查询接口
        PersonResp personResp = collectionChannelFeignClient.getPerson(personReq);
        if (personResp != null) {
            Optional.ofNullable(personResp.getCustomerNation()).ifPresent(casePersonalResponse::setCustomerNation);
            Optional.ofNullable(personResp.getEducationDegree()).ifPresent(casePersonalResponse::setEducationDegree);
            Optional.ofNullable(personResp.getIdCard()).ifPresent(casePersonalResponse::setIdCard);
            String idCardAddress = StringUtils.isNotBlank(personResp.getIdCardAddress())
                    ? personResp.getIdCardAddress() : caseInfoExtRepository.selectIdCardAddressByCaseNumber(caseNumber);
            casePersonalResponse.setIdCardAddress(PrivacyUtil.encryptIdCardAddress(idCardAddress == null ? "" : idCardAddress));
            casePersonalResponse.setMarital(personResp.getMarriage());
            casePersonalResponse.setCompanyName(PrivacyUtil.encryptDataAll(personResp.getCompanyName()));
            casePersonalResponse.setEmail(PrivacyUtil.encryptEmail(personResp.getEmail() == null ? "" : personResp.getEmail()));
            casePersonalResponse.setVerifyTime(personResp.getVerifyTime());
            casePersonalResponse.setCardNo(PrivacyUtil.encryptBankAcct(personResp.getDefaultDeductCardNo()));
            casePersonalResponse.setBankName(personResp.getDefaultDeductBankName());
            casePersonalResponse.setAge(personResp.getAge());
        }
        //判断年龄
        if ((casePersonalResponse.getAge() == null || casePersonalResponse.getAge().isEmpty()) && (casePersonalResponse.getIdCard() != null && !casePersonalResponse.getIdCard().isEmpty())) {
            casePersonalResponse.setAge(getAgeByCertId(casePersonalResponse.getIdCard()));
        }
        //最后加密证件号
        if (cn.caijiajia.collectionbase.enums.Tenant.isMediationTenant(tenantCode)) {
            casePersonalResponse.setIdCard(PrivacyUtil.encryptIdCard3(StringUtils.isBlank(casePersonalResponse.getIdCard()) ? null : casePersonalResponse.getIdCard()));
        } else {
            casePersonalResponse.setIdCard(PrivacyUtil.encryptIdCard2(StringUtils.isBlank(casePersonalResponse.getIdCard()) ? null : casePersonalResponse.getIdCard()));
        }
        return casePersonalResponse;
    }

    /**
     * 查询明文信息
     *
     * @param caseNumber caseNumber
     * @param attribute  attribute
     * @param clientIp   clientIp
     * @param userModel  userModel
     * @return PersonInfoResponse
     */
    public PersonInfoResponse queryPersonalInfoNoSensitive(String caseNumber, String attribute, String clientIp, UserModel userModel) {
        PersonInfoResponse response = new PersonInfoResponse();
        CaseInfo caseInfo = this.getCaseInfoByCaseNumber(caseNumber);
        // 查询客户唯一标识
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber);
        // 查询
        PersonReq req = new PersonReq();
        req.setUid(caseInfo.getUid());
        req.setTenantCode(userModel.getSelectTenantCode());
        req.setChannelCustNo(channelCustNo);
        PersonResp personResp = collectionChannelFeignClient.getPerson(req);
        String remark = null;
        String reasonContent = "";
        if (Objects.equals(PersonalInfoAttributeEnum.identAddress.name(), attribute)) {
            remark = RemarkTypeEnum.ADRESS_DECODE.getDesc();
            String idCardAddress = personResp != null ? personResp.getIdCardAddress() : null;
            if (StringUtils.isBlank(idCardAddress)) {
                idCardAddress = caseInfoExtRepository.selectIdCardAddressByCaseNumber(caseNumber);
            }
            response.setIdentAddress(idCardAddress);
            if (StringUtils.isNotBlank(idCardAddress)) {
                reasonContent = toEncord(idCardAddress);
            }
        } else if (Objects.equals(PersonalInfoAttributeEnum.email.name(), attribute)) {
            if (personResp != null) {
                remark = RemarkTypeEnum.EMAIL_DECODE.getDesc();
                String email = personResp.getEmail();
                response.setEmail(email);
                if (StringUtils.isNotBlank(email)) {
                    reasonContent = PrivacyUtil.encryptEmail(email);
                }
            }
        } else if (Objects.equals(PersonalInfoAttributeEnum.idCard.name(), attribute)) {
            remark = RemarkTypeEnum.ID_CARD_VIEW.getDesc();
            String idCard = personResp == null || StringUtils.isBlank(personResp.getIdCard()) ? caseInfo.getIdCard() :
                    personResp.getIdCard();
            if (StringUtils.isNotBlank(idCard)) {
                response.setIdCard(idCard);
                reasonContent = PrivacyUtil.encryptIdCard2(idCard);
            }
        } else if (Objects.equals(PersonalInfoAttributeEnum.companyName.name(), attribute)){
            if (personResp != null) {
                remark = RemarkTypeEnum.COMPANY_NAME_DECODE.getDesc();
                String companyName = personResp.getCompanyName();
                response.setCompanyName(companyName);
                if (StringUtils.isNotBlank(companyName)) {
                    reasonContent = PrivacyUtil.encryptDataAll(companyName);
                }
            }
        }
        SystemLoginLog systemLogs = new SystemLoginLog();
        // 记录稽核
        systemLogs.setRemark(remark);
        systemLogs.setOperator(userModel.getUserName());
        Date now = new Date();
        systemLogs.setOperateTime(now);
        systemLogs.setClientIp(clientIp);
        systemLogs.setFailureReason("客户号-" + caseNumber + ":" + reasonContent);
        systemLogs.setLoginStatus("0");
        systemLogs.setCaseNumber(caseNumber);
        systemLogs.setCreatedAt(now);
        systemLogs.setUpdatedAt(now);
        systemLoginLogRepository.save(systemLogs);
        return response;
    }

    public static boolean hasDigit(String content) {
        boolean flag = false;
        Pattern p = Pattern.compile(".*\\d+.*");
        Matcher m = p.matcher(content);
        if (m.matches()) {
            flag = true;
        }
        return flag;
    }

    public static String toEncord(String str) {
        return PrivacyUtil.encryptDataAll(str);
    }

    /**
     * 根据身份证号获取年龄
     *
     * @param certId
     * @return
     */
    public static String getAgeByCertId(String certId) {
        String birthday = "";
        if (certId.length() == 18) {
            birthday = certId.substring(6, 10) + "/"
                    + certId.substring(10, 12) + "/"
                    + certId.substring(12, 14);
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        Date now = new Date();
        Date birth = new Date();
        try {
            birth = sdf.parse(birthday);
        } catch (ParseException e) {
        }
        long intervalMilli = now.getTime() - birth.getTime();
        int age = (int) (intervalMilli / (24 * 60 * 60 * 1000)) / 365;
        return age + "";
    }

    /**
     * 查询账户明细信息
     *
     * @param caseNumber caseNumber
     * @param userModel userModel
     * @return CaseDetailInfoResponse
     */
    public CaseDetailInfoResponse queryCaseDetailInfo(String caseNumber, UserModel userModel) {
        CaseInfo caseInfo = this.getCaseInfoByCaseNumber(caseNumber);
        CaseDetailInfoResponse detailInfoResponse = new CaseDetailInfoResponse();
        MyBeanUtils.copyProperties(caseInfo, detailInfoResponse);
        detailInfoResponse.setLostContactRepairFlag(getLostContactRepairFlag(caseNumber, caseInfo.getUid()));
//        Map<String, Object> recordByCaseNumber = caseInfoRepository.findRecordByCaseNumber(String.valueOf(caseNumber));
        // 默认值
        CaseInfoRecord one = caseInfoRecordRepository.queryByCaseNumber(caseNumber);
        if (one != null) {
            detailInfoResponse.setAssistCollectorRealName(StringUtils.defaultString(one.getAssistCollectorRealName()));
            detailInfoResponse.setCurrentCollectorRealName(StringUtils.defaultString(one.getCurrentCollectorRealName()));
            detailInfoResponse.setAssistCollectorId(StringUtils.defaultString(String.valueOf(one.getAssistCollectorId())));
            detailInfoResponse.setCurrentCollectorId(StringUtils.defaultString(String.valueOf(one.getCurrentCollectorId())));
            detailInfoResponse.setHandworkCode(StringUtils.defaultString(one.getHandworkCode()));
            detailInfoResponse.setTotalUnpaidPrincipal(caseInfo.getTotalUnpaidPrincipal());
        }
        String uid = caseInfo.getUid();
        List<String> loanNoList = loanInfoRepository.findLoanNoByCaseNumber(caseInfo.getCaseNumber());
        // 查询渠道客户号
        MedCaseInfo medCaseInfo = medCaseInfoRepository.findByCaseNumber(caseNumber);
        String channelCustNo = medCaseInfo == null ? null : medCaseInfo.getChannelCustNo();
        CaseInfoResp caseInfoResp = null;
        try {
            CaseInfoReq caseInfoReq = new CaseInfoReq();
            caseInfoReq.setUid(uid);
            caseInfoReq.setLoanNoList(loanNoList);
            caseInfoReq.setTenantCode(userModel.getSelectTenantCode());
            caseInfoReq.setChannelCustNo(channelCustNo);
            //过滤掉资处类订单
            caseInfoReq.setFilterTagType(true);
            caseInfoResp = collectionChannelFeignClient.getCaseInfo(caseInfoReq);
        } catch (Exception e) {
            LOGGER.error("error,uid:{}", uid, e);
        }
        if (caseInfoResp != null) {
            this.setDetailInfoResponse(detailInfoResponse, caseInfoResp);
        }
        String lastRemark = caseRemarkRepository.findBycaseNumber(caseNumber);
        detailInfoResponse.setLastRemark(StringUtils.isEmpty(lastRemark) ? "" : lastRemark);
        //判断当前客户是否为分润客户
        detailInfoResponse.setFrFundSource(caseInfoService.isFrFunSource(caseNumber));
        // 调解信息
        if (medCaseInfo != null) {
            this.setMedCase(detailInfoResponse, medCaseInfo);
        }
        // 是否有过协商还款-调解
        detailInfoResponse.setConsultRepaymentFlag(this.getConsultRepaymentFlag(caseNumber, userModel.getSelectTenantCode()));
        return detailInfoResponse;
    }

    private String getLostContactRepairFlag(String caseNumber, String uid) {
        try {
            if (StringUtils.isNotBlank(caseNumber)
                    && plcLostContactDetailRepository.existsByCaseNumberAndStatus(caseNumber, LOST_CONTACT_PROCESSING)) {
                return LOST_CONTACT_REPAIR_FLAG_Y;
            }
            if (StringUtils.isNotBlank(uid)
                    && plcLostContactDetailRepository.existsByUidAndStatus(uid, LOST_CONTACT_PROCESSING)) {
                return LOST_CONTACT_REPAIR_FLAG_Y;
            }
            return LOST_CONTACT_REPAIR_FLAG_N;
        } catch (Exception e) {
            LOGGER.warn("query lost contact repair flag error, caseNumber:{}, uid:{}", caseNumber, uid, e);
            return LOST_CONTACT_REPAIR_FLAG_N;
        }
    }

    /**
     * 调解案件补充字段
     *
     * @param detailInfoResponse detailInfoResponse
     * @param medCaseInfo        medCaseInfo
     */
    private void setMedCase(CaseDetailInfoResponse detailInfoResponse, MedCaseInfo medCaseInfo) {
        detailInfoResponse.setMedNo(medCaseInfo.getMedNo());
        detailInfoResponse.setCaseStatus(medCaseInfo.getCaseStatus());
        detailInfoResponse.setCaseStatusDesc(MedCaseStatus.getDescByCode(medCaseInfo.getCaseStatus()));
        detailInfoResponse.setMedFilingDate(medCaseInfo.getMedFilingDate());
        detailInfoResponse.setMedExpiryDate(medCaseInfo.getMedExpiryDate());
        detailInfoResponse.setApplyName(medCaseInfo.getApplyName());
        detailInfoResponse.setMedMoney(PriceFormatUtils.transformRmbByBigDecimal(medCaseInfo.getMedMoney()));
        detailInfoResponse.setChannelCustNo(medCaseInfo.getChannelCustNo());
    }

    public void setDetailInfoResponse(CaseDetailInfoResponse detailInfoResponse, CaseInfoResp caseInfoResp) {
        detailInfoResponse.setLastPublicTransferTime(caseInfoResp.getLastPublicTransferTime());
        detailInfoResponse.setSurplusPublicTransferAmount(caseInfoResp.getSurplusPublicTransferAmount());
        detailInfoResponse.setOfflineIncomingAmount(caseInfoResp.getOfflineIncomingAmount());
        // 客户管制码
        String blockCode = caseInfoResp.getBlockCode();
        detailInfoResponse.setControlCode(blockCode);
        if (StringUtils.isNotBlank(blockCode)) {
            List<ConstantConfig> khgzmzs = constantConfigRepository.findByParentParamCode("khgzmzs");
            Map<String, String> roleCodeMap = khgzmzs.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getDescription));
            String[] split = blockCode.split(",");
            StringJoiner joiner = new StringJoiner("\n");
            Arrays.stream(split).forEach(s -> joiner.add(s + ":" + (StringUtils.isNotBlank(roleCodeMap.get(s)) ? roleCodeMap.get(s) : "无")));
            detailInfoResponse.setControlName(joiner.toString());
        }
        // 疫情风险标识
        detailInfoResponse.setMark(caseInfoResp.getEpidemicRiskLevel());
        // 特殊资方更新完成状态
        detailInfoResponse.setSpecialManagement(caseInfoResp.getSpecialCapitalUpdateDoneStatus());
        detailInfoResponse.setSex(caseInfoResp.getSex());
        Optional.ofNullable(caseInfoResp.getOverdueDays()).ifPresent(detailInfoResponse::setOverdueDays);
        Optional.ofNullable(caseInfoResp.getOverdueStatus()).ifPresent(detailInfoResponse::setOverdueStatus);
        Optional.ofNullable(caseInfoResp.getCurrentScheduleTotalAmount()).ifPresent(detailInfoResponse::setCurrentScheduleTotalAmount);
        Optional.ofNullable(caseInfoResp.getLastRepaymentTime()).ifPresent(detailInfoResponse::setLastRepaymentTime);
        try{
            BigDecimal totalUnpaidAmount = Optional.ofNullable(caseInfoResp.getTotalUnpaidAmount()).orElse(BigDecimal.ZERO);
            BigDecimal totalUnpaidPrincipal = Optional.ofNullable(caseInfoResp.getTotalUnpaidPrincipal()).orElse(BigDecimal.ZERO);
            BigDecimal totalOverdueAmount = Optional.ofNullable(caseInfoResp.getTotalOverdueAmount()).orElse(BigDecimal.ZERO);
            if("nwd".equals(detailInfoResponse.getTenantCode())){
                detailInfoResponse.setRepayLabel(null);
            }else{
                // 计算标签的值
                if (BigDecimal.ZERO.compareTo(totalUnpaidAmount) == 0) {
                    detailInfoResponse.setRepayLabel("4");
                } else if (BigDecimal.ZERO.compareTo(totalOverdueAmount) == 0 && !"0".equals(detailInfoResponse.getOverdueStatus())) {
                    detailInfoResponse.setRepayLabel("3");
                } else if (detailInfoResponse.getTodayMoney() != null && detailInfoResponse.getTodayMoney().compareTo(BigDecimal.ZERO) != 0) {
                    detailInfoResponse.setRepayLabel("2");
                }
            }
            detailInfoResponse.setTotalUnpaidAmount(totalUnpaidAmount);
            detailInfoResponse.setTotalUnpaidPrincipal(totalUnpaidPrincipal);
            detailInfoResponse.setTotalOverdueAmount(totalOverdueAmount);
        }catch (Exception e){
            LOGGER.error("setNewAmount error:{}",e);
        }
        detailInfoResponse.setAmountDueWithInSevDays(caseInfoResp.getAmountDueWithInSevDays());
        detailInfoResponse.setExternalCaseNumber(caseInfoResp.getExternalCaseNumber());
    }

    public CaseDetailInfoResponse queryCaseInfo(String caseNumber,String tenantCode) {
        CaseInfo caseInfo = this.getCaseInfoByCaseNumber(caseNumber,tenantCode);
        CaseDetailInfoResponse detailInfoResponse = new CaseDetailInfoResponse();
        MyBeanUtils.copyProperties(caseInfo, detailInfoResponse);
        return detailInfoResponse;
    }

    /**
     * 查询账户逾期信息
     *
     * @param caseId
     * @return
     */
    public CaseOverdueInfoResponse queryCaseOverdueInfo(Long caseId) {
        CaseInfo caseInfo = this.getCaseInfoByCaseInfoId(caseId);
        CaseOverdueInfoResponse overdueInfoResponse = new CaseOverdueInfoResponse();
        setCommonCaseInfo(caseInfo, overdueInfoResponse);
        return overdueInfoResponse;
    }

    /**
     * 查询账户实体信息
     *
     * @param caseId
     * @return
     */
    public CaseEntityInfoResponse queryCaseEntityInfo(Long caseId) {
        CaseInfo caseInfo = this.getCaseInfoByCaseInfoId(caseId);
        CaseEntityInfoResponse entityInfoResponse = new CaseEntityInfoResponse();
        setCommonCaseInfo(caseInfo, entityInfoResponse);
        return entityInfoResponse;
    }

    /**
     * 查询账户还款信息
     *
     * @param caseId
     * @return
     */
    public CaseRepaymentInfoResponse queryCaseRepaymentInfo(Long caseId) {
        CaseInfo caseInfo = this.getCaseInfo(caseId);
        CaseRepaymentInfoResponse caseRepaymentInfoResponse = new CaseRepaymentInfoResponse();
        setCommonCaseInfo(caseInfo, caseRepaymentInfoResponse);

        return caseRepaymentInfoResponse;
    }

    private void setCommonCaseInfo(CaseInfo caseInfo, CaseBaseInfoResponse response) {
        MyBeanUtils.copyProperties(caseInfo, response);
//        //客户标签
//        if (!CollectionUtils.isEmpty(caseInfo.getUserTags())) {
//            response.setCaseTags(caseInfo.getUserTags().stream().sorted(Comparator.comparing(UserTag::getPriority)).map(e -> new TagModel(e.getId(), e.getDescription()))
//                    .collect(Collectors.toList()));
//        }
    }

    public LoanInfoResponse queryLoanInfo(String accountNo, String loanNo) {
        Iterable<LoanInfo> infoIterable = loanInfoRepository.findAll(QLoanInfo.loanInfo.accountNo.eq(accountNo));
        List<LoanInfo> infoList = IterableUtils.toList(infoIterable);
        if (CollectionUtils.isEmpty(infoList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "借据不存在");
        }
        Map<String, LoanInfo> map = infoList.stream().collect(Collectors.toMap(LoanInfo::getLoanNo, loanInfo -> loanInfo));
        Set<String> loanNos = map.keySet();
        LoanInfo target = null;
        if (StringUtils.isEmpty(loanNo)) {
            target = infoList.get(0);
        } else {
            target = map.get(loanNo);
        }
        LoanInfoResponse response = new LoanInfoResponse();
        MyBeanUtils.copyProperties(target, response);
        response.setLoanNos(loanNos);
//        CaseInfo caseInfo = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(accountNo)).get();
//        response.setOverduePeriod(caseInfo.getOverduePeriod());
//        response.setCaseMoney(caseInfo.getCaseMoney());
//        response.setMinShouldRepayAmount(caseInfo.getMinShouldRepayAmount());
//        response.setMinOverdueAmount(caseInfo.getMinOverdueAmount());
        return response;
    }

    public List<LoanInfoResponse> queryLoanInfoList(String caseNumber) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(QLoanInfo.loanInfo.overdueStatus.ne("1"));
        builder.and(QLoanInfo.loanInfo.caseNumber.eq(caseNumber));
        Iterable<LoanInfo> infoIterable = loanInfoRepository.findAll(builder);
        List<LoanInfo> infoList = IterableUtils.toList(infoIterable);
        if (CollectionUtils.isEmpty(infoList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "借据不存在");
        }
//        Map<String, LoanInfo> map = infoList.stream().collect(Collectors.toMap(LoanInfo::getLoanNo, loanInfo -> loanInfo));
//        Set<String> loanNos = map.keySet();
//        LoanInfo target = null;
//        if (StringUtils.isEmpty(loanNo)) {
//            target = infoList.get(0);
//        } else {
//            target = map.get(loanNo);
//        }
//        List<LoanInfoResponse> response = new List<LoanInfoResponse>();
//        MyBeanUtils.copyProperties(target, response);
//        response.setLoanNos(loanNos);
//        CaseInfo caseInfo = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(accountNo)).get();
////        response.setOverduePeriod(caseInfo.getOverduePeriod());
//        response.setCaseMoney(caseInfo.getCaseMoney());
////        response.setMinShouldRepayAmount(caseInfo.getMinShouldRepayAmount());
////        response.setMinOverdueAmount(caseInfo.getMinOverdueAmount());

        List<LoanInfoResponse> list = new ArrayList<>();
        infoList.forEach(e -> {
            LoanInfoResponse response = new LoanInfoResponse();
            MyBeanUtils.copyPropertiesIgnoreNull(e, response);
            if (Objects.nonNull(e.getLoanNo())) {
//                CaseFollowupRecord lastRecord = caseFollowupRecordRepository.findFirstByTargetPhoneAndCaseNumberOrderByCreatedAtDesc(e.getPhone(),e.getCaseNumber());
//                if (Objects.nonNull(lastRecord)) {
//                    response.setFollowTime(lastRecord.getFollowTime());
                // 最近接通电话时间
//                    response.setFollowAcceptedTime(lastRecord.getFollowTime());
//                }
                // 调用数禾接口
                if (Objects.nonNull(1)) {
                    //复利
                    response.setCompoundInterest("");
                }
            }
//            增加停催到期时间
//            caseApplyRecord.ifPresent(s -> response.setPauseDueTime(s.getPauseDueTime()));
            list.add(response);
        });
        return list;
    }


    /**
     * 分页查询订单
     *
     * @param pageable   pageable
     * @param caseNumber caseNumber
     * @param uid        uid
     * @param userModel  userModel
     * @return Page<LoanInfoResponse>
     */
    public Page<LoanInfoResponse> queryLoanInfo(Pageable pageable, String caseNumber, String uid, UserModel userModel) {
        //此账户下所有催记
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(QLoanInfo.loanInfo.caseNumber.eq(caseNumber));
        Page<LoanInfo> all = loanInfoRepository.findAll(builder, pageable);
        Type listType = new TypeToken<List<LoanInfoResponse>>() {
        }.getType();
        List<LoanInfoResponse> loanInfoResponse = modelMapper.map(all.getContent(), listType);
        this.checkLoanSpecialList(loanInfoResponse, uid);
        if (loanInfoResponse.size() > 0) {
            LoanResp loanResp = null;
            try {
                LoanReq loanReq = new LoanReq();
                loanReq.setUid(uid);
                loanReq.setLoanNoList(loanInfoResponse.stream().map(LoanInfoResponse::getLoanNo).collect(Collectors.toList()));
                loanReq.setTenantCode(userModel.getSelectTenantCode());
                loanResp = collectionChannelFeignClient.getLoanList(loanReq);
            } catch (Exception e) {
                LOGGER.error("error,uid:{}", uid, e);
            }
            Map<String, LoanVO> loanVoByLoanNoMap = Optional.ofNullable(loanResp)
                    .flatMap(resp -> Optional.ofNullable(resp.getLoanVOList())
                            .flatMap(loanVOList -> Optional.of(loanVOList.stream()
                                    .filter(loanVO -> loanVO.getLoanNo() != null)
                                    .collect(Collectors.toMap(LoanVO::getLoanNo, loanVO -> loanVO, (v1, v2) -> v2)))))
                    .orElse(Collections.emptyMap());
            loanInfoResponse.forEach(loanInfo -> {
                String loanNo = loanInfo.getLoanNo();
                try {
                    LoanVO loanVO = loanVoByLoanNoMap.get(loanNo);
                    this.assembleLoanInfo(uid, loanVO, loanInfo);
                } catch (Exception e) {
                    LOGGER.error("error,uid:{},loanNo:{}", uid, loanNo, e);
                }
            });
            // 将需要高亮显示的数据排在首位
            loanInfoResponse.sort(Comparator.comparing(LoanInfoResponse::getHigSort, Comparator.nullsLast(Integer::compareTo)).reversed());
        }
        return new PageImpl<>(loanInfoResponse, all.getPageable(), all.getTotalElements());
    }

    /**
     * 组装订单信息
     *
     * @param uid uid
     * @param loanVO loanVO
     * @param loanInfo loanInfo
     */
    private void assembleLoanInfo(String uid, LoanVO loanVO, LoanInfoResponse loanInfo) {
        loanInfo.setLoanCardNo(PrivacyUtil.encryptBankAcct(loanInfo.getLoanCardNo() == null ? "" : loanInfo.getLoanCardNo()));
        String overdueStatus = null;
        if (loanVO != null) {
            loanInfo.setCompoundInterest(loanVO.getLeftCompoundInterest());
            Optional.ofNullable(loanVO.getCrtTime()).ifPresent(loanInfo::setCrtTime);
            loanInfo.setArrears(loanVO.getArrears());
            loanInfo.setPrincipal(loanVO.getPrincipal());
            loanInfo.setFee(loanVO.getFee());
            loanInfo.setInterest(loanVO.getInterest());
            loanInfo.setLateFee(loanVO.getLateFee());
            loanInfo.setWarrentyFee(loanVO.getWarrentyFee());
            loanInfo.setLeftAmount(loanVO.getLeftAmount());
            loanInfo.setApplyId(loanVO.getApplyId());
            loanInfo.setCorporateAccountInfo(loanVO.getCorporateAccountInfo());
            String fundBackMsg = this.getFundBackMsg(uid, loanInfo.getLoanNo(), loanInfo.getFundChannel());
            if (StringUtils.isNotBlank(fundBackMsg)) {
                loanInfo.setFundBackMsg(fundBackMsg);
            }
            String fundChannelVo = loanVO.getFundChannel();
            if (StringUtils.isNotBlank(fundChannelVo)) {
                loanInfo.setFundChannel(fundChannelVo);
            }
            String orderChannel = loanVO.getOrderChannel();
            if (StringUtils.isNotBlank(orderChannel)) {
                loanInfo.setOrderChannel(orderChannel);
            }
            String orderType = loanVO.getOrderType();
            if (StringUtils.isNotBlank(orderType)) {
                loanInfo.setOrderType(orderType);
            }
            overdueStatus = loanVO.getOverdueStatus();
            Optional.ofNullable(loanVO.getOverdueDays()).ifPresent(loanInfo::setOverdueDays);
            Optional.ofNullable(loanVO.getLastRepaymentTime()).ifPresent(loanInfo::setLastRepaymentTime);
        }
        if (StringUtils.isBlank(overdueStatus)) {
            loanInfo.setOverdueStatus(this.dealOverdueStatus(loanInfo.getOverdueStatus()));
        } else {
            loanInfo.setOverdueStatus(overdueStatus);
        }
        String orderChannel = constantConfigRepository.findParamNameByCode(loanInfo.getOrderChannel());
        if (StringUtils.isNotBlank(orderChannel)) {
            loanInfo.setOrderChannel(orderChannel);
        }
        if (loanInfo.getOrderAmount() != null) {
            loanInfo.setOrderAmount(this.setRMB(loanInfo.getOrderAmount()));
        }
        boolean highLight = loanInfoService.isHighLight(loanInfo.getOrderChannel());
        loanInfo.setIsHighLight(highLight);
        // 需要高亮显示则排序值为sort，不需要高亮显示，排序值为0。
        loanInfo.setHigSort(highLight ? 1 : 0);
        loanInfo.setAssertTag(this.getDataTagBoList(loanInfo.getLoanNo()));
    }

    /**
     * 回购提示信息
     *
     * @param uid uid
     * @param loanNo loanNo
     * @param fundChannel fundChannel
     * @return String
     */
    private String getFundBackMsg(String uid, String loanNo, String fundChannel) {
        if (StringUtils.isBlank(fundChannel)) {
            return null;
        }
        int i = fundChannel.indexOf("(");
        if (i > 0) {
            fundChannel = fundChannel.substring(0, i);
        }
        Map<String, FundBackConfig> aresPreStatusFunds = configs.getAresPreStatusFunds();
        FundBackConfig fundBackConfig = aresPreStatusFunds.get(fundChannel);
        if (fundBackConfig == null) {
            return null;
        }
        // 调用获取回购标签
        FundCoreStageOrderReq fundCoreStageOrderReq = FundCoreStageOrderReq.builder().orderNo(loanNo).uid(uid).bank(fundChannel).build();
        BankStageOrderBo stageOrder = null;
        try {
            stageOrder = fundCoreFeignClient.getStageOrder(fundCoreStageOrderReq);
        } catch (HttpClientException e) {
            if (null != e.getCause() && e.getCause() instanceof CjjClientException) {
                log.warn("getStageOrder error", e);
                return null;
            }
            log.error("error", e);
        } catch (Exception e) {
            log.error("error", e);
        }
        LOGGER.debug("fundCore返回结果：{}", stageOrder);
        if (stageOrder == null || CollectionUtils.isEmpty(stageOrder.getStagePlans())) {
            return null;
        }
        // FundPreStatus判定
        List<BankStagePlanBo> stagePlans = stageOrder.getStagePlans();
        List<BankStagePlanBo> stagePlansList = stagePlans.stream().filter(a -> StringUtils.equals(a.getFundPreStatus(), "1")).collect(Collectors.toList());
        // 资金包过滤
        List<String> assetIds = fundBackConfig.getAssetId();
        String assetId = stageOrder.getAssetId();
        boolean assetIdChecked = (CollectionUtils.isEmpty(assetIds) || assetIds.contains(assetId)) && CollectionUtils.isEmpty(stagePlansList);
        if (assetIdChecked) {
            return fundBackConfig.getFundBackMsg();
        }
        return null;
    }

    /**
     * 处理逾期阶段展示
     *
     * @param overdueStatus 逾期状态
     * @return String
     */
    private String dealOverdueStatus(String overdueStatus) {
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
            return messageSource.getMessage(overduePeriodStatus.getMessageKey(overduePeriodStatus), null, Locale.CHINA);
        }
        return messageSource.getMessage(OverduePeriodStatus.M7.getMessageKey(OverduePeriodStatus.M7), null, Locale.CHINA);
    }

    /**
     * 获取标签
     *
     * @param loanNo loanNo
     * @return List<DataTagBo>
     */
    private List<DataTagBo> getDataTagBoList(String loanNo) {
        List<DataTagBo> dataTagBoList = new ArrayList<>();
        try {
            ListContentBo legalListingContentBo = listhubApiFeignClient.queryListContent(null,
                    configs.getLegalListingConfigCode(), loanNo);
            if (Objects.nonNull(legalListingContentBo) && !CollectionUtils.isEmpty(legalListingContentBo.getDataTag())) {
                dataTagBoList.addAll(legalListingContentBo.getDataTag());
            }
            ListContentBo overLoanListingContentBo = listhubApiFeignClient.queryListContent(null,
                    configs.getOverLoanListingConfigCode(), loanNo);
            if (Objects.nonNull(overLoanListingContentBo) && !CollectionUtils.isEmpty(overLoanListingContentBo.getDataTag())) {
                dataTagBoList.addAll(overLoanListingContentBo.getDataTag());
            }
        } catch (Exception e) {
            LOGGER.error("error,loanNo:{}", loanNo, e);
        }
        return dataTagBoList;
    }

    /**
     * 处理人民币单位:元
     *
     * @return
     */
    private BigDecimal setRMB(BigDecimal amount) {
        if (amount == null) {
            return null;
        }
        if (BigDecimal.ZERO.compareTo(amount) == 0) {
            return BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP);
        } else {
            return amount.divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        }
    }


    /**
     * 分页查询app
     *
     * @param pageable
     * @param caseNumber
     * @return
     */
    public Page<AppResponse> queryApp(Pageable pageable, String caseNumber, UserModel userModel, String uid) {
        if (StringUtils.isBlank(uid)) {
            CaseInfo caseInfo = this.getCaseInfoByCaseNumber(caseNumber);
            uid = caseInfo.getUid();
        }
        LoginLogPageResp loginLogPageResp = collectionChannelFeignClient.getLoginLogList(uid,
                userModel.getRealName()
                , "",
                pageable.getPageNumber() + 1,
                pageable.getPageSize(),
                "DESC",
                userModel.getSelectTenantCode()
        );
        // 判断
        if (loginLogPageResp == null) {
            return null;
        }
        List<LoginLogVO> loginLogVOList = loginLogPageResp.getData();
        if (CollectionUtils.isEmpty(loginLogVOList)) {
            return null;
        }
        Long total = loginLogPageResp.getTotal();
        Type type = new TypeToken<List<AppResponse>>() {
        }.getType();
        List<AppResponse> appResponse = modelMapper.map(loginLogVOList, type);
        return new PageImpl<>(appResponse, pageable, total);
    }

    public Page<LawyerLetterResponse> lawyerLetterList(Pageable pageable, String caseNumber, String uid) {
        HashMap<String, String> objectObjectHashMap = new HashMap<>();
        if (StringUtils.isBlank(uid)) {
            CaseInfo caseInfo = this.getCaseInfoByCaseNumber(caseNumber);
            objectObjectHashMap.put("uid", caseInfo.getUid());
        }else {
            objectObjectHashMap.put("uid", uid);
        }
        objectObjectHashMap.put("pageNum", String.valueOf(pageable.getPageNumber() + 1));
        objectObjectHashMap.put("pageSize", String.valueOf(pageable.getPageSize()));
        String result = HttpUtil.doGet(shuheLawyerLetter, objectObjectHashMap);
        LOGGER.debug("数禾接口返回结果：{}", result);
        try {
            if (!"".equals(result)) {
                JSONObject jsonObject = JSON.parseObject(result);
                JSONArray data = jsonObject.getJSONArray("data");
                Long total = Long.valueOf(jsonObject.get("total").toString());

                List<LawyerLetterResponse> appResponse = JSON.parseObject(data.toJSONString(), new TypeReference<List<LawyerLetterResponse>>() {
                });
                return new PageImpl<>(appResponse, pageable, total);
            }
        } catch (Exception e) {
            LOGGER.error("数禾接口返回异常");
        }
        return null;
    }

    public Map<String, Object> credit(String caseNumber) {
        CaseInfo caseInfo = this.getCaseInfoByCaseNumber(caseNumber);
        HashMap<String, Object> objectObjectHashMap = new HashMap<>();
        objectObjectHashMap.put("uid", caseInfo.getUid());
        objectObjectHashMap.put("username", caseInfo.getCustomerName());
        InetAddress ip4 = null;
        try {
            ip4 = Inet4Address.getLocalHost();
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }
        objectObjectHashMap.put("clientip", ip4.getHostAddress());
        objectObjectHashMap.put("overduedays", String.valueOf(caseInfo.getOverdueDays()));
        String result = HttpUtil.doGet(credit + "?uid=" + caseInfo.getUid() + "&username=" + caseInfo.getCustomerName() +
                "&clientip=" + ip4.getHostAddress() + "&overdueDays=" + String.valueOf(caseInfo.getOverdueDays()));
        LOGGER.debug("数禾征信接口返回结果：{}", result);
        try {
            if (!"".equals(result)) {
                JSONObject jsonObject = JSON.parseObject(result);
                if (jsonObject.containsKey("code")) {
                    objectObjectHashMap.put("result", "201");
                    objectObjectHashMap.put("description", "查询异常，code：{" + jsonObject.get("code") + "}，status：{" + jsonObject.get("status") + "}，message：{" + jsonObject.get("message") + "}");
                } else {
                    objectObjectHashMap.put("result", "200");
                    objectObjectHashMap.put("description", "查询成功！");
//                    objectObjectHashMap.put("data",jsonObject.toJSONString());
                    objectObjectHashMap.put("cttAdr", jsonObject.get("cttAdr"));
                    objectObjectHashMap.put("idtAdr", jsonObject.get("idtAdr"));
                    objectObjectHashMap.put("spsNam", jsonObject.get("spsNam"));
                    objectObjectHashMap.put("spsCmpNam", jsonObject.get("spsCmpNam"));
                    List<Object> mobList = new ArrayList<>();
                    for (int i = 1; i < 6; i++) {
                        if (null != jsonObject.get("mob" + i)) {
                            HashMap<String, Object> mobMap = new HashMap<>();
                            mobMap.put("id", i);
                            mobMap.put("mob", jsonObject.get("mob" + i));
                            mobMap.put("mobVir", jsonObject.get("mobVir" + i));
                            if (StringUtils.isNotBlank(jsonObject.getString("mobUpdDte" + i))) {
                                mobMap.put("mobUpdDte", strToUtilDate(jsonObject.getString("mobUpdDte" + i), "yyyy-MM"));
                            }
                            mobList.add(mobMap);
                        }
                    }
                    objectObjectHashMap.put("mobList", mobList);
                    List<Object> jobList = new ArrayList<>();
                    for (int i = 1; i < 6; i++) {
                        if (null != jsonObject.get("jobUnt" + i)) {
                            HashMap<String, Object> jobMap = new HashMap<>();
                            jobMap.put("id", i);
                            jobMap.put("jobUnt", PrivacyUtil.encryptEveryWord((String) jsonObject.get("jobUnt" + i)));
                            jobMap.put("jobMob", jsonObject.get("jobMob" + i));
                            jobMap.put("jobMobVir", jsonObject.get("jobMobVir" + i));
                            jobMap.put("jobAdr", jsonObject.get("jobAdr" + i));
                            if (StringUtils.isNotBlank(jsonObject.getString("jobUpdDte" + i))) {
                                jobMap.put("jobUpdDte", strToUtilDate(jsonObject.getString("jobUpdDte" + i), "yyyy-MM"));
                            }
                            jobList.add(jobMap);
                        }
                    }
                    objectObjectHashMap.put("jobList", jobList);
                    List<Object> liveList = new ArrayList<>();
                    for (int i = 1; i < 6; i++) {
                        if (null != jsonObject.get("livAdr" + i)) {
                            HashMap<String, Object> liveMap = new HashMap<>();
                            liveMap.put("id", i);
                            liveMap.put("livAdr", jsonObject.get("livAdr" + i));
                            if (StringUtils.isNotBlank(jsonObject.getString("livAdrUpdDte" + i))) {
                                liveMap.put("livAdrUpdDte", strToUtilDate(jsonObject.getString("livAdrUpdDte" + i), "yyyy-MM"));
                            }
                            liveList.add(liveMap);
                        }
                    }
                    objectObjectHashMap.put("liveList", liveList);
                }
                return objectObjectHashMap;
            }
        } catch (Exception e) {
            LOGGER.error("数禾接口返回异常");
        }
        return null;
    }

    public static String strToUtilDate(String strDate, String dateFormat) {
        SimpleDateFormat format = new SimpleDateFormat(dateFormat);

        Long time = new Long(strDate);

        return format.format(time);

    }

    public Page<CaseStopRecordResponse> queryStopList(Pageable pageable, String caseNumber, Date stopCollectionDateStart, Date stopCollectionDateEnd,
                                                      StopCollectionCategory stopCollectionCategory, UserModel userModel) {
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.DESC, "createdAt"));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(QStopCollectionRecord.stopCollectionRecord.applyStatus.eq(ApplyStatus.PASS.toString()));
        if (Objects.nonNull(stopCollectionDateEnd)) {
            builder.and(QStopCollectionRecord.stopCollectionRecord.createdAt.loe(stopCollectionDateEnd));
        }
        if (Objects.nonNull(stopCollectionDateStart)) {
            builder.and(QStopCollectionRecord.stopCollectionRecord.createdAt.goe(stopCollectionDateStart));
        }
        if (Objects.nonNull(stopCollectionCategory)) {
            builder.and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(stopCollectionCategory.name()));
        }
        builder.and(QStopCollectionRecord.stopCollectionRecord.caseNumber.eq(caseNumber));
        Page<StopCollectionRecord> all = stopCollectionRecordRepository.findAll(builder, pageable);
        // 租户
        String selectTenantCode = userModel.getSelectTenantCode();
        List<CaseStopRecordResponse> responseList = all.stream().map(record -> {
            CaseStopRecordResponse caseStopRecordResponse = new CaseStopRecordResponse();
            caseStopRecordResponse.setCaseNumber(record.getCaseNumber());
            caseStopRecordResponse.setStopReleaseTime(record.getStopBizDate());
            caseStopRecordResponse.setStopCollectionCategory(record.getStopType());
            // 动作类型
            String actionType = StopActionEnum.findByAction(record.getStopAction()).getDesc();
            caseStopRecordResponse.setActionType(StopUtil.replaceStopOrMediateMsg(selectTenantCode, actionType));
            caseStopRecordResponse.setPhone(PrivacyUtil.encryptMobile(record.getContValue()));
            caseStopRecordResponse.setStopCollectionReason(record.getReason());
            caseStopRecordResponse.setStopExpireDate(record.getStopEndDate());
            caseStopRecordResponse.setRealName(record.getApplyRealName());
            caseStopRecordResponse.setCreatedAt(record.getCreatedAt());
            return caseStopRecordResponse;
        }).collect(Collectors.toList());

        return new PageImpl<>(responseList, all.getPageable(), all.getTotalElements());
    }


    /**
     * 查询最新逾期信息
     *
     * @param accountNo
     * @param loanNo
     * @return
     */
    public LoanInfoResponse queryRepayLoanInfo(String accountNo, String loanNo) {
        Iterable<LoanInfo> infoIterable = loanInfoRepository.findAll(QLoanInfo.loanInfo.accountNo.eq(accountNo));
        List<LoanInfo> infoList = IterableUtils.toList(infoIterable);
        if (CollectionUtils.isEmpty(infoList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "借据不存在");
        }
        Map<String, LoanInfo> map = infoList.stream().collect(Collectors.toMap(LoanInfo::getLoanNo, loanInfo -> loanInfo));
        Set<String> loanNos = map.keySet();
        LoanInfo target = null;
        if (StringUtils.isEmpty(loanNo)) {
            target = infoList.get(0);
        } else {
            target = map.get(loanNo);
        }
        LoanInfoResponse response = new LoanInfoResponse();
        MyBeanUtils.copyProperties(target, response);
        response.setLoanNos(loanNos);
        CaseInfo caseInfo = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(accountNo)).get();
        return response;
    }

    public void setListHubTagValue(List<PersonalContactsResponse> personalContactsResponseList,String tenantCode){
        if(!"open".equals(configs.getAresListHubTag())){
            return;
        }
        personalContactsResponseList.parallelStream().forEach(personalContactsResponse->{
            personalContactsResponse.setListHubTag(execListHub(personalContactsResponse.getContValue()));
        });

    }

    public String execListHub(String mobiles){
        try{
            String sha256Mobile = HexUtil.encodeHexStr(DigestUtil.sha256(mobiles));
            HttpClientThreadLocal.setConnectTimeout(1000);
            HttpClientThreadLocal.setReadTimeout(1000);
            ListContentBo listContentBo = listhubApiFeignClient.queryListContent(null,configs.getAresListHubTagContact(),sha256Mobile);
            if(listContentBo!=null){
                return listContentBo.getRemark();
            }
        }catch (Exception e){
            log.error("execListHub:{}",mobiles,e);
        }
        return null;

    }

    /**
     * 分页查询跟进(催收查询调解记录)
     * @param pageable pageable
     * @param req CaseFollowupRecordQueryRequestBase
     * @param userModel UserModel
     * @return Page<CaseFollowupRecordQueryResponse>
     */
    public Page<CaseFollowupRecordQueryResponse> queryCaseFollowupRecordColFindMed(Pageable pageable, CaseFollowupRecordQueryRequestBase req, UserModel userModel) {

        // 获取渠道下所有客户号uid就是med的channelCustNo
        String uid = caseInfoRepository.findUidByCaseNumber(req.getCaseNumber());
        if(StringUtils.isEmpty(uid)){
            log.warn("【queryFollowupRecordForColFindMed】uid为空,caseNumber: {}",req.getCaseNumber());
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }
        List<String> caseNumbers = medCaseInfoRepository.findCaseNumberByCustNoAndChannel(uid, Constants.CHANNEL_HB);
        if(org.apache.commons.collections4.CollectionUtils.isEmpty(caseNumbers)){
            log.warn("【resultColFindMed】caseNumbers为空,plc_case_info:uid: {}",uid);
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }

        return getCaseFollowupRecordQueryResponses(pageable, req, userModel, caseNumbers);

    }

    /**
     * 分页查询跟进(调解查询催收记录)
     * @param pageable pageable
     * @param req CaseFollowupRecordQueryRequestBase
     * @param userModel UserModel
     * @return Page<CaseFollowupRecordQueryResponse>
     */
    public Page<CaseFollowupRecordQueryResponse> queryCaseFollowupRecordMedAndCol(Pageable pageable, CaseFollowupRecordQueryRequestBase req, UserModel userModel) {
        //  根据调解的caseNumber查询出对应的channelcustNo(就是催收案件的uid)
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByCaseNumber(req.getCaseNumber());
        if(StringUtils.isEmpty(channelCustNo)){
            log.warn("【queryCaseFollowupRecordMedAndCol】channelCustNo为空,caseNumber: {}",req.getCaseNumber());
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }
        //再根据channelCustNo查询出对应催收的的caseNumber
        String caseNumber = caseInfoRepository.findCaseNumberByUidAndTenantCode(channelCustNo, cn.caijiajia.collectionbase.enums.Tenant.SHUHE.getCode());
        if(StringUtils.isEmpty(caseNumber)){
            log.warn("【queryCaseFollowupRecordMedAndCol】催收caseNumbr为空,调解channelCustNo: {}", channelCustNo);
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }
        req.setCaseNumber(caseNumber);
        return getCaseFollowupRecordQueryResponses(pageable, req, userModel, null);
    }

    /**
     * 还款计划详情
     *
     * @param orderNo   订单号
     * @param uid       uid
     * @param userModel userModel
     * @return List<StagePlansResponse>
     */
    public List<StagePlansResponse> getLoanStage(String orderNo, String uid, UserModel userModel) {
        // 查询客户唯一标识
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByUid(uid);
        // 查询
        LoanStageReq req = new LoanStageReq();
        req.setUid(uid);
        req.setLoanNo(orderNo);
        req.setTenantCode(userModel.getSelectTenantCode());
        req.setChannelCustNo(channelCustNo);
        LoanStageResp loanStageResp = collectionChannelFeignClient.getLoanStage(req);
        if (loanStageResp == null) {
            return Collections.emptyList();
        }
        List<LoanStageVO> loanStageVOList = loanStageResp.getLoanStageVOList();
        if (CollectionUtils.isEmpty(loanStageVOList)) {
            return Collections.emptyList();
        }
        Type type = new TypeToken<List<StagePlansResponse>>() {
        }.getType();
        return modelMapper.map(loanStageVOList, type);
    }

    /**
     * @return cn.fintecher.fplms.entity.domain.CaseInfo
     * @Author fan.cheng
     * 功能描述: <br>
     * <获取CaseInfo对象>
     * @Date 2019/8/19 17:05
     * @Param [taskId]
     **/
    public CaseInfo getCaseInfo(Long taskId) {
        //案件管理-待分配案件传的是案件id,其他页面传的是任务id
        Optional<CaseInfoRecord> caseInfoRecordSearch = caseInfoRecordRepository.findById(taskId);
        if (caseInfoRecordSearch.isPresent()) {
            return caseInfoRecordSearch.get().getCaseInfo();
        }
        return caseInfoRepository.findById(taskId).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, CASE_IS_NOT_EXIST));
    }

    /**
     * 通过caseId查询CaseInfo信息
     *
     * @param caseNumber
     * @return
     */
    public CaseInfo getCaseInfoByCaseInfoId(Long caseNumber) {
        return caseInfoRepository.findByCaseNumber(String.valueOf(caseNumber));
    }

    public CaseInfo getCaseInfoByCaseNumber(String caseNumber) {
        return JSON.parseObject(JSON.toJSONString(caseInfoRepository.findOneByCaseNumber(caseNumber)), CaseInfo.class);
    }

    public CaseInfo getCaseInfoByCaseNumber(String caseNumber,String tenantCode) {
        return JSON.parseObject(JSON.toJSONString(caseInfoRepository.findOneByCaseNumber(caseNumber,tenantCode)), CaseInfo.class);
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.common.model.response.DebtCaseInfoResponse>
     * @Author fan.cheng
     * 功能描述: <br>
     * <共债信息查询>
     * @Date 2019/8/30 11:38
     * @Param [pageable, taskId]
     **/
    public Page<DebtCaseInfoResponse> queryDebtCaseInfo(Pageable pageable, Long taskId) {
        CaseInfo caseInfo = this.getCaseInfo(taskId);
        BooleanBuilder builder = getBoolQueryBuilder(caseInfo);
        Page<CaseInfoRecord> caseInfoPage = caseInfoRecordRepository.findAll(builder, pageable);
        Type listType = new TypeToken<List<DebtCaseInfoResponse>>() {
        }.getType();
        List<DebtCaseInfoResponse> debtCaseInfoResponses = modelMapper.map(caseInfoPage.getContent(), listType);
        return new PageImpl<>(debtCaseInfoResponses, caseInfoPage.getPageable(), caseInfoPage.getTotalElements());
    }

    /**
     * @return org.elasticsearch.index.query.BoolQueryBuilder
     * @Author fan.cheng
     * 功能描述:
     * 方法名:<getBoolQueryBuilder>
     * @Date 2019/8/30 14:41
     * @Param [caseInfo]
     **/
    private BooleanBuilder getBoolQueryBuilder(CaseInfo caseInfo) {
        BooleanBuilder builder = new BooleanBuilder();
        QCaseInfoRecord qCaseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        builder.and(qCaseInfoRecord.caseInfo.id.eq(caseInfo.getId()));
        // builder.and(qCaseInfoRecord.collectionStatus.notIn(CollectionStatus.SHUT_DOWN, CollectionStatus.INNER_PAYOFF, CollectionStatus.OUTER_PAYOFF));
//        builder.and(qCaseInfoRecord.caseInfo.personal.idCard.eq(caseInfo.getPersonal().getIdCard()));
        return builder;
    }

//    /**
//     * @return void
//     * @Author fan.cheng
//     * 功能描述: 增加催收总结
//     * 方法名:<addCaseTelRecord>
//     * @Date 2019/9/18 15:15
//     * @Param [caseTelRecordAddRequest, userModel]
//     **/
//    public void addCaseTelRecord(CaseTelRecordAddRequest caseTelRecordAddRequest, UserModel userModel) {
//        CaseInfo caseInfo = getCaseInfo(caseTelRecordAddRequest.getCaseId());
//        CaseTelRecord caseTelRecord = new CaseTelRecord();
//        MyBeanUtils.copyPropertiesIgnoreNull(caseTelRecordAddRequest, caseTelRecord);
//        caseTelRecord.setRemark(caseTelRecordAddRequest.getFollowContent());
//        caseTelRecord.setId(null);
//        caseTelRecord.setPhoneStatusDate(new Date());
//        caseTelRecord.setCaseId(caseTelRecordAddRequest.getCaseId());
//        caseTelRecord.setOperatorId(userModel.getUserId());
//        caseTelRecord.setOperatorRealName(userModel.getRealName());
//        caseTelRecord.setTimeCreated(new Date());
//        caseTelRecordRepository.save(caseTelRecord);
//        PersonalContact personalContact = null;
//        if (Objects.nonNull(caseTelRecordAddRequest.getId())) {
//            personalContact = personalContactRepository.getOne(caseTelRecordAddRequest.getId());
//        } else {
//            personalContact = new PersonalContact();
////            personalContact.setPersonalId(caseInfo.getPersonal().getId());
////            personalContact.setRelation(caseTelRecordAddRequest.getRelationship());
////            personalContact.setContName(caseTelRecordAddRequest.getTargetName());
////            personalContact.setPhone(caseTelRecordAddRequest.getTargetPhone());
////            personalContact.setPhoneStatus(caseTelRecordAddRequest.getPhoneStatus());
//            personalContact.setId(StringToLong.covertStringToLong(UUID.randomUUID().toString()));
//        }
//        caseTelRecord.setCallType(CallType.CALLER);
////        caseTelRecord.setRelationship(personalContact.getRelation());
//        caseTelRecordRepository.save(caseTelRecord);
//        personalContact.setLatelyContactTime(caseTelRecord.getPhoneStatusDate());
//        personalContactRepository.save(personalContact);
//    }

    /**
     * 添加案件地址簿中的联系方式
     * 筛选方法:关系和电话相同时为同一人
     *
     * @param personalAddressRequest 联系方式请求类
     * @return 联系方式返回类
     */
    public PersonalAddressResponse addPersonalAddress(PersonalAddressRequest personalAddressRequest) {
        CaseInfo caseInfo = getCaseInfoByCaseInfoId(personalAddressRequest.getCaseId());
        PersonalAddress personalAddress = new PersonalAddress();
        MyBeanUtils.copyProperties(personalAddressRequest, personalAddress);
//        personalAddress.setPersonalNo(caseInfo.getPersonalNo());
        personalAddress.setDataSource(DataSource.ADD);
        personalAddress.setAddressStatus(AddressStatus.VALIDADDR);
        personalAddress.setUpdateTime(new Date());
        personalAddress.setAreaId(JSON.toJSONString(personalAddressRequest.getAreaIds()));
        personalAddress.setSyncFlag(UUID.randomUUID().toString().replaceAll("-", ""));
        personalAddressRepository.save(personalAddress);
//        增加地址信息同步
        PersonalAddressSyncRequest personalAddressSyncRequest = new PersonalAddressSyncRequest();
        personalAddressSyncRequest.setCaseNumber(caseInfo.getCaseNumber());
        personalAddressSyncRequest.setType(0);
        personalAddressSyncRequest.setPersonalAddress(personalAddress);
        outsourceSyncService.addressToOutsource(personalAddressSyncRequest);
        PersonalAddressResponse response = new PersonalAddressResponse();
        MyBeanUtils.copyPropertiesIgnoreNull(personalAddress, response);
        return response;
    }

    public void deletePersonalAddress(Long id) {
        personalAddressRepository.deleteById(id);
    }

    /**
     * @return void
     * @Author fan.cheng
     * 功能描述: 删除联系人信息 对某一联系人信息进行禁用
     * 方法名:<deletePersonalConcact>
     * @Date 2019/9/18 18:07
     * @Param [id]
     **/
    public void deletePersonalContact(Long id) {
        personalContactRepository.deleteById(id);
    }

    /**
     * 分页查询电话总结
     *
     * @param pageable pageable
     * @param caseFollowupRecordQueryRequest caseFollowupRecordQueryRequest
     * @param userModel userModel
     * @return Page<CaseFollowupRecordQueryResponse>
     */
    public Page<CaseFollowupRecordQueryResponse> queryCaseFollowupRecord(Pageable pageable, CaseFollowupRecordQueryRequestBase caseFollowupRecordQueryRequest, UserModel userModel) {
        String caseNumber = caseFollowupRecordQueryRequest.getCaseNumber();
        // 获取渠道下所有客户号
        List<String> caseNumberList = this.getChannelAllCaseNumber(caseNumber, userModel.getSelectTenantCode());
        return getCaseFollowupRecordQueryResponses(pageable, caseFollowupRecordQueryRequest, userModel, caseNumberList);
    }

    /**
     * 分页查询跟进的电话总结
     * @param pageable  pageable
     * @param caseFollowupRecordQueryRequest caseFollowupRecordQueryRequest
     * @param userModel userModel
     * @param caseNumberList caseNumberList
     * @return PageImpl<CaseFollowupRecordQueryResponse>
     */
    private PageImpl<CaseFollowupRecordQueryResponse> getCaseFollowupRecordQueryResponses(Pageable pageable, CaseFollowupRecordQueryRequestBase caseFollowupRecordQueryRequest, UserModel userModel, List<String> caseNumberList) {
        if (caseFollowupRecordQueryRequest.getContId() != null) {
            PersonalContact personalContactEntity =
                    personalContactRepository.findById(caseFollowupRecordQueryRequest.getContId()).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "联系人不存在"));
            caseFollowupRecordQueryRequest.setTargetPhone(personalContactEntity.getContValue());
            caseFollowupRecordQueryRequest.setRelationShip(personalContactEntity.getSocialRelation());
        }
        // 查询
        FollowupRecordReq req = caseFollowupConverter.toFollowupRecordReq(caseFollowupRecordQueryRequest);
        req.setPage(pageable.getPageNumber() + 1);
        req.setSize(pageable.getPageSize());
        if (CollectionUtils.isEmpty(caseNumberList)) {
            req.setCaseNumbers(Collections.singletonList(caseFollowupRecordQueryRequest.getCaseNumber()));
        } else {
            req.setCaseNumbers(caseNumberList);
        }
        req.setBaseUserModel(UserUtil.getFullUserModel(userModel));
        cn.caijiajia.aresplus.dto.common.PageResponse<FollowupQueryResp> pageResponse = aresPlusFeignClient.queryFollowUpRecordList(req);
        if (Objects.isNull(pageResponse) || CollectionUtils.isEmpty(pageResponse.getContent())) {
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }
        // 转化
        Type listType = new TypeToken<List<CaseFollowupRecordQueryResponse>>() {
        }.getType();
        List<CaseFollowupRecordQueryResponse> recordQueryResponses = modelMapper.map(pageResponse.getContent(), listType);
        // 返回
        long totalElements = pageResponse.getTotalElements();
        return new PageImpl<>(recordQueryResponses, pageable, totalElements);
    }

    /**
     * 根据渠道唯一客户号，查询所有作业系统客户号
     *
     * @param caseNumber caseNumber
     * @param tenantCode 租户Code
     * @return List<String>
     */
    private List<String> getChannelAllCaseNumber(String caseNumber, String tenantCode) {
        // 根据客户号查询同一个渠道客户号下所有的客户号
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber);
        if (StringUtils.isBlank(channelCustNo)) {
            return null;
        }
        List<String> caseNumberList = caseInfoExtRepository.selectCaseNumbersByChannelCustNo(channelCustNo);
        if (CollectionUtils.isEmpty(caseNumberList)) {
            return null;
        }
        // 当前租户客户号
        caseNumberList = caseInfoRepository.findCaseNumberByCaseNumberAndTenantCode(caseNumberList, tenantCode);
        return caseNumberList;
    }

    public Page<CaseActionQueryResponse> queryCaseAction(Pageable pageable, CaseActionQueryRequestBase caseActionQueryRequestBase, UserModel userModel) {
        Sort sort = new Sort(Sort.Direction.DESC, "createdAt");
        //此账户下所有催记
        BooleanBuilder booleanBuilder = caseActionQueryRequestBase.generateQueryBuilder();
        //是否查询委外的
        Integer outSourceSwitch = switchConfigs.getAresOutSourceSwitch();
        if (outSourceSwitch == 1 && DepartmentType.OUTER.equals(userModel.getDepartmentType())) {
            booleanBuilder.and(QCaseAction.caseAction.operatorId.in(userModel.getDeptInAllUserId()));
        }
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<CaseAction> all = caseActionRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<CaseActionQueryResponse>>() {
        }.getType();
        List<CaseActionQueryResponse> recordQueryResponses = modelMapper.map(all.getContent(), listType);
        return new PageImpl<>(recordQueryResponses, all.getPageable(), all.getTotalElements());
    }

    /**
     * @return void
     * @Author fan.cheng
     * 功能描述: 添加案件备注
     * 方法名:<addCaseRemark>
     * @Date 2019/9/27 11:50
     * @Param [caseRemarkAddRequest, userModel]
     **/
    public void addCaseRemark(CaseRemarkAddRequest caseRemarkAddRequest, UserModel userModel) {
        boolean matches = caseRemarkAddRequest.getContents().matches("^.*\\d{7}.*$");
        if (matches) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不能含有连续7位及以上的阿拉伯数字");
        }
        CaseRemark caseRemark = new CaseRemark();
        caseRemark.setContents(caseRemarkAddRequest.getContents());
        caseRemark.setOperatorId(userModel.getUserId());
        caseRemark.setOperatorRealName(userModel.getRealName());
        caseRemark.setCreatedAt(new Date());
        caseRemark.setCaseNumber(caseRemarkAddRequest.getCaseNumber());
        caseRemarkRepository.save(caseRemark);
    }

    /**
     * 案件备注置顶
     *
     * @param request
     * @param userModel
     */
    public void updateCaseRemarkTop(CaseRemarkUpdateRequest request, UserModel userModel) {
        try {
            for (ConstraintViolation<CaseRemarkUpdateRequest> constraintViolation : validator.validate(request)) {
                LOGGER.error("案件备注置顶参数:{}", constraintViolation.getMessage());
            }
            Optional<CaseRemark> one = caseRemarkRepository.findOne(QCaseRemark.caseRemark.id.eq(request.getRemarkId()));
            CaseRemark caseRemark = one.orElse(new CaseRemark());
            CaseRemark caseRemark1 = caseRemarkRepository.saveAndFlush(caseRemark);
        } catch (Exception exception) {
            exception.printStackTrace();
            LOGGER.error("案件备注置顶异常Exception.{}", exception.getMessage());
        }
    }

    /**
     * 更改风险客户标识
     *
     * @param taskId
     * @param userModel
     */
    public void modifyRiskFlag(Long taskId, UserModel userModel) {
        CaseInfo caseInfo = getCaseInfo(taskId);
        caseInfoRepository.save(caseInfo);
    }

//    /**
//     * 外访总结获取联系人信息
//     *
//     * @param request
//     */
//    public PersonalContactsResponse getPersonalContactInfo(CaseFollowupRecordAddVisitRequest request) {
//        return null;
//    }

    /**
     * 通过caseInfoRecordId确认当前案件是否在电催催收中，并且当前催收员是否是当前登陆人
     *
     * @param caseInfoRecordId
     * @param userModel
     * @return
     */
    public Boolean getCaseInfoRecordIdById(Long caseInfoRecordId, UserModel userModel) {
        Optional<CaseInfoRecord> caseInfoRecordSearchOptional = caseInfoRecordRepository.findById(caseInfoRecordId);
        //案件状态是电催催收中，当前催收员是当前登陆人
        if (caseInfoRecordSearchOptional.isPresent()) {
            CaseInfoRecord caseInfoRecordSearch = caseInfoRecordSearchOptional.get();
        }
        return false;
    }



    /**
     * 获取所有联系人电话等级去重
     */
    public List<String> getPhoneRankList() {
        return personalContactRepository.getPhoneRankList();
    }

    /**
     * 保存经办进入查看案件详情操作
     *
     * @param userModel
     * @param caseNumber
     * @param type
     * @param eventType
     * @param ip
     */
    public void saveCaseQueryOperation(UserModel userModel, String caseNumber, String type, String eventType, String ip) {
        SystemLoginLog systemLogs = new SystemLoginLog();
        systemLogs.setOperator(userModel.getUserName());
        systemLogs.setOperateTime(new Date());
        systemLogs.setRemark(type);
        systemLogs.setClientIp(ip);
        systemLogs.setCaseNumber(caseNumber);
        systemLogs.setFailureReason(eventType + ",客户号：" + caseNumber);
        systemLogs.setLoginStatus("0");
        systemLogs.setCreatedAt(new Date());
        systemLogs.setUpdatedAt(new Date());
        systemLoginLogRepository.save(systemLogs);
    }

    public String oneContacts(Long id) {
        String phoneNum = "";
        Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(id);
        if (personalContactOptional.isPresent()) {
            //判断是否展示小眼睛
            checkStopContact(personalContactOptional.get());
            phoneNum = personalContactOptional.get().getContValue();
        }
        return phoneNum;
    }

//    /**
//     * 获取明文号码
//     *
//     * @param id        id
//     * @param userModel userModel
//     * @return String
//     */
//    public String decodeContactWhenStopOrRed(Long id, UserModel userModel) {
//        log.info("get cont_value,userName:{},id:{}", userModel.getUserName(), id);
//        return personalContactRepository.selectContValueById(id);
//    }

    public void checkStopContact(PersonalContact personalContact){
        //查询红警名单
        if(StringUtils.isBlank(personalContact.getContValue())){
            return;
        }
        boolean redAlertExists = plcRedAlertService.redAlertExists(personalContact.getContValue());
        if(redAlertExists){
            throw new CjjClientException(500, "该号码属于红警名单或停催名单无法查看！");
        }
        //查询短信停催管理和电话停催管理
        if(StringUtils.isBlank(personalContact.getCaseNumber())){
            return;
        }
        Date time = new Date();
        int stopNum = stopCollectionRepository.countBySmsPhoneDateUid(time, personalContact.getCaseNumber(), personalContact.getContValue());
        if(stopNum>0){
            throw new CjjClientException(500, "该号码属于红警名单或停催名单无法查看！");
        }
    }

    /**
     * 查询还款交易
     *
     * @param request request
     * @param userModel userModel
     * @return QueryRepayApplyResponse
     */
    public QueryRepayApplyResponse queryRepayApply(QueryRepayApplyRequest request, UserModel userModel) {
        // 查询客户唯一标识
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByUid(request.getUid());
        // 查询
        RepayPageReq req = new RepayPageReq();
        req.setUid(request.getUid());
        req.setRepayStatusList(request.getRepayStatusList());
        req.setRepayStartTime(request.getTimeStart());
        req.setRepayEndTime(request.getTimeEnd());
        req.setPageNum(request.getPageNum());
        req.setPageSize(request.getPageSize());
        req.setTenantCode(userModel.getSelectTenantCode());
        req.setChannelCustNo(channelCustNo);
        RepayPageResp repayPageResp = collectionChannelFeignClient.getRepayList(req);
        QueryRepayApplyResponse response = new QueryRepayApplyResponse();
        if (repayPageResp == null) {
            response.setRecordCount(0L);
            response.setHasMore(Boolean.FALSE);
            return response;
        }
        long total = Optional.ofNullable(repayPageResp.getTotal()).orElse(0L);
        Integer pageNum = request.getPageNum();
        Integer pageSize = request.getPageSize();
        int pageCount = (int) (total / (long) pageSize) + 1;
        response.setPage(pageNum);
        response.setPageSize(pageSize);
        response.setPageCount(pageCount);
        response.setRecordCount(total);
        response.setHasMore(pageNum < pageCount);
        Optional.ofNullable(repayPageResp.getData()).ifPresent(repayVoList -> {
            List<RepayApplyResponse> list =
                    repayVoList.stream().map(repayVo -> {
                        RepayApplyResponse applyResponse = new RepayApplyResponse();
                        applyResponse.setCreateAt(repayVo.getCreateAt());
                        applyResponse.setUpdateAt(repayVo.getUpdateAt());
                        applyResponse.setLoanNo(repayVo.getLoanNo());
                        applyResponse.setRepayAmount(repayVo.getRepayAmount());
                        applyResponse.setRepaySuccessAmount(repayVo.getRepaySuccessAmount());
                        applyResponse.setRepayFailureAmount(repayVo.getRepayFailureAmount());
                        applyResponse.setRepayStatus(repayVo.getRepayStatus());
                        applyResponse.setStatusDesc(repayVo.getStatusDesc());
                        applyResponse.setRepayWay(repayVo.getRepayWay());
                        applyResponse.setFailDesc(repayVo.getFailDesc());
                        applyResponse.setDeductChannel(repayVo.getDeductChannel());
                        applyResponse.setBankName(repayVo.getBankName());
                        applyResponse.setCardNo(repayVo.getCardNo());
                        applyResponse.setRepayApplyNo(repayVo.getRepayApplyNo());
                        return applyResponse;
                    }).collect(Collectors.toList());
            response.setRepayApplyVoList(list);
        });
        return response;
    }

    /**
     * 查询还款交易明细
     *
     * @param request request
     * @param userModel userModel
     * @return QueryDeductBillResponse
     */
    public QueryDeductBillResponse queryDeductBill(QueryDeductBillRequest request, UserModel userModel) {
        // 查询
        Integer pageNum = request.getPageNum() + 1; // 前端传入的页码从0开始

        DeductBillReq req = new DeductBillReq();
        req.setRepayApplyNo(request.getRepayApplyNo());
        req.setTimeStart(request.getTimeStart());
        req.setTimeEnd(request.getTimeEnd());
        req.setPageNum(pageNum);
        req.setPageSize(request.getPageSize());
        req.setTenantCode(userModel.getSelectTenantCode());
        DeductBillResp deductBillResp = collectionChannelFeignClient.getDeductBill(req);
        QueryDeductBillResponse response = new QueryDeductBillResponse();
        if (deductBillResp == null) {
            response.setRecordCount(0L);
            response.setHasMore(Boolean.FALSE);
            return response;
        }
        long total = Optional.ofNullable(deductBillResp.getTotal()).orElse(0L);
        Integer pageSize = request.getPageSize();
        int pageCount = (int) (total / (long) pageSize) + 1;
        response.setPage(pageNum);
        response.setPageSize(pageSize);
        response.setPageCount(pageCount);
        response.setRecordCount(total);
        response.setHasMore(pageNum < pageCount);

        Optional.ofNullable(deductBillResp.getData()).ifPresent(deductBillInfoVoList -> {
            List<DeductBillInfoResponse> deductBillInfoResponseList = deductBillInfoVoList.stream().map(deductBillInfoVo -> {
                DeductBillInfoResponse deductBillInfoResponse = new DeductBillInfoResponse();
                deductBillInfoResponse.setUid(deductBillInfoVo.getUid());
                deductBillInfoResponse.setIncomeSerialNo(deductBillInfoVo.getIncomeSerialNo());
                deductBillInfoResponse.setDeductAmount(deductBillInfoVo.getDeductAmount());
                deductBillInfoResponse.setRealDeductAmount(deductBillInfoVo.getRealDeductAmount());
                deductBillInfoResponse.setStageOrderNoList(deductBillInfoVo.getStageOrderNoList());
                deductBillInfoResponse.setPayType(deductBillInfoVo.getPayType());
                deductBillInfoResponse.setPayInstrumentNo(deductBillInfoVo.getPayInstrumentNo());
                deductBillInfoResponse.setBankName(deductBillInfoVo.getBankName());
                deductBillInfoResponse.setRepayChannel(deductBillInfoVo.getRepayChannel());
                deductBillInfoResponse.setDeductStatus(deductBillInfoVo.getDeductStatus());
                deductBillInfoResponse.setRawMsg(deductBillInfoVo.getRawMsg());
                deductBillInfoResponse.setAssetBank(deductBillInfoVo.getAssetBank());
                deductBillInfoResponse.setPayChannel(deductBillInfoVo.getPayChannel());
                return deductBillInfoResponse;
            }).collect(Collectors.toList());

            response.setRepayApplyVoList(deductBillInfoResponseList);
        });
        return response;
    }

    public  String transPayChannel(String payChannel){
        switch (payChannel){
            case "DOCKING":
                return "资方支付";
            case "PAYMENT":
                return "数禾支付";
            case "TOUTIAO":
                return "今日头条扣款";
            case "SYSTEM":
                return "系统调整";
            case "COUPON":
                return "优惠券抵扣";
            case "AO_OFFLINE":
                return "数禾线下支付";
            case "DOCKING_OFFLINE":
                return "资方线下支付";
            case "ACCOUNT_BALANCE":
                return "溢缴款账户支付";
            default:return payChannel;
        }
    }

    private void checkLoanSpecialList(List<LoanInfoResponse> loanInfoResponse, String uid) {
        Map<String, List<String>> overLoanList = configs.getOverLoanList();
        List<String> list = overLoanList.get(uid);
        if (list != null && list.size() > 0) {
            //去重
            List<String> collect = loanInfoResponse.stream().map(s -> s.getLoanNo()).collect(Collectors.toList());
            List<String> filterList = list.stream().filter(a -> !collect.contains(a)).collect(Collectors.toList());
            //未入逾的超放订单获取核心接口，组装订单。
            filterList.stream().forEach(item -> {
                TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
                tnqBillReqFeign.setBillNos(Collections.singletonList(item));
                tnqBillReqFeign.setRange("L");
                TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
                if (Objects.isNull(tnqBillRespFeignV2)) {
                    return;
                }
                LOGGER.debug("新核心接口返回的订单维度数据 loanInfo:{}", JSON.toJSONString(tnqBillRespFeignV2));
                List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
                if (CollectionUtils.isEmpty(loanList)) {
                    return;
                }
                LoanInfoNewItemFeignV2 loanCoreBillInfoResponse = loanList.stream().filter(loan -> Objects.equals(loan.getBillNo(), item))
                        .findFirst().orElse(null);
                if (Objects.isNull(loanCoreBillInfoResponse)) {
                    return;
                }
                LoanInfoResponse overLoanInfo = new LoanInfoResponse();
                overLoanInfo.setLoanNo(loanCoreBillInfoResponse.getBillNo());
                overLoanInfo.setCrtTime(loanCoreBillInfoResponse.getWithdrawDate());
                overLoanInfo.setOrderAmount(BigDecimal.valueOf(loanCoreBillInfoResponse.getLoanPrin()));
                overLoanInfo.setTotalStage(loanCoreBillInfoResponse.getLoanTerm());
                overLoanInfo.setDueDate(loanCoreBillInfoResponse.getOverDueDate() == null ? "" : DateUtils.convert2Str(loanCoreBillInfoResponse.getOverDueDate(), DateUtils.YMD2));
                overLoanInfo.setOverdueDays(loanCoreBillInfoResponse.getOverDueDays());
                String overdueStatus = "";
                //逾期阶段，前端要求不带M
                if (StringUtils.isNotBlank(loanCoreBillInfoResponse.getExceedStatus())) {
                    String exceedStatus = loanCoreBillInfoResponse.getExceedStatus();
                    String regEx = "[^0-9]";
                    Pattern p = Pattern.compile(regEx);
                    Matcher m = p.matcher(exceedStatus);
                    overdueStatus = m.replaceAll("").trim();
                }
                overLoanInfo.setOverdueStatus(StringUtils.isBlank(overdueStatus) ? loanCoreBillInfoResponse.getExceedStatus() : overdueStatus);
                overLoanInfo.setMinOverdueStage(loanCoreBillInfoResponse.getOverDueTerm());
                overLoanInfo.setFundChannel(loanCoreBillInfoResponse.getBank());
                overLoanInfo.setOrderType(loanCoreBillInfoResponse.getProductName());
                overLoanInfo.setOrderChannel(loanCoreBillInfoResponse.getChannel());
                loanInfoResponse.add(overLoanInfo);
            });
        }
    }

    /**
     * 分页查询注记
     *
     * @param pageable 分页
     * @param caseNumber 客户号
     * @return Page<CaseRemarkResponse>
     */
    public Page<CaseRemarkResponse> queryCaseRemark(Pageable pageable, String caseNumber) {
        BooleanBuilder queueBuilder = new BooleanBuilder();
        queueBuilder.and(QCaseRemark.caseRemark.caseNumber.eq(caseNumber));
        Page<CaseRemark> caseRemarkPage = caseRemarkRepository.findAll(queueBuilder, pageable);
        if (caseRemarkPage.isEmpty()) {
            return new PageImpl<>(Collections.emptyList(), pageable, 0);
        }
        return this.assemblePageCaseRemarkResponse(pageable, caseRemarkPage);
    }

    /**
     * 分页查询注记
     *
     * @param pageable   分页
     * @param caseNumber 客户号
     * @return Page<CaseRemarkResponse>
     */
    public Page<CaseRemarkResponse> queryRecentCaseRemark(Pageable pageable, String caseNumber) {
        BooleanBuilder queueBuilder = new BooleanBuilder();
        queueBuilder.and(QCaseRemark.caseRemark.caseNumber.eq(caseNumber));
        Integer workbenchCaseRemarkDay = this.getWorkbenchCaseRemarkDay();
        if (workbenchCaseRemarkDay != null) {
            Date date = Date.from(LocalDate.now().minusDays(workbenchCaseRemarkDay).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
            queueBuilder.and(QCaseRemark.caseRemark.createdAt.after(date));
        }
        Page<CaseRemark> caseRemarkPage = caseRemarkRepository.findAll(queueBuilder, pageable);
        if (caseRemarkPage.isEmpty()) {
            return new PageImpl<>(Collections.emptyList(), pageable, 0);
        }
        return this.assemblePageCaseRemarkResponse(pageable, caseRemarkPage);
    }

    /**
     * 组装注记
     *
     * @param pageable       pageable
     * @param caseRemarkPage caseRemarkPage
     * @return Page<CaseRemarkResponse>
     */
    private Page<CaseRemarkResponse> assemblePageCaseRemarkResponse(Pageable pageable, Page<CaseRemark> caseRemarkPage) {
        Type listType = new TypeToken<List<CaseRemarkResponse>>() {
        }.getType();
        List<CaseRemarkResponse> caseRemarkResponseList = modelMapper.map(caseRemarkPage.getContent(), listType);
        caseRemarkResponseList.forEach(response -> {
            if (StringUtils.isNotBlank(response.getContents())) {
                response.setContents(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(response.getContents()));
            }
        });
        return new PageImpl<>(caseRemarkResponseList, pageable, caseRemarkPage.getTotalElements());
    }

    /**
     * 获取工作台-历史注记展示时间
     *
     * @return Integer
     */
    private Integer getWorkbenchCaseRemarkDay() {
        ConstantConfig constantConfig = constantConfigService.findByParamCode("workbenchCaseRemarkDay");
        if (constantConfig == null) {
            return null;
        }
        String paramValue = constantConfig.getParamValue();
        if (StringUtils.isBlank(paramValue)) {
            return null;
        }
        return Integer.parseInt(paramValue);
    }

    /**
     * 查询客服小结
     *
     * @param req req
     * @return PageCommonResponse<KFInboundRecordResp>
     */
    public PageCommonResponse<KFInboundRecordResp> getKFInboundRecord(KfInboundRequest req) {
        String uid = req.getUid();
        Long startTime = req.getStartTime() == null ? DateUtils.subMonth(6).getTime() : req.getStartTime().getTime();
        Long endTime = req.getEndTime() == null ? System.currentTimeMillis() : req.getEndTime().getTime();
        String resp = customerSystemFeignClient.getInboundRecords(uid, startTime, endTime);
        if (StringUtils.isBlank(resp)) {
            return PageCommonResponse.empty();
        }
        List<KFInboundRecordResp> respList = JSONArray.parseArray(resp, KFInboundRecordResp.class);
        // 排序
        respList.sort(Comparator.comparing(KFInboundRecordResp::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        // 分页
        Integer size = req.getSize();
        List<List<KFInboundRecordResp>> allPageList = Lists.partition(respList, size);
        Integer page = req.getPage();
        if (page - 1 >= allPageList.size()) {
            return PageCommonResponse.empty();
        }
        // 返回
        List<KFInboundRecordResp> pageList = allPageList.get(page - 1);
        pageList.forEach(kfInboundRecordResp -> {
            kfInboundRecordResp.setEvaluation(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(kfInboundRecordResp.getEvaluation()));
            if (StringUtils.isNotBlank(kfInboundRecordResp.getMobile())) {
                kfInboundRecordResp.setMobile(PrivacyUtil.encryptMobile(kfInboundRecordResp.getMobile()));
            }
        });
        return PageCommonResponse.of(pageList, (long) respList.size(), allPageList.size());
    }

    /**
     * 获取通话类型
     * @return List<ConstantConfigResponse>
     */
    public List<ConstantConfigResponse> getCallType() {
        ConstantRequest req = new ConstantRequest();
        req.setParentParamCode(ConstantsConfig.CALL_TYPE_FOLLOW);
        return systemBasisFeignClient.queryConstantByParamCache(req);
    }

    /**
     * 获取是否有过协商还款-调解
     *
     * @param caseNumber 客户号
     * @param tenantCode 租户Code
     * @return String
     */
    private String getConsultRepaymentFlag(String caseNumber, String tenantCode) {
        int count = caseInfoRepository.countHistoryByCaseNumber(caseNumber, MedNegotiateRepaymentStatus.ARES_APPLY_FAIL.getCode(), tenantCode);
        return count > 0 ? CommonFlag.YES.getDesc() : CommonFlag.NO.getDesc();
    }
}

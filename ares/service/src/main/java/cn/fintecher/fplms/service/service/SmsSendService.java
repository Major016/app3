package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.sms.QuerySmsRecordRequest;
import cn.caijiajia.aresplus.dto.resp.sms.QuerySmsRecordResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectioncore.common.req.SmsRecordByUidsReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordReq;
import cn.caijiajia.collectioncore.common.resp.SmsRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SmsPrivatizationEnum;
import cn.fintecher.fplms.common.enums.StrategyEliminateType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.LoanBillRequest;
import cn.fintecher.fplms.common.model.response.LoanBillInfoResponse;
import cn.fintecher.fplms.common.model.response.LoanBillResponse;
import cn.fintecher.fplms.common.model.response.LoanBnpResponse;
import cn.fintecher.fplms.common.model.response.LoanTermResponse;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.LoanCoreFeignClient;
import cn.fintecher.fplms.service.feign.QualityFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.ResultDto;
import cn.fintecher.fplms.service.model.response.SmsRecordResultResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.SmsTemplateChannelEnum;
import cn.fintecher.fplms.service.utils.ExceptionUtil;
import cn.fintecher.fplms.service.utils.WorkPhoneUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.entity.domain.QCaseInfo.caseInfo;

/**
 * SmsSendService
 */
@Service
public class SmsSendService {

    private static final Logger logger = LoggerFactory.getLogger(SmsSendService.class);

    @Autowired
    private SmsTemplateRepository smsTemplateRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private SmsRecordRepository smsRecordRepository;
    @Autowired
    private RecordDetailSearchRepository recordDetailSearchRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private SystemParamRepository systemParamRepository;
    @Autowired
    private MobileAccountRepository mobileAccountRepository;

    @Autowired
    private Configs configs;

    @Autowired
    private ConstantConfigService constantConfigService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;

    @Autowired
    private MedCaseInfoRepository medCaseInfoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private QualityFeignClient qualityFeignClient;

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    public Page<SmsRecord> querySmsRecord(SmsSendRecordRequest smsSendRecordRequest, Pageable pageable,UserModel userModel) {
        BooleanBuilder booleanBuilder = smsSendRecordRequest.generateQueryBuilder();
        booleanBuilder.and(QSmsRecord.smsRecord.caseNumber.eq(smsSendRecordRequest.getCaseNumber()));

        buildSelectParamsWithSms(smsSendRecordRequest, userModel, booleanBuilder);

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<SmsRecord> smsRecords = smsRecordRepository.findAll(booleanBuilder, pageable);

        return fillSmsRecord(smsRecords);
    }

    /**
     * 填充数据
     * @param smsRecords smsRecords
     * @return Page<SmsRecord>
     */
    private Page<SmsRecord> fillSmsRecord(Page<SmsRecord> smsRecords){
        List<SmsRecord> aList = smsRecords.getContent();
        List<String> aresPersonContactSpecialSymbols = configs.getAresPersonContactSpecialSymbols();
        aList.forEach(e -> {
            if(Objects.nonNull(e.getPhone()) && !e.getPhone().isEmpty()){
                e.setPhone(PrivacyUtil.encryptMobile(e.getPhone()));
                e.setCustomerName(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptStr(e.getCustomerName(), aresPersonContactSpecialSymbols));
            }
            Optional.ofNullable(e.getSmsContent())
                    .ifPresent(smsContent -> {
                        // 脱敏号码
                        smsContent = PrivacyUtil.encryptMobileWhenMatch(smsContent);
                        // 脱敏短链
                        smsContent = cn.caijiajia.collectionbase.util.PrivacyUtil.encryptShortUrl(smsContent);
                        e.setSmsContent(smsContent);
                    });
            if(StringUtils.isNotBlank(e.getSimPhone())){
                e.setSimPhone(PrivacyUtil.encryptMobile(e.getSimPhone()));
            }
        });
        return new PageImpl<>(aList, smsRecords.getPageable(), smsRecords.getTotalElements());
    }

    /**
     * 构建查询条件
     *
     * @param smsSendRecordRequest 请求参数
     * @param userModel            当前登录用户
     * @param booleanBuilder       查询条件构造器
     */
    private void buildSelectParamsWithSms(SmsSendRecordRequest smsSendRecordRequest, UserModel userModel, BooleanBuilder booleanBuilder){
        //发送时间
        if (Objects.nonNull(smsSendRecordRequest.getStartTime()) && Objects.nonNull(smsSendRecordRequest.getEndTime())) {
            booleanBuilder.and(QSmsRecord.smsRecord.createdAt.between(smsSendRecordRequest.getStartTime(), smsSendRecordRequest.getEndTime()));
        }
        //发送状态
        if (smsSendRecordRequest.getSmsStatus() != null) {
            booleanBuilder.and(QSmsRecord.smsRecord.smsStatus.eq(smsSendRecordRequest.getSmsStatus()));
        }
        //是否查询委外的
        Integer outSourceSwitch = switchConfigs.getAresOutSourceSwitch();
        if(outSourceSwitch == 1 && DepartmentType.OUTER.equals(userModel.getDepartmentType())){
            booleanBuilder.and(QSmsRecord.smsRecord.operatorId.in(userModel.getDeptInAllUserId()));
        }
    }

    /**
     * 拼装短信发送短信内容
     *
     * @param smsTemplateRequest 发送短信请求模板
     * @param userModel          当前登录用户
     * @return 拼装完成键值对
     */
    public Map<String, Object> buildMessageContent(SmsTemplateRequest smsTemplateRequest, UserModel userModel) {
        HashMap<String, Object> stringObjectHashMap = new HashMap<>();
//        调用系统字段
//        ${name} - 客户姓名,
//        ${dpd} - 逾期天数,
//        ${delqDate} - 逾期日期（年-月-日），
//        ${debt_sum_fee} - 客户逾期总金额，
//        ${amountStr} - 可调整金额（默认值展示逾期总金额，在发送消息时这个变量可以编辑）
//        ${total_loan_amount_fee} - 客户总欠款金额
//        再加一个${servNum} - 进线电话（这个是系统参数页面配置）---用作告知客户用什么号码进线咨询）
        Optional<CaseInfo> caseInfos = caseInfoRepository.findOne(caseInfo.caseNumber.eq(smsTemplateRequest.getCaseNumber()));
        CaseInfo caseInfo = caseInfos.orElse(new CaseInfo());
        stringObjectHashMap.put("name", caseInfo.getCustomerName());
        stringObjectHashMap.put("dpd", caseInfo.getOverdueDays().toString());
        stringObjectHashMap.put("delqDate", caseInfo.getDueDate());
        DecimalFormat df = new DecimalFormat("#,##0.00");
        stringObjectHashMap.put("debt_sum_fee", df.format(caseInfo.getTotalOverdueAmount()));
        // 欠款总金额
        BigDecimal totalUnpaidAmount = caseInfo.getTotalUnpaidAmount();
        if (totalUnpaidAmount != null) {
            stringObjectHashMap.put("total_loan_amount_fee", df.format(totalUnpaidAmount));
        }
        stringObjectHashMap.put("servNum",  systemParamRepository.findParamValueByParamCode("intoLine"));
        MobileAccount mobileAccount = mobileAccountRepository.findmobileAccountByStaffUserName(userModel.getUserName());
        stringObjectHashMap.put("workPhoneNum", WorkPhoneUtils.getCurrentSimPhone(mobileAccount));
        stringObjectHashMap.put("currentScheduleTotalAmount", df.format(this.getCurrentScheduleTotalAmount(caseInfo.getCaseNumber())));//当期应还金额
        stringObjectHashMap.put("amountDueWithInSevDays",df.format(this.getAmountDueWithIn7Days(caseInfo.getCaseNumber())));//-7天内到期金额
        if(!StringUtils.isBlank(smsTemplateRequest.getTemplateContent())){
            //自定义短信不传短信内容
            String content = generateJsonWelcome(stringObjectHashMap, smsTemplateRequest.getTemplateContent());
            stringObjectHashMap.put("content", content);
        }
        stringObjectHashMap.put("amountStr", df.format(caseInfo.getTotalOverdueAmount()));
        stringObjectHashMap.put("templateContent", smsTemplateRequest.getTemplateContent());
        stringObjectHashMap.put("caseNumber", smsTemplateRequest.getCaseNumber());
        stringObjectHashMap.put("allowanceByCaseNumber", this.getAllowanceByCaseNumber(caseInfo.getCaseNumber()));
        stringObjectHashMap.put("allowanceByCaseNumberAndPhone", this.getAllowanceByCaseNumberAndPhone(caseInfo.getCaseNumber(),smsTemplateRequest.getContId()));
        //获取模板次数
        SmsTemplate smsTemplates = smsTemplateRepository.findById(smsTemplateRequest.getId()).orElse(new SmsTemplate());
        Integer temNumber = smsTemplates.getConfinedNumber();
        stringObjectHashMap.put("templateName", smsTemplates.getTemplateName());
        stringObjectHashMap.put("contentType",smsTemplates.getContentType().name());
        //获取当天已经拨打次数
        int dayNum = 0;
        if (StringUtils.isNotBlank(smsTemplateRequest.getCaseNumber())) {
            dayNum = smsRecordRepository.countByCaseNumberAndTemplate(smsTemplateRequest.getCaseNumber(),
                    smsTemplates.getTemplateCode());
        }
        stringObjectHashMap.put("num", Math.max(temNumber - dayNum, 0));
        // 私有模板单独处理发送次数
        if (Objects.equals(SmsPrivatizationEnum.PRIVATE, smsTemplates.getPrivatization())) {
            ConstantConfig constantConfig = constantConfigService.findByParamCode("smsTemplateSendLimit");
            if (Objects.nonNull(constantConfig)) {
                // 查询当天所有AO_CHUANG渠道的私有短信
                int dayACNum = smsRecordRepository.countByCaseNumberAndChannel(smsTemplateRequest.getCaseNumber(), SmsTemplateChannelEnum.AO_CHUANG.name());
                int limit = Integer.parseInt(constantConfig.getParamValue());
                stringObjectHashMap.put("num", limit - dayACNum < 0 ? 0 : limit - dayACNum);
            }
        }
        stringObjectHashMap.put("id", smsTemplateRequest.getId());
        return stringObjectHashMap;
    }

    private Object getAllowanceByCaseNumberAndPhone(String caseNumber, Long contId) {
        //by客户+联系号码维度可发送短信条数限制（公共+私有）；新增常量配置：客户和号码发送短信您数量限制（khhhmfsdxslxz）
        ConstantConfig constantConfig = constantConfigService.findByParamCode("khhhmfsdxslxz");
        if(Objects.isNull(constantConfig)){
            //未配置返回0
            return 0;
        }
        //查询该客户联系号码当天已发送短信的次数
        Optional<PersonalContact> person = personalContactRepository.findById(contId);
        if(!person.isPresent()){
            //联系人不存在
            return 0;
        }
        if(!"MOBILE".equals(person.get().getPhoneType().toString())){
            //联系人非手机号
            return 0;
        }
        int countToday=smsRecordRepository.countTodaySmsByPhone(caseNumber,person.get().getContValue());
        int limit = Integer.parseInt(constantConfig.getParamValue());
        logger.info("2今日已发短信数量:{},时间:{},电话:{},数量:{},案件号:{},限制数量:{}",countToday,DateUtil.beginOfDay(new Date()),person.get().getContValue(),caseNumber,limit);
        return limit - countToday <= 0 ? 0 : limit - countToday;
    }

    private Object getAllowanceByCaseNumber(String caseNumber) {
        //客户发送短信数量限制（khfsdxslxz），常量值：by客户维度可发送短信条数限制（公共+私有）
        ConstantConfig constantConfig = constantConfigService.findByParamCode("khfsdxslxz");
        if(Objects.isNull(constantConfig)){
            //未配置返回0
            return 0;
        }
        //查询该客户当天发送短信数量
        int countToday=smsRecordRepository.countTodaySms(caseNumber);
        int limit = Integer.parseInt(constantConfig.getParamValue());
        logger.info("1今日已发短信数量:{},时间:{},数量:{},案件号:{},限制数量:{}",countToday,DateUtil.beginOfDay(new Date()),caseNumber,limit);
        return limit - countToday <= 0 ? 0 : limit - countToday;

    }

    // -7天内到期金额,分期中逾期状态M0且还款中的最近一期分期的收款项总和的总和
    public BigDecimal getAmountDueWithIn7Days(String caseNumber){
        int unpaidAmtTotal=0;
        try {
            CaseInfo caseInfo= caseInfoRepository.findByCaseNumber(caseNumber);
            if(ObjectUtil.isNotEmpty(caseInfo)){
                LoanBillRequest loanBillRequest = new LoanBillRequest();
                loanBillRequest.setUid(caseInfo.getUid());
                loanBillRequest.setRange("T");
                loanBillRequest.setStatuses(Arrays.asList("N","O","T"));
                LoanBillResponse loanBillResponse = loanCoreFeignClient.queryLoanInfo(loanBillRequest);
                if(ObjectUtil.isNotEmpty(loanBillResponse)){
                    List<LoanBillInfoResponse> loanList=loanBillResponse.getLoanList();
                    if(ObjectUtil.isNotEmpty(loanList)){
                        for(LoanBillInfoResponse loanBillInfoResponse:loanList){//分期中逾期状态M0且还款中(U)的分期
                            List<LoanTermResponse> termList = loanBillInfoResponse.getTermList();
                            termList=termList.stream().filter(LoanTermResponse ->
                                    DateUtil.offsetDay(new Date(),7).getTime()>LoanTermResponse.getPmtDueDate().getTime()&&
                                            LoanTermResponse.getPmtDueDate().getTime()>= DateUtil.beginOfDay(new Date()).getTime()&&
                                            "U".equals(LoanTermResponse.getTermStatus())&& "M0".equals(LoanTermResponse.getExceedStatus())).collect(Collectors.toList());
                            if(ObjectUtil.isNotEmpty(termList)){
                                LoanTermResponse loanTermResponse=termList.get(0);
                                unpaidAmtTotal=unpaidAmtTotal+sumUnpaidAmt(loanTermResponse);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("error,caseNumber:{},", caseNumber, e);
            // 处理熔断异常
            ExceptionUtil.dealSentinelException(e);
        }
        return NumberUtil.div(unpaidAmtTotal+"","100",2);
    }

    //获取当期应还金额
    public BigDecimal getCurrentScheduleTotalAmount(String caseNumber){
        final AtomicInteger unpaidAmtTotal =  new AtomicInteger(0);
        int unpaidAmtTotal1=0;
        try {
            CaseInfo caseInfo= caseInfoRepository.findByCaseNumber(caseNumber);
            if(ObjectUtil.isNotEmpty(caseInfo)){
                LoanBillRequest loanBillRequest = new LoanBillRequest();
                loanBillRequest.setUid(caseInfo.getUid());
                loanBillRequest.setRange("T");
                loanBillRequest.setStatuses(Arrays.asList("N","O","T"));
                LoanBillResponse loanBillResponse = loanCoreFeignClient.queryLoanInfo(loanBillRequest);
                if(ObjectUtil.isNotEmpty(loanBillResponse)){
                    //当期应还金额
                    List<LoanTermResponse> termListTotal= new ArrayList<>();
                    List<LoanBillInfoResponse> loanList = loanBillResponse.getLoanList();
                    if(ObjectUtil.isNotEmpty(loanList)){
                        //都是M0的->预提醒订单：订单a中有3笔，订单b中有2笔，从这5笔中取离系统时间最近的还款中的bnp订单
                        if(ObjectUtil.isEmpty(loanList.stream().filter(e -> !"M0".equals(e.getExceedStatus())).collect(Collectors.toList()))){
                            loanList.forEach(loanBillInfoResponse->{
                                loanBillInfoResponse.getTermList().stream().filter(LoanTermResponse -> "U".equals(LoanTermResponse.getTermStatus())).
                                        collect(Collectors.toList()).forEach(e->{termListTotal.add(e);});
                            });
                            termListTotal.forEach(e->{
                                e.setDateTime((Math.abs(e.getPmtDueDate().getTime()-DateUtil.beginOfDay(new Date()).getTime()))/86400000);
                            });
                            LoanTermResponse loanTermResponse=termListTotal.stream().min(Comparator.comparing(LoanTermResponse::getDateTime)).get();//获取最小值
                            List<LoanTermResponse> termListTotalFilter=termListTotal.stream().filter(e->e.getDateTime().equals(loanTermResponse.getDateTime())).collect(Collectors.toList());
                            if(termListTotalFilter.size()==1){
                                return NumberUtil.div(sumUnpaidAmt(loanTermResponse)+"","100",2);
                            }else if(termListTotalFilter.size()>1){
                                for(LoanTermResponse e:termListTotalFilter){
                                    unpaidAmtTotal1=unpaidAmtTotal1+sumUnpaidAmt(e);
                                }
                                return NumberUtil.div(unpaidAmtTotal1+"","100",2);
                            }
                            return NumberUtil.div(unpaidAmtTotal1+"","100",2);
                        }else{
                            //逾期订单：该字段取值逻辑同订单的【逾期总金额】字段
                            loanBillResponse.getLoanList().stream().forEach(loanInfoNewItemFeignV2 -> {
                                loanInfoNewItemFeignV2.getTermList().stream().forEach(loanTermNewItemFeignV2 -> {
                                    loanTermNewItemFeignV2.getBnpList().stream().filter(r-> LoanInfoService.BNP_TYPE.contains(r.getBnpType())).forEach(loanBnpNewItemFeignV2 -> {
                                        if(!"M0".equals(loanTermNewItemFeignV2.getExceedStatus())){
                                            unpaidAmtTotal.updateAndGet(v1->v1+loanBnpNewItemFeignV2.getUnpaidAmt());
                                        }
                                    });
                                });
                            });
                            return NumberUtil.div(unpaidAmtTotal+"","100",2);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("error,caseNumber:{},", caseNumber, e);
            // 处理熔断异常
            ExceptionUtil.dealSentinelException(e);
        }
        return NumberUtil.div(unpaidAmtTotal+"","100",2);
    }
    public static Integer sumUnpaidAmt(LoanTermResponse loanTermResponse){
        int unpaidAmtTotal=0;
        List<Integer> list = new ArrayList<>();
        if(ObjectUtil.isNotEmpty(loanTermResponse)){
            List<LoanBnpResponse> bnpList=loanTermResponse.getBnpList();//分期列表
            bnpList = bnpList.stream().filter(e -> LoanInfoService.BNP_TYPE.contains(e.getBnpType())).collect(Collectors.toList());
            for (LoanBnpResponse loanBnpResponse : bnpList) {
                list.add(loanBnpResponse.getUnpaidAmt());
            }
        }
        for(int i=0;i<list.size();i++){
            unpaidAmtTotal=unpaidAmtTotal+list.get(i);
        }
        return  unpaidAmtTotal;
    }

    /**
     * 检查是否需要发短信
     * 规则剔除、名单剔除：在剔除案件池（剔除日志表）中，且剔除渠道为短信，在有效期内，且剔除类型是坐席剔除，不需要发短信
     *短信停催不能发短信
     * @param caseNumber 账户号
     * @return true:需要，false：不需要
     */
    public boolean isNeedSendSMS(String caseNumber) {
        //账户剔除&&客户剔除  规则剔除
        Iterable<RecordDetailSearch> all = recordDetailSearchRepository.findAll(QRecordDetailSearch.recordDetailSearch.caseNumber.eq(caseNumber)
                .and(QRecordDetailSearch.recordDetailSearch.eliminateChannel.eq(ChannelType.MESSAGE))
                .and(QRecordDetailSearch.recordDetailSearch.strategyEliminateType.eq(StrategyEliminateType.SEAT_ELIMINATE)
                        .or(QRecordDetailSearch.recordDetailSearch.strategyEliminateType.eq(StrategyEliminateType.SEAT_AUTO_ELIMINATE)))
                .and(QRecordDetailSearch.recordDetailSearch.expirationDate.after(new Date()))
                .and(QRecordDetailSearch.recordDetailSearch.effectiveDate.eq(ZwDateUtil.getNowDate()))
        );
        if (all == null || IterableUtils.toList(all) == null || IterableUtils.toList(all).size() == 0) {
            logger.info("该案件不在剔除案件池内，需要发短信，账户号：{}", caseNumber);
            return true;
        } else {
            RecordDetailSearch detailSearch = IterableUtils.toList(all).get(0);
            Date expirationDate = detailSearch.getExpirationDate();
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_LIMIT_CODE,
                    "当前账户已被剔除短信发送，剔除截止到" + ZwDateUtil.fomratterDate(expirationDate, null) + "，期间不能发送短信");
        }
    }

    public static String generateJsonWelcome(Map<String, Object> jsonMap, String template) {
        for (Object s : jsonMap.keySet()) {
            template = template.replaceAll("\\$\\{".concat(s.toString()).concat("\\}")
                    , jsonMap.get(s.toString()) == null ? "" : jsonMap.get(s.toString()).toString());
        }
        return template;
    }

    /**
     * 分页查询短信发送记录(调解案件查询催收记录)
     * @param req smsSendRecordMedFindColRequest
     * @param pageable pageable
     * @param userModel userModel
     * @return Page<SmsRecord>
     */
    public Page<SmsRecord> querySmsRecordMedFindCol(SmsSendRecordMedFindColRequest req, Pageable pageable, UserModel userModel) {
        //med_case_info的channel_cust_no字段就是plc_case_info表的uid
        CaseInfo caseInfo = caseInfoRepository.findByUid(req.getChannelCustNo());
        if(Objects.isNull(caseInfo)){
            logger.warn("【querySmsRecordColFindMed】uid为空,channelCustNo: {}",req.getChannelCustNo());
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }
        req.setCaseNumber(caseInfo.getCaseNumber());
        return this.querySmsRecord(req, pageable, userModel);
    }

    /**
     * 分页查询短信发送记录(催收案件查询调解记录)
     * @param request smsSendRecordRequest
     * @param pageable pageable
     * @param userModel userModel
     * @return Page<SmsRecord>
     */
    public Page<SmsRecord> querySmsRecordColFindMed(SmsSendRecordRequest request, Pageable pageable, UserModel userModel) {
        //先根据催收案件的caseNumber获取催收的uid
        String uid = caseInfoRepository.findUidByCaseNumber(request.getCaseNumber());
        if(StringUtils.isEmpty(uid)){
            logger.warn("【queryFollowupRecordForColFindMed】uid为空,caseNumber: {}",request.getCaseNumber());
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }
        //根据uid去查询med_case_info表中是否有数据，如果没有就返回null
        List<String> caseNumbers = medCaseInfoRepository.findCaseNumberByCustNoAndChannel(uid, Constants.CHANNEL_HB);
        if(CollectionUtils.isEmpty(caseNumbers)){
            logger.warn("【queryFollowupRecordForColFindMed】caseNumbers为空,plc_case_info:uid: {}",uid);
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }

        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        booleanBuilder.and(QSmsRecord.smsRecord.caseNumber.in(caseNumbers));

        buildSelectParamsWithSms(request, userModel, booleanBuilder);

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<SmsRecord> smsRecords = smsRecordRepository.findAll(booleanBuilder, pageable);

        return fillSmsRecord(smsRecords);
    }

    /**
     * 分页查询短信发送记录
     * @param req SmsQueryRecordRequest
     * @param userModel userModel
     * @return PageBean<SmsRecordResultResponse>
     */
    public PageBean<SmsRecordResultResponse> result(SmsQueryRecordRequest req, UserModel userModel) {
        List<SmsRecordResultResponse> smsRecordResultResponses= new ArrayList<>();
        PageBean<SmsRecordResultResponse> resultPage = new PageBean<>();
        try {
            if(ObjectUtil.isEmpty(req.getUid())){
                throw new CjjClientException(500,"入参缺少必填参数:uid！");
            }
            checkSmsQueryRecordRequest(req);

            SmsRecordReq smsRecordReq= new SmsRecordReq();
            BeanUtils.copyProperties(req,smsRecordReq);//数据拷贝
            ResultDto<PageBean<SmsRecordResp>> resultDto =qualityFeignClient.smsRecordQuery(smsRecordReq);//调用cc接口返回
            logger.info("resultDto:{}",resultDto);
            if(ObjectUtil.isEmpty(resultDto.getData())){//没有data节点
                return resultPage;
            }
            PageBean<SmsRecordResp> s= resultDto.getData();
            if(ObjectUtil.isEmpty(s.getList())){//data节点内没有list
                return resultPage;
            }
            List<SmsRecordResp> SmsRecordResps =s.getList();
            logger.info("SmsRecordResps:{}",SmsRecordResps);
            CaseInfo caseInfo = caseInfoRepository.findByUid(req.getUid());
            SmsRecordResps.forEach(e->{
                SmsRecordResultResponse ss = new SmsRecordResultResponse();
                BeanUtils.copyProperties(e,ss);//数据拷贝
                if("c".equals(e.getRole())){
                    if(ObjectUtil.isNotEmpty(caseInfo)){
                        List<PersonalContact> contacts = personalContactRepository.findByCaseNumberAndContValue(caseInfo.getCaseNumber(),e.getMobile());
                        if(ObjectUtil.isNotEmpty(contacts)){
                            ss.setContactName(ObjectUtil.isNotEmpty(contacts.get(0).getContName())?contacts.get(0).getContName():"");
                            ss.setSocialRelation(ObjectUtil.isNotEmpty(contacts.get(0).getSocialRelation())?contacts.get(0).getSocialRelation():"");
                        }
                    }
                }
                if("s".equals(e.getRole())){
                    if(ObjectUtil.isNotEmpty(e.getStaffId())){
                        ss.setKeFu(ObjectUtil.isNotEmpty(userRepository.findByUserNameAndIsDel(e.getStaffId(), 1))?
                                userRepository.findByUserNameAndIsDel(e.getStaffId(), 1).getRealName():"");
                    }
                }
                ss.setContent(ss.getContent().replaceAll("\\w{3,}(\\w{4})", "*****$1"));
                // 脱敏短链
                ss.setContent(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptShortUrl(ss.getContent()));
                if(StringUtils.isNotBlank(ss.getMobile())){
                    ss.setMobile(PrivacyUtil.encryptMobile(ss.getMobile()));
                }

                smsRecordResultResponses.add(ss);
            });
            resultPage.setList(smsRecordResultResponses);
            resultPage.setTotal(ObjectUtil.isNotEmpty(s.getTotal())?s.getTotal():0L);
        }catch (Exception e){
            resultPage.setList(smsRecordResultResponses);
            resultPage.setTotal(0L);
            logger.info("resultDtoException:{}",e.getMessage());
        }
        return resultPage;
    }

    /**
     * 校验查询短信记录入参
     * @param req SmsQueryRecordRequest
     */
    private void checkSmsQueryRecordRequest(SmsQueryRecordRequest req){
        if(ObjectUtil.isEmpty(req.getFrom())){
            req.setFrom(DateUtil.format(DateUtil.offsetDay(new Date(),-31),"yyyy-MM-dd HH:mm:ss"));
        }
        if(ObjectUtil.isEmpty(req.getTo())){
            req.setTo(DateUtil.format(new Date(),"yyyy-MM-dd HH:mm:ss"));
        }
        if(ObjectUtil.isNotEmpty(req.getId())){
            req.setMobile(ObjectUtil.isNotEmpty(personalContactRepository.findById(req.getId()))?
                    personalContactRepository.findById(req.getId()).get().getContValue():"");
        }
    }

    /**
     * 分页查询短信发送记录(调解案件查询催收记录)
     * @param req SmsQueryRecordMedFindColRequest
     * @param userModel userModel
     * @return PageBean<SmsRecordResultResponse>
     */
    public PageBean<SmsRecordResultResponse> resultMedFindCol(SmsQueryRecordMedFindColRequest req, UserModel userModel) {
        CaseInfo caseInfo = caseInfoRepository.findByUid(req.getChannelCustNo());
        if(Objects.isNull(caseInfo)){
            logger.warn("【resultMedFindCol】uid为空,channelCustNo: {}",req.getChannelCustNo());
            return null;
        }
        req.setUid(caseInfo.getUid());
        return this.result(req, userModel);
    }

    /**
     * 分页查询短信发送记录(催收案件查询调解记录)
     * @param req SmsQueryRecordRequest
     * @param userModel userModel
     * @return PageBean<SmsRecordResultResponse>
     */
    public PageBean<SmsRecordResultResponse> resultColFindMed(SmsQueryRecordRequest req, UserModel userModel) {
        //根据uid去查询med_case_info表中是否有数据，如果没有就返回null
        String uid = req.getUid();
        List<String> caseNumbers = medCaseInfoRepository.findCaseNumberByCustNoAndChannel(uid, Constants.CHANNEL_HB);
        if(CollectionUtils.isEmpty(caseNumbers)){
            logger.warn("【resultColFindMed】caseNumbers为空,plc_case_info:uid: {}",uid);
            return null;
        }
        List<String> uids = caseInfoRepository.findUidsByCaseNumbers(caseNumbers);
        if(CollectionUtils.isEmpty(caseNumbers)){
            logger.warn("【queryFollowupRecordForColFindMed】uids为空,caseNumbers: {}",caseNumbers);
            return null;
        }
        return this.resultByUids(req, uids);
    }

    /**
     * 根据uids查询短信记录
     * @param req SmsQueryRecordRequest
     * @param uids uids
     * @return PageBean<SmsRecordResultResponse>
     */
    public PageBean<SmsRecordResultResponse> resultByUids(SmsQueryRecordRequest req, List<String> uids) {
        List<SmsRecordResultResponse> smsRecordResultResponses= new ArrayList<>();
        PageBean<SmsRecordResultResponse> resultPage = new PageBean<>();
        try {
            checkSmsQueryRecordRequest(req);

            SmsRecordByUidsReq smsRecordReq= new SmsRecordByUidsReq();
            BeanUtils.copyProperties(req,smsRecordReq);//数据拷贝
            smsRecordReq.setUids(uids);

            ResultDto<PageBean<SmsRecordResp>> resultDto =qualityFeignClient.smsRecordByUidsQuery(smsRecordReq);//调用cc接口返回
            logger.info("resultDto:{}",resultDto);
            if(ObjectUtil.isEmpty(resultDto.getData())){//没有data节点
                return resultPage;
            }
            PageBean<SmsRecordResp> s= resultDto.getData();
            if(ObjectUtil.isEmpty(s.getList())){//data节点内没有list
                return resultPage;
            }
            List<SmsRecordResp> SmsRecordResps =s.getList();
            logger.info("SmsRecordResps:{}",SmsRecordResps);
            List<CaseInfo> caseInfos = caseInfoRepository.findByUids(uids);
            //把数据构建成 key：uid，value：caseNumber的Map数据
            Map<String,String> caseNumberMap = caseInfos.stream().collect(Collectors.toMap(CaseInfo::getUid,CaseInfo::getCaseNumber));
            SmsRecordResps.forEach(e->{
                SmsRecordResultResponse ss = new SmsRecordResultResponse();
                BeanUtils.copyProperties(e,ss);//数据拷贝
                if("c".equals(e.getRole())){
                    String caseNumber = caseNumberMap.get(e.getUid());
                    if(ObjectUtil.isNotEmpty(caseNumber)){
                        List<PersonalContact> contacts = personalContactRepository.findByCaseNumberAndContValue(caseNumber,e.getMobile());
                        if(ObjectUtil.isNotEmpty(contacts)){
                            ss.setContactName(ObjectUtil.isNotEmpty(contacts.get(0).getContName())?contacts.get(0).getContName():"");
                            ss.setSocialRelation(ObjectUtil.isNotEmpty(contacts.get(0).getSocialRelation())?contacts.get(0).getSocialRelation():"");
                        }
                    }
                }
                if("s".equals(e.getRole())){
                    if(ObjectUtil.isNotEmpty(e.getStaffId())){
                        ss.setKeFu(ObjectUtil.isNotEmpty(userRepository.findByUserNameAndIsDel(e.getStaffId(), 1))?
                                userRepository.findByUserNameAndIsDel(e.getStaffId(), 1).getRealName():"");
                    }
                }
                ss.setContent(ss.getContent().replaceAll("\\w{3,}(\\w{4})", "*****$1"));
                // 脱敏短链
                ss.setContent(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptShortUrl(ss.getContent()));
                if(StringUtils.isNotBlank(ss.getMobile())){
                    ss.setMobile(PrivacyUtil.encryptMobile(ss.getMobile()));
                }

                smsRecordResultResponses.add(ss);
            });
            resultPage.setList(smsRecordResultResponses);
            resultPage.setTotal(ObjectUtil.isNotEmpty(s.getTotal())?s.getTotal():0L);
        }catch (Exception e){
            resultPage.setList(smsRecordResultResponses);
            resultPage.setTotal(0L);
            logger.info("resultDtoException:{}",e.getMessage());
        }
        return resultPage;
    }

    /**
     * 根据查询条件和分页信息获取云手机短信发送
     *
     * @param smsSendRecordRequest 短信发送记录的查询条件，包括可能的筛选项如发送时间、短信内容等
     * @param pageable 分页信息，包括当前页码和每页大小，用于控制返回结果的数量和起始位置
     * @param userModel 用户模型，包含用户相关的身份验证和权限信息，用于确定查询的上下文环境
     * @return 返回一个分页的短信记录对象，包含满足查询条件的短信记录列表以及分页信息
     */
    public Page<SmsRecord> findCloudMobileSmsRecordLog(CloudMobileSmsRecordRequest smsSendRecordRequest, Pageable pageable,UserModel userModel) {
        BooleanBuilder booleanBuilder = smsSendRecordRequest.generateQueryBuilder();
        //是否查询委外的
        Integer outSourceSwitch = switchConfigs.getAresOutSourceSwitch();
        if(outSourceSwitch == 1 && DepartmentType.OUTER.equals(userModel.getDepartmentType())){
            booleanBuilder.and(QSmsRecord.smsRecord.operatorId.in(userModel.getDeptInAllUserId()));
        }
        //排序
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<SmsRecord> smsRecords = smsRecordRepository.findAll(booleanBuilder, pageable);
        //手机号脱敏
        return fillSmsRecord(smsRecords);
    }

    /**
     * 根据查询条件和分页信息获取云手机短信发送
     *
     * @param smsSendRecordRequest 短信发送记录的查询条件，包括可能的筛选项如发送时间、短信内容等
     * @param pageable 分页信息，包括当前页码和每页大小，用于控制返回结果的数量和起始位置
     * @param userModel 用户模型，包含用户相关的身份验证和权限信息，用于确定查询的上下文环境
     * @return 返回一个分页的短信记录对象，包含满足查询条件的短信记录列表以及分页信息
     */
    public Page<SmsRecord> findCloudMobileSmsRecordByMed(CloudMobileSmsRecordByMedRequest smsSendRecordRequest, Pageable pageable,UserModel userModel) {
        //med_case_info的channel_cust_no字段就是plc_case_info表的uid
        CaseInfo caseInfo = caseInfoRepository.findByUid(smsSendRecordRequest.getChannelCustNo());
        if(Objects.isNull(caseInfo)){
            logger.warn("【findCloudMobileSmsRecordByMed】uid为空,channelCustNo: {}",smsSendRecordRequest.getChannelCustNo());
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }
        smsSendRecordRequest.setCaseNumber(caseInfo.getCaseNumber());
        //调用原来查询短信信息的接口
        return this.findCloudMobileSmsRecordLog(smsSendRecordRequest, pageable, userModel);
    }

    /**
     * 查询手机短信发送
     * @param req           查询短信的请求参数
     * @param userModel     用户模型
     * @param pageable      分页信息
     * @return  PageBean<QuerySmsRecordResp>
     */
    public PageBean<QuerySmsRecordResp> resultV2(CloudMobileSmsRecordRequest req, UserModel userModel, Pageable pageable) {
        QuerySmsRecordRequest querySmsRecordRequest = getQuerySmsRecordRequest(req, pageable);

        //构建查询条件
        PageResponse<QuerySmsRecordResp> querySmsRecordRespPageResponse = aresPlusFeignClient.querySms(querySmsRecordRequest);
        //如果响应结果为空，则返回空
        PageBean<QuerySmsRecordResp> resultPage = new PageBean<>();
        if(querySmsRecordRespPageResponse.getContent().isEmpty()) {
            resultPage.setList(new ArrayList<>());
            resultPage.setTotal(0L);
            return resultPage;
        }
        List<QuerySmsRecordResp> querySmsRecordResps = querySmsRecordRespPageResponse.getContent();
        fillQuerySmsRecordResp(querySmsRecordResps);
        resultPage.setList(querySmsRecordResps);
        resultPage.setTotal(querySmsRecordRespPageResponse.getTotalElements());
        return resultPage;
    }

    /**
     * 分页查询短信发送记录(调解案件查询催收记录) v2
     * @param req
     * @param userModel
     * @param pageable
     * @return
     */
    public PageBean<QuerySmsRecordResp> resultMedFindColV2(CloudMobileSmsRecordByMedRequest req, UserModel userModel, Pageable pageable) {
        //案件号转译
        CaseInfo caseInfo = caseInfoRepository.findByUid(req.getChannelCustNo());
        if(Objects.isNull(caseInfo)){
            logger.warn("【resultMedFindCol】uid为空,channelCustNo: {}",req.getChannelCustNo());
            return null;
        }
        req.setCaseNumber(caseInfo.getCaseNumber());
        QuerySmsRecordRequest querySmsRecordRequest = getQuerySmsRecordRequest(req, pageable);
        //构建查询条件
        PageResponse<QuerySmsRecordResp> querySmsRecordRespPageResponse = aresPlusFeignClient.querySms(querySmsRecordRequest);
        //如果响应结果为空，则返回空
        PageBean<QuerySmsRecordResp> resultPage = new PageBean<>();
        if(querySmsRecordRespPageResponse.getContent().isEmpty()) {
            resultPage.setList(new ArrayList<>());
            resultPage.setTotal(0L);
            return resultPage;
        }
        List<QuerySmsRecordResp> querySmsRecordResps = querySmsRecordRespPageResponse.getContent();
        fillQuerySmsRecordResp(querySmsRecordResps);
        resultPage.setList(querySmsRecordResps);
        resultPage.setTotal(querySmsRecordRespPageResponse.getTotalElements());
        return resultPage;
    }

    /**
     * 分页查询短信发送记录(催收案件查询调解记录) v2
     * @param req       查询短信的请求参数
     * @param userModel 用户模型
     * @param pageable  分页信息
     * @return
     */
    public PageBean<QuerySmsRecordResp> resultColFindMedV2(CloudMobileSmsRecordByMedRequest req, UserModel userModel, Pageable pageable) {
        //案件号转译
        //根据uid去查询med_case_info表中是否有数据，如果没有就返回null
        String uid = req.getChannelCustNo();
        List<String> caseNumbers = medCaseInfoRepository.findCaseNumberByCustNoAndChannel(uid, Constants.CHANNEL_HB);
        if(CollectionUtils.isEmpty(caseNumbers)){
            logger.warn("【resultColFindMedV2】caseNumbers为空,plc_case_info:uid: {}",uid);
            return null;
        }
        QuerySmsRecordRequest querySmsRecordRequest = getQuerySmsRecordRequest(req, pageable);
        //替换caseNumber
        querySmsRecordRequest.setCaseNumbers(caseNumbers);
        //构建查询条件
        PageResponse<QuerySmsRecordResp> querySmsRecordRespPageResponse = aresPlusFeignClient.querySms(querySmsRecordRequest);
        //如果响应结果为空，则返回空
        PageBean<QuerySmsRecordResp> resultPage = new PageBean<>();
        if(querySmsRecordRespPageResponse.getContent().isEmpty()) {
            resultPage.setList(new ArrayList<>());
            resultPage.setTotal(0L);
            return resultPage;
        }
        List<QuerySmsRecordResp> querySmsRecordResps = querySmsRecordRespPageResponse.getContent();
        fillQuerySmsRecordResp(querySmsRecordResps);
        resultPage.setList(querySmsRecordResps);
        resultPage.setTotal(querySmsRecordRespPageResponse.getTotalElements());
        return resultPage;
    }


    /**
     * 填充数据
     * @param querySmsRecordResps querySmsRecordResps
     */
    private void fillQuerySmsRecordResp(List<QuerySmsRecordResp> querySmsRecordResps){
        List<String> aresPersonContactSpecialSymbols = configs.getAresPersonContactSpecialSymbols();
        querySmsRecordResps.forEach(e -> {
            if(Objects.nonNull(e.getPhone()) && !e.getPhone().isEmpty()){
                e.setPhone(PrivacyUtil.encryptMobile(e.getPhone()));
                e.setCustomerName(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptStr(e.getCustomerName(), aresPersonContactSpecialSymbols));
            }
            if(StringUtils.isNotEmpty(e.getSmsContent())){
                String encryptMobileWhenMatch = PrivacyUtil.encryptMobileWhenMatch(e.getSmsContent());
                String smsContent = cn.caijiajia.collectionbase.util.PrivacyUtil.encryptShortUrl(encryptMobileWhenMatch);
                e.setSmsContent(smsContent);
            }
            if(StringUtils.isNotBlank(e.getSimPhone())){
                e.setSimPhone(PrivacyUtil.encryptMobile(e.getSimPhone()));
            }
        });
    }

    /**
     * 获取查询短信的请求参数
     * @param req       渠道案件号
     * @param pageable  分页信息
     * @return QuerySmsRecordRequest
     */
    private QuerySmsRecordRequest getQuerySmsRecordRequest(CloudMobileSmsRecordRequest req, Pageable pageable) {
        QuerySmsRecordRequest querySmsRecordRequest = new QuerySmsRecordRequest();
        querySmsRecordRequest.setCustomerName(req.getCustomerName());
        querySmsRecordRequest.setCaseNumbers(Arrays.asList(req.getCaseNumber()));
        querySmsRecordRequest.setChannel("AO_CHUANG");
        querySmsRecordRequest.setStartTime(req.getStartTime());
        querySmsRecordRequest.setEndTime(req.getEndTime());
        querySmsRecordRequest.setOperatorRealName(req.getOperatorRealName());
        querySmsRecordRequest.setSendStatuss(req.getSendStatuss());
        querySmsRecordRequest.setSmsType(req.getSmsType());
        querySmsRecordRequest.setSize(pageable.getPageSize());
        querySmsRecordRequest.setPage(pageable.getPageNumber() + 1);
        return querySmsRecordRequest;
    }

}

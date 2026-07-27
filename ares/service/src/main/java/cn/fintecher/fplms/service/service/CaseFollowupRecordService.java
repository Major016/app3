package cn.fintecher.fplms.service.service;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.bo.AiSummaryCompletedMsg;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.PhoneCode;
import cn.fintecher.fplms.entity.managentment.QPhoneCode;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.feign.CollectionEngineFeignClient;
import cn.fintecher.fplms.service.job.sendmessage.CaseFollowUpRecordMsg;
import cn.fintecher.fplms.service.job.sendmessage.TemplateCodeSendCount;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.FollowupRecordResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.fintecher.fplms.service.utils.WorkPhoneUtils;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import jodd.util.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;


/**
 * The type Case followup record service.
 *
 * @Author: jian.li
 * @Description: 跟进记录service
 * @Date 2019 /1/17
 */
@Service
public class CaseFollowupRecordService {

    private static final Logger logger = LoggerFactory.getLogger(CaseFollowupRecordService.class);


    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private PlcLostContactDetailRepository plcLostContactDetailRepository;

    @Autowired
    private PlcLostContactVirtualIdRepository plcLostContactVirtualIdRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private SystemParamRepository systemParamRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private PhoneCodeRepository phoneCodeRepository;

    @Autowired
    private PlcCasePtpCheckRecordReposittory plcCasePtpCheckRecordReposittory;
    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Autowired
    private CaseStopService caseStopService;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;
    @Autowired
    private PlcCallRecordServer plcCallRecordServer;

    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    @Autowired
    private PTPService ptpService;
    @Autowired
    private CaseFollowupAttributeRepository caseFollowupAttributeRepository;

    @Autowired
    private MobileAccountRepository mobileAccountRepository;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CaseRecommendService caseRecommendService;

    @Autowired
    private CollectionEngineFeignClient collectionEngineFeignClient;
    @Autowired
    private PlcCallRecordSubRepository plcCallRecordSubRepository;
    @Autowired
    private PhoneCodeServer phoneCodeServer;
    @Resource
    private SmsService smsService;
    @Resource
    private MedCaseInfoRepository medicationInfoRepository;

    @Resource
    private PlcAiAutoRecordRepository plcAiAutoRecordRepository;
    private static LocalDateTime dateToLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());

    }
    private static Date localDateTimeToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());

    }

    /**
     * At start of day date.
     *
     * @param date the date
     * @return the date
     */
    public static Date atStartOfDay(Date date) {
        LocalDateTime localDateTime = dateToLocalDateTime(date);

        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);

        return localDateTimeToDate(startOfDay);

    }

    /**
     * Case info record.
     *
     * @param caseInfoRecord the case info record
     * @param userModel      the user model
     * @param num            the num
     * @param caseInfo       the case info
     * @param callTypeEnum   the call type enum
     */
    public void caseInfoRecord(CaseInfoRecord caseInfoRecord,UserModel userModel,String num,CaseInfo caseInfo,CallTypeEnum callTypeEnum){
        caseInfoRecord.setDeptId(userModel.getDeptId());
        caseInfoRecord.setCurrentCollectorCode(userModel.getHandCode());
        caseInfoRecord.setCurrentCollectorRealName(userModel.getRealName());
        caseInfoRecord.setCurrentCollectorId(userModel.getUserId());
        caseInfoRecord.setDeptCode(userModel.getDeptCode());
        caseInfoRecord.setTenantCode(userModel.getSelectTenantCode());
        caseInfoRecord.setCaseExpireDate(LocalDateUtils.getAfterSeveralDaysDate(new Date(),
                Integer.parseInt(StringUtils.isBlank(num) ? "0" : num) - 1));
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setDistributeTime(new Date());
        caseInfoRecord.setRuleCode(caseInfo.getRuleCode());
        caseInfoRecord.setRuleCategory(RuleCategory.TEL);
        caseInfoRecord.setOperatorId(userModel.getUserId());
        caseInfoRecord.setOperatorRealName(userModel.getRealName());
        caseInfoRecord.setCreatedAt(new Date());
        caseInfoRecord.setUpdatedAt(new Date());
        caseInfoRecord.setDeptName(userModel.getDeptName());
        if (Objects.equals(callTypeEnum, CallTypeEnum.RECOMMEND_OUTBOUND)) {
            caseInfoRecord.setSource(null);
        }
        caseInfoRecordRepository.save(caseInfoRecord);
    }

    /**
     * Turn out record.
     *
     * @param caseInfoRecord the case info record
     * @param caseInfo       the case info
     * @param callTypeEnum   the call type enum
     */
    public void turnOutRecord(CaseInfoRecord caseInfoRecord,CaseInfo caseInfo,CallTypeEnum callTypeEnum){
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        caseTurnRecord.setCaseTurnTime(new Date());
        caseTurnRecord.setCreatedAt(new Date());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setDeptId(caseInfoRecord.getDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("system");
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        if (Objects.equals(CallTypeEnum.PREDICT_OUTBOUND, callTypeEnum)) {
            caseTurnRecord.setTurnType(TurnType.FORECAST_P_OUT);
        } else if (Objects.equals(CallTypeEnum.RECOMMEND_OUTBOUND, callTypeEnum)) {
            caseTurnRecord.setTurnType(TurnType.POOLMODE_P_OUT);
        }
        caseTurnRecord.setUpdatedAt(new Date());
        caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
        caseTurnRecordRepository.save(caseTurnRecord);
    }

    /**
     * Turn into record.
     *
     * @param caseInfoRecord the case info record
     * @param caseInfo       the case info
     * @param userModel      the user model
     * @param num            the num
     * @param callTypeEnum   the call type enum
     */
    public void turnIntoRecord(CaseInfoRecord caseInfoRecord,CaseInfo caseInfo,UserModel userModel,String num,CallTypeEnum callTypeEnum){
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        caseTurnRecord.setCaseTurnTime(new Date());
        caseTurnRecord.setCreatedAt(new Date());
        caseTurnRecord.setCurrentCollectorId(userModel.getUserId());
        caseTurnRecord.setCurrentCollectorName(userModel.getRealName());
        caseTurnRecord.setDeptId(userModel.getDeptId());
        caseTurnRecord.setDeptName(userModel.getDeptName());
        caseTurnRecord.setLeaveDueDate(LocalDateUtils.getAfterSeveralDaysDate(new Date(),
                Integer.parseInt( StringUtils.isBlank(num) ? "0" : num ) - 1));
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("system");
        caseTurnRecord.setRuleCode(caseInfo.getRuleCode());
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_TO);
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        if (Objects.equals(CallTypeEnum.PREDICT_OUTBOUND, callTypeEnum)) {
            caseTurnRecord.setTurnType(TurnType.FORECAST_P_INTO);
        } else if (Objects.equals(CallTypeEnum.RECOMMEND_OUTBOUND, callTypeEnum)) {
            caseTurnRecord.setTurnType(TurnType.POOLMODE_P_INTO);
        }
        caseTurnRecord.setUpdatedAt(new Date());
        caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
        caseTurnRecordRepository.save(caseTurnRecord);
    }
    

    /**
     * Save followup attribute.
     *
     * @param attributeRequestList the attribute request list
     * @param followupId           the followup id
     * @param caseNumber           the case number
     * @param operatorId           the operator id
     */
    public void saveFollowupAttribute(List<FollowupAttributeDTO> attributeRequestList, Long followupId, String caseNumber, int operatorId) {
        Date now = new Date();
        List<CaseFollowupAttribute> followupAttributeList = attributeRequestList.stream().map(attribute -> {
            CaseFollowupAttribute caseFollowupAttribute = new CaseFollowupAttribute();
            caseFollowupAttribute.setFollowupId(followupId);
            caseFollowupAttribute.setCaseNumber(caseNumber);
            caseFollowupAttribute.setAttributeCode(attribute.getAttributeCode());
            caseFollowupAttribute.setAttributeValue(attribute.getAttributeValue());
            caseFollowupAttribute.setOperatorId(operatorId);
            caseFollowupAttribute.setCreatedAt(now);
            caseFollowupAttribute.setUpdatedAt(now);
            return caseFollowupAttribute;
        }).collect(Collectors.toList());
        caseFollowupAttributeRepository.saveAll(followupAttributeList);
    }

    private void sendMessage(Addfollowuprecord request, UserModel userModel, CaseFollowupRecord caseFollowupRecord) {
        //1消息组装
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        if (StringUtils.isNotBlank(caseFollowupRecord.getCaseNumber())){
            Optional<CaseInfo> one = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(caseFollowupRecord.getCaseNumber()));
            CaseInfo caseInfo = one.orElse(new CaseInfo());
            CaseInfoRecord record = caseInfoRecordRepository.queryByCaseNumber(caseInfo.getCaseNumber());
            //承诺还款时间--根据常量获取具体弹窗时间
            if (null!= request.getCheckAt()) {
                //发送消息
                MsgNotice msgNotice = buildMsgNotice(caseInfo, userModel);
                msgNotice.setNoticeTime(dateBeforeMin(request.getCheckAt(),
                        null==systemParamRepository.findParamValueByParamCode("paymentCoupon")?0:Integer.valueOf(systemParamRepository.findParamValueByParamCode("paymentCoupon"))));
                msgNotice.setMsgName(NoticeMsgName.REPAY_APPOINTMENT);
                msgNotice.setMsgType(NoticeMsgType.REPAY_APPOINTMENT);
                msgNotice.setMsgContent("客户\""+caseInfo.getCustomerName()+"\""
                        + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())+
                        "预约还款时间"+dateToStr(request.getCheckAt())+"，请跟进！");
                msgNoticeList.add(msgNotice);
                if(record != null){
                    //主催发送
                    if (record.getCurrentCollectorId() != null
                            && !Objects.equals(record.getCurrentCollectorId(), userModel.getUserId())) {
                        MsgNotice currentMsgNotice = new MsgNotice();
                        BeanUtils.copyProperties(msgNotice, currentMsgNotice);
                        currentMsgNotice.setUserId(record.getCurrentCollectorId());
                        msgNoticeList.add(currentMsgNotice);
                    }
                    //协催发送
                    if (record.getAssistCollectorId() != null
                            && !Objects.equals(record.getAssistCollectorId(), userModel.getUserId())) {
                        MsgNotice assistMsgNotice = new MsgNotice();
                        BeanUtils.copyProperties(msgNotice, assistMsgNotice);
                        assistMsgNotice.setUserId(record.getAssistCollectorId());
                        msgNoticeList.add(assistMsgNotice);
                    }
                }
            }
            //下次跟进时间--时间提前，根据常量获取具体值
            if(null!= request.getCheckTime()){
                //发送消息
                MsgNotice msgNotice = buildMsgNotice(caseInfo, userModel);
                msgNotice.setNoticeTime(dateBeforeMin(request.getCheckTime(),
                        null==systemParamRepository.findParamValueByParamCode("followUp")?0:Integer.valueOf(systemParamRepository.findParamValueByParamCode("followUp"))));
                msgNotice.setMsgName(NoticeMsgName.NEXT_FOLLOW_UP);
                msgNotice.setMsgType(NoticeMsgType.NEXT_FOLLOW_UP);
                msgNotice.setMsgContent("客户\""+caseInfo.getCustomerName()+"\""
                        +String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())+
                        "预约跟进时间"+dateToStr(request.getCheckTime())+"，请跟进！");
                msgNoticeList.add(msgNotice);
            }
        }
        // 开始发送消息
        if (msgNoticeList.size() > 0) {
            msgNoticeService.sendAsyncMsg(msgNoticeList);
        }
    }

    private MsgNotice buildMsgNotice(CaseInfo caseInfoRecord, UserModel userModel) {
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfoRecord.getCaseNumber());
        msgNotice.setUid(caseInfoRecord.getUid());
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setCustomerName(caseInfoRecord.getCustomerName());
        msgNotice.setUserId(userModel.getUserId());
        return msgNotice;
    }

    /**
     * Date before min date.
     *
     * @param date the date
     * @param n    the n
     * @return the date
     */
    public static Date dateBeforeMin(Date date,int n) {
        Calendar beforeTime = Calendar.getInstance();
        beforeTime.setTime(date);
        // 5分钟之前的时间
        beforeTime.add(Calendar.MINUTE, -n);
        return beforeTime.getTime();
    }

    /**
     * Date to str string.
     *
     * @param dateDate the date date
     * @return the string
     */
    public static String dateToStr(Date dateDate) {
        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_TIME_PATTERN);
        return formatter.format(dateDate);
    }

    /**
     * 检查手机号和收藏夹状态
     *
     * @param callId    调用ID，用于唯一标识一次调用
     * @param userModel 用户模型对象，包含用户的手机号等信息
     * @return 返回检查结果的字符串 ，具体根据业务规则定义 该方法的主要作用是检查用户的手机号是否合法以及其在收藏夹中的状态， 是用户访问某些功能前的必要检查步骤。通过调用ID和用户模型对象作为参数， 实现对用户请求的快速验证和处理。
     */
    public String  checkMobileAndCollector(String callId,UserModel userModel){
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(callId);
        if(plcCallRecord==null){
            return null;
        }
        String mobile = plcCallRecord.getDnis();
        String userName =mobileAccountRepository.findUserNameByMobileNumber(mobile);
        if(StringUtils.isBlank(userName)){
            return null;
        }
        if(userName.equals(userModel.getUserName())){
            return callId;
        }
        return null;


    }

    /**
     * 查询跟进记录列表
     *
     * @param request 查询跟进记录请求对象，包含查询条件
     * @return 跟进记录响应对象列表 list
     */
    public List<FollowupRecordResponse> queryFollowupRecord(FollowupRecordRequest request) {
        CaseInfo caseInfo = caseInfoRepository.findByUid(request.getUid());
        if (Objects.isNull(caseInfo)) {
            throw new CjjClientException(402, "客户不存在");
        }
        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        booleanBuilder.and(QCaseFollowupRecord.caseFollowupRecord.caseNumber.eq(caseInfo.getCaseNumber()));
        Iterable<CaseFollowupRecord> caseFollowupRecords = caseFollowupRecordRepository.findAll(booleanBuilder);
        if (IterableUtils.isEmpty(caseFollowupRecords)) {
            return Lists.newArrayList();
        }
        return buildFollowupRecordResp(caseFollowupRecords);
    }

    /**
     * 构建跟进记录响应对象
     *
     * @param caseFollowupRecords 跟进记录列表
     * @return 跟进记录响应对象列表
     */
    private List<FollowupRecordResponse> buildFollowupRecordResp(Iterable<CaseFollowupRecord> caseFollowupRecords){
        // callType
        Map<Long, Integer> followupCallType = IterableUtils.toList(caseFollowupRecords).stream().collect(Collectors.toMap(k -> k.getId(), v -> v.getCallType(), (newVal, oldVal) -> oldVal));
        Type listType = new TypeToken<List<FollowupRecordResponse>>() {
        }.getType();
        List<FollowupRecordResponse> recordQueryResponses = modelMapper.map(caseFollowupRecords, listType);

        List<Long> followupIds = recordQueryResponses.stream().map(FollowupRecordResponse::getId).collect(Collectors.toList());
        Map<Long, List<CaseFollowupAttribute>> followupAttribute = getFollowupAttribute(followupIds);

        List<String> callIds = recordQueryResponses.stream().map(FollowupRecordResponse::getCallId).collect(Collectors.toList());
        List<PlcCallRecord> callRecords = plcCallRecordReposittory.findByCallIdIn(callIds);
        Map<String, PlcCallRecord> callRecordMap = callRecords.stream().collect(Collectors.toMap(PlcCallRecord::getCallId, plcCallRecord -> plcCallRecord));
        List<Long> operatorIds = callRecords.stream().map(PlcCallRecord::getOperatorId).collect(Collectors.toList());

        List<User> users = userRepository.findByIdIn(operatorIds);
        Map<Long, String> realName = users.stream().collect(Collectors.toMap(k -> k.getId(), v -> v.getRealName(), (newVal, oldVal) -> oldVal));

        List<String> followupPhoneCodes = recordQueryResponses.stream().map(FollowupRecordResponse::getPhoneCode).collect(Collectors.toList());
        List<PhoneCode> phoneCodes = phoneCodeRepository.findByTelephoneCodeIn(followupPhoneCodes);
        Map<String, String> phoneCodeMap = phoneCodes.stream().collect(Collectors.toMap(k -> k.getTelephoneCode(), v -> v.getPhoneCodeParaphrase(), (newVal, oldVal) -> oldVal));

        Map<String, String> callType = configs.getFollowupCallType();
        recordQueryResponses.forEach(v -> {
            v.setPhoneCode(phoneCodeMap.get(v.getPhoneCode()));
            if (StringUtils.isNotBlank(v.getFollowContent())) {
                v.setFollowContent(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(v.getFollowContent()));
            }
            if(Objects.nonNull(callRecordMap.get(v.getCallId()))){
                PlcCallRecord plcCallRecord = callRecordMap.get(v.getCallId());
                if(Objects.nonNull(plcCallRecord.getCallTime())){
                    v.setCallTime(plcCallRecord.getCallTime());
                }
                if(Objects.nonNull(plcCallRecord.getEndTime())){
                    v.setEndTime(plcCallRecord.getEndTime());
                }
                if(Objects.nonNull(plcCallRecord.getCallType())){
                    v.setCallType(callType.get(String.valueOf(followupCallType.get(v.getId()))));
                }
                if(Objects.nonNull(plcCallRecord.getOperatorId())){
                    v.setOperatorRealName(realName.get(plcCallRecord.getOperatorId()));
                }

//                if(StringUtils.isNotBlank(v.getTargetPhone())){
//                    v.setTargetPhone(PrivacyUtil.encryptMobile(v.getTargetPhone()));
//                }
            }
            // 客户特征
            List<CaseFollowupAttribute> followupAttributes = followupAttribute.get(v.getId());
            if (CollectionUtils.isNotEmpty(followupAttributes)) {
                followupAttributes.forEach(f -> {
                    List<CaseFollowupAttribute> caseFollowupAttributes = followupAttribute.get(v.getId());
                    if (CollectionUtils.isNotEmpty(caseFollowupAttributes)) {
                        List<String> collect1 = caseFollowupAttributes.stream().map(c -> c.getAttributeCode()).collect(Collectors.toList());
                        // 查询特征常量
                        List<ConstantConfig> constantConfig = constantConfigRepository.findByParamCodes(collect1);
                        Map<String, String> constantMap = constantConfig.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
                        List<FollowupAttributeDTO> attributeDTOS = caseFollowupAttributes.stream().map(attributes -> {
                            FollowupAttributeDTO followupAttributeDTO = new FollowupAttributeDTO();
                            followupAttributeDTO.setAttributeName(constantMap.get(attributes.getAttributeCode()));
                            followupAttributeDTO.setAttributeValue(attributes.getAttributeValue());
                            return followupAttributeDTO;
                        }).collect(Collectors.toList());
                        v.setAttributeList(attributeDTOS);
                    }
                });
            }
        });
        return recordQueryResponses;
    }

    private Map<Long, List<CaseFollowupAttribute>> getFollowupAttribute(List<Long> followupIds) {
        if (org.springframework.util.CollectionUtils.isEmpty(followupIds)) {
            return Maps.newHashMap();
        }
        Iterable<CaseFollowupAttribute> result = caseFollowupAttributeRepository.findAll(QCaseFollowupAttribute.caseFollowupAttribute.followupId.in(followupIds));
        List<CaseFollowupAttribute> attributeList = IterableUtils.toList(result);
        if (org.springframework.util.CollectionUtils.isEmpty(attributeList)) {
            return Maps.newHashMap();
        }
        Map<Long, List<CaseFollowupAttribute>> attributeMap = attributeList.stream().collect(Collectors.groupingBy(CaseFollowupAttribute::getFollowupId));
        return attributeMap;
    }

    /**
     * Generate case follow up record msg case follow up record msg.
     *
     * @param caseFollowupRecord the case followup record
     * @return the case follow up record msg
     */
    public CaseFollowUpRecordMsg generateCaseFollowUpRecordMsg(CaseFollowupRecord caseFollowupRecord){
        if(Objects.isNull(caseFollowupRecord)){
            return null;
        }
        CaseFollowUpRecordMsg caseFollowUpRecordMsg = new CaseFollowUpRecordMsg();
        //获取caseFollowupRecord信息
        Long id = caseFollowupRecord.getId();
        String callId = caseFollowupRecord.getCallId();
        Long operatorId = caseFollowupRecord.getOperatorId();
        Date operatorTime = caseFollowupRecord.getOperatorTime();
        Integer callType = caseFollowupRecord.getCallType();
        String phoneCode = caseFollowupRecord.getPhoneCode();
        double followAmount = caseFollowupRecord.getFollowAmount();
        Date checkTime = caseFollowupRecord.getCheckTime();
        String inboundReason = caseFollowupRecord.getInboundReason();
        String source = caseFollowupRecord.getSource();
        String sourceScene = caseFollowupRecord.getSourceScene();
        String contactServiceId = caseFollowupRecord.getContactServiceId();
        String targetPhone = caseFollowupRecord.getTargetPhone();

        caseFollowUpRecordMsg.setFollowupRecordId(id);
        caseFollowUpRecordMsg.setCallId(callId);
        caseFollowUpRecordMsg.setOperatorTime(operatorTime);
        caseFollowUpRecordMsg.setCallType(callType);
        caseFollowUpRecordMsg.setPhoneCode(phoneCode);
        caseFollowUpRecordMsg.setFollowAmount(followAmount);
        caseFollowUpRecordMsg.setCheckTime(checkTime);
        caseFollowUpRecordMsg.setInboundReason(inboundReason);
        caseFollowUpRecordMsg.setSource(source);
        caseFollowUpRecordMsg.setSourceScene(sourceScene);
        caseFollowUpRecordMsg.setContactServiceId(contactServiceId);
        caseFollowUpRecordMsg.setPhone(targetPhone);

        String caseNumber = caseFollowupRecord.getCaseNumber();
        if(StringUtil.isNotBlank(caseNumber)){
            caseFollowUpRecordMsg.setCaseNumber(caseNumber);
            //获取caseInfo
            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
            if(Objects.nonNull(caseInfo)){
                caseFollowUpRecordMsg.setUid(caseInfo.getUid());
                caseFollowUpRecordMsg.setRuleCode(caseInfo.getRuleCode());
                caseFollowUpRecordMsg.setOverdueDays(caseInfo.getOverdueDays());
            }
        }

        //获取callRecord信息
        if(StringUtils.isNotBlank(callId)){
            PlcCallRecord callRecord = plcCallRecordReposittory.findByCallId(callId);
            if(Objects.nonNull(callRecord)){
                caseFollowUpRecordMsg.setContId( callRecord.getContId());
                caseFollowUpRecordMsg.setSocialRelations(callRecord.getSocialRelations());
                caseFollowUpRecordMsg.setPhoneType(callRecord.getPhoneType());
                caseFollowUpRecordMsg.setAgentExt(callRecord.getAgentExt());
                caseFollowUpRecordMsg.setCallTime(callRecord.getCallTime());
                caseFollowUpRecordMsg.setAnswerTime(callRecord.getAnswerTime());
                caseFollowUpRecordMsg.setDeptName(callRecord.getDeptName());
                caseFollowUpRecordMsg.setPhoneCircuitPrefix(callRecord.getPhoneCircuitPrefix());
            }else {
                logger.warn("【generateCaseFollowUpRecordMsg】callRecord为空,callId: {}",callId);
            }

        }

        //获取user信息
        if(Objects.nonNull(operatorId)){
            String userName = userRepository.queryUserNameById(String.valueOf(operatorId));
            caseFollowUpRecordMsg.setOperatorUserName(userName);
            if (StringUtils.isNotBlank(userName)) {
                cn.fintecher.fplms.entity.managentment.MobileAccount mobileAccount =
                        mobileAccountRepository.findmobileAccountByStaffUserName(userName);
                if (Objects.nonNull(mobileAccount)) {
                    caseFollowUpRecordMsg.setDeviceId(mobileAccount.getDeviceId());
                    caseFollowUpRecordMsg.setSimSlot(WorkPhoneUtils.resolveCurrentSimSlot(mobileAccount.getCurrentSimSlot()));
                }
            }
        }
        // 当日短信模板发送成功统计次数
        List<TemplateCodeSendCount> templateCodeAndSendCount = smsService.countSmsSendSucByUid(caseFollowUpRecordMsg.getUid(), targetPhone);
        caseFollowUpRecordMsg.setTemplateCodeAndSendCount(templateCodeAndSendCount);
        return caseFollowUpRecordMsg;
    }

    /**
     * 客服调用总结查询（调解案件查询催收记录）
     *
     * @param request FollowupRecordMedFindColRequest
     * @return List<FollowupRecordResponse>  list
     */
    public List<FollowupRecordResponse> queryFollowupRecordForMedFindCol(FollowupRecordMedFindColRequest request) {
        //med_case_info的channel_cust_no字段就是plc_case_info表的uid
        CaseInfo caseInfo = caseInfoRepository.findByUid(request.getChannelCustNo());
        if(Objects.isNull(caseInfo)){
            logger.warn("【queryFollowupRecordForMedFindCol】uid为空,channelCustNo: {}",request.getChannelCustNo());
            return Lists.newArrayList();
        }
        //然后再调用原本的客服调用总结查询接口
        request.setUid(caseInfo.getUid());
        try {
            return this.queryFollowupRecord(request);
        } catch (CjjClientException e) {
            logger.warn("queryFollowupRecordForMedFindCol is fail。", e);
        }
        return Lists.newArrayList();
    }

    /**
     * 催收调用总结查询（催收案件查询调解记录）
     *
     * @param request FollowupRecordRequest
     * @return List<FollowupRecordResponse>  list
     */
    public List<FollowupRecordResponse> queryFollowupRecordForColFindMed(FollowupRecordRequest request) {
        //根据uid去查询med_case_info表中是否有数据，如果没有就返回null
        List<String> caseNumbers = medicationInfoRepository.findCaseNumberByCustNoAndChannel(request.getUid(), Constants.CHANNEL_HB);
        if(CollectionUtils.isEmpty(caseNumbers)){
            logger.warn("【queryFollowupRecordForColFindMed】caseNumbers为空,channelCustNo: {}",request.getUid());
            return Lists.newArrayList();
        }
        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        booleanBuilder.and(QCaseFollowupRecord.caseFollowupRecord.caseNumber.in(caseNumbers));
        Iterable<CaseFollowupRecord> caseFollowupRecords = caseFollowupRecordRepository.findAll(booleanBuilder);
        if (IterableUtils.isEmpty(caseFollowupRecords)) {
            return Lists.newArrayList();
        }
        return buildFollowupRecordResp(caseFollowupRecords);
    }


    /**
     * Update followup case followup record.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the case followup record
     */
    public CaseFollowupRecord updateFollowup(UpdateFollowupRecordReq request, UserModel userModel) {

        //备注正则表达
        boolean matches = request.getFollowContent().matches("^.*\\d{7}.*$");
        if (matches){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不能包含连续7位及以上的阿拉伯数字");
        }
        PlcCallRecord plcCallRecord;
        if("HAND".equals(request.getType())){
            if(StringUtils.isBlank(request.getConnId())){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "connId不能为空");
            }
            plcCallRecord = plcCallRecordReposittory.findByConnId(request.getConnId());
        }else{
            if(StringUtils.isBlank(request.getCallId())){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "callId不能为空");
            }
            plcCallRecord = plcCallRecordReposittory.findByCallId(request.getCallId());
        }

        if(plcCallRecord==null){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "通话记录不存在");
        }
        //查催记是否存在
        CaseFollowupRecord caseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
        if(caseFollowupRecord==null){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "原小结不存在");
        }
        // 是否可以补充总结: 本人 & (未总结 ｜ AI下的总结)
        String phoneCode = caseFollowupRecord.getPhoneCode();
        Long userId = userModel.getUserId();
        Long callRecordOperatorId = plcCallRecord.getOperatorId();
        Long caseFollowupRecordOperatorId = caseFollowupRecord.getOperatorId();
        boolean isCanUpdate = userId.equals(callRecordOperatorId)
                && (Constant.WZJ.equals(phoneCode) || cn.caijiajia.collectionbase.common.Constants.AI_ID.equals(caseFollowupRecordOperatorId)
        );
        if (!isCanUpdate) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "催记已更新，无需补充");
        }
        Date date = new Date();
        caseFollowupRecord.setCallId(plcCallRecord.getCallId());
        //更新联系人电话码及设置联系人信息
        if (plcCallRecord.getContId()!=null&&plcCallRecord.getContId()>0) {
            PersonalContact personalContact = personalContactRepository.findFirstOwnerById(plcCallRecord.getContId());
            if(personalContact!=null){
                //电话码
                personalContact.setPhoneCode(request.getPhoneCode());
                //更新联系人信息
                personalContactRepository.updatePhoneCode(personalContact.getId(), personalContact.getPhoneCode());
            }
        }
        //电话码
        caseFollowupRecord.setPhoneCode(request.getPhoneCode());
        //承诺金额
        caseFollowupRecord.setFollowAmount(request.getFollowAmount());
        //下次更进时间
        caseFollowupRecord.setCheckTime(request.getCheckTime());
        //备注
        caseFollowupRecord.setFollowContent(request.getFollowContent());
        //操作人id
        caseFollowupRecord.setOperatorId(userModel.getUserId());
        //操作人姓名
        caseFollowupRecord.setOperatorRealName(userModel.getRealName());
        caseFollowupRecord.setOperatorTime(date);
        //修改时间
        caseFollowupRecord.setUpdatedAt(date);
        //复核时间
        caseFollowupRecord.setCheckTime(request.getCheckTime());
        //下次更进时间
        caseFollowupRecord.setCheckAt(request.getCheckAt());
        if(StringUtils.isNotBlank(request.getCaseNumber())){
            caseFollowupRecord.setCaseNumber(request.getCaseNumber());
        }else{
            request.setCaseNumber(caseFollowupRecord.getCaseNumber());
        }

        caseFollowupRecord.setReminderContent(request.getReminderContent());
        caseFollowupRecord.setInboundReasonId(request.getInboundReasonId());
        caseFollowupRecord.setInboundReason(request.getInboundReason());
        caseFollowupRecordRepository.save(caseFollowupRecord);

        //更新plc_call_record的caseNumber
        if("Y".equals(request.getHandInputCaseNumber())&&StringUtils.isBlank(plcCallRecord.getCaseNumber())){
            plcCallRecordReposittory.updateCaseNumberByCallId(request.getCaseNumber(), plcCallRecord.getCallId());
            plcAiAutoRecordRepository.updateCaseNumberByCallId(request.getCaseNumber(), plcCallRecord.getCallId());

        }

        // REQ-17464 呼入总结新增借款属性标签，用于大数据人群画像分析
        if (CollectionUtils.isNotEmpty(request.getAttributeList())) {
            this.saveFollowupAttribute(request.getAttributeList(), caseFollowupRecord.getId(), request.getCaseNumber(), userModel.getUserId().intValue());
        }

        //更新客户信息表催记字段
        if(StringUtils.isNotBlank(caseFollowupRecord.getCaseNumber())&&StringUtils.isNotBlank(request.getPhoneCode())){
            caseInfoRepository.updateFollowupInfo(request.getCaseNumber(), date, request.getPhoneCode(), FollowupStatus.YES.name());
            boolean ptpexists = phoneCodeRepository.exists(QPhoneCode.phoneCode.telephoneCode.eq(request.getPhoneCode()).and(QPhoneCode.phoneCode.ptpStatus.eq(State.YES)));
            //ptp电话码更新分案表
            if(ptpexists){
                Optional<CaseInfoRecord> one = caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseFollowupRecord.getCaseNumber()));
                phoneCodeServer.saveCaseInfoExtend(request.getCaseNumber(),request.getPhoneCode(),request.getCheckAt(),one.isPresent() ? one.get().getId() : null);
                if(one.isPresent()){
                    CaseInfoRecord caseInfoRecord=one.get();
                    caseInfoRecord.setPtpCode(request.getPhoneCode());
                    caseInfoRecord.setPtpUpdatedAt(request.getCheckTime());
                    caseInfoRecordRepository.save(caseInfoRecord);
                }
            }
            // 如果为呼入,则更新最近caseInfoRecord的呼入时间
            if (Objects.equals(1, caseFollowupRecord.getCallType())) {
                caseInfoRecordRepository.updateLastInboundTime(plcCallRecord.getCreatedAt(), request.getCaseNumber());
            }
        }


        updateLostContactPhoneCode(plcCallRecord, request.getPhoneCode());
        //发送消息
        this.updateFollowUpSendMessage(request, userModel, caseFollowupRecord.getCaseNumber());
        return caseFollowupRecord;

    }


    /**
     * Update follow up send message.
     *
     * @param request    the request
     * @param userModel  the user model
     * @param caseNumber the case number
     */
    public void updateFollowUpSendMessage(UpdateFollowupRecordReq request, UserModel userModel, String caseNumber) {
        //1消息组装
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        if (StringUtils.isNotBlank(caseNumber)){
            Optional<CaseInfo> one = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(caseNumber));
            CaseInfo caseInfo = one.orElse(new CaseInfo());
            CaseInfoRecord record = caseInfoRecordRepository.queryByCaseNumber(caseInfo.getCaseNumber());
            //承诺还款时间--根据常量获取具体弹窗时间
            if (null!= request.getCheckAt()) {
                //发送消息
                MsgNotice msgNotice = buildMsgNotice(caseInfo, userModel);
                msgNotice.setNoticeTime(dateBeforeMin(request.getCheckAt(),
                        null==systemParamRepository.findParamValueByParamCode("paymentCoupon")?0:Integer.valueOf(systemParamRepository.findParamValueByParamCode("paymentCoupon"))));
                msgNotice.setMsgName(NoticeMsgName.REPAY_APPOINTMENT);
                msgNotice.setMsgType(NoticeMsgType.REPAY_APPOINTMENT);
                msgNotice.setMsgContent("客户\""+caseInfo.getCustomerName()+"\""
                        + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())+
                        "预约还款时间"+dateToStr(request.getCheckAt())+"，请跟进！");
                msgNoticeList.add(msgNotice);
                if(record != null){
                    //主催发送
                    if (record.getCurrentCollectorId() != null
                            && !Objects.equals(record.getCurrentCollectorId(), userModel.getUserId())) {
                        MsgNotice currentMsgNotice = new MsgNotice();
                        BeanUtils.copyProperties(msgNotice, currentMsgNotice);
                        currentMsgNotice.setUserId(record.getCurrentCollectorId());
                        msgNoticeList.add(currentMsgNotice);
                    }
                    //协催发送
                    if (record.getAssistCollectorId() != null
                            && !Objects.equals(record.getAssistCollectorId(), userModel.getUserId())) {
                        MsgNotice assistMsgNotice = new MsgNotice();
                        BeanUtils.copyProperties(msgNotice, assistMsgNotice);
                        assistMsgNotice.setUserId(record.getAssistCollectorId());
                        msgNoticeList.add(assistMsgNotice);
                    }
                }
            }
            //下次跟进时间--时间提前，根据常量获取具体值
            if(null!= request.getCheckTime()){
                //发送消息
                MsgNotice msgNotice = buildMsgNotice(caseInfo, userModel);
                msgNotice.setNoticeTime(dateBeforeMin(request.getCheckTime(),
                        null==systemParamRepository.findParamValueByParamCode("followUp")?0:Integer.valueOf(systemParamRepository.findParamValueByParamCode("followUp"))));
                msgNotice.setMsgName(NoticeMsgName.NEXT_FOLLOW_UP);
                msgNotice.setMsgType(NoticeMsgType.NEXT_FOLLOW_UP);
                msgNotice.setMsgContent("客户\""+caseInfo.getCustomerName()+"\""
                        +String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())+
                        "预约跟进时间"+dateToStr(request.getCheckTime())+"，请跟进！");
                msgNoticeList.add(msgNotice);
            }
        }
        // 开始发送消息
        if (msgNoticeList.size() > 0) {
            msgNoticeService.sendAsyncMsg(msgNoticeList);
        }
    }

    /**
     * Wzj followup.
     *
     * @param plcCallRecord the plc call record
     */
    public void wzjFollowup(PlcCallRecord plcCallRecord) {

        //下催记
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCallId(plcCallRecord.getCallId());
        caseFollowupRecord.setCaseNumber(plcCallRecord.getCaseNumber());
        caseFollowupRecord.setRelationShip(plcCallRecord.getSocialRelations());
        caseFollowupRecord.setContName(plcCallRecord.getContName());
        caseFollowupRecord.setTargetPhone(plcCallRecord.getPhone());
        caseFollowupRecord.setPhoneCode(Constant.WZJ);
        caseFollowupRecord.setFollowAmount(0);
        caseFollowupRecord.setOperatorTime(new Date());
        caseFollowupRecord.setCallType(getFollowupCallType(plcCallRecord.getCallType()));;
        caseFollowupRecord.setReminderContent("");
        caseFollowupRecord.setFollowContent("");
        caseFollowupRecord.setOperatorId(plcCallRecord.getOperatorId());
        if(plcCallRecord.getOperatorId()==null||plcCallRecord.getOperatorId()==0){
            caseFollowupRecord.setOperatorRealName("system");
        }else{
            caseFollowupRecord.setOperatorRealName(userRepository.findUserNameById(plcCallRecord.getOperatorId()+""));
        }
        Date date = DateUtil.date().toJdkDate();
        caseFollowupRecord.setCreatedAt(date);
        caseFollowupRecord.setUpdatedAt(date);
        if(plcCallRecord.getContId()!=null&&plcCallRecord.getContId()>0){
            PersonalContact personalContact = personalContactRepository.findFirstOwnerById(plcCallRecord.getContId());
            if(personalContact!=null){
                caseFollowupRecord.setSource(personalContact.getSource());
                caseFollowupRecord.setSourceScene(personalContact.getSourceScene());
                caseFollowupRecord.setContactServiceId(personalContact.getContactServiceId());
            }
        }
        caseFollowupRecordRepository.save(caseFollowupRecord);

        //更新跟进状态
        if(StringUtils.isNotBlank(plcCallRecord.getCaseNumber())){
            caseInfoRepository.updateFollowupStatusByCaseNumber(plcCallRecord.getCaseNumber());
        }

    }

    /**
     * 获取跟进类型
     *
     * @param callType the call type
     * @return followup call type
     */
    public int getFollowupCallType(String callType) {
        if (callType.equals("2")) {
            return 1;
        } else if (callType.equals("3")) {
            return 0;
        } else if (callType.equals("4")) {
            return 4;
        } else if (callType.equals("5")) {
            return 5;
        } else if (callType.equals("6")) {
            return 6;
        } else if (callType.equals("7")) {
            return 7;
        } else if (callType.equals("8")) {
            return 2;
        } else if (callType.equals("20")) {
            return 20;
        } else if (callType.equals("11")) {
            return 11;
        }else{
            return 0;
        }
    }


    /**
     * Ai summary update follow up.
     *
     * @param aiSummaryCompletedMsg the ai summary completed msg
     */
    public void aiSummaryUpdateFollowUp(AiSummaryCompletedMsg aiSummaryCompletedMsg){
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(aiSummaryCompletedMsg.getCallId());
        if(plcCallRecord==null){
            logger.warn("plcCallRecord is null:{}",aiSummaryCompletedMsg);
            return;
        }
        CaseFollowupRecord caseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
        if(caseFollowupRecord==null){
            logger.warn("小结记录不存在:{}",aiSummaryCompletedMsg);
            return;
        }
        // 仅未总结允许更新
        String phoneCode = caseFollowupRecord.getPhoneCode();
        if (!Constant.WZJ.equals(phoneCode)) {
            logger.warn("not wzj,phoneCode:{}", phoneCode);
            return;
        }
        //更新联系人电话码及设置联系人信息
        if (plcCallRecord.getContId()!=null&&plcCallRecord.getContId()>0) {
            PersonalContact personalContact = personalContactRepository.findFirstOwnerById(plcCallRecord.getContId());
            if(personalContact!=null){
                //电话码
                personalContact.setPhoneCode(aiSummaryCompletedMsg.getPhoneCode());
                //更新联系人信息
                personalContactRepository.updatePhoneCode(personalContact.getId(), personalContact.getPhoneCode());
            }
        }
        Date date = DateUtil.date().toJdkDate();
        caseFollowupRecord.setPhoneCode(aiSummaryCompletedMsg.getPhoneCode());
        caseFollowupRecord.setFollowContent(aiSummaryCompletedMsg.getSummary());
        caseFollowupRecord.setOperatorTime(date);
        caseFollowupRecord.setOperatorId(cn.caijiajia.collectionbase.common.Constants.AI_ID);
        caseFollowupRecord.setOperatorRealName(cn.caijiajia.collectionbase.common.Constants.AI);
        caseFollowupRecord.setUpdatedAt(date);
        //更新客户信息表催记字段
        if(StringUtils.isNotBlank(caseFollowupRecord.getCaseNumber())&&StringUtils.isNotBlank(aiSummaryCompletedMsg.getPhoneCode())){
            caseInfoRepository.updateFollowupInfo(caseFollowupRecord.getCaseNumber(), date, aiSummaryCompletedMsg.getPhoneCode(), FollowupStatus.YES.name());
            boolean ptpexists = phoneCodeRepository.exists(QPhoneCode.phoneCode.telephoneCode.eq(aiSummaryCompletedMsg.getPhoneCode()).and(QPhoneCode.phoneCode.ptpStatus.eq(State.YES)));
            //ptp电话码更新分案表
            if(ptpexists){
                caseFollowupRecord.setCheckAt(date);
                Optional<CaseInfoRecord> one = caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseFollowupRecord.getCaseNumber()));
                phoneCodeServer.saveCaseInfoExtend(caseFollowupRecord.getCaseNumber(),aiSummaryCompletedMsg.getPhoneCode(),date,one.isPresent() ? one.get().getId() : null);
                if(one.isPresent()){
                    CaseInfoRecord caseInfoRecord=one.get();
                    caseInfoRecord.setPtpCode(aiSummaryCompletedMsg.getPhoneCode());
                    caseInfoRecord.setPtpUpdatedAt(date);
                    caseInfoRecordRepository.save(caseInfoRecord);
                }
            }
            // 如果为呼入,则更新最近caseInfoRecord的呼入时间
            if (Objects.equals(1, caseFollowupRecord.getCallType())) {
                caseInfoRecordRepository.updateLastInboundTime(plcCallRecord.getCreatedAt(), caseFollowupRecord.getCaseNumber());
            }
        }
        caseFollowupRecordRepository.save(caseFollowupRecord);
        // Update SLFZ virtual ID phone code
        updateLostContactPhoneCode(plcCallRecord, aiSummaryCompletedMsg.getPhoneCode());
        //发送消息
        UserModel userModel = new UserModel();
        userModel.setUserId(plcCallRecord.getOperatorId());
        this.aiSummaryFollowUpSendMessage(caseFollowupRecord, userModel, caseFollowupRecord.getCaseNumber());

    }


    /**
     * Ai summary follow up send message.
     *
     * @param request    the request
     * @param userModel  the user model
     * @param caseNumber the case number
     */
    public void aiSummaryFollowUpSendMessage(CaseFollowupRecord request, UserModel userModel, String caseNumber) {
        //1消息组装
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        if (StringUtils.isNotBlank(caseNumber)){
            Optional<CaseInfo> one = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(caseNumber));
            CaseInfo caseInfo = one.orElse(new CaseInfo());
            CaseInfoRecord record = caseInfoRecordRepository.queryByCaseNumber(caseInfo.getCaseNumber());
            //承诺还款时间--根据常量获取具体弹窗时间
            if (null!= request.getCheckAt()) {
                //发送消息
                MsgNotice msgNotice = buildMsgNotice(caseInfo, userModel);
                msgNotice.setNoticeTime(dateBeforeMin(request.getCheckAt(),
                        null==systemParamRepository.findParamValueByParamCode("paymentCoupon")?0:Integer.valueOf(systemParamRepository.findParamValueByParamCode("paymentCoupon"))));
                msgNotice.setMsgName(NoticeMsgName.REPAY_APPOINTMENT);
                msgNotice.setMsgType(NoticeMsgType.REPAY_APPOINTMENT);
                msgNotice.setMsgContent("客户\""+caseInfo.getCustomerName()+"\""
                        + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())+
                        "预约还款时间"+dateToStr(request.getCheckAt())+"，请跟进！");
                msgNoticeList.add(msgNotice);
                if(record != null){
                    //主催发送
                    if (record.getCurrentCollectorId() != null
                            && !Objects.equals(record.getCurrentCollectorId(), userModel.getUserId())) {
                        MsgNotice currentMsgNotice = new MsgNotice();
                        BeanUtils.copyProperties(msgNotice, currentMsgNotice);
                        currentMsgNotice.setUserId(record.getCurrentCollectorId());
                        msgNoticeList.add(currentMsgNotice);
                    }
                    //协催发送
                    if (record.getAssistCollectorId() != null
                            && !Objects.equals(record.getAssistCollectorId(), userModel.getUserId())) {
                        MsgNotice assistMsgNotice = new MsgNotice();
                        BeanUtils.copyProperties(msgNotice, assistMsgNotice);
                        assistMsgNotice.setUserId(record.getAssistCollectorId());
                        msgNoticeList.add(assistMsgNotice);
                    }
                }
            }
            //下次跟进时间--时间提前，根据常量获取具体值
            if(null!= request.getCheckTime()){
                //发送消息
                MsgNotice msgNotice = buildMsgNotice(caseInfo, userModel);
                msgNotice.setNoticeTime(dateBeforeMin(request.getCheckTime(),
                        null==systemParamRepository.findParamValueByParamCode("followUp")?0:Integer.valueOf(systemParamRepository.findParamValueByParamCode("followUp"))));
                msgNotice.setMsgName(NoticeMsgName.NEXT_FOLLOW_UP);
                msgNotice.setMsgType(NoticeMsgType.NEXT_FOLLOW_UP);
                msgNotice.setMsgContent("客户\""+caseInfo.getCustomerName()+"\""
                        +String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())+
                        "预约跟进时间"+dateToStr(request.getCheckTime())+"，请跟进！");
                msgNoticeList.add(msgNotice);
            }
        }
        // 开始发送消息
        if (msgNoticeList.size() > 0) {
            msgNoticeService.sendAsyncMsg(msgNoticeList);
        }
    }

    public CaseFollowupRecord addfollowupNew(UpdateFollowupRecordReq request, UserModel userModel) {
        //备注正则表达
        boolean matches = request.getFollowContent().matches("^.*\\d{7}.*$");
        if (matches){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不能包含连续7位及以上的阿拉伯数字");
        }
        if("Y".equals(request.getHandInputCaseNumber())){
            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(request.getCaseNumber());
            if(caseInfo==null){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "客户号不存在");
            }
        }

        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();

        Date date = new Date();
        //电话码
        caseFollowupRecord.setPhoneCode(request.getPhoneCode());
        //承诺金额
        caseFollowupRecord.setFollowAmount(request.getFollowAmount());
        //下次更进时间
        caseFollowupRecord.setCheckTime(request.getCheckTime());
        //备注
        caseFollowupRecord.setFollowContent(request.getFollowContent());
        //操作人id
        caseFollowupRecord.setOperatorId(userModel.getUserId());
        //操作人姓名
        caseFollowupRecord.setOperatorRealName(userModel.getRealName());
        caseFollowupRecord.setOperatorTime(date);
        //创建时间
        caseFollowupRecord.setCreatedAt(date);
        //修改时间
        caseFollowupRecord.setUpdatedAt(date);
        //复核时间
        caseFollowupRecord.setCheckTime(request.getCheckTime());
        //下次更进时间
        caseFollowupRecord.setCheckAt(request.getCheckAt());
        if(StringUtils.isNotBlank(request.getCaseNumber())){
            caseFollowupRecord.setCaseNumber(request.getCaseNumber());
        }

        caseFollowupRecord.setReminderContent(request.getReminderContent());
        caseFollowupRecord.setInboundReasonId(request.getInboundReasonId());
        caseFollowupRecord.setInboundReason(request.getInboundReason());
        caseFollowupRecord.setCallType(99);
        if(request.getContId()!=null){
            PersonalContact personalContact = personalContactRepository.findFirstOwnerById(request.getContId());
            if(personalContact!=null){
                caseFollowupRecord.setRelationShip(personalContact.getSocialRelation());
                caseFollowupRecord.setContName(personalContact.getContName());
                caseFollowupRecord.setSource(personalContact.getSource());
                caseFollowupRecord.setSourceScene(personalContact.getSourceScene());
                caseFollowupRecord.setContactServiceId(personalContact.getContactServiceId());
                caseFollowupRecord.setTargetPhone(personalContact.getContValue());
                personalContact.setPhoneCode(request.getPhoneCode());
                //更新联系人信息
                personalContactRepository.updatePhoneCode(personalContact.getId(), personalContact.getPhoneCode());
            }
        }
        if (StringUtils.isBlank(caseFollowupRecord.getRelationShip())) {
            caseFollowupRecord.setRelationShip(request.getRelationShip());
        }
        if (StringUtils.isBlank(caseFollowupRecord.getContName())) {
            caseFollowupRecord.setContName(request.getContName());
        }
        if (StringUtils.isBlank(caseFollowupRecord.getTargetPhone())) {
            caseFollowupRecord.setTargetPhone(StringUtils.defaultIfBlank(request.getTargetPhone(), request.getContPhone()));
        }
        caseFollowupRecordRepository.save(caseFollowupRecord);

        if (CollectionUtils.isNotEmpty(request.getAttributeList())) {
            this.saveFollowupAttribute(request.getAttributeList(), caseFollowupRecord.getId(), request.getCaseNumber(), userModel.getUserId().intValue());
        }



        //更新客户信息表催记字段
        if(StringUtils.isNotBlank(caseFollowupRecord.getCaseNumber())&&StringUtils.isNotBlank(request.getPhoneCode())){
            caseInfoRepository.updateFollowupInfo(request.getCaseNumber(), date, request.getPhoneCode(), FollowupStatus.YES.name());
            boolean ptpexists = phoneCodeRepository.exists(QPhoneCode.phoneCode.telephoneCode.eq(request.getPhoneCode()).and(QPhoneCode.phoneCode.ptpStatus.eq(State.YES)));
            //ptp电话码更新分案表
            if(ptpexists){
                Optional<CaseInfoRecord> one = caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseFollowupRecord.getCaseNumber()));
                phoneCodeServer.saveCaseInfoExtend(request.getCaseNumber(),request.getPhoneCode(),request.getCheckAt(),one.isPresent() ? one.get().getId() : null);
                if(one.isPresent()){
                    CaseInfoRecord caseInfoRecord=one.get();
                    caseInfoRecord.setPtpCode(request.getPhoneCode());
                    caseInfoRecord.setPtpUpdatedAt(request.getCheckTime());
                    caseInfoRecordRepository.save(caseInfoRecord);
                }
            }
        }
        //发送消息
        this.updateFollowUpSendMessage(request, userModel, caseFollowupRecord.getCaseNumber());
        return caseFollowupRecord;
    }

    private void updateLostContactPhoneCode(PlcCallRecord plcCallRecord, String phoneCode) {
        if (plcCallRecord == null || StringUtils.isBlank(phoneCode)) {
            return;
        }
        // For SLFZ: Use dnis directly to find and update PlcLostContactVirtualId
        if (!"失联辅助".equals(plcCallRecord.getPhoneType())) {
            return;
        }
        String virtualNumber = plcCallRecord.getDnis();
        if (StringUtils.isBlank(virtualNumber)) {
            return;
        }

        plcLostContactVirtualIdRepository.findByVirtualId(virtualNumber).ifPresent(virtualId -> {
            virtualId.setLatelyPhoneCode(phoneCode);
            plcLostContactVirtualIdRepository.save(virtualId);
        });
    }
}

package cn.fintecher.fplms.service.service;


import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.CallAssistBo;
import cn.fintecher.fplms.common.bo.CallRecordBo;
import cn.fintecher.fplms.common.bo.WorkPhoneCallRecordOssUrlMsg;
import cn.fintecher.fplms.common.bo.WorkPhoneCallRecordResultMsg;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.BizScenesEnum;
import cn.fintecher.fplms.common.enums.CallRecordType;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.enums.FollowupStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.WorkPhoneFeignClientRequest;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.entity.managentment.QMobileAccount;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.feign.WorkPhoneFeignClient;
import cn.fintecher.fplms.service.job.sendmessage.MoreInformation;
import cn.fintecher.fplms.service.job.sendmessage.PushQualityMsg;
import cn.fintecher.fplms.service.model.request.AddCallRecordRequest;
import cn.fintecher.fplms.service.model.request.ModifyCallRecordRequest;
import cn.fintecher.fplms.service.model.request.PhoneEventReq;
import cn.fintecher.fplms.service.model.request.WorkPhoneRequest;
import cn.fintecher.fplms.service.model.response.QICallRecordResponse;
import cn.fintecher.fplms.service.producer.CjjRabbitConstants;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.ExceptionUtil;
import cn.fintecher.fplms.service.utils.WorkPhoneUtils;
import cn.fintecher.fplms.service.utils.TimeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.common.enums.OutboundSceneEnum.WORK_PHONE;

/**
 * The type Call record service.
 *
 * @author xiongzixuan
 */
@Service
@Slf4j
public class CallRecordService {

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private PlcCaseDaycallRepository plcCaseDaycallRepository;

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private InfoconverterFeignClient infoconverterFeignClient;

    @Autowired
    private MobileAccountRepository mobileAccountRepository;

    @Autowired
    private WorkPhoneFeignClient workPhoneFeignClient;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private PhoneCircuitService phoneCircuitService;

    @Resource(name = "phoneCircuitCountTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private CallAssistService callAssistService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private PhoneEventService phoneEventService;

    @Autowired
    private Configs configs;

    @Autowired
    private UserRepository userRepository;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Resource
    private EventProducer eventProducer;
    @Value("${ares.collection.record.file.bucketName}")
    private String bucketName;

    @Autowired
    private PlcUserAgentInfoRepository plcUserAgentInfoRepository;

    @Autowired
    private PlcCallRecordExtendService plcCallRecordExtendService;
    /**
     * The Plc hecc account log repository.
     */
    @Autowired
    PlcHeccAccountLogRepository plcHeccAccountLogRepository;

    @Autowired
    private CaseFollowupRecordService caseFollowupRecordService;


    /**
     * 保存电话流水
     *
     * @param request   the request
     * @param userModel the user model
     */
    public void saveCallRecord(AddCallRecordRequest request, UserModel userModel) {
        // callType==2或6是呼入和客服转接
        if(CallServiceType.HECC.getCode().equals(request.getTelService())){
            request.setCallId(request.getCallId());
        }else{
            request.setCallId(StringUtils.equalsAny(request.getCallType(), "2", "6","20") ? ShortUUID.generateCallId() : request.getCallId());
        }

        // 参数校验
        checkParams(request);
        // 查询联系人信息并更新联系人最近联系时间
        PersonalContact personalContact = updateLatelyContactTime(request.getContId());
        // 构建电话流水
        PlcCallRecord plcCallRecord = buildPlcCallRecord(request, userModel, personalContact);
        //新增电话流水
        plcCallRecordReposittory.save(plcCallRecord);
        // 呼出新增当日拨打次数记录
        if ("3".equals(request.getCallType())) {
            savePlcCaseDaycall(request, personalContact);
        }
        //下催记
        if ("20".equals(request.getCallType())) {
            CaseFollowupRecord caseFollowupRecord=new CaseFollowupRecord();
            caseFollowupRecord.setCaseNumber(request.getCaseNumber());
            caseFollowupRecord.setContName(request.getContName());
            caseFollowupRecord.setCallId(request.getCallId());
            //电话码
            caseFollowupRecord.setPhoneCode("KFZX");
            //操作人id
            caseFollowupRecord.setOperatorId(0L);
            //操作人姓名
            caseFollowupRecord.setOperatorRealName("system");
            caseFollowupRecord.setCallType(20);
            caseFollowupRecord.setOperatorTime(new Date());
            //创建时间
            caseFollowupRecord.setCreatedAt(new Date());
            //修改时间
            caseFollowupRecord.setUpdatedAt(new Date());
            caseFollowupRecordRepository.save(caseFollowupRecord);
        }else{
            caseFollowupRecordService.wzjFollowup(plcCallRecord);
        }
    }


    /**
     * 保存电话流水-未接听
     *
     * @param request   the request
     * @param userModel the user model
     */
    public void saveCallRecordByNoAnswer(AddCallRecordRequest request, UserModel userModel) {
        // callType==2或6是呼入和客服转接
        if(CallServiceType.HECC.getCode().equals(request.getTelService())){
            request.setCallId(request.getCallId());
        }else{
            request.setCallId(StringUtils.equalsAny(request.getCallType(), "2", "6","20") ? ShortUUID.generateCallId() : request.getCallId());
        }

        // 参数校验
        checkParams(request);
        // 查询联系人信息并更新联系人最近联系时间
        PersonalContact personalContact = updateLatelyContactTime(request.getContId());
        // 构建电话流水
        PlcCallRecord plcCallRecord = this.buildNoAnswerCallRecord(request, userModel, personalContact);
        //新增电话流水
        plcCallRecordReposittory.save(plcCallRecord);
        // 呼出新增当日拨打次数记录
        if ("3".equals(request.getCallType())) {
            savePlcCaseDaycall(request, personalContact);
        }
        //下催记
        if ("20".equals(request.getCallType())) {
            CaseFollowupRecord caseFollowupRecord=new CaseFollowupRecord();
            caseFollowupRecord.setCaseNumber(request.getCaseNumber());
            caseFollowupRecord.setContName(request.getContName());
            caseFollowupRecord.setCallId(request.getCallId());
            //电话码
            caseFollowupRecord.setPhoneCode("KFZX");
            //操作人id
            caseFollowupRecord.setOperatorId(0L);
            //操作人姓名
            caseFollowupRecord.setOperatorRealName("system");
            caseFollowupRecord.setCallType(20);
            caseFollowupRecord.setOperatorTime(new Date());
            //创建时间
            caseFollowupRecord.setCreatedAt(new Date());
            //修改时间
            caseFollowupRecord.setUpdatedAt(new Date());
            caseFollowupRecordRepository.save(caseFollowupRecord);
        }
    }

    /**
     * 新增电话流水号参数校验
     *
     * @param request
     */
    private void checkParams(AddCallRecordRequest request) {
        if ("3".equals(request.getCallType()) && (Objects.isNull(request.getCallId()) || "".equals(request.getCallId()))) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼出流水号为空，请重新拨打");
        }
        boolean exists = plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.callId.eq(request.getCallId()));
        if ("3".equals(request.getCallType()) && exists) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼出流水号为重复，请重新拨打");
        }
        if ("2".equals(request.getCallType()) && exists) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼入流水号为重复，请重新拨打");
        }
        if ("3".equals(request.getCallType()) && (Objects.isNull(request.getCaseNumber()) || "".equals(request.getCaseNumber()))) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼出客户号为空，请重新拨打");
        }
    }


    /**
     * 更新联系人最近联系时间
     *
     * @param contId
     * @return
     */
    private PersonalContact updateLatelyContactTime(Long contId) {
        PersonalContact personalContact = null;
        Optional<PersonalContact> optionalPersonalContact = personalContactRepository.findById(contId);
        if (optionalPersonalContact.isPresent()) {
            personalContact = optionalPersonalContact.get();
            // 更新联系人最近联系时间
            personalContact.setLatelyContactTime(new Date());
            personalContact.setUpdatedAt(new Date());
            personalContactRepository.updateLatelyContactTime(personalContact.getId(), personalContact.getLatelyContactTime());
        }
        return personalContact;
    }


    /**
     * 构建电话流水对象
     *
     * @param request
     * @param userModel
     * @return
     */
    private PlcCallRecord buildPlcCallRecord(AddCallRecordRequest request, UserModel userModel, PersonalContact personalContact) {
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        // 电话流水号
        plcCallRecord.setCallId(request.getCallId());
        //客户号
        plcCallRecord.setCaseNumber(request.getCaseNumber());
        //亿讯connId
        plcCallRecord.setConnId(request.getConnId());
        if (null != userModel) {
            //坐席工号
            plcCallRecord.setAgentId(userModel.getAgentId());
            //坐席分机
            plcCallRecord.setAgentExt(userModel.getAgentExt());
            //操作人id
            plcCallRecord.setOperatorId(userModel.getUserId());
            //机构id
            plcCallRecord.setDeptId(userModel.getDeptId());
            //机构姓名
            plcCallRecord.setDeptName(userModel.getDeptName());
        }else{
            plcCallRecord.setOperatorId(0l);
        }
        plcCallRecord.setCallType(request.getCallType());
        Date now = new Date();
        plcCallRecord.setCreatedAt(now);
        plcCallRecord.setUpdatedAt(now);
        //人工ai
        plcCallRecord.setCallMode("0");
        // 联系人信息设置
        plcCallRecord.setContId(request.getContId());
        if(StringUtils.isBlank(request.getTelService())){
            request.setTelService(CallServiceType.GENESYS.getCode());
        }
        plcCallRecord.setTelService(request.getTelService());
        if (personalContact != null) {
            plcCallRecord.setContName(personalContact.getContName());
            plcCallRecord.setPhoneType(personalContact.getContactRelation());
            plcCallRecord.setSocialRelations(personalContact.getSocialRelation());
        } else if (isLostContactAssistRequest(request)) {
            plcCallRecord.setContName(request.getContName());
            plcCallRecord.setPhoneType("失联辅助");
            plcCallRecord.setSocialRelations(request.getSocialRelation());
        }
        switch (request.getCallType()) {
            case "2":
            case "11":
                if (StringUtils.isNotBlank(request.getAni())) {
                    plcCallRecord.setAni(request.getAni());
                }
                plcCallRecord.setDnis(infoconverterFeignClient.getRealMobile(request.getContPhone()));
                plcCallRecord.setPhone(plcCallRecord.getDnis());
                // inbound未接听逻辑
                if (StringUtils.isNotBlank(request.getDnis())) {
                    plcCallRecord.setDnis(request.getDnis());
                    plcCallRecord.setPhone(request.getDnis());
                }
                break;
            case "3":
                if (isLostContactAssistRequest(request)) {
                    String virtualPhone = StringUtils.defaultIfBlank(request.getDnis(), request.getContPhone());
                    plcCallRecord.setDnis(virtualPhone);
                    plcCallRecord.setPhone(virtualPhone);
                    break;
                }
                plcCallRecord.setCallMode(request.getContId() == 0 ? null : plcCallRecord.getCallMode());
                plcCallRecord.setContId(request.getContId() == 0 ? null : plcCallRecord.getContId());
                plcCallRecord.setDnis(personalContact != null ? personalContact.getContValue() : request.getContPhone());
                if (request.getContId() == 0 || Long.valueOf(request.getContId()) == null) {
                    //呼叫类型7，在没有联系人的情况下存在
                    plcCallRecord.setCallType("7");
                }
                break;
            case "6":
                if (StringUtils.isNotBlank(request.getAni())) {
                    plcCallRecord.setAni(request.getAni());
                    plcCallRecord.setPhone(request.getAni());
                }
                plcCallRecord.setContId(request.getContId() == 0 ? null : plcCallRecord.getContId());
                if (null != userModel.getAgentExt()) {
                    plcCallRecord.setDnis(userModel.getAgentExt());
                }
                // inbound未接听逻辑
                if (StringUtils.isNotBlank(request.getDnis())) {
                    plcCallRecord.setDnis(request.getDnis());
                }
                // 客服转接的ani为联系人号码
                if (Objects.nonNull(personalContact)) {
                    plcCallRecord.setAni(personalContact.getContValue());
                    plcCallRecord.setPhone(personalContact.getContValue());

                }
                break;
            case "20":
                if (StringUtils.isNotBlank(request.getAni())) {
                    plcCallRecord.setAni(request.getAni());
                }
                if (null != userModel.getAgentExt()) {
                    plcCallRecord.setDnis(userModel.getAgentExt());
                }
                break;
            default:
                break;
        }
        return plcCallRecord;
    }

    private boolean isLostContactAssistRequest(AddCallRecordRequest request) {
        return Objects.nonNull(request)
                && request.getContId() < 0
                && StringUtils.equals(request.getBizScenes(), BizScenesEnum.SLFZ.name());
    }


    /**
     * 构建当日拨打次数记录
     *
     * @param request
     * @return
     */
    private PlcCaseDaycall buildPlcCaseDaycall(AddCallRecordRequest request) {
        PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        //客户号
        plcCaseDaycall.setCaseNumber(request.getCaseNumber());
        //今日已拨打
        plcCaseDaycall.setTodayDial(1);
        //今日已接通
        plcCaseDaycall.setTodayAccepted(0);
        plcCaseDaycall.setCreatedAt(new Date());
        plcCaseDaycall.setUpdatedAt(new Date());
        return plcCaseDaycall;
    }


    /**
     * 新增当日拨打次数记录
     *
     * @param request
     * @param personalContact
     */
    private void savePlcCaseDaycall(AddCallRecordRequest request, PersonalContact personalContact) {
        BooleanBuilder builder = new BooleanBuilder();
        QPlcCaseDaycall qPlcCaseDaycall = QPlcCaseDaycall.plcCaseDaycall;
        if (request.getContId() == 0) {
            builder.and(qPlcCaseDaycall.caseNumber.eq(request.getCaseNumber()));
            builder.and(qPlcCaseDaycall.phone.eq(request.getContPhone()));
        } else {
            builder.and(qPlcCaseDaycall.caseNumber.eq(personalContact.getCaseNumber()));
            builder.and(qPlcCaseDaycall.phone.eq(personalContact.getContValue()));
            builder.and(qPlcCaseDaycall.todayDate.eq(DateUtils.convert2Str(new Date(), DateUtils.YMD)));
        }
        List<PlcCaseDaycall> daycall = IterableUtils.toList(plcCaseDaycallRepository.findAll(builder));
        PlcCaseDaycall plcCaseDaycall = null;
        if (CollectionUtils.isNotEmpty(daycall)) {
            //当日拨打次数记录表
            plcCaseDaycall = daycall.get(0);
            //今日已拨打
            plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial() + 1);
            plcCaseDaycall.setUpdatedAt(new Date());
        } else {
            plcCaseDaycall = buildPlcCaseDaycall(request);
            //联系人号码
            plcCaseDaycall.setPhone(request.getContId() == 0 ? request.getContPhone() : personalContact.getContValue());
            //当天日期
            plcCaseDaycall.setTodayDate(request.getContId() == 0 ? null : DateUtils.convert2Str(new Date(), DateUtils.YMD));
        }
        plcCaseDaycallRepository.save(plcCaseDaycall);
    }

    /**
     * Completion call record 2.
     *
     * @param request the request
     */
    public void completionCallRecord2(ModifyCallRecordRequest request) {
        // 查询电话流水
        PlcCallRecord plcCallRecord = getPlcCallRecord(request);
        if (plcCallRecord == null || StringUtils.isNotBlank(plcCallRecord.getCallUuid())) {
            return;
        }
        Long contId = plcCallRecord.getContId();
        // 构建更新电话流水对象
        buildUpdateCallRecord(plcCallRecord, request);
        // 有通话时长且有联系人id，更新拨打记录表和联系人表
        saveCaseDaycallAndLatelyContactTime2(request, contId);
        // callResult不为0时，处理逻辑
        if (!"0".equals(request.getCallResult())) {
            // 通过联系人id查询联系人
            Optional<PersonalContact> contactOptional = personalContactRepository.findById(request.getContId() == null ? 0 : request.getContId());
            PersonalContact personalContact = contactOptional.isPresent() ? contactOptional.get() : new PersonalContact();
            //更新客户信息表催记字段
            caseInfoRepository.updateFollowupInfo(plcCallRecord.getCaseNumber(), new Date(), personalContact.getPhoneCode(), FollowupStatus.YES.name());
            // 构建CaseFollowupRecord
            CaseFollowupRecord caseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
            if(caseFollowupRecord!=null){
                caseFollowupRecord.setPhoneCode(getPhoneCodeByCallResult(request.getCallResult()));
                caseFollowupRecord.setOperatorId(0l);
                caseFollowupRecord.setOperatorRealName("system");
                caseFollowupRecordRepository.save(caseFollowupRecord);
            }

        }
        // 更新电话流水记录
        plcCallRecordReposittory.save(plcCallRecord);
        // 异步往redis写线路使用次数等
        CallRecordBo callRecordBo = new CallRecordBo();
        BeanUtils.copyProperties(request, callRecordBo);
        threadPoolTaskExecutor.execute(() -> phoneCircuitService.count(callRecordBo));
    }

    /**
     * 查询电话流水记录
     *
     * @param request the request
     * @return plc call record
     */
    public PlcCallRecord getPlcCallRecord(ModifyCallRecordRequest request) {
        PlcCallRecord plcCallRecord = null;
        // 查询电话流水
        if (StringUtils.isNotBlank(request.getConnId())) {
            plcCallRecord = plcCallRecordReposittory.findByConnId(request.getConnId());
        }
        if (plcCallRecord == null) {
            plcCallRecord = plcCallRecordReposittory.findByCallId(request.getCallId());
        }
        return plcCallRecord;
    }


    /**
     * 构建电话流水更新对象
     *
     * @param plcCallRecord the plc call record
     * @param request       the request
     * @return
     */
    public void buildUpdateCallRecord(PlcCallRecord plcCallRecord, ModifyCallRecordRequest request) {
        /*呼叫类型*/
        plcCallRecord.setCallType("6".equals(plcCallRecord.getCallType()) ? plcCallRecord.getCallType() : request.getCallType());
        //亿讯uuid
        plcCallRecord.setCallUuid(request.getCallUUID());
        //易迅唯一id
        plcCallRecord.setConnId(request.getConnId());
        //主叫号码
        plcCallRecord.setAni(request.getAni());
        //拨打时间
        plcCallRecord.setCallTime(request.getCallDialTime());
        //应答时间
        plcCallRecord.setAnswerTime(request.getCallAnswerTime());
        //结束时间
        plcCallRecord.setEndTime(request.getCallEndTime());
        //振铃时长
        plcCallRecord.setRingLength(request.getRingDuration());
        //通话时长
        plcCallRecord.setTalkLength(request.getCallDuration());
        plcCallRecord.setUpdatedAt(new Date());
        boolean outbound = StringUtils.equalsAny(request.getCallType(), "3", "7", "8") && StringUtils.isNotBlank(request.getDnis());
        plcCallRecord.setPhoneCircuitPrefix(outbound ? request.getDnis().substring(0, 4) : null);
        plcCallRecord.setPhone(outbound ? StringUtils.substringAfter(request.getDnis(), plcCallRecord.getPhoneCircuitPrefix()) : null);
        if (null == request.getCallResult()) {
            plcCallRecord.setRingingResult("-2");
        } else if ("".equals(request.getCallResult())) {
            plcCallRecord.setRingingResult("-1");
        } else {
            plcCallRecord.setRingingResult(request.getCallResult());
        }
    }

    /**
     * 保存拨打记录表和更新联系人最近联系时间
     *
     * @param request the request
     * @param contId  the cont id
     */
    public void saveCaseDaycallAndLatelyContactTime2(ModifyCallRecordRequest request, Long contId) {
        if (/*StringUtils.isNotBlank(request.getCallDuration()) && Integer.parseInt(request.getCallDuration()) > 0
                && */request.getContId() != null && request.getContId() != 0) {
            Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(request.getContId());
            if (personalContactOptional.isPresent()) {
                // 联系人存在，查询拨打记录表并更新接通次数
                PersonalContact personalContact = personalContactOptional.get();
                BooleanBuilder builder = new BooleanBuilder();
                QPlcCaseDaycall qPlcCaseDaycall = QPlcCaseDaycall.plcCaseDaycall;
                builder.and(qPlcCaseDaycall.phone.eq(personalContact.getContValue()));
                builder.and(qPlcCaseDaycall.caseNumber.eq(personalContact.getCaseNumber()));
                builder.and(qPlcCaseDaycall.todayDate.eq(DateUtils.convert2Str(new Date(), DateUtils.YMD)));
                List<PlcCaseDaycall> daycall = IterableUtils.toList(plcCaseDaycallRepository.findAll(builder));
                PlcCaseDaycall plcCaseDaycall = null;
                if (CollectionUtils.isNotEmpty(daycall)) {
                    //当日拨打次数记录表
                    plcCaseDaycall = daycall.get(0);
                    //今日已拨打
                    plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial() + 1);
                    plcCaseDaycall.setUpdatedAt(new Date());
                } else {
                    plcCaseDaycall = new PlcCaseDaycall();
                    //客户号
                    plcCaseDaycall.setCaseNumber(request.getCaseNumber());
                    //今日已拨打
                    plcCaseDaycall.setTodayDial(1);
                    //今日已接通
                    plcCaseDaycall.setTodayAccepted(0);
                    plcCaseDaycall.setCreatedAt(new Date());
                    plcCaseDaycall.setUpdatedAt(new Date());
                    //联系人号码
                    plcCaseDaycall.setPhone(personalContact.getContValue());
                    //当天日期
                    plcCaseDaycall.setTodayDate(DateUtils.convert2Str(new Date(), DateUtils.YMD));
                }
                // 保存
                plcCaseDaycallRepository.save(plcCaseDaycall);
                if ("0".equals(request.getCallResult())) {//接通
                    //今日已接通
                    plcCaseDaycall.setTodayAccepted(plcCaseDaycall.getTodayAccepted() + 1);
                    // 最近接通时间
                    Date latelyAnswerTime = request.getCallAnswerTime();
                    // 更新联系表的接通时间
                    personalContactRepository.updateLatelyContactTimeAndAnswerTime(personalContact.getId(), new Date(), latelyAnswerTime);
                    return;
                }
                // 更新联系表的接通时间
                personalContactRepository.updateLatelyContactTime(personalContact.getId(), personalContact.getLatelyContactTime());
            }
        }
    }

    /**
     * 保存联系人最近联系时间和更新客户信息表催记字段
     *
     * @param hasCallRecord   the has call record
     * @param hasContact      the has contact
     * @param callRecord      the call record
     * @param personalContact the personal contact
     * @param callTime        the call time
     */
    public void saveLatelyContactTimeAndCaseInfo(boolean hasCallRecord, boolean hasContact, PlcCallRecord callRecord, PersonalContact personalContact, Date callTime) {
        if (hasCallRecord && hasContact) {
            //最近联系时间
            if(Objects.isNull(personalContact.getLatelyContactTime()) || (Objects.nonNull(callTime) && callTime.after(personalContact.getLatelyContactTime()))){
                personalContact.setLatelyContactTime(callTime);
                personalContact.setUpdatedAt(new Date());
                //更新联系人信息
                personalContactRepository.save(personalContact);
                //更新客户信息表催记字段
                CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(callRecord.getCaseNumber());
                if (null != byCaseNumber && (byCaseNumber.getLatelyFollowupTime()==null || callTime.after(byCaseNumber.getLatelyFollowupTime()))) {
                    caseInfoRepository.updateFollowupInfo(callRecord.getCaseNumber(), callTime, personalContact.getPhoneCode(), FollowupStatus.YES.name());
                }
            }else {
                log.warn("预测外呼回调caseNumber:{}, 联系人:{}, 外呼时间:{}", callRecord.getCaseNumber(), personalContact.getId(),callTime);
            }
        }
    }

    private CaseFollowupRecord buildCaseFollowupRecord2(PlcCallRecord callRecord, PersonalContact personalContact, ModifyCallRecordRequest request) {
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        //电话流水id
        caseFollowupRecord.setCallId(request.getCallId());
        //创建时间
        caseFollowupRecord.setCreatedAt(new Date());
        //修改时间
        caseFollowupRecord.setUpdatedAt(new Date());
        caseFollowupRecord.setOperatorTime(new Date());
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCallType(2);
        // 设置phoneCode
        if (!StringUtils.equalsAny(request.getCallType(), "2", "6") || StringUtils.isBlank(request.getCallResult())) {
            String phoneCode = getPhoneCodeByCallResult(request.getCallResult());
            caseFollowupRecord.setPhoneCode(phoneCode);
            personalContactRepository.updatePhoneCode(personalContact.getId(), phoneCode);
        }
        caseFollowupRecord.setRelationShip(personalContact.getSocialRelation());
        // 联系人姓名
        caseFollowupRecord.setContName(personalContact.getContName());
        // 联系电话
        caseFollowupRecord.setTargetPhone(personalContact.getContValue());
        // 客户号
        caseFollowupRecord.setCaseNumber(callRecord.getCaseNumber());
        // 操作人id
        caseFollowupRecord.setOperatorId(callRecord.getOperatorId());
        return caseFollowupRecord;
    }

    /**
     * 设置phoneCode
     *
     * @param request            the request
     * @param personalContact    the personal contact
     * @param caseFollowupRecord the case followup record
     */
    public void setPhoneCode(ModifyCallRecordRequest request, PersonalContact personalContact, CaseFollowupRecord caseFollowupRecord) {
        if (!StringUtils.equalsAny(request.getCallType(), "2", "6")||StringUtils.isBlank(request.getCallResult())) {
            String phoneCode = getPhoneCodeByCallResult(request.getCallResult());
            caseFollowupRecord.setPhoneCode(phoneCode);
            personalContact.setPhoneCode(phoneCode);
        }
    }

    /**
     * 根据外呼结果获取电话码
     *
     * @param callResult 外呼结果
     * @return 电话码 string
     */
    public String getPhoneCodeByCallResult(String callResult){
        if(StringUtils.isBlank(callResult)){
            callResult="null";
        }
        return configs.getAresPhoneCode().get(callResult);
    }

    /**
     * Call work phone response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    public ResponseEntity callWorkPhone(WorkPhoneRequest request, UserModel userModel) {
        String userName = userModel.getUserName();
        Optional<MobileAccount> mobileAccountOptional = mobileAccountRepository.findOne(QMobileAccount.mobileAccount1.staffUserName.eq(userName)
                .and(QMobileAccount.mobileAccount1.isDeleted.eq(false)));
        if (!mobileAccountOptional.isPresent()) {
            throw new CjjClientException(1000205, "您的工作手机已经解绑，请联系管理员！");
        }
        MobileAccount mobileAccount = mobileAccountOptional.get();
        int currentSimSlot = WorkPhoneUtils.resolveCurrentSimSlot(mobileAccount.getCurrentSimSlot());
        String currentSimPhone = WorkPhoneUtils.getSimPhoneBySlot(mobileAccount, currentSimSlot);
        if (StringUtils.isBlank(currentSimPhone)) {
            throw new CjjClientException(1000203, "您当前卡槽中未绑定手机号！");
        }
        Optional<PersonalContact> optional;
        PersonalContact personalContact = new PersonalContact();
        String callId = ShortUUID.generateCallId();
        if (!org.springframework.util.StringUtils.isEmpty(request.getId())) {
            optional = personalContactRepository.findById(request.getId());
            if (optional.isPresent()) {
                personalContact = optional.get();
                request.setContPhone(personalContact.getContValue());
            } else {
                personalContact.setContValue(request.getContPhone());
            }
        } else {
            personalContact.setContValue(request.getContPhone());
        }
        // 呼叫辅助逻辑(判断是否能呼)
        if (switchConfigs.getWorkPhoneAssistSwitch() == 1) {
            String message = this.dealCallAssist(callId, request, userModel);
            if (StringUtils.isNotBlank(message)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, message);
            }
        }// 空跑不对返回值做判断
        else if (switchConfigs.getWorkPhoneAssistSwitch() == 2) {
            this.dealCallAssist(callId, request, userModel);
        } else {
            // do nothing
        }
        String caseNumber = request.getCaseNumber();
        String uid = caseInfoRepository.findUidByCaseNumber(caseNumber);
        //调用collectioncore接口
        WorkPhoneFeignClientRequest workPhoneRequest = new WorkPhoneFeignClientRequest();
        workPhoneRequest.setCallId(callId);
        workPhoneRequest.setUid(uid);
        workPhoneRequest.setPhone(personalContact.getContValue());
        workPhoneRequest.setDeviceId(mobileAccount.getDeviceId());
        workPhoneRequest.setSimSlot(currentSimSlot);
        workPhoneRequest.setChannel(CallServiceType.AOCHUANG.getCode());
        log.info("调用collectioncore参数：{}", JSON.toJSON(workPhoneRequest));
        try {
            workPhoneFeignClient.call(workPhoneRequest);
        } catch (Exception e) {
            ExceptionUtil.dealFeignClientExceptionLog(e, "调用collectioncore工作手机接口异常,callId:{}", callId);
            JSONObject msg = JSONObject.parseObject(e.getMessage());
            String errMsg = msg.getString("message");
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "调用工作手机接口异常:"+errMsg);
        }
        //新增电话流水
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId(callId);
        //客户号
        plcCallRecord.setCaseNumber(request.getCaseNumber());
        plcCallRecord.setContId(personalContact.getId());
        plcCallRecord.setContName(personalContact.getContName());
        plcCallRecord.setSocialRelations(personalContact.getSocialRelation());
        //人工ai
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType(personalContact.getContactRelation());
        plcCallRecord.setDnis(personalContact.getContValue());
        //坐席工号
        plcCallRecord.setAgentId(userModel.getAgentId());
        //坐席分机
        plcCallRecord.setAgentExt(userModel.getAgentExt());
        //呼叫类型
        plcCallRecord.setCallType("5");
        //机构ID
        plcCallRecord.setDeptId(userModel.getDeptId());
        plcCallRecord.setDeptName(userModel.getDeptName());
        //操作人id
        plcCallRecord.setOperatorId(userModel.getUserId());
        plcCallRecord.setCreatedAt(new Date());
        plcCallRecord.setUpdatedAt(new Date());
        plcCallRecord.setPhone(personalContact.getContValue());
        plcCallRecord.setTelService(CallServiceType.AOCHUANG.getCode());
        plcCallRecordReposittory.save(plcCallRecord);
        caseFollowupRecordService.wzjFollowup(plcCallRecord);
        //增加当日拨打次数
        List<PlcCaseDaycall> oPlcCaseDaycall = IterableUtils.toList(plcCaseDaycallRepository.findAll(QPlcCaseDaycall.plcCaseDaycall.phone.eq(personalContact.getContValue()).
                and(QPlcCaseDaycall.plcCaseDaycall.caseNumber.eq(request.getCaseNumber()))));
        PlcCaseDaycall plcCaseDaycall;
        if (CollectionUtils.isNotEmpty(oPlcCaseDaycall)) {
            plcCaseDaycall = oPlcCaseDaycall.get(0);
            plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial() + 1);
            plcCaseDaycall.setUpdatedAt(new Date());
        } else {
            plcCaseDaycall = new PlcCaseDaycall();
            plcCaseDaycall.setCaseNumber(request.getCaseNumber());
            plcCaseDaycall.setPhone(personalContact.getContValue());
            plcCaseDaycall.setTodayDate(DateUtils.convert2Str(new Date(), DateUtils.YMD));
            plcCaseDaycall.setTodayDial(1);
            plcCaseDaycall.setTodayAccepted(0);
            plcCaseDaycall.setCreatedAt(new Date());
            plcCaseDaycall.setUpdatedAt(new Date());
        }
        plcCaseDaycallRepository.save(plcCaseDaycall);
        // 处理输入项
        this.dealPhoneEvent(callId, request.getContPhone(), request.getCaseNumber(), "WORKPHONE_EVENT_DIALING");
        return ResponseEntity.ok().body(null);
    }

    private String dealCallAssist(String callId, WorkPhoneRequest request, UserModel userModel) {
        CallAssistBo req = CallAssistBo.builder()
                .bizSerial(callId)
                .phone(request.getContPhone())
                .operator(userModel.getUserName())
                .outBoundScenes(WORK_PHONE.name())
                .caseNumber(request.getCaseNumber())
                .contId(request.getId())
                .circuitType(request.getCircuitType())
                .build();
        List<CallAssistBo> result = callAssistService.callOutFrequencyControl(Collections.singletonList(req),CallServiceType.AOCHUANG.getCode());
        if (CollectionUtils.isEmpty(result)) {
            log.error("呼叫辅助无返回值,request={}", req);
            return ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENC_INTERCEPT_ERROR_MSG;
        }
        CallAssistBo callAssistBo = result.get(0);
        Boolean isAllowCall = callAssistBo.getIsAllowCall();
        if (null == isAllowCall) {
            log.error("呼叫辅助无返回值,request={}", req);
            return ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENC_INTERCEPT_ERROR_MSG;
        }
        if (isAllowCall) {
            return "";
        } else {
            return "呼叫辅助拦截,原因:" + callAssistBo.getRefuseMsg();
        }
    }

    private void dealPhoneEvent(String callId, String phone, String caseNumber, String eventType) {
        PhoneEventReq phoneEventReq = PhoneEventReq.builder()
                .phone(phone)
                .caseNumber(caseNumber)
                .eventType(eventType)
                .bizSerial(callId)
                .build();
        phoneEventService.save(phoneEventReq);
    }


    /**
     * Completion work phone call record.
     *
     * @param callRecordResultMsg the call record result msg
     */
    public void completionWorkPhoneCallRecord(WorkPhoneCallRecordResultMsg callRecordResultMsg) {
        distributedLock.lock(DistributedLockConstant.WORK_PHONE_CALL_RECORD_UPDATE_LOCK + callRecordResultMsg.getExternalCallId());
        try {
            // 更新电话流水
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(callRecordResultMsg.getCallId());
            if (plcCallRecord == null || StringUtils.isNotBlank(plcCallRecord.getCallUuid())) {
                return;
            }
            //更新催记信息
            if(!"已接通".equals(callRecordResultMsg.getRingingResult())){
                CaseFollowupRecord caseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(callRecordResultMsg.getCallId());
                if(caseFollowupRecord!=null){
                    if("网络忙".equals(callRecordResultMsg.getRingingResult())){
                        caseFollowupRecord.setPhoneCode("BUSY");
                    }else{
                        caseFollowupRecord.setPhoneCode("NOAS");
                    }
                    caseFollowupRecord.setUpdatedAt(new Date());
                    caseFollowupRecord.setFollowContent(callRecordResultMsg.getRingingResult());
                    caseFollowupRecord.setOperatorId(0l);
                    caseFollowupRecord.setOperatorRealName("system");
                    caseFollowupRecordRepository.save(caseFollowupRecord);
                }
            }
            if("网络忙".equals(callRecordResultMsg.getRingingResult())){
                plcCallRecord.setRingingResult("14");
                plcCallRecord.setRecordFileUrl("");
                plcCallRecordReposittory.save(plcCallRecord);
                this.savePlcCallRecordExtend(plcCallRecord.getCallId());
                return;
            }
            // 判断电话号码是否一致
            if (!Objects.equals(plcCallRecord.getPhone(), callRecordResultMsg.getDnis())&&!"4".equals(plcCallRecord.getCallType())) {
                log.error("数据异常,工作手机接通回调手机号与呼出手机号不一致,callId={},回调手机号={}", plcCallRecord.getCallId(), callRecordResultMsg.getDnis());
                return;
            }
            BeanUtils.copyProperties(callRecordResultMsg, plcCallRecord);
            plcCallRecord.setCallUuid(callRecordResultMsg.getExternalCallId());
            plcCallRecord.setUpdatedAt(new Date());
            plcCallRecord.setRecordFileUrl("");
            plcCallRecord.setRingingResult("已接通".equals(callRecordResultMsg.getRingingResult()) ? "0" : "1");
            plcCallRecordReposittory.save(plcCallRecord);
            this.savePlcCallRecordExtend(plcCallRecord.getCallId());
            // 接通次数+1
            if (!"已接通".equals(callRecordResultMsg.getRingingResult())) {
                return;
            }
            //排除caseNumber为空的问题
            if(StringUtils.isNotEmpty(plcCallRecord.getCaseNumber())&&StringUtils.isNotEmpty(plcCallRecord.getDnis())){
                BooleanBuilder builder = new BooleanBuilder();
                QPlcCaseDaycall qPlcCaseDaycall = QPlcCaseDaycall.plcCaseDaycall;
                builder.and(qPlcCaseDaycall.phone.eq(callRecordResultMsg.getDnis()));
                builder.and(qPlcCaseDaycall.caseNumber.eq(plcCallRecord.getCaseNumber()));
                List<PlcCaseDaycall> daycall = IterableUtils.toList(plcCaseDaycallRepository.findAll(builder));
                if (CollectionUtils.isEmpty(daycall)) {
                    return;
                }
                PlcCaseDaycall plcCaseDaycall = daycall.get(0);
                plcCaseDaycall.setTodayAccepted(plcCaseDaycall.getTodayAccepted() + 1);
                plcCaseDaycall.setUpdatedAt(new Date());
                plcCaseDaycallRepository.save(plcCaseDaycall);
            }
            // 输入项
            if(!"4".equals(plcCallRecord.getCallType())){
                this.dealPhoneEvent(plcCallRecord.getCallId(), plcCallRecord.getPhone(), plcCallRecord.getCaseNumber(), "WORKPHONE_EVENT_ESTABLISHED");
            }
        } finally {
            distributedLock.unlock(DistributedLockConstant.WORK_PHONE_CALL_RECORD_UPDATE_LOCK + callRecordResultMsg.getExternalCallId());
        }
    }

    /**
     * Query records url json object.
     *
     * @param callIds the call ids
     * @return the json object
     */
    public JSONObject queryRecordsUrl(List<String> callIds){
        List<PlcCallRecord> plcCallRecords = plcCallRecordReposittory.findByCallIdIn(callIds);
        JSONObject jsonObject =new JSONObject();
        if(CollectionUtils.isEmpty(plcCallRecords)){
            jsonObject.put("code","201");
            jsonObject.put("msg","没有此录音");
            return jsonObject;
        }
        List<PlcCallRecord> dataList = plcCallRecords.stream().map(record ->{
            PlcCallRecord plcCallRecord = new PlcCallRecord();
            plcCallRecord.setCallId(record.getCallId());
            plcCallRecord.setRecordFileUrl(record.getRecordFileUrl());
            return plcCallRecord;
        }).collect(Collectors.toList());

        jsonObject.put("code","200");
        jsonObject.put("data",dataList);
        return jsonObject;
    }

    /**
     * Query call record for qi qi call record response.
     *
     * @param callId the call id
     * @return the qi call record response
     */
    public QICallRecordResponse queryCallRecordForQI(String callId) {
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(callId);
        if(plcCallRecord != null ){
            QICallRecordResponse qICallRecordResponse = new QICallRecordResponse();
            BeanUtils.copyProperties(plcCallRecord,qICallRecordResponse);
            Map<String,String> resultMap = null;
            if(CallServiceType.DUYAN.getCode().equals(plcCallRecord.getTelService())){
                resultMap = plcUserAgentInfoRepository.findQiInfoByCallId(callId,plcCallRecord.getCallTime());
            }else if(CallServiceType.HECC.getCode().equals(plcCallRecord.getTelService())){

                resultMap = plcHeccAccountLogRepository.findQiInfoByCallId(callId,plcCallRecord.getCallTime());
            }else{
                resultMap = plcCallRecordReposittory.findQiInfoByCallId(callId,plcCallRecord.getCreatedAt());
            }
            if(resultMap != null ){
                qICallRecordResponse.setAgentName(resultMap.get("agentName"));
                qICallRecordResponse.setUserName(resultMap.get("userName"));
                qICallRecordResponse.setAgentNo(resultMap.get("employeeNumber"));
            }else{
                Optional<User> optional =userRepository.findById(plcCallRecord.getOperatorId());
                if(optional.isPresent()){
                    User user = optional.get();
                    qICallRecordResponse.setAgentName(user.getRealName());
                    qICallRecordResponse.setUserName(user.getUserName());
                    qICallRecordResponse.setAgentNo(user.getEmployeeNumber());

                }
            }
            CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(plcCallRecord.getCaseNumber());
            if(byCaseNumber != null){
                qICallRecordResponse.setUid(byCaseNumber.getUid());
            }
            return qICallRecordResponse;
        }
        return null;
    }

    /**
     * Query uid by phone string.
     *
     * @param phone the phone
     * @return the string
     */
    public String queryUidByPhone(String phone) {
        List<String> aresContactRelation = configs.getAresContactRelation();
        //查询联系人表
        List<PersonalContact> byContValue = personalContactRepository.findByContValue(phone);
        if(!CollectionUtils.isEmpty(byContValue)){
            //判断是否注册号码
            List<PersonalContact> personalContacts = byContValue.stream().filter(s -> aresContactRelation.contains(s.getContactRelation())).collect(Collectors.toList());
            if(!CollectionUtils.isEmpty(personalContacts)){
                String caseNumber = personalContacts.get(0).getCaseNumber();
                CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
                return caseInfo != null ? caseInfo.getUid() : "";
            }
            //联系人表唯一记录
            if(byContValue.size() == 1){
                CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(byContValue.get(0).getCaseNumber());
                return caseInfo != null ? caseInfo.getUid() : "";
            }
            //联系人多条记录
            List<String> caseNumbers = byContValue.stream().map(PersonalContact::getCaseNumber).collect(Collectors.toList());
            List<CaseInfo> byCaseNumberIn = caseInfoRepository.findByCaseNumberIn(caseNumbers);
            if(CollectionUtils.isEmpty(byCaseNumberIn)){
                return "";
            }else{
                List<CaseInfo> collect = byCaseNumberIn.stream().sorted(Comparator.comparing(CaseInfo::getOverdueDays).reversed()).collect(Collectors.toList());
                return collect.get(0).getUid();
            }
        }else{
            //
            Integer callRecordInterval = configs.getCallRecordInterval();
            PlcCallRecord phoneAndInterval = plcCallRecordReposittory.findByPhoneAndInterval(phone, callRecordInterval);
            if(phoneAndInterval != null ){
                CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(phoneAndInterval.getCaseNumber());
                return caseInfo != null ? caseInfo.getUid() : "";
            }else{
                return "";
            }
        }
    }


    /**
     * Update call record oss url.
     *
     * @param workPhoneCallRecordOssUrlMsg the work phone call record oss url msg
     */
    public void updateCallRecordOssUrl(WorkPhoneCallRecordOssUrlMsg workPhoneCallRecordOssUrlMsg) {
        distributedLock.lock(DistributedLockConstant.WORK_PHONE_CALL_RECORD_UPDATE_LOCK + workPhoneCallRecordOssUrlMsg.getCallId());
        try {
            // 更新电话流水
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallUuid(workPhoneCallRecordOssUrlMsg.getCallId());
            if(plcCallRecord!=null&&"workPhone".equals(workPhoneCallRecordOssUrlMsg.getSource())){
                plcCallRecord.setRecordFileUrl(workPhoneCallRecordOssUrlMsg.getOssUrl());
                plcCallRecord.setUpdatedAt(new Date());
                plcCallRecordReposittory.save(plcCallRecord);
            }
        } finally {
            distributedLock.unlock(DistributedLockConstant.WORK_PHONE_CALL_RECORD_UPDATE_LOCK + workPhoneCallRecordOssUrlMsg.getCallId());
        }
    }

    /**
     * Query call record for qi by call push quality msg.
     *
     * @param callId the call id
     * @return the push quality msg
     */
    public PushQualityMsg queryCallRecordForQIByCall(String callId) {
        PushQualityMsg pushQualityMsg =new PushQualityMsg();
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(callId);
        if(plcCallRecord != null ){

            pushQualityMsg.setCallId(plcCallRecord.getCallId());
            pushQualityMsg.setSource(plcCallRecord.getTelService());
            pushQualityMsg.setOssUrl(plcCallRecord.getRecordFileUrl());
            MoreInformation more = new MoreInformation();
            more.setCallTime(plcCallRecord.getCallTime() != null ? plcCallRecord.getCallTime() : plcCallRecord.getCreatedAt());
            if(StringUtils.isNotBlank(plcCallRecord.getTalkLength())){
                more.setTalkLength(TimeUtils.secondsToTime(Integer.valueOf(plcCallRecord.getTalkLength())));
            }
            CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(plcCallRecord.getCaseNumber());
            if(byCaseNumber !=null ){
                if(StringUtils.isNotBlank(byCaseNumber.getUid())){
                    more.setUid(byCaseNumber.getUid());
                }else{
                    more.setUid("unknown999");
                }
            }else{
                more.setUid("unknown999");
            }
            String userNameByAgent = userRepository.findUserNameByAgent(plcCallRecord.getAgentId(), plcCallRecord.getCreatedAt());
            more.setStaffId(userNameByAgent);
            buildCustomerPhone(plcCallRecord.getPhone(), plcCallRecord.getContId(), more);
            // 添加号码类型字段（支持失联修复场景识别）
            if(StringUtils.isNotBlank(plcCallRecord.getPhoneType())){
                more.setPhoneType(plcCallRecord.getPhoneType());
            }
            pushQualityMsg.setMoreInformation(more);
        }
        return pushQualityMsg;
    }

    /**
     * Send mq by record file url call back.
     *
     * @param plcCallRecord the plc call record
     * @param telService    the tel service
     */
    public void sendMqByRecordFileUrlCallBack(PlcCallRecord plcCallRecord,String telService){
        if(Arrays.asList("4","5").contains(plcCallRecord.getCallType())) {
            return;
        }
        User user = userRepository.findById(plcCallRecord.getOperatorId()).get();
        CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(plcCallRecord.getCaseNumber());
        //发送消息到质检
        if(!Arrays.asList("20").contains(plcCallRecord.getCallType())) {
            sendQuality(plcCallRecord,telService,user,byCaseNumber);
        }
        //发送录音录
        if(CallServiceType.GENESYS.getCode().equals(telService)||(CallServiceType.DUYAN.getCode().equals(telService)&&switchConfigs.getAresRecordMessageDuyanSwitch()==1)){
            sendCallRecord(plcCallRecord,telService,user,byCaseNumber);
        }
    }

    /**
     * Send quality.
     *
     * @param plcCallRecord the plc call record
     * @param telService    the tel service
     * @param user          the user
     * @param byCaseNumber  the by case number
     */
    public void sendQuality(PlcCallRecord plcCallRecord,String telService,User user,CaseInfo byCaseNumber){
        PushQualityMsg pushQualityMsg =bulidPushQualityMsg(plcCallRecord);
        pushQualityMsg.setSource(telService);
        pushQualityMsg.setCallType(plcCallRecord.getCallType());
        MoreInformation more = bulidMoreInformation(plcCallRecord,byCaseNumber);
        if(StringUtils.isNotBlank(plcCallRecord.getTalkLength())){
            more.setTalkLength(secondsToTime(Integer.valueOf(plcCallRecord.getTalkLength())));
        }
        more.setStaffId(user.getUserName());

        //先根据callRecordId中的联系人id 查询，如果联系人id为空， 则根据callRecordId中的手机号查询
        Long contId = plcCallRecord.getContId();
        buildCustomerPhone(plcCallRecord.getPhone(), contId, more);

        pushQualityMsg.setMoreInformation(more);
        log.info("发送质检消息，消息内容为:{}", pushQualityMsg);
        eventProducer.send(configs.getRecordingFinishResultEventCode(), (new Date()).getTime(), pushQualityMsg.getCallId(), pushQualityMsg);
    }

    /**
     * Build customer phone.
     *
     * @param defaultPhone the default phone
     * @param contId       the conn id
     * @param more         the more
     */
    public void buildCustomerPhone(String defaultPhone, Long contId, MoreInformation more) {
        // 将联系人Id设置到 MoreInformation 中，供后续策略引擎使用
        more.setContactId(contId);
        // 如果联系人Id不为空，查询联系人实际手机号；否则使用默认手机号
        if (contId != null) {
            Optional<PersonalContact> byId = personalContactRepository.findById(contId);
            if(byId.isPresent()){
                PersonalContact personalContact = byId.get();
                if (StringUtils.isNotBlank(personalContact.getContValue())) {
                    more.setPhone(personalContact.getContValue());
                } else {
                    more.setPhone(defaultPhone);
                }
            }
            return;
        }
        more.setPhone(defaultPhone);
    }

    /**
     * Bulid push quality msg push quality msg.
     *
     * @param plcCallRecord the plc call record
     * @return the push quality msg
     */
    public PushQualityMsg bulidPushQualityMsg(PlcCallRecord plcCallRecord){
        PushQualityMsg pushQualityMsg =new PushQualityMsg();
        pushQualityMsg.setCallId(plcCallRecord.getCallId());
        pushQualityMsg.setOssUrl(plcCallRecord.getRecordFileUrl());
        return pushQualityMsg;
    }

    /**
     * Bulid more information more information.
     *
     * @param plcCallRecord the plc call record
     * @param byCaseNumber  the by case number
     * @return the more information
     */
    public MoreInformation bulidMoreInformation(PlcCallRecord plcCallRecord,CaseInfo byCaseNumber){
        MoreInformation more = new MoreInformation();
        more.setCallTime(plcCallRecord.getCallTime() != null ? plcCallRecord.getCallTime() : plcCallRecord.getCreatedAt());
        if(byCaseNumber !=null ){
            if(StringUtils.isNotBlank(byCaseNumber.getUid())){
                more.setUid(byCaseNumber.getUid());
            }else{
                more.setUid("unknown999");
            }
        }else{
            more.setUid("unknown999");
        }
        // 添加号码类型字段（支持失联修复场景识别）
        if(StringUtils.isNotBlank(plcCallRecord.getPhoneType())){
            more.setPhoneType(plcCallRecord.getPhoneType());
        }
        return more;

    }

    /**
     * Send call record.
     *
     * @param plcCallRecord the plc call record
     * @param telService    the tel service
     * @param user          the user
     * @param byCaseNumber  the by case number
     */
    public void sendCallRecord(PlcCallRecord plcCallRecord,String telService,User user,CaseInfo byCaseNumber){

            PushQualityMsg pushQualityMsg =bulidPushQualityMsg(plcCallRecord);
            pushQualityMsg.setSource(telService.toUpperCase());
            if(CallServiceType.DUYAN.getCode().equals(telService)){
                pushQualityMsg.setBucketName(configs.getDuyanBucketName());
            }else{
                pushQualityMsg.setBucketName(bucketName);
            }
            pushQualityMsg.setJobType("人工");
            pushQualityMsg.setCallType(CallRecordType.findType(plcCallRecord.getCallType()));//暂定
            pushQualityMsg.setTenant("DH");//暂定
            MoreInformation more = bulidMoreInformation(plcCallRecord,byCaseNumber);
            more.setTalkLengthSecond(plcCallRecord.getTalkLength() != null ? plcCallRecord.getTalkLength() : "0");

            if(StringUtils.isNotBlank(user.getUserUid())){
                //如果是委外或plc_user没有user_uid，取plc_user主键id
                more.setUserId(user.getUserUid());
                more.setStaffType("O_SYSTEM");
            }else{
                more.setUserId(String.valueOf(user.getId()));
                more.setStaffType("OUTSOURCING");
            }
            more.setStaffRealName(user.getRealName());
            more.setBeginTime(plcCallRecord.getAnswerTime() != null ? plcCallRecord.getAnswerTime():plcCallRecord.getCreatedAt());
            more.setEndTime(plcCallRecord.getEndTime()!= null ? plcCallRecord.getEndTime():plcCallRecord.getCreatedAt());
            more.setAni(plcCallRecord.getAni());
            more.setDnis(plcCallRecord.getDnis());
            pushQualityMsg.setMoreInformation(more);
            log.info("发送录音库消息，消息内容为:{}", pushQualityMsg);
            rabbitTemplate.convertAndSend(CjjRabbitConstants.RECORD_LIB_EXCHANGE, null, pushQualityMsg);

    }

    private String secondsToTime(int seconds) {
        int h = seconds / 3600;            //小时
        int m = (seconds % 3600) / 60;        //分钟
        int s = (seconds % 3600) % 60;        //秒
        StringBuilder hStr = new StringBuilder();
        StringBuilder mStr = new StringBuilder();
        StringBuilder sStr = new StringBuilder();
        if (h < 10) {
            hStr.append("0");
        }
        hStr.append(h);
        if (m < 10) {
            mStr.append("0");
        }
        mStr.append(m);
        if (s < 10) {
            sStr.append("0");
        }
        sStr.append(s);
        return hStr.append(":").append(mStr).append(":").append(sStr).toString();
    }

    /**
     * 新增通话记录ext
     * @param callId callId
     */
    private void savePlcCallRecordExtend(String callId) {
        //新增通话记录ext
        PlcCallRecordExt plcCallRecordExt = new PlcCallRecordExt();
        plcCallRecordExt.setCallId(callId);
        plcCallRecordExt.setBusinessCode("");
        plcCallRecordExt.setLostCall("");
        plcCallRecordExtendService.savePlcCallRecordExtend(plcCallRecordExt);
    }

    /**
     * 构建未接通通话记录
     *
     * @param request         req
     * @param userModel       user
     * @param personalContact personalContact
     * @return PlcCallRecord
     */
    private PlcCallRecord buildNoAnswerCallRecord(AddCallRecordRequest request, UserModel userModel, PersonalContact personalContact) {
        // 初始化话务
        PlcCallRecord plcCallRecord = this.buildPlcCallRecord(request, userModel, personalContact);
        // 补全未接通通话记录
        plcCallRecord.setCallUuid(request.getCallUUID());
        Date callTime = request.getCallDialTime();
        Date endTime = new Date();
        plcCallRecord.setCallTime(callTime);
        plcCallRecord.setEndTime(endTime);
        plcCallRecord.setRingingResult("-2");
        plcCallRecord.setRingLength(String.valueOf(endTime.getTime() - callTime.getTime()));
        plcCallRecord.setTalkLength(Constants.ZERO);
        plcCallRecord.setPhone(plcCallRecord.getAni());
        return plcCallRecord;
    }

}

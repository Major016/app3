package cn.fintecher.fplms.service.service;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.callcentercdrserver.feignclient.CallcentercdrserverFeignClient;
import cn.caijiajia.cdr.dto.resp.CommonResponse;
import cn.caijiajia.cdr.dto.resp.audio.AudioRecordQueryResponse;
import cn.caijiajia.cdr.dto.resp.record.CallRecordBo;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.HeccCallAudioReturnBo;
import cn.fintecher.fplms.common.bo.HeccCallResultReturnBo;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.enums.FollowupStatus;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.RedisKeyConstant;
import cn.fintecher.fplms.service.converter.HeccCallAudioReturnConverter;
import cn.fintecher.fplms.service.converter.HeccCallResultReturnConverter;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.job.sendmessage.MoreInformation;
import cn.fintecher.fplms.service.job.sendmessage.PushQualityMsg;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.common.enums.CallTypeEnum.*;

/**
 * 自研呼叫中心数据服务类
 *
 * @ClassName HeccCallDataService
 * @Author liuyafei
 * @Date 2025 /7/7 19:51
 * @Version 1.0
 */
@Slf4j
@Service
public class HeccCallDataService {

    @Autowired
    private RedisManager redisManager;
    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Autowired
    private Configs configs;

    @Autowired
    private CallcentercdrserverFeignClient callcentercdrserverFeignClient;

    @Autowired
    private HeccCallResultReturnConverter heccCallResultReturnConverter;
    @Autowired
    private HeccCallAudioReturnConverter heccCallAudioReturnConverter;
    @Resource
    private EventProducer eventProducer;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private PlcMultiCallStatusRepository plcMultiCallStatusRepository;
    @Autowired
    private PlcCallRecordExtendService plcCallRecordExtendService;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private PlcCaseDaycallRepository plcCaseDaycallRepository;
    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private PlcHeccRecordReposittory plcHeccRecordReposittory;
    @Resource(name = "phoneCircuitCountTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private PhoneCircuitService phoneCircuitService;

    @Autowired
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;

    @Autowired
    private InfoconverterFeignClient infoconverterFeignClient;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private CaseFollowupRecordService caseFollowupRecordService;

    @Resource
    private CallRecordService callRecordService;
    @Autowired
    private PlcLostContactVirtualIdRepository plcLostContactVirtualIdRepository;
    private final static String[] NEED_COMPUTE_CALL_TYPE = {OUTBOUND.getCode(), MANUAL_OUTBOUND.getCode(), MULTI_OUTBOUND.getCode()};

    /**
     * 拉取录音数据
     *
     * @param externalData the external data
     */
    public void pullCallRecord(String externalData){
        if (StringUtils.isNotBlank(externalData)) {
            log.info("手动指定需要拉取的话务数据[{}]", externalData);
            List<String> callUuids = JSON.parseArray(externalData, String.class);
            dealRecordResponse(callUuids);
        } else {
            String key = Constants.HECC_CALL_REDIS + "record-max-id";
            String oldMaxId = String.valueOf(redisManager.getValueFromRedis(key));
            if (StringUtils.isBlank(oldMaxId) || "null".equals(oldMaxId)) {
                oldMaxId = "0";
            }
            Integer findNum = configs.getCallRecordInfoNumber();
            Integer callUuidRecordDay = configs.getCallUuidRecordDay();

            List<PlcCallRecord> callRecords = plcCallRecordReposittory.plcRecordsByHecc(Long.parseLong(oldMaxId),findNum,callUuidRecordDay);
            if (CollectionUtils.isEmpty(callRecords)) {
                log.info("当前无符合条件的回调信息需要拉取录音地址");
                return;
            }
            if (callRecords.size() < findNum) {
                redisManager.setToRedis(key, "0", 1, TimeUnit.DAYS);
            } else {
                Long maxId = callRecords.stream().map(PlcCallRecord::getId).max(Long::compareTo).get();
                redisManager.setToRedis(key, String.valueOf(maxId), 1, TimeUnit.DAYS);
            }
            List<String> callUuids = callRecords.stream().map(PlcCallRecord::getConnId).collect(Collectors.toList());
            dealRecordResponse(callUuids);
        }
    }

    /**
     * 处理话务数据
     *
     * @param callUuids the call uuids
     */
    public void dealRecordResponse(List<String> callUuids){
        for (String callUuid : callUuids) {
            try{
                CommonResponse<CallRecordBo> callRecordQueryResponse = callcentercdrserverFeignClient.callRecordBoByCallUuid(callUuid);
                if(callRecordQueryResponse.getCode()==10000&&callRecordQueryResponse.getData()!=null){
                    saveCallResultReturn(heccCallResultReturnConverter.callRecordQueryResponse2ResultBo(callRecordQueryResponse.getData()));
                }
            }catch (Exception e){
                log.warn("获取录音数据失败:{}",callUuid,e);
            }

        }
    }

    /**
     * 处理录音数据
     *
     * @param callUuids the call uuids
     */
    public void dealAudioResponse(List<String> callUuids){
        for (String callUuid : callUuids) {
            try{
                CommonResponse<AudioRecordQueryResponse> audioRecordQueryResponse = callcentercdrserverFeignClient.audioRecordDetailByCallUuid(callUuid);
                if(audioRecordQueryResponse.getCode()==10000&&audioRecordQueryResponse.getData()!=null){
                    saveCallAudioReturn(heccCallAudioReturnConverter.audioRecordQueryResponse2ResultBo(audioRecordQueryResponse.getData()));
                }
            }catch (Exception e){
                log.warn("获取录音数据失败:{}",callUuid,e);
            }

        }
     }


    /**
     * 拉取录音数据
     *
     * @param externalData the external data
     */
    public void pullCallAudio(String externalData){
        if(StringUtils.isNotBlank(externalData)){
            log.info("手动指定需要拉取的录音数据[{}]", externalData);
            List<String> callUuids = JSON.parseArray(externalData, String.class);
            dealAudioResponse(callUuids);
        }else {
            String key = Constants.HECC_CALL_REDIS + "audio-max-id";
            String oldMaxId = String.valueOf(redisManager.getValueFromRedis(key));
            if (StringUtils.isBlank(oldMaxId) || "null".equals(oldMaxId)) {
                oldMaxId = "0";
            }
            Integer findNum = configs.getCallRecordFileNumber();;
            Integer historyCallRecordDay = configs.getHistoryCallRecordDay();

            List<PlcCallRecord> plcCallRecords = plcCallRecordReposittory.plcAudiosByHecc(findNum, historyCallRecordDay, Long.parseLong(oldMaxId));;
            if (CollectionUtils.isEmpty(plcCallRecords)) {
                log.info("当前无符合条件的回调信息需要拉取录音地址");
                return;
            }
            if (plcCallRecords.size() < findNum) {
                redisManager.setToRedis(key, "0", 1, TimeUnit.DAYS);
            } else {
                Long maxId = plcCallRecords.stream().map(PlcCallRecord::getId).max(Long::compareTo).get();
                redisManager.setToRedis(key, String.valueOf(maxId), 1, TimeUnit.DAYS);
            }

            List<String> callUuids = plcCallRecords.stream().map(PlcCallRecord::getCallUuid).collect(Collectors.toList());
            dealAudioResponse(callUuids);
        }
    }

    /**
     * 保存话务结果
     *
     * @param heccCallResultReturnBo the hecc call result return bo
     */
    public void saveCallResultDefault(HeccCallResultReturnBo heccCallResultReturnBo){
        if(1==heccCallResultReturnBo.getCallType()){
            PlcCallRecord plcCallRecord = new PlcCallRecord();
            plcCallRecord.setCallId(heccCallResultReturnBo.getBizSerial());
            plcCallRecord.setConnId(heccCallResultReturnBo.getCallUuid());
            plcCallRecord.setCallType("3");
            if(StringUtils.isBlank(heccCallResultReturnBo.getBizSerial())){
                return;
            }
            JSONObject userData = JSON.parseObject(heccCallResultReturnBo.getUserData());
            Long contId=null;
            if(userData!=null){
                contId = userData.getLong("contId");
                plcCallRecord.setCaseNumber(userData.getString("caseNumber"));
            }
            if(contId!=null&&contId!=0){
                PersonalContact personalContact = personalContactRepository.findFirstOwnerById(contId);
                if(personalContact!=null){
                    plcCallRecord.setContName(personalContact.getContName());
                    plcCallRecord.setSocialRelations(personalContact.getSocialRelation());
                    plcCallRecord.setPhoneType(personalContact.getContactRelation());
                }
            }else{
                plcCallRecord.setCallType("7");
            }
            plcCallRecord.setCreatedAt(heccCallResultReturnBo.getStartStamp());
            plcCallRecord.setCallTime(heccCallResultReturnBo.getStartStamp());
            plcCallRecord.setAgentExt(heccCallResultReturnBo.getCallerNumber());


            plcCallRecord.setContId(contId);
            String dnis = infoconverterFeignClient.getRealMobile(heccCallResultReturnBo.getDestinationNumber());
            plcCallRecord.setDnis(dnis);
            plcCallRecord.setAni(heccCallResultReturnBo.getCallerNumber());
            plcCallRecord.setPhone(dnis);

            PlcHeccAccountLog plcHeccAccountLog = plcHeccAccountLogRepository.findByAgentExt(heccCallResultReturnBo.getCallerNumber());
            if(plcHeccAccountLog!=null){
                plcCallRecord.setAgentExt(plcHeccAccountLog.getAgentExt());
                plcCallRecord.setAgentId(plcHeccAccountLog.getAgentId());
                plcCallRecord.setOperatorId(plcHeccAccountLog.getUserId());
            }
            plcCallRecord.setCallMode("0");

            if(plcCallRecord.getOperatorId()!=null){
                Optional<User> optional = userRepository.findById(plcCallRecord.getOperatorId());
                if(optional.isPresent()){
                    User user = optional.get();
                    plcCallRecord.setDeptName(user.getDepartment().getDeptName());
                    plcCallRecord.setDeptId(user.getDepartment().getId());
                }
            }

            //校验
            if(StringUtils.isBlank(plcCallRecord.getConnId())||StringUtils.isBlank(plcCallRecord.getAgentId())||
                    StringUtils.isBlank(plcCallRecord.getCallType())||plcCallRecord.getOperatorId()==null){
                log.info("callinfo校验为空:{}",plcCallRecord);
                return;
            }
            plcCallRecord.setTelService(CallServiceType.HECC.getCode());
            plcCallRecordReposittory.save(plcCallRecord);
            caseFollowupRecordService.wzjFollowup(plcCallRecord);
            log.info("callinfo补偿成功,callType=1,agentId={},userId-{}", plcCallRecord.getAgentId(), plcCallRecord.getOperatorId());
        }else if(2==heccCallResultReturnBo.getCallType()||6==heccCallResultReturnBo.getCallType()||8==heccCallResultReturnBo.getCallType()){
            PlcCallRecord plcCallRecord = new PlcCallRecord();
            //呼叫中心的callUuid
            plcCallRecord.setCallId(heccCallResultReturnBo.getBizSerial());
            plcCallRecord.setConnId(heccCallResultReturnBo.getCallUuid());
            if(2==heccCallResultReturnBo.getCallType()){
                plcCallRecord.setCallType("2");
            }else if(6==heccCallResultReturnBo.getCallType()){
                plcCallRecord.setCallType("6");
            }else if(8==heccCallResultReturnBo.getCallType()){
                plcCallRecord.setCallType("20");
            }

            JSONObject userData = JSON.parseObject(heccCallResultReturnBo.getUserData());
            //根据手机号查询
            if(userData!=null){
                plcCallRecord.setCaseNumber(userData.getString("caseNumber"));
            }
            if(StringUtils.isNotBlank(plcCallRecord.getCaseNumber())){

                List<PersonalContact> personalContacts = personalContactRepository.findByCaseNumberAndContValue(plcCallRecord.getCaseNumber(),heccCallResultReturnBo.getCallerNumber());
                if(CollectionUtils.isNotEmpty(personalContacts)){
                    plcCallRecord.setContName(personalContacts.get(0).getContName());
                    plcCallRecord.setSocialRelations(personalContacts.get(0).getSocialRelation());
                    plcCallRecord.setPhoneType(personalContacts.get(0).getContactRelation());
                    plcCallRecord.setContId(personalContacts.get(0).getId());
                }
            }
            plcCallRecord.setCreatedAt(heccCallResultReturnBo.getStartStamp());
            plcCallRecord.setCallTime(heccCallResultReturnBo.getStartStamp());
            plcCallRecord.setAgentExt(heccCallResultReturnBo.getDestinationNumber());


            plcCallRecord.setDnis(heccCallResultReturnBo.getDestinationNumber());
            plcCallRecord.setAni(heccCallResultReturnBo.getCallerNumber());
            plcCallRecord.setPhone(plcCallRecord.getAni());

            PlcHeccAccountLog plcHeccAccountLog = plcHeccAccountLogRepository.findByAgentExt(heccCallResultReturnBo.getDestinationNumber());
            if(plcHeccAccountLog!=null){
                plcCallRecord.setAgentExt(plcHeccAccountLog.getAgentExt());
                plcCallRecord.setAgentId(plcHeccAccountLog.getAgentId());
                plcCallRecord.setOperatorId(plcHeccAccountLog.getUserId());
            }
            plcCallRecord.setCallMode("0");

            if(plcCallRecord.getOperatorId()!=null){
                Optional<User> optional = userRepository.findById(plcCallRecord.getOperatorId());
                if(optional.isPresent()){
                    User user = optional.get();
                    plcCallRecord.setDeptName(user.getDepartment().getDeptName());
                    plcCallRecord.setDeptId(user.getDepartment().getId());
                }
            }

            //校验
            if(StringUtils.isBlank(plcCallRecord.getConnId())||StringUtils.isBlank(plcCallRecord.getAgentId())||
                    StringUtils.isBlank(plcCallRecord.getCallType())||plcCallRecord.getOperatorId()==null){
                log.info("callinfo校验为空:{}",plcCallRecord);
                return;
            }
            plcCallRecord.setTelService(CallServiceType.HECC.getCode());
            plcCallRecordReposittory.save(plcCallRecord);

            if("20".equals(plcCallRecord.getCallType())){
                //下催记
                CaseFollowupRecord caseFollowupRecord=new CaseFollowupRecord();
                caseFollowupRecord.setCaseNumber(plcCallRecord.getCaseNumber());
                caseFollowupRecord.setContName(plcCallRecord.getContName());
                caseFollowupRecord.setCallId(plcCallRecord.getCallId());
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
            log.info("callinfo补偿成功,callType={},agentId={},userId-{}", plcCallRecord.getCallType(), plcCallRecord.getAgentId(), plcCallRecord.getOperatorId());
        }else if(5==heccCallResultReturnBo.getCallType()){
            PlcCallRecord plcCallRecord = new PlcCallRecord();
            //从一键多呼中获取信息
            PlcMultiCallStatus plcMultiCallStatus = plcMultiCallStatusRepository.findByCallId(heccCallResultReturnBo.getBizSerial());
            if(plcMultiCallStatus==null){
                return;
            }
            //一键外呼会有多个calUUid
            PlcCallRecord historyCallRecord = plcCallRecordReposittory.findByCallId(plcMultiCallStatus.getCallId());
            if(historyCallRecord!=null){
                return;
            }
            plcCallRecord.setCallId(heccCallResultReturnBo.getBizSerial());
            plcCallRecord.setConnId(heccCallResultReturnBo.getCallUuid());
            plcCallRecord.setCallType("8");
            plcCallRecord.setOperatorId(plcMultiCallStatus.getCreatedId());
            if(StringUtils.isBlank(heccCallResultReturnBo.getBizSerial())){
                return;
            }
            Long contId=plcMultiCallStatus.getContId();

            plcCallRecord.setCaseNumber(plcMultiCallStatus.getCaseNumber());

            PersonalContact personalContact = personalContactRepository.findFirstOwnerById(contId);
            if(personalContact!=null){
                plcCallRecord.setContName(personalContact.getContName());
                plcCallRecord.setSocialRelations(personalContact.getSocialRelation());
                plcCallRecord.setPhoneType(personalContact.getContactRelation());
            }

            plcCallRecord.setCreatedAt(heccCallResultReturnBo.getStartStamp());
            plcCallRecord.setCallTime(heccCallResultReturnBo.getStartStamp());
            plcCallRecord.setAgentExt(heccCallResultReturnBo.getCallerNumber());


            plcCallRecord.setContId(contId);

            plcCallRecord.setDnis(heccCallResultReturnBo.getDestinationNumber());
            plcCallRecord.setAni(plcMultiCallStatus.getContValue());
            plcCallRecord.setPhone(plcCallRecord.getAni());

            PlcHeccAccountLog plcHeccAccountLog = plcHeccAccountLogRepository.findByAgentExt(heccCallResultReturnBo.getCallerNumber());
            if(plcHeccAccountLog!=null){
                plcCallRecord.setAgentExt(plcHeccAccountLog.getAgentExt());
                plcCallRecord.setAgentId(plcHeccAccountLog.getAgentId());
                plcCallRecord.setOperatorId(plcHeccAccountLog.getUserId());
            }
            plcCallRecord.setCallMode("0");

            if(plcCallRecord.getOperatorId()!=null){
                Optional<User> optional = userRepository.findById(plcCallRecord.getOperatorId());
                if(optional.isPresent()){
                    User user = optional.get();
                    plcCallRecord.setDeptName(user.getDepartment().getDeptName());
                    plcCallRecord.setDeptId(user.getDepartment().getId());
                }
            }

            //校验
            if(StringUtils.isBlank(plcCallRecord.getConnId())||StringUtils.isBlank(plcCallRecord.getAgentId())||
                    StringUtils.isBlank(plcCallRecord.getCallType())||plcCallRecord.getOperatorId()==null){
                log.info("callinfo校验为空:{}",plcCallRecord);
                return;
            }
            plcCallRecord.setTelService(CallServiceType.HECC.getCode());
            plcCallRecordReposittory.save(plcCallRecord);
            caseFollowupRecordService.wzjFollowup(plcCallRecord);
            log.info("callinfo补偿成功,callType=5,agentId={},userId-{}", plcCallRecord.getAgentId(), plcCallRecord.getOperatorId());
        }else if(4==heccCallResultReturnBo.getCallType()){

            if(0!=heccCallResultReturnBo.getCallResult()){
                return;
            }

            PlcCallRecord plcCallRecord = new PlcCallRecord();
            //呼叫中心的callUuid
            plcCallRecord.setCallId(heccCallResultReturnBo.getBizSerial());
            plcCallRecord.setConnId(heccCallResultReturnBo.getCallUuid());

            plcCallRecord.setCallType("11");


            JSONObject userData = JSON.parseObject(heccCallResultReturnBo.getUserData());
            //根据手机号查询
            if(userData!=null){
                plcCallRecord.setCaseNumber(userData.getString("X-JT-caseNumber"));
            }
            if(StringUtils.isNotBlank(plcCallRecord.getCaseNumber())){

                List<PersonalContact> personalContacts = personalContactRepository.findByCaseNumberAndContValue(plcCallRecord.getCaseNumber(),heccCallResultReturnBo.getCallerNumber());
                if(CollectionUtils.isNotEmpty(personalContacts)){
                    plcCallRecord.setContName(personalContacts.get(0).getContName());
                    plcCallRecord.setSocialRelations(personalContacts.get(0).getSocialRelation());
                    plcCallRecord.setPhoneType(personalContacts.get(0).getContactRelation());
                    plcCallRecord.setContId(personalContacts.get(0).getId());
                }
            }
            plcCallRecord.setCreatedAt(heccCallResultReturnBo.getStartStamp());
            plcCallRecord.setCallTime(heccCallResultReturnBo.getStartStamp());
            plcCallRecord.setAgentExt(heccCallResultReturnBo.getDestinationNumber());


            plcCallRecord.setDnis(heccCallResultReturnBo.getDestinationNumber());
            plcCallRecord.setAni(heccCallResultReturnBo.getCallerNumber());
            plcCallRecord.setPhone(plcCallRecord.getAni());

            PlcHeccAccountLog plcHeccAccountLog = plcHeccAccountLogRepository.findByAgentExt(heccCallResultReturnBo.getDestinationNumber());
            if(plcHeccAccountLog!=null){
                plcCallRecord.setAgentExt(plcHeccAccountLog.getAgentExt());
                plcCallRecord.setAgentId(plcHeccAccountLog.getAgentId());
                plcCallRecord.setOperatorId(plcHeccAccountLog.getUserId());
            }
            plcCallRecord.setCallMode("0");

            if(plcCallRecord.getOperatorId()!=null){
                Optional<User> optional = userRepository.findById(plcCallRecord.getOperatorId());
                if(optional.isPresent()){
                    User user = optional.get();
                    plcCallRecord.setDeptName(user.getDepartment().getDeptName());
                    plcCallRecord.setDeptId(user.getDepartment().getId());
                }
            }

            //校验
            if(StringUtils.isBlank(plcCallRecord.getConnId())||StringUtils.isBlank(plcCallRecord.getAgentId())||
                    StringUtils.isBlank(plcCallRecord.getCallType())||plcCallRecord.getOperatorId()==null){
                log.info("callinfo校验为空:{}",plcCallRecord);
                return;
            }
            plcCallRecord.setTelService(CallServiceType.HECC.getCode());

            plcCallRecordReposittory.save(plcCallRecord);
            caseFollowupRecordService.wzjFollowup(plcCallRecord);
            log.info("callinfo补偿成功,callType=4,agentId={},userId-{}", plcCallRecord.getAgentId(), plcCallRecord.getOperatorId());
        }

    }

    /**
     * 处理话务数据
     * @param heccCallResultReturnBo 处理参数体
     */
    public void saveCallResultReturn(HeccCallResultReturnBo heccCallResultReturnBo){
        String key = DistributedLockConstant.ARES_SEND_QUALITY_LOCK+heccCallResultReturnBo.getCallUuid();
        distributedLock.lock(key);
        PlcCallRecord plcCallRecord = null;
        try{
            plcCallRecord = plcCallRecordReposittory.findByConnId(heccCallResultReturnBo.getCallUuid());
            if(plcCallRecord==null){
                log.info("无此通话记录，callUuid[{}]",heccCallResultReturnBo.getCallUuid());
                try{
                    //事件丢失需要进行兜底
                    saveCallResultDefault(heccCallResultReturnBo);
                }catch (Exception e){
                    log.warn("saveCallResultDefault error",e.getCause());
                }

                return;
            }
            //先判断一键外呼 更新一键外呼的信息
            if("8".equals(plcCallRecord.getCallType())){
                PlcMultiCallStatus plcMultiCallStatus = plcMultiCallStatusRepository.findByCallId(plcCallRecord.getCallId());
                if(plcMultiCallStatus!=null) {
                    log.info("更新任务状态3-1:batchNum={},callStatus={},codeStatus={}", plcMultiCallStatus.getBatchNum(),plcMultiCallStatus.getCallStatus(),plcMultiCallStatus.getCodeStatus());
                    plcCallRecord.setContId(plcMultiCallStatus.getContId());
                    if(StringUtils.isNotBlank(heccCallResultReturnBo.getLossCall())&& Objects.equals(heccCallResultReturnBo.getLossCall(),"1")){
                        plcMultiCallStatus.setCallStatus("4");
                    }else if(heccCallResultReturnBo.getCallResult()!=null&&heccCallResultReturnBo.getCallResult()==0){
                        plcMultiCallStatus.setCallStatus("5");
                        if(heccCallResultReturnBo.getBillsec()!=null){
                            plcMultiCallStatus.setTalkTime(Long.parseLong(heccCallResultReturnBo.getBillsec()+""));
                        }
                    }else if(heccCallResultReturnBo.getCallResult()!=null&& !Objects.equals(heccCallResultReturnBo.getCallResult(),0)){
                        plcMultiCallStatus.setCallStatus("3");
                    }
                    plcMultiCallStatus.setUpdatedAt(new Date());
                    plcMultiCallStatusRepository.updateCallStatusByMsgIn(plcMultiCallStatus.getId(),plcMultiCallStatus.getCallStatus(),plcMultiCallStatus.getTalkTime());
                    log.info("更新任务状态3:batchNum={},callStatus={},codeStatus={}", plcMultiCallStatus.getBatchNum(),plcMultiCallStatus.getCallStatus(),plcMultiCallStatus.getCodeStatus());
                }

            }
            //写入PlcCallRecordExt表
            if(StringUtils.isNotBlank(heccCallResultReturnBo.getBusinessCode())||StringUtils.isNotBlank(heccCallResultReturnBo.getLossCall())){
                try{
                    PlcCallRecordExt plcCallRecordExt = new PlcCallRecordExt();
                    plcCallRecordExt.setCallId(plcCallRecord.getCallId());
                    plcCallRecordExt.setLostCall(heccCallResultReturnBo.getLossCall());
                    plcCallRecordExt.setBusinessCode(heccCallResultReturnBo.getBusinessCode());
                    plcCallRecordExtendService.savePlcCallRecordExtend(plcCallRecordExt);
                }catch (Exception e){
                    log.warn("plcCallRecordExtendRepository:{}",heccCallResultReturnBo,e);
                }
            }

            //话务信息补全
            //设置callUuid
            plcCallRecord.setCallUuid(heccCallResultReturnBo.getCallUuid());
            //拨打时间
            plcCallRecord.setCallTime(heccCallResultReturnBo.getStartStamp());
            //应答时间
            plcCallRecord.setAnswerTime(heccCallResultReturnBo.getAnswerStamp());
            //结束时间
            plcCallRecord.setEndTime(heccCallResultReturnBo.getEndStamp());
            //振铃时长
            String ringingTime = heccCallResultReturnBo.getDuration()+"";
            //通话时长
            plcCallRecord.setTalkLength(heccCallResultReturnBo.getBillsec()+"");
            if(0==heccCallResultReturnBo.getCallResult()){
                ringingTime = DateUtil.between(heccCallResultReturnBo.getStartStamp(),heccCallResultReturnBo.getAnswerStamp(), DateUnit.SECOND)+"";
            }else{
                plcCallRecord.setTalkLength("0");
            }
            plcCallRecord.setRingLength(ringingTime);


            //设置线路前缀
            plcCallRecord.setPhoneCircuitPrefix(heccCallResultReturnBo.getPhoneCircuitPrefix());
            //设置手机号
            if(StringUtils.equalsAny(plcCallRecord.getCallType(), "3", "7")){
                plcCallRecord.setPhone(plcCallRecord.getDnis());
                plcCallRecord.setAni(heccCallResultReturnBo.getCallerNumber());
            }else if(StringUtils.equalsAny(plcCallRecord.getCallType(), "2","11", "6")){
                plcCallRecord.setPhone(heccCallResultReturnBo.getCallerNumber());
                plcCallRecord.setAni(heccCallResultReturnBo.getCallerNumber());
                plcCallRecord.setDnis(heccCallResultReturnBo.getDestinationNumber());
            }else if(StringUtils.equalsAny(plcCallRecord.getCallType(), "8")){
                plcCallRecord.setPhone(heccCallResultReturnBo.getDestinationNumber());
                plcCallRecord.setAni(heccCallResultReturnBo.getCallerNumber());
                plcCallRecord.setDnis(heccCallResultReturnBo.getDestinationNumber());
            }else if(StringUtils.equalsAny(plcCallRecord.getCallType(), "20")){
                plcCallRecord.setAni(heccCallResultReturnBo.getCallerNumber());
                plcCallRecord.setDnis(heccCallResultReturnBo.getDestinationNumber());
            }

            //设置振铃结果
            if (null == heccCallResultReturnBo.getCallResult()) {
                plcCallRecord.setRingingResult("-2");
            } else {
                plcCallRecord.setRingingResult(heccCallResultReturnBo.getCallResult()+"");
            }
            // 更新电话流水记录
            plcCallRecordReposittory.save(plcCallRecord);
            //推送质检
            sendQuality(plcCallRecord);
        }finally {
            distributedLock.unlock(key);
        }


        //获取联系人
        PersonalContact personalContact = null;
        if(plcCallRecord.getContId()!=null&&plcCallRecord.getContId()!=0){
            PersonalContact personalContactOptional = personalContactRepository.findFirstOwnerById(plcCallRecord.getContId());
            if(personalContactOptional!=null) {
                personalContact = personalContactOptional;
            }
        }

        //呼出
        if(StringUtils.equalsAny(plcCallRecord.getCallType(), "3", "7")){
            delaOutBoundCall(heccCallResultReturnBo,plcCallRecord,personalContact);
        }else if(StringUtils.equalsAny(plcCallRecord.getCallType(), "2","11", "6","20")){
            dealInBoundCall(heccCallResultReturnBo,plcCallRecord,personalContact);

        }else if(StringUtils.equalsAny(plcCallRecord.getCallType(), "8")){
            dealMultiCall(heccCallResultReturnBo,plcCallRecord,personalContact);

        }


    }

    /**
     * Deal multi call.
     *
     * @param heccCallResultReturnBo the hecc call result return bo
     * @param plcCallRecord          the plc call record
     * @param personalContact        the personal contact
     */
    public void dealMultiCall(HeccCallResultReturnBo heccCallResultReturnBo,PlcCallRecord plcCallRecord,PersonalContact personalContact){
        //保存挂断方
        if(StringUtils.isNotBlank(heccCallResultReturnBo.getHangUpBy())){
            PlcHeccRecord plcHeccRecord = new PlcHeccRecord();
            plcHeccRecord.setCallId(plcCallRecord.getCallId());
            if("caller".equals(heccCallResultReturnBo.getHangUpBy())){
                plcHeccRecord.setHangUp("LOCAL");
            }else{
                plcHeccRecord.setHangUp("REMOTE");
            }
            plcHeccRecordReposittory.save(plcHeccRecord);
        }

        List<PlcCaseDaycall> daycalls = plcCaseDaycallRepository.findByCaseNumberAndPhoneAndTodayDateEquals(plcCallRecord.getCaseNumber(), plcCallRecord.getDnis(), DateUtils.convert2Str(new Date(), DateUtils.YMD));
        PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        if (CollectionUtils.isNotEmpty(daycalls)) {
            plcCaseDaycall = daycalls.get(0);
            plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial()+1);
        } else {
            plcCaseDaycall.setCaseNumber(plcCallRecord.getCaseNumber());
            plcCaseDaycall.setPhone(plcCallRecord.getDnis());
            plcCaseDaycall.setTodayDate(DateUtils.convert2Str(new Date(), DateUtils.YMD));
            plcCaseDaycall.setCreatedAt(new Date());
            plcCaseDaycall.setUpdatedAt(new Date());
            plcCaseDaycall.setTodayDial(1);
            plcCaseDaycall.setTodayAccepted(0);
        }
        //接通记录已接信息
        if(0 == heccCallResultReturnBo.getCallResult()){
            plcCaseDaycall.setTodayAccepted(plcCaseDaycall.getTodayAccepted() + 1);
        }
        plcCaseDaycallRepository.save(plcCaseDaycall);


        //初始化催记记录
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        String phoneCode = getPhoneCodeByCallResult(heccCallResultReturnBo.getCallResult() + "");
        caseFollowupRecord.setPhoneCode(phoneCode);
        if (personalContact!=null) {
            // 设置phoneCode
            if (StringUtils.isNotBlank(phoneCode)) {
                personalContactRepository.updatePhoneCode(personalContact.getId(), phoneCode);
            }
            if (0 == heccCallResultReturnBo.getCallResult()) {
                // 更新联系表的接通时间
                personalContactRepository.updateLatelyContactTimeAndAnswerTime(personalContact.getId(), new Date(), heccCallResultReturnBo.getAnswerStamp());
            } else {
                //未接听自动下催记-有联系人ID
                //电话流水id
                caseFollowupRecord.setCallId(plcCallRecord.getCallId());
                //创建时间
                caseFollowupRecord.setCreatedAt(new Date());
                //修改时间
                caseFollowupRecord.setUpdatedAt(new Date());
                caseFollowupRecord.setOperatorTime(new Date());
                caseFollowupRecord.setOperatorRealName("system");
                caseFollowupRecord.setCallType(0);
                // 操作人id
                caseFollowupRecord.setOperatorId(0L);
                caseFollowupRecord.setRelationShip(personalContact.getSocialRelation());
                // 联系人姓名
                caseFollowupRecord.setContName(personalContact.getContName());
                // 联系电话
                caseFollowupRecord.setTargetPhone(personalContact.getContValue());
                // 客户号
                caseFollowupRecord.setCaseNumber(personalContact.getCaseNumber());
                //更新客户信息表催记字段
                if(StringUtils.isNotBlank(plcCallRecord.getCaseNumber())&&StringUtils.isNotBlank(phoneCode)){
                    caseInfoRepository.updateFollowupInfo(plcCallRecord.getCaseNumber(), new Date(), phoneCode, FollowupStatus.YES.name());
                }
                CaseFollowupRecord updateCaseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
                if(updateCaseFollowupRecord!=null){
                    updateCaseFollowupRecord.setPhoneCode(phoneCode);
                    updateCaseFollowupRecord.setOperatorId(0l);
                    updateCaseFollowupRecord.setOperatorRealName("system");
                    caseFollowupRecordRepository.save(updateCaseFollowupRecord);
                }
            }

        }else{
            //联系人为空
            if (0 != heccCallResultReturnBo.getCallResult()){
                CaseFollowupRecord updateCaseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
                if(updateCaseFollowupRecord!=null){
                    updateCaseFollowupRecord.setPhoneCode(phoneCode);
                    updateCaseFollowupRecord.setOperatorId(0l);
                    updateCaseFollowupRecord.setOperatorRealName("system");
                    caseFollowupRecordRepository.save(updateCaseFollowupRecord);
                }
            }
        }
        // 异步往redis写线路使用次数等
        threadPoolTaskExecutor.execute(() -> circuitCount(plcCallRecord));
    }

    /**
     * Deal in bound call.
     *
     * @param heccCallResultReturnBo the hecc call result return bo
     * @param plcCallRecord          the plc call record
     * @param personalContact        the personal contact
     */
    public void dealInBoundCall(HeccCallResultReturnBo heccCallResultReturnBo,PlcCallRecord plcCallRecord,PersonalContact personalContact){
        if(!"20".equals(plcCallRecord.getCallType())){
            //保存挂断方
            if(StringUtils.isNotBlank(heccCallResultReturnBo.getHangUpBy())){
                PlcHeccRecord plcHeccRecord = new PlcHeccRecord();
                plcHeccRecord.setCallId(plcCallRecord.getCallId());
                if("caller".equals(heccCallResultReturnBo.getHangUpBy())){
                    plcHeccRecord.setHangUp("REMOTE");
                }else{
                    plcHeccRecord.setHangUp("LOCAL");
                }
                plcHeccRecordReposittory.save(plcHeccRecord);
            }
            if(0!=heccCallResultReturnBo.getCallResult()){
                CaseFollowupRecord updateCaseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
                if(updateCaseFollowupRecord!=null){
                    updateCaseFollowupRecord.setOperatorId(0l);
                    updateCaseFollowupRecord.setOperatorRealName("system");
                    caseFollowupRecordRepository.save(updateCaseFollowupRecord);
                }
            }
        }
        if(personalContact!=null&&heccCallResultReturnBo.getCallResult()==0&&!"20".equals(plcCallRecord.getCallType())){
            personalContactRepository.updateLatelyAnswerTime(personalContact.getId(), heccCallResultReturnBo.getAnswerStamp());
        }
    }

    /**
     * Dela out bound call.
     *
     * @param heccCallResultReturnBo the hecc call result return bo
     * @param plcCallRecord          the plc call record
     * @param personalContact        the personal contact
     */
    public void delaOutBoundCall(HeccCallResultReturnBo heccCallResultReturnBo,PlcCallRecord plcCallRecord,PersonalContact personalContact){
        //保存挂断方
        if(StringUtils.isNotBlank(heccCallResultReturnBo.getHangUpBy())){
            PlcHeccRecord plcHeccRecord = new PlcHeccRecord();
            plcHeccRecord.setCallId(plcCallRecord.getCallId());
            if("caller".equals(heccCallResultReturnBo.getHangUpBy())){
                plcHeccRecord.setHangUp("LOCAL");
            }else{
                plcHeccRecord.setHangUp("REMOTE");
            }
            plcHeccRecordReposittory.save(plcHeccRecord);
        }

        //接通记录已接信息
        if(0 == heccCallResultReturnBo.getCallResult()){
            List<PlcCaseDaycall> daycalls = plcCaseDaycallRepository.findByCaseNumberAndPhoneAndTodayDateEquals(plcCallRecord.getCaseNumber(), plcCallRecord.getDnis(), DateUtils.convert2Str(new Date(), DateUtils.YMD));
            PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
            if (CollectionUtils.isNotEmpty(daycalls)) {
                plcCaseDaycall = daycalls.get(0);
            } else {
                plcCaseDaycall.setCaseNumber(plcCallRecord.getCaseNumber());
                plcCaseDaycall.setPhone(plcCallRecord.getDnis());
                plcCaseDaycall.setTodayDate(DateUtils.convert2Str(new Date(), DateUtils.YMD));
                plcCaseDaycall.setCreatedAt(new Date());
                plcCaseDaycall.setUpdatedAt(new Date());
                plcCaseDaycall.setTodayDial(1);
                plcCaseDaycall.setTodayAccepted(0);
            }
            plcCaseDaycall.setTodayAccepted(plcCaseDaycall.getTodayAccepted() + 1);
            plcCaseDaycallRepository.save(plcCaseDaycall);
        }


        //初始化催记记录
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        String phoneCode = getPhoneCodeByCallResult(heccCallResultReturnBo.getCallResult() + "");
        caseFollowupRecord.setPhoneCode(phoneCode);

        // Step 6: SLFZ Callback - Update PlcLostContactVirtualId with answer time and phone code
        updateLostContactAnswerTimeAndPhoneCode(plcCallRecord, heccCallResultReturnBo, phoneCode);

        if (personalContact!=null) {
            // 设置phoneCode
            if (StringUtils.isNotBlank(phoneCode)) {
                personalContactRepository.updatePhoneCode(personalContact.getId(), phoneCode);
            }
            if (0 == heccCallResultReturnBo.getCallResult()) {
                // 更新联系表的接通时间
                personalContactRepository.updateLatelyContactTimeAndAnswerTime(personalContact.getId(), new Date(), heccCallResultReturnBo.getAnswerStamp());
            } else {
                //未接听自动下催记-有联系人ID
                //电话流水id
                caseFollowupRecord.setCallId(plcCallRecord.getCallId());
                //创建时间
                caseFollowupRecord.setCreatedAt(new Date());
                //修改时间
                caseFollowupRecord.setUpdatedAt(new Date());
                caseFollowupRecord.setOperatorTime(new Date());
                caseFollowupRecord.setOperatorRealName("system");
                caseFollowupRecord.setCallType(0);
                // 操作人id
                caseFollowupRecord.setOperatorId(0L);
                caseFollowupRecord.setRelationShip(personalContact.getSocialRelation());
                // 联系人姓名
                caseFollowupRecord.setContName(personalContact.getContName());
                // 联系电话
                caseFollowupRecord.setTargetPhone(personalContact.getContValue());
                // 客户号
                caseFollowupRecord.setCaseNumber(personalContact.getCaseNumber());
                //更新客户信息表催记字段
                if(StringUtils.isNotBlank(plcCallRecord.getCaseNumber())&&StringUtils.isNotBlank(phoneCode)){
                    caseInfoRepository.updateFollowupInfo(plcCallRecord.getCaseNumber(), new Date(), phoneCode, FollowupStatus.YES.name());
                }

                CaseFollowupRecord updateCaseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
                if(updateCaseFollowupRecord!=null){
                    updateCaseFollowupRecord.setPhoneCode(phoneCode);
                    updateCaseFollowupRecord.setOperatorId(0l);
                    updateCaseFollowupRecord.setOperatorRealName("system");
                    caseFollowupRecordRepository.save(updateCaseFollowupRecord);
                }

            }

        }else{
            //联系人为空
            if (0 != heccCallResultReturnBo.getCallResult()){
                CaseFollowupRecord updateCaseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
                if(updateCaseFollowupRecord!=null){
                    updateCaseFollowupRecord.setPhoneCode(phoneCode);
                    updateCaseFollowupRecord.setOperatorId(0l);
                    updateCaseFollowupRecord.setOperatorRealName("system");
                    caseFollowupRecordRepository.save(updateCaseFollowupRecord);
                }
            }
        }
    }

    /**
     * Circuit count.
     *
     * @param plcCallRecord the plc call record
     */
    public void circuitCount(PlcCallRecord plcCallRecord){
        // 是否计算
        if (!needCount(plcCallRecord)) {
            return;
        }

        // 解析电话线路和电话号码
        if(StringUtils.isBlank(plcCallRecord.getPhoneCircuitPrefix())){
            log.warn("电话线路使用计数时线路前缀为空,dnis:{}",plcCallRecord.getDnis());
            return;
        }
        try {
            // 线路使用计数
            redisManager.increment(RedisKeyConstant.PHONE_CIRCUIT_USAGE_NUMBER, plcCallRecord.getPhoneCircuitPrefix(), 1);
            // 电话在线路上的使用次数
            redisManager.increment(RedisKeyConstant.PHONE_ON_CIRCUIT_USAGE_NUMBER + plcCallRecord.getPhone(), plcCallRecord.getPhoneCircuitPrefix(), 1);
            // 设置key过期时间
            LocalDate localDate = LocalDate.now().plusDays(1);
            Date expireAt = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Long circuitCountKeyExpire = redisManager.getExpire(RedisKeyConstant.PHONE_CIRCUIT_USAGE_NUMBER);
            if (circuitCountKeyExpire != null && (circuitCountKeyExpire == -1 || circuitCountKeyExpire == -2)) {
                redisManager.expireAt(RedisKeyConstant.PHONE_CIRCUIT_USAGE_NUMBER, expireAt);
            }
            Long phoneCountKeyExpire = redisManager.getExpire(RedisKeyConstant.PHONE_ON_CIRCUIT_USAGE_NUMBER + plcCallRecord.getPhone());
            if (phoneCountKeyExpire != null && (phoneCountKeyExpire == -1 || phoneCountKeyExpire == -2)) {
                redisManager.expireAt(RedisKeyConstant.PHONE_ON_CIRCUIT_USAGE_NUMBER + plcCallRecord.getPhone(), expireAt);
            }
        } catch (Exception e) {
            log.warn("电话线路使用计数异常,线路前缀:{},被叫号码:{}",plcCallRecord.getPhoneCircuitPrefix(),plcCallRecord.getPhone(),e);
        }
        log.info("电话线路使用计数成功,线路前缀:{},被叫号码:{}",plcCallRecord.getPhoneCircuitPrefix(),plcCallRecord.getPhone());
    }


    /**
     * 是否需要计算
     *
     * @param plcCallRecord
     * @return
     */
    private boolean needCount(PlcCallRecord plcCallRecord) {
        if (StringUtils.isAnyBlank(plcCallRecord.getCallId(), plcCallRecord.getDnis())) {
            return false;
        }
        if(!StringUtils.equalsAny(plcCallRecord.getCallType(), NEED_COMPUTE_CALL_TYPE)){
            return false;
        }
        String key= RedisKeyConstant.CIRCUIT_USAGE_NUMBER_COUNT + plcCallRecord.getCallId();
        Boolean absent = redisManager.setIfAbsent(key, "1", 1, TimeUnit.DAYS);
        if(!Boolean.TRUE.equals(absent)){
            return false;
        }
        if(plcCallRecord.getCallTime()!=null){
            Date callDialTime = plcCallRecord.getCallTime();
            LocalDate callDate = callDialTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            return callDate.equals(LocalDate.now());
        }
        return true;
    }

    /**
     * 处理录音数据
     *
     * @param heccCallAudioReturnBo the hecc call audio return bo
     */
    public void saveCallAudioReturn(HeccCallAudioReturnBo heccCallAudioReturnBo){
        String key = DistributedLockConstant.ARES_SEND_QUALITY_LOCK+heccCallAudioReturnBo.getCallUuid();
        distributedLock.lock(key);
        try{
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByConnId(heccCallAudioReturnBo.getCallUuid());
            if(plcCallRecord==null){
                log.info("无此通话记录[{}]",heccCallAudioReturnBo.getCallUuid());
                return;
            }
            plcCallRecord.setRecordFileUrl(heccCallAudioReturnBo.getOssPath());
            plcCallRecordReposittory.save(plcCallRecord);
            //推送质检
            sendQuality(plcCallRecord);
        }finally {
            distributedLock.unlock(key);
        }


    }


    /**
     * 推送质检
     *
     * @param plcCallRecord the plc call record
     */
    public void sendQuality(PlcCallRecord plcCallRecord){
        String telService =CallServiceType.HECC.getCode();
        if(StringUtils.isBlank(plcCallRecord.getCallUuid())||StringUtils.isBlank(plcCallRecord.getRecordFileUrl())){
            log.info("话务数据不完整，不推送质检callId=[{}]",plcCallRecord.getCallId());
            return;
        }
        if(plcCallRecord.getOperatorId()==null){
            return;
        }
        if("20".equals(plcCallRecord.getCallType())){
            return;
        }
        User user = userRepository.findById(plcCallRecord.getOperatorId()).get();
        CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(plcCallRecord.getCaseNumber());


        PushQualityMsg pushQualityMsg =new PushQualityMsg();
        pushQualityMsg.setCallId(plcCallRecord.getCallId());
        pushQualityMsg.setOssUrl(plcCallRecord.getRecordFileUrl());

        pushQualityMsg.setSource(telService);
        pushQualityMsg.setCallType(plcCallRecord.getCallType());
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


        if(StringUtils.isNotBlank(plcCallRecord.getTalkLength())){
            more.setTalkLength(secondsToTime(Integer.valueOf(plcCallRecord.getTalkLength())));
        }
        more.setStaffId(user.getUserName());

        callRecordService.buildCustomerPhone(plcCallRecord.getPhone(), plcCallRecord.getContId(), more);
        // 添加号码类型字段（支持失联修复场景识别）
        if(StringUtils.isNotBlank(plcCallRecord.getPhoneType())){
            more.setPhoneType(plcCallRecord.getPhoneType());
        }
        pushQualityMsg.setMoreInformation(more);
        log.info("发送质检消息，消息callId为:{}", pushQualityMsg.getCallId());
        eventProducer.send(configs.getRecordingFinishResultEventCode(), (new Date()).getTime(), pushQualityMsg.getCallId(), pushQualityMsg);
    }

    /**
     * 秒转时分秒
     *
     * @param seconds the seconds
     * @return string string
     */
    public String secondsToTime(int seconds) {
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
     * Get phone code by call result string.
     *
     * @param callResult the call result
     * @return the string
     */
    public String getPhoneCodeByCallResult(String callResult){
        if(StringUtils.isBlank(callResult)){
            callResult="null";
        }
        return configs.getAresPhoneCode().get(callResult);
    }

    /**
     * Update SLFZ lost contact virtual ID with answer time and phone code from callback.
     *
     * @param plcCallRecord the plc call record
     * @param heccCallResultReturnBo the hecc call result return bo
     * @param phoneCode the phone code
     */
    private void updateLostContactAnswerTimeAndPhoneCode(PlcCallRecord plcCallRecord, HeccCallResultReturnBo heccCallResultReturnBo, String phoneCode) {
        if (plcCallRecord == null || !"失联辅助".equals(plcCallRecord.getPhoneType())) {
            return;
        }
        String virtualNumber = plcCallRecord.getDnis();
        if (StringUtils.isBlank(virtualNumber)) {
            return;
        }
        plcLostContactVirtualIdRepository.findByVirtualId(virtualNumber).ifPresent(virtualId -> {
            // Update latest answer time if call was answered
            if (0 == heccCallResultReturnBo.getCallResult() && heccCallResultReturnBo.getAnswerStamp() != null) {
                virtualId.setLatelyAnswerTime(heccCallResultReturnBo.getAnswerStamp());
            }
            // Update phone code derived from call result
            if (StringUtils.isNotBlank(phoneCode)) {
                virtualId.setLatelyPhoneCode(phoneCode);
            }
            plcLostContactVirtualIdRepository.save(virtualId);
        });
    }
}

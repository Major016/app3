package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.config.SwitchConfigs;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.AiSummaryStatusEnum;
import cn.caijiajia.aresjob.enums.ContactRelationEnum;
import cn.caijiajia.aresjob.producer.CjjRabbitConstants;
import cn.caijiajia.aresjob.req.AiSummaryResultMsg;
import cn.caijiajia.aresjob.req.AsrCompletedBo;
import cn.caijiajia.aresjob.threadpool.ThreadPoolConfig;
import cn.caijiajia.copilot.common.req.AIOfflineSummaryReq;
import cn.caijiajia.copilot.common.req.AISummaryGenerateReq;
import cn.caijiajia.copilot.common.resp.ai.AIOfflineSummaryResp;
import cn.caijiajia.copilot.common.resp.ai.AISummaryGenerateResp;
import cn.caijiajia.copilot.feignclient.SummaryFeignClient;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.tp.starter.core.DtpExecutor;
import cn.caijiajia.tp.starter.core.ThreadPoolExecutorProxy;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;
import javax.annotation.Resource;

/**
 * 实时AI小结服务
 *
 * @ClassName RealTimeAISummaryService
 * @Author liuyafei
 * @Date 2025 /9/15 14:25
 * @Version 1.0
 */
@Service
@Slf4j
public class RealTimeAISummaryService {

    @Resource(name = "aresjob")
    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;
    @Resource
    private PlcAiAutoRecordMapper plcAiAutoRecordMapper;

    @Resource
    private PlcUserMapper plcUserMapper;

    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private ThreadPoolConfig threadPoolConfig;

    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    @Resource
    private SummaryFeignClient summaryFeignClient;

    @Resource
    private PlcPhoneCodeMapper plcPhoneCodeMapper;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Resource
    private Configs configs;

    @Autowired
    private DistributedLock distributedLock;

    /**
     * Receive asr completed.
     *
     * @param asrCompletedBo the asr completed bo
     */
    public void receiveAsrCompleted(AsrCompletedBo asrCompletedBo){
        //根据source判断是哪一个asr服务完成
        PlcCallRecord plcCallRecord = null;
        if("workPhone".equals(asrCompletedBo.getSource())){
            plcCallRecord = plcCallRecordMapper.selectByCallUuid(asrCompletedBo.getQualitySourceKey());
        }else{
            plcCallRecord = plcCallRecordMapper.selectByCallId(asrCompletedBo.getQualitySourceKey());
        }
        //判断plc_call_record 是否有记录
        if(plcCallRecord==null){
            log.warn("plcCallRecord is null,asrCompleted:{}",asrCompletedBo);
            return;
        }
        String lockKey = RedisConstant.REDIS_KEY_PREFIX+RedisConstant.AI_SUMMARY_MQ + plcCallRecord.getCallId();
        //加锁防止并发
        distributedLock.lock(lockKey);
        try{
            //先判断plc_ai_auto_record是否有记录
            PlcAiAutoRecord plcAiAutoResult = plcAiAutoRecordMapper.selectByCallId(plcCallRecord.getCallId());
            if(plcAiAutoResult!=null){
                return;
            }
            PlcUser plcUser = plcUserMapper.selectByPrimaryKey(plcCallRecord.getOperatorId());
            //插入plc_ai_auto_record
            PlcAiAutoRecord plcAiAutoRecord = new PlcAiAutoRecord();
            plcAiAutoRecord.setContName(plcCallRecord.getContName());
            plcAiAutoRecord.setTargetPhone(plcCallRecord.getPhone());
            if(StringUtils.isBlank(plcCallRecord.getPhone())){
                if(2 == plcCallRecord.getCallType() || 6 == plcCallRecord.getCallType() || 11 == plcCallRecord.getCallType()){
                    plcAiAutoRecord.setTargetPhone(plcCallRecord.getAni());
                } else {
                    plcAiAutoRecord.setTargetPhone(plcCallRecord.getDnis());
                }
            }
            plcAiAutoRecord.setCaseNumber(plcCallRecord.getCaseNumber());
            plcAiAutoRecord.setCallId(plcCallRecord.getCallId());
            plcAiAutoRecord.setCreatedAt(new Date());
            plcAiAutoRecord.setUpdatedAt(new Date());
            plcAiAutoRecord.setOperatorTime(plcCallRecord.getUpdatedAt());
            plcAiAutoRecord.setOperatorId(plcCallRecord.getOperatorId());
            if(plcUser!=null){
                plcAiAutoRecord.setOperatorRealName(plcUser.getRealName());
            }
            plcAiAutoRecord.setRelationShip(plcCallRecord.getSocialRelations());
            plcAiAutoRecord.setCallType(plcCallRecord.getCallType());
            plcAiAutoRecord.setStatus(AiSummaryStatusEnum.INIT.getCode());
            plcAiAutoRecordMapper.insertSelective(plcAiAutoRecord);
        }finally {
            distributedLock.unlock(lockKey);
        }


        //判断线程队列有多少值
        int currentQueueSize=threadPoolConfig.getDtpExecutor().getQueue().size();
        log.info("currentQueueSize:"+currentQueueSize);
        int QUEUE_SIZE_THRESHOLD=configs.getAiSummaryMqQueueLimit();
        while (currentQueueSize>QUEUE_SIZE_THRESHOLD){
            try {

                Thread.sleep(500);
                currentQueueSize=threadPoolConfig.getDtpExecutor().getQueue().size();
                log.info("currentQueueSize:"+currentQueueSize);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // 根据实际情况决定是否要跳出循环或结束处理
                break;
            }
        }
        String callId = plcCallRecord.getCallId();
        //放入线程池
        threadPoolConfig.getDtpExecutor().execute(() -> {
            handleAiAutoSummary(callId);
        });
    }

    /**
     * Handle ai auto summary.
     *
     * @param callId the call id
     */
    public void handleAiAutoSummary(String callId){
        //特殊情况下紧急关闭
        if(switchConfigs.getAiSummaryThreadExecuteSwitch()==1){
            return;
        }
        log.info("handleAiAutoSummary start,callId:{}",callId);
        PlcAiAutoRecord plcAiAutoRecord = plcAiAutoRecordMapper.selectByCallId(callId);
        try {
            PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callId);
            //构建参数
            AISummaryGenerateReq req = new AISummaryGenerateReq();
            //就是存在表里获取不到联系人的id  有些手工拨号或者呼入，caseNumber也可能为空
            String caseNumber = plcCallRecord.getCaseNumber();
            if (StringUtils.isNotEmpty(caseNumber)) {
                PlcCaseInfo plcCaseInfo = plcCaseInfoMapper.findByCaseNumber(caseNumber);
                if(Objects.nonNull(plcCaseInfo)){
                    req.setUid(plcCaseInfo.getUid());
                    req.setCustomerName(plcCaseInfo.getCustomerName());
                }
            }
            PlcUser plcUser = plcUserMapper.selectByPrimaryKey(plcCallRecord.getOperatorId());
            PlcDepartment plcDepartment = plcDepartmentMapper.selectByPrimaryKey(plcUser.getDeptId());
            PlcDepartment parentDep = plcDepartmentMapper.selectByPrimaryKey(plcDepartment.getParentId());

            String socialRelations = plcCallRecord.getSocialRelations();
            req.setCallId(plcCallRecord.getCallId());

            if("aochuang".equals(plcCallRecord.getTelService())){
                req.setCallType("workPhone");
            }else{
                req.setCallType(plcCallRecord.getTelService());
            }

            req.setContactRelation(socialRelations);
            req.setSource("postLoan");
            req.setAiContactRelation(ContactRelationEnum.ONESELF.getDesc().equals(socialRelations) ? ContactRelationEnum.ONESELF.getDesc() : ContactRelationEnum.THIRD_PARTY.getDesc());
            req.setCallStartTime(plcCallRecord.getAnswerTime());
            req.setCallDuration(plcCallRecord.getTalkLength());
            req.setAgentId(plcUser.getUserName());
            req.setAgentName(plcUser.getRealName());
            req.setAgentOrganization(plcDepartment.getDeptName());
            req.setAgentWorkplace(plcUser.getJobMarket());
            req.setAgentManager(plcDepartment.getDeptOwnerRealName());
            //可能存在没有上级的情况
            if (Objects.nonNull(parentDep)) {
                req.setAgentDirector(parentDep.getDeptOwnerRealName());
            }
            req.setPhoneType(plcCallRecord.getPhoneType());
            //调用接口
            AISummaryGenerateResp resp = summaryFeignClient.generateAiSummary(req);
            //处理结果
            executeReulst(resp,plcAiAutoRecord);
        } catch (Exception e) {
            plcAiAutoRecord.setUpdatedAt(new Date());
            plcAiAutoRecord.setStatus(AiSummaryStatusEnum.FAIL.getCode());
            plcAiAutoRecord.setRetryNum(plcAiAutoRecord.getRetryNum()+1);
            plcAiAutoRecord.setFailReason("接口异常");
            plcAiAutoRecordMapper.updateByPrimaryKeySelective(plcAiAutoRecord);
            log.warn("AiAutoSummaryService：调用接口异常， callId:{}",plcAiAutoRecord.getCallId() , e);
        }

    }


    /**
     * Execute reulst.
     *
     * @param resp            the resp
     * @param plcAiAutoRecord the plc ai auto record
     */
    public void executeReulst(AISummaryGenerateResp resp,PlcAiAutoRecord plcAiAutoRecord){
        if (Objects.nonNull(resp) && "suc".equals(resp.getStatus())) {
            log.info("AiAutoSummaryService：成功， callId:{}",plcAiAutoRecord.getCallId());
            plcAiAutoRecord.setSummary(resp.getSummary());
            plcAiAutoRecord.setCommunicateResult(resp.getResult());
            plcAiAutoRecord.setUpdatedAt(new Date());
            plcAiAutoRecord.setOperatorTime(new  Date());
            plcAiAutoRecord.setStatus(AiSummaryStatusEnum.SUCCESS.getCode());
            //根据resp.getResult()其实就是电话码的中文名称
            String phoneCode = plcPhoneCodeMapper.selectTelephoneCodeByPhoneCode(resp.getResult());
            plcAiAutoRecord.setPhoneCode(phoneCode);
            plcAiAutoRecordMapper.updateByPrimaryKeySelective(plcAiAutoRecord);
        } else if (Objects.nonNull(resp) && "fail_asr_empty".equals(resp.getStatus())) {
            log.info("AiAutoSummaryService：fail_asr_empty， callId:{}",plcAiAutoRecord.getCallId());
            plcAiAutoRecord.setSummary("接电无声");
            plcAiAutoRecord.setCommunicateResult("接电无声");
            plcAiAutoRecord.setUpdatedAt(new Date());
            plcAiAutoRecord.setOperatorTime(new Date());
            plcAiAutoRecord.setStatus(AiSummaryStatusEnum.SUCCESS.getCode());
            plcAiAutoRecord.setPhoneCode("YJJD");
            plcAiAutoRecord.setFailReason(resp.getStatus());
            plcAiAutoRecordMapper.updateByPrimaryKeySelective(plcAiAutoRecord);
        } else if (Objects.nonNull(resp) && "fail_model_empty".equals(resp.getStatus())) {
            log.info("AiAutoSummaryService：fail_model_empty， callId:{}",plcAiAutoRecord.getCallId());
            plcAiAutoRecord.setSummary("无法沟通");
            plcAiAutoRecord.setCommunicateResult("无法沟通");
            plcAiAutoRecord.setUpdatedAt(new Date());
            plcAiAutoRecord.setOperatorTime(new Date());
            plcAiAutoRecord.setStatus(AiSummaryStatusEnum.SUCCESS.getCode());
            plcAiAutoRecord.setPhoneCode("OUGT");
            plcAiAutoRecord.setFailReason(resp.getStatus());
            plcAiAutoRecordMapper.updateByPrimaryKeySelective(plcAiAutoRecord);
        }else{
            String failReason = "返回异常";
            if(Objects.nonNull(resp)){
                failReason = resp.getFailReason();
            }
            plcAiAutoRecord.setUpdatedAt(new Date());
            plcAiAutoRecord.setStatus(AiSummaryStatusEnum.FAIL.getCode());
            plcAiAutoRecord.setRetryNum(plcAiAutoRecord.getRetryNum()+1);
            plcAiAutoRecord.setFailReason(failReason);
            plcAiAutoRecordMapper.updateByPrimaryKeySelective(plcAiAutoRecord);
            log.warn("AiAutoSummaryService：失败， callId:{}, failReason:{}",plcAiAutoRecord.getCallId(), resp.getFailReason());
        }
        if(AiSummaryStatusEnum.SUCCESS.getCode().equals(plcAiAutoRecord.getStatus())){
            //发送mq
            rabbitTemplate.convertAndSend(CjjRabbitConstants.ARESJOB_AI_SUMMARY_COMPLETED,null, plcAiAutoRecord);
        }
    }

    /**
     * Receive ai summary result.
     *
     * @param aiSummaryResultMsg the ai summary result msg
     */
    public void receiveAiSummaryResult(AiSummaryResultMsg aiSummaryResultMsg){
        PlcAiAutoRecord plcAiAutoRecord = plcAiAutoRecordMapper.selectByCallId(aiSummaryResultMsg.getCallId());

        if(plcAiAutoRecord==null){
            return;
        }

        AISummaryGenerateResp resp = new AISummaryGenerateResp();
        resp.setStatus(aiSummaryResultMsg.getStatus());
        resp.setSummary(aiSummaryResultMsg.getSummary());
        resp.setResult(aiSummaryResultMsg.getResult());
        resp.setFailReason(aiSummaryResultMsg.getFailReason());
        executeReulst(resp,plcAiAutoRecord);

    }

    /**
     * Execute job.
     *
     * @param externalData the external data
     */
    public void executeJob(String externalData){

        if(StringUtils.isNotBlank(externalData)){
            List<String> callIds = JSON.parseArray(externalData, String.class);
            for(int i=0;i<callIds.size();i++){
                String callId = callIds.get(i);
                //放入线程池
                threadPoolConfig.getDtpExecutor().execute(() -> {
                    handleAiAutoSummary(callId);
                });
            }
        }else{
            String stime= DateUtil.formatDateTime(DateUtil.offsetDay(new Date(),-1));
            List<PlcAiAutoRecord> plcAiAutoRecords = plcAiAutoRecordMapper.selectByDate(stime);
            int QUEUE_SIZE_THRESHOLD=configs.getAiSummaryJobQueueLimit();
            for(int i=0;i<plcAiAutoRecords.size();i++){
                //放入线程池
                //判断线程队列有多少值
                int currentQueueSize=threadPoolConfig.getDtpExecutor().getQueue().size();
                log.info("当前队列长度:{}",currentQueueSize);
                String callId=plcAiAutoRecords.get(i).getCallId();
                if(currentQueueSize<QUEUE_SIZE_THRESHOLD){
                    //放入线程池
                    threadPoolConfig.getDtpExecutor().execute(() -> {
                        handleAiAutoSummary(callId);
                    });
                }
            }
        }


    }
}

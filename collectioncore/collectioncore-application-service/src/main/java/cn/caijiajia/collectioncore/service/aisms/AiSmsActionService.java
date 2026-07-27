package cn.caijiajia.collectioncore.service.aisms;

import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsDoSendRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsSendRequest;
import cn.caijiajia.collectioncore.common.resp.NluIdentifyResponse;
import cn.caijiajia.collectioncore.common.vo.KeyValueItem;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.domain.bo.AiCallMobileInfoBo;
import cn.caijiajia.collectioncore.domain.bo.AiSmsNluEvent;
import cn.caijiajia.collectioncore.domain.bo.AiSmsReceiptsMsg;
import cn.caijiajia.collectioncore.domain.bo.AiSmsReplyMsg;
import cn.caijiajia.collectioncore.domain.bo.NluFlowControlConfig;
import cn.caijiajia.collectioncore.domain.bo.NluResultBo;
import cn.caijiajia.collectioncore.domain.bo.NluStandardQuestion;
import cn.caijiajia.collectioncore.domain.bo.ReplyNluMqMsg;
import cn.caijiajia.collectioncore.domain.enums.AiTaskOutboundObjectTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.BatchOrSingleEnum;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.YESNOEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.AiSmsSessionTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.EndReasonEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.NluStatusEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.SendRoleEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.SendStatusEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsSession;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsStrategyTemplate;
import cn.caijiajia.collectioncore.producer.AiSmsProducer;
import cn.caijiajia.collectioncore.producer.ReplyNluMqProducer;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsRecordRepository;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsSessionRepository;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsStrategyTemplateBORepository;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.supplier.client.JieTongSupplierClient;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.collectioncore.util.ParamUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.messageengine.client.impl.SmsMessageClientImpl;
import cn.caijiajia.messageengine.client.param.SmsTemplateMessageParam;
import cn.caijiajia.messageengine.common.enums.MessageBizTypeEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 交互式短信交互模块
 *
 * @author liuxiang2640
 * @date 2024/4/24
 */
@Service
@Slf4j
public class AiSmsActionService {

    @Resource
    private AiSmsStrategyTemplateBORepository aiSmsStrategyTemplateBORepository;

    @Resource
    private AiSmsSessionRepository aiSmsSessionRepository;

    @Resource
    private AiSmsRecordRepository aiSmsRecordRepository;

    @Resource(name = "aiSmsTriggerBizPlanExecutor")
    private ThreadPoolTaskExecutor aiSmsTriggerBizPlanExecutor;

    @Resource
    private BizSystemTriggerService bizSystemTriggerService;

    @Resource
    private SmsMessageClientImpl smsMessageClientImpl;

    @Resource
    private ReplyNluMqProducer repayNluMqProducer;

    @Resource
    private Configs configs;
    @Resource
    private JieTongSupplierClient jieTongSupplierClient;
    @Resource
    private AiCallRecordMapper aiCallRecordMapper;
    @Resource
    private NluService nluService;
    @Resource
    private CollectionCoreService collectionCoreService;
    @Resource
    private AiSmsProducer aiSmsProducer;
    @Resource
    private SwitchConfigs switchConfigs;


    /**
     * 创建交互式短信会话
     * @param phone 短信接收人手机号
     * @param aiSmsSendRequest 接口请求参数
     * @param strategyTemplate 交互式短信策略模板
     * @return 会话id
     */
    public String createSession(String phone,AiSmsSendRequest aiSmsSendRequest, AiSmsStrategyTemplate strategyTemplate) {
        String sessionId = UUID.randomUUID().toString();
        AiSmsSession aiSmsSession = new AiSmsSession();
        aiSmsSession.setSessionId(sessionId);
        aiSmsSession.setTenent(strategyTemplate.getTenent());
        aiSmsSession.setNluCode(strategyTemplate.getNluCode());
        aiSmsSession.setSystemSource(aiSmsSendRequest.getSystemSource());
        aiSmsSession.setUid(aiSmsSendRequest.getUid());
        aiSmsSession.setSendTargetCode(aiSmsSendRequest.getSendTargetCode());
        aiSmsSession.setSendTargetName(aiSmsSendRequest.getSendTargetName());
        aiSmsSession.setReceivePhone(phone);
        aiSmsSession.setRepayDeadline(getSessionDeadline(strategyTemplate.getPeriodType(), strategyTemplate.getPeriodTime(), strategyTemplate.getTimeType()));
        aiSmsSession.setOperator(aiSmsSendRequest.getOperator());
        aiSmsSession.setCreatedBy(aiSmsSendRequest.getOperator());
        aiSmsSession.setStrategyTemplateCode(strategyTemplate.getStrategyTemplateCode());
        aiSmsSession.setStrategyTemplateName(strategyTemplate.getStrategyTemplateName());
        aiSmsSessionRepository.save(aiSmsSession);
        return sessionId;
    }

    /**
     * @param periodType relative：相对 absolute：绝对
     * @param periodTime 相对时存的是秒数，绝对时是一个绝对时间，eg:"yyyy-MM-dd HH:mm:ss"
     * @param timeType   periodTime相对时间类型，D:天 H:小时 M:分钟 S:秒
     * @return 计算会话截止时间
     */
    private Date getSessionDeadline(String periodType, String periodTime, String timeType) {
        //绝对时间
        if (AiSmsSessionTypeEnum.AI_SMS_SESSION_TYPE_ABSOLUTE.getField().equals(periodType)) {
            return DateUtil.convertStrToDate(periodTime);
        }
        //相对时间
        if (AiSmsSessionTypeEnum.AI_SMS_SESSION_TYPE_RELATIVE.getField().equals(periodType)) {
            return DateUtil.getTimeByAmount(new Date(), this.getField(timeType), Integer.parseInt(periodTime));
        }
        return new Date();
    }

    private int getField(String timeType) {
        switch (timeType) {
            case "D":
                return Calendar.DATE;
            case "H":
                return Calendar.HOUR_OF_DAY;
            case "M":
                return Calendar.MINUTE;
            default:
                return Calendar.SECOND;
        }

    }

    /**
     * 创建会话、执行交互式短信经营计划
     *
     * @param aiSmsSendRequest req
     * @return 会话id
     */
    public String send(AiSmsSendRequest aiSmsSendRequest) {
        String strategyTemplateCode = aiSmsSendRequest.getStrategyTemplateCode();
        AiSmsStrategyTemplate strategyTemplate = aiSmsStrategyTemplateBORepository.getByTemplateCode(strategyTemplateCode);
        log.info("strategyTemplateCode:{},AiSmsStrategyTemplate:{}", strategyTemplateCode, JSON.toJSONString(strategyTemplate));
        if (null == strategyTemplate) {
            log.warn("strategyTemplateCode:{};模板不存在", strategyTemplateCode);
            return "";
        }
        String phone=getPhone(aiSmsSendRequest.getPhone(),aiSmsSendRequest.getUid(),strategyTemplate.getSendTargetCode());
        if(StringUtils.isBlank(phone)){
            log.warn("交互式短信获取手机号失败，uid,{},sendTargetCode,{}",aiSmsSendRequest.getUid(),strategyTemplate.getSendTargetCode());
            return "未查到到手机号，创建会话失败";
        }
        // 1、创建session
        String sessionId = this.createSession(phone,aiSmsSendRequest, strategyTemplate);
        // 2、触发交互式短信经营计划发送开场白
        sendOpening(sessionId, aiSmsSendRequest.getUid(),phone, aiSmsSendRequest.getTemplateCode(), aiSmsSendRequest.getSmsContentParam(), strategyTemplate.getBizKey());
        return sessionId;
    }

    /**
     * 获取短信接收人手机号
     * @param phone  原始输入手机号
     * @param uid uid
     * @param sendTargetCode sendTargetCode
     * @return 手机号
     */
    private String getPhone(String phone, String uid, String sendTargetCode) {
        if(StringUtils.isNotBlank(phone)){
            return phone;
        }
        if (StringUtils.isAnyBlank(uid,sendTargetCode)){
            return null;
        }
        AiCallMobileInfoBo mobileInfo = collectionCoreService.getMobileInfo(uid, sendTargetCode);
        return mobileInfo.getMobile();
    }


    /**
     * 执行交互式短信经营计划发送开场白
     *
     * @param sessionId        会话id
     * @param uid              是否是开场白
     * @param phone            手机号
     * @param templateCode     通知中心短信模板号（可选）
     * @param smsContentParam  通知中心短信模板参数（可选）
     * @param planBizKey       交互式短信经营计划key
     */
    private void sendOpening(String sessionId, String uid,String phone, String templateCode, Map<String, Object> smsContentParam, String planBizKey) {
        Map<String, Object> facts = new HashMap<>();
        //是否是开场白 YES or NO
        facts.put("isOpening", "YES");
        //会话id
        facts.put("sessionId", sessionId);
        //手机号
        facts.put("phone", phone);
        //uid
        facts.put("uid", uid);
        //通知中心短信模板code
        facts.put("templateCode", templateCode);
        //通知中心短信模板参数
        facts.put("smsContentParam", smsContentParam);
        this.buildInputs(sessionId,uid,phone,facts,false);
        log.info("sendOpening facts,{}",JSON.toJSONString(facts));
        aiSmsTriggerBizPlanExecutor.execute(() -> runBizFlowV2(facts, planBizKey, "AI交互式短信开场白"));
    }

    /**
     * 执行交互式短信经营计划回复客户
     *
     * @param sessionId  会话id
     * @param uid        uid
     * @param phone      手机号
     * @param nluResults nlu结果
     * @param planBizKey 交互式短信经营计划key
     */
    public void reply(String sessionId, String uid, String phone, List<String> nluResults, String planBizKey) {
        Map<String, Object> facts = new HashMap<>();
        //是否是开场白 YES or NO
        facts.put("isOpening", "NO");
        //会话id
        facts.put("sessionId", sessionId);
        //uid
        facts.put("uid", uid);
        //uid
        facts.put("phone", phone);
        //回复内容nlu结果
        facts.put("nluResults", nluResults.stream().distinct().collect(Collectors.toList()));

        buildInputs(sessionId, uid, phone, facts,true);

        log.info("aiSms reply,facts:{}", JSON.toJSONString(facts));
        //执行经营计划回复客户
        aiSmsTriggerBizPlanExecutor.execute(() -> runBizFlowV2(facts, planBizKey, "AI交互式短信回复"));
    }

    /**
     * 构建透传输入项
     * @param sessionId 会话id
     * @param uid uid
     * @param phone 手机号
     * @param facts 输入项容器
     * @param isReply 是否是回复场景输入项
     */
    private void buildInputs(String sessionId, String uid, String phone, Map<String, Object> facts,boolean isReply) {
        //uid、手机号、当日的发送短信总条数与成功条数
        List<AiSmsRecord> aiSmsL0dSendRecords = aiSmsRecordRepository.getAiSmsRecords(uid, phone);
        log.info("aiSmsL0dSendRecords:{}", JSON.toJSONString(aiSmsL0dSendRecords));
        facts.putAll(aiSmsRecordRepository.buildL0dSendResult(aiSmsL0dSendRecords));

        // 该uid+手机号当天发送成功的短信大类分组
        Map<String, Long> groupByCompleteTypeMap = aiSmsL0dSendRecords.stream().filter(aiSmsRecord -> "SUCCESS".equals(aiSmsRecord.getSendStatus())
                        && StringUtils.isNotBlank(aiSmsRecord.getTemplateTypeCode()))
                .collect(Collectors.groupingBy(AiSmsRecord::getTemplateTypeCode, Collectors.counting()));
        facts.put("l0d_aiSms_uid_phone_group_by_template_type_code", groupByCompleteTypeMap);


        AiSmsSession aiSmsSession = aiSmsSessionRepository.getBySessionId(sessionId);
        log.info("aiSmsSession:{}", JSON.toJSONString(aiSmsSession));
        if(isReply){
            //当前session交互轮次(发送的次数)
            facts.put("current_session_send_count", aiSmsSession.getSendCount());
        }
        //当前session手机号和uid的关系;上游给了取上游的，上游没给取当前模板配置的关系；和产品确认都是取code
        String sendTargetRelationship=aiSmsSession.getSendTargetCode();
        if(StringUtils.isBlank(sendTargetRelationship)){
            AiSmsStrategyTemplate aiSmsStrategyTemplate = aiSmsStrategyTemplateBORepository.getByTemplateCode(aiSmsSession.getStrategyTemplateCode());
            sendTargetRelationship=aiSmsStrategyTemplate.getSendTargetCode();
        }
        facts.put("current_session_uid_phone_relationship", sendTargetRelationship);

        //外呼沟通结果输入项；uid、当日、已完成外呼的外呼记录
        List<AiCallRecord> allAiCallRecord = getAllRecords(uid);
        //本人的AI外呼记录
        List<AiCallRecord> selfAiRecords = allAiCallRecord.stream().filter(aiCallRecord -> AiTaskOutboundObjectTypeEnum.PHONE_TYPE_REGISTER_PHONE.getCode().equals(aiCallRecord.getOutboundObject())).collect(Collectors.toList());
        //当前uid、当日、已完成外呼、取最近一条外呼结果输入项
        facts.put("l0d_aiCall_uid_myself_latest_communicate_result", CollectionUtils.isNotEmpty(selfAiRecords) ? selfAiRecords.get(0).getCommunicationResult() : null);

        //当前uid、当日、手机号、AI外呼沟通结果分组输入项
        facts.put("l0d_aiCall_uid_phone_group_by_communicate_result", buildCommunicateResultMap(allAiCallRecord, phone));
    }


    /**
     * 当前手机号的，按照沟通结果分组
     *
     * @param allAiCallRecord 初步筛选后的所有外呼记录；AiSmsActionService#getAllRecords(java.lang.String)
     * @param phone           手机号
     * @return 沟通结果分类次数map
     */
    public Map<String, Long> buildCommunicateResultMap(List<AiCallRecord> allAiCallRecord, String phone) {
        return allAiCallRecord.stream()
                .filter(aiCallRecord -> phone.equals(aiCallRecord.getMobile()) && StringUtils.isNotBlank(aiCallRecord.getCommunicationResult()))
                .collect(Collectors.groupingBy(AiCallRecord::getCommunicationResult, Collectors.counting()));
    }


    /**
     * 查询ai外呼、uid、当日、已完成外呼的外呼记录
     *
     * @param uid uid
     * @return 所有外呼记录(按主键降序排序)
     */
    private List<AiCallRecord> getAllRecords(String uid) {
        //打开开关走新逻辑
        if (switchConfigs.getAiCallTodayInputSwitch()) {
            List<AiCallRecord> aiCallRecords = aiCallRecordMapper.queryAiCallRecordByUid(uid);
            log.info("优化后getAllRecords:{}", JSON.toJSONString(aiCallRecords));
            return aiCallRecords;
        }
        Condition<AiCallRecord> condition = new Condition<>(AiCallRecord.class);
        condition.and()
                .andEqual(AiCallRecord::getUid, uid)
                .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()))
                .andEqual(AiCallRecord::getCallStatus, CallStatus.DONE.name())
                .andEqual(AiCallRecord::getDelFlag, 1);

        Hints<Object> hints = new Hints<>();
        hints.addSort("id", Direction.DESC);

        List<AiCallRecord> allAiCallRecord = aiCallRecordMapper.findAllByConditionHints(condition, hints);
        log.info("getAllRecords:{}", JSON.toJSONString(allAiCallRecord));
        return allAiCallRecord;
    }


    /**
     * 执行经营计划
     *
     * @param facts       输入项
     * @param bizKey      经营计划key
     * @param bizFlowDesc 描述信息
     */
    public void runBizFlowV2(Map<String, Object> facts, String bizKey, String bizFlowDesc) {
        try {
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(bizKey)
                    .facts(facts)
                    .bizSerial(UUID.randomUUID().toString()).build();
            long startTime = System.currentTimeMillis();
            BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo);
            long endTime = System.currentTimeMillis();
            log.info("bizKey:{};执行结果bizSystemBo:{};执行耗时{}毫秒", bizKey, JSON.toJSONString(bizSystemBo), endTime - startTime);
        } catch (Exception e) {
            log.warn("执行{}bizFlow异常", bizFlowDesc, e);
        }
    }


    /**
     * 发丝变更
     *
     * @param aiSmsDoSendRequest 参数
     */
    public void doSend(AiSmsDoSendRequest aiSmsDoSendRequest) {
        //1、寻session
        String sessionId = aiSmsDoSendRequest.getSessionId();
        AiSmsSession session = aiSmsSessionRepository.getBySessionId(sessionId);

        //2、初始化短信发送记录（回执时更新）
        AiSmsRecord sendRecord = initAiSmsSendRecord(session, aiSmsDoSendRequest);

        //3、对接通知中心发送短信
        doSend(aiSmsDoSendRequest, session, sendRecord);

        //4、更新当前会话总发送次数
        updateSessionSendCount(session.getId(), session.getSendCount() + 1);

    }

    /**
     * 更新当前会话总发送次数
     *
     * @param id        AiSmsSession 主键
     * @param sendCount 总发送次数
     */
    private void updateSessionSendCount(Long id, int sendCount) {
        AiSmsSession aiSmsSession = new AiSmsSession();
        aiSmsSession.setId(id);
        aiSmsSession.setSendCount(sendCount);
        aiSmsSessionRepository.updateById(aiSmsSession);
    }

    /**
     * doSend
     *
     * @param aiSmsDoSendRequest req
     * @param session            会话
     * @param sendRecord         短信发送记录
     */
    private void doSend(AiSmsDoSendRequest aiSmsDoSendRequest, AiSmsSession session, AiSmsRecord sendRecord) {
        SmsTemplateMessageParam param = new SmsTemplateMessageParam();
        //与通知中心沟通去除，param.setUid(session.getUid());
        param.setMobile(session.getReceivePhone());
        param.setBizType(MessageBizTypeEnum.COMMON.getCode());
        param.setBizSerial(sendRecord.getSmsSerial());
        param.setTemplateCode(aiSmsDoSendRequest.getTemplateCode());
        param.setProperties(aiSmsDoSendRequest.getSmsContentParam());
        param.setTransSerial(sendRecord.getSmsSerial());
        log.info("param:{}", JSON.toJSONString(param));
        smsMessageClientImpl.sendSms(param);
    }

    /**
     * 初始化发送记录
     *
     * @param session            当前会话
     * @param aiSmsDoSendRequest 发送请求实体
     * @return 发送记录
     */
    private AiSmsRecord initAiSmsSendRecord(AiSmsSession session, AiSmsDoSendRequest aiSmsDoSendRequest) {
        AiSmsRecord aiSmsRecord = new AiSmsRecord();
        aiSmsRecord.setSystemSource(session.getSystemSource());
        aiSmsRecord.setActionSerial(aiSmsDoSendRequest.getActionSerial());
        aiSmsRecord.setBizSerial(aiSmsDoSendRequest.getBizSerial());
        aiSmsRecord.setTaskId(aiSmsDoSendRequest.getTaskId());
        aiSmsRecord.setSessionId(session.getSessionId());
        aiSmsRecord.setSmsSerial(UUID.randomUUID().toString());
        aiSmsRecord.setStrategyTemplateCode(session.getStrategyTemplateCode());
        aiSmsRecord.setStrategyTemplateName(session.getStrategyTemplateName());
        aiSmsRecord.setUid(session.getUid());
        aiSmsRecord.setReceivePhone(session.getReceivePhone());
        aiSmsRecord.setSendTargetCode(session.getSendTargetCode());
        aiSmsRecord.setSendTargetName(session.getSendTargetName());
        aiSmsRecord.setTemplateCode(aiSmsDoSendRequest.getTemplateCode());
        aiSmsRecord.setSmsParam(JSON.toJSONString(aiSmsDoSendRequest.getSmsContentParam()));
        aiSmsRecord.setSendRole(SendRoleEnum.SEND.name());
        aiSmsRecord.setOprateor(session.getSendCount() == 0 ? session.getOperator() : "AI");
        aiSmsRecord.setSendStatus(SendStatusEnum.SENDING.name());
        aiSmsRecord.setCallRoundNum(session.getSendCount() + 1);
        aiSmsRecord.setRepayFlag(YESNOEnum.NO.name());
        aiSmsRecord.setSendNluDone(YESNOEnum.NO.name());
        aiSmsRecord.setTenent(session.getTenent());
        aiSmsRecord.setTemplateTypeCode(aiSmsDoSendRequest.getTemplateTypeCode());
        aiSmsRecord.setTemplateTypeName(aiSmsDoSendRequest.getTemplateTypeName());
        aiSmsRecordRepository.save(aiSmsRecord);
        return aiSmsRecord;
    }

    /**
     * 回执更新
     *
     * @param aiSmsReceiptsMsg 回执信息
     */
    public void receiptsUpdate(AiSmsReceiptsMsg aiSmsReceiptsMsg) {
        //通过短信流水查询发送记录
        AiSmsRecord sendRecordBySmsSerial = aiSmsRecordRepository.queryBySmsSerial(aiSmsReceiptsMsg.getTransSerial());
        log.info("aiSmsReceiptsMsg:{};aiSmsReceiptsMsg:{}", JSON.toJSONString(aiSmsReceiptsMsg), JSON.toJSONString(sendRecordBySmsSerial));
        if (sendRecordBySmsSerial == null) {
            log.info("短信流水号smsSerial:{},短信发送记录不存在,不属于交互式短信平台发送的短信，忽略", aiSmsReceiptsMsg.getTransSerial());
            return;
        }
        //通过msgId查询是否已有发送记录绑定该msgId
        AiSmsRecord sendRecordByMsgId = this.getSendRecord(aiSmsReceiptsMsg.getMsgId());
        if (sendRecordByMsgId != null && !sendRecordBySmsSerial.getId().equals(sendRecordByMsgId.getId())) {
            log.warn("msgId错误，msgId:{}已绑定其他发送记录:{}", aiSmsReceiptsMsg.getMsgId(), JSON.toJSONString(sendRecordByMsgId));
            return;
        }

        AiSmsRecord updateRecord = new AiSmsRecord();
        updateRecord.setId(sendRecordBySmsSerial.getId());
        updateRecord.setSmsContext(aiSmsReceiptsMsg.getContent());
        updateRecord.setMessageLength(StringUtils.isNotBlank(aiSmsReceiptsMsg.getContent()) ? aiSmsReceiptsMsg.getContent().length() : 0);
        updateRecord.setSupplier(aiSmsReceiptsMsg.getChannelCode());
        updateRecord.setSendStatus(aiSmsReceiptsMsg.getStatus());
        updateRecord.setSendStatusDesc(aiSmsReceiptsMsg.getDescription());
        updateRecord.setSendOrReveivedTime(aiSmsReceiptsMsg.getSentAt());
        updateRecord.setTemplateName(aiSmsReceiptsMsg.getTitle());
        updateRecord.setMsgId(aiSmsReceiptsMsg.getMsgId());

        aiSmsRecordRepository.updateById(updateRecord);
    }


    /**
     * 短信回复处理
     *
     * @param aiSmsReplyMsg 回复消息实体
     */
    public void handReply(AiSmsReplyMsg aiSmsReplyMsg) {
        //找发送记录
        AiSmsRecord sendRecord = getSendRecord(aiSmsReplyMsg.getMsgId());
        log.info("回复的短信:{}；通过msgId找到发送记录为:{}", JSON.toJSONString(aiSmsReplyMsg), JSON.toJSONString(sendRecord));
        if (sendRecord == null) {
            log.warn("找不到对应的发送记录");
            return;
        }
        //保存回复记录
        AiSmsRecord receiveRecord = saveReplyMsg(aiSmsReplyMsg, sendRecord);
        //特殊处理 ：回复超时、已经nlu过了、短信内容非空的 发送nlu结果事件
        if (!NluStatusEnum.NLU_INIT.name().equals(receiveRecord.getNluStatus()) && StringUtils.isNotBlank(receiveRecord.getSmsContext())){
            //回复超时、已经nlu过了、短信内容非空的 发送nlu结果事件
            log.info("回复短信smsSerial,{},回复超时或已经nlu过了，发送nlu事件，此时不经过nlu,所以扩展问及标准问字段会为空",receiveRecord.getSmsSerial());
            AiSmsNluEvent aiSmsNluEvent = AiSmsNluEvent.builder()
                    .uid(receiveRecord.getUid())
                    .smsSerials(receiveRecord.getSmsSerial())
                    .smsContents(receiveRecord.getSmsContext())
                    .nluResult("")
                    .standardQuestion("")
                    .build();
            aiSmsProducer.sendAiCallResultEvent(aiSmsNluEvent);
        }
        //是第一条回复，实现流控配置X规则
        if (YESNOEnum.NO.name().equals(sendRecord.getRepayFlag())) {
            //CAS乐观锁更新
            boolean updateSuccess = updateRepayFlag(sendRecord.getId());
            if (updateSuccess) {
                sendRepayNluMq(sendRecord.getSmsSerial());
            }
        }
    }

    /**
     * 发送nlu延迟消息
     *
     * @param smsSerial 短信流水号
     */
    private void sendRepayNluMq(String smsSerial) {
        NluFlowControlConfig repayNluConfig = configs.getRepayNluConfig();
        ReplyNluMqMsg repayNluMqMsg = new ReplyNluMqMsg();
        repayNluMqMsg.setSmsSerial(smsSerial);
        repayNluMqMsg.setReplyNluConfig(repayNluConfig);
        repayNluMqProducer.sendReplyNluMsg(repayNluMqMsg);
    }

    /**
     * 回复标志位
     *
     * @param id ID
     * @return 成功标志
     */
    private boolean updateRepayFlag(Long id) {
        return aiSmsRecordRepository.updateRepayFlag(id);
    }


    /**
     * 落地回复记录
     *
     * @param aiSmsReplyMsg 回复消息实体
     * @param sendRecord    短信发送记录
     * @return 回复记录
     */
    private AiSmsRecord saveReplyMsg(AiSmsReplyMsg aiSmsReplyMsg, AiSmsRecord sendRecord) {
        String sessionId = sendRecord.getSessionId();
        AiSmsSession session = aiSmsSessionRepository.getBySessionId(sessionId);
        log.info("sessionId:{},session:{}", sessionId, JSON.toJSONString(session));
        AiSmsRecord receiveRecord = new AiSmsRecord();
        receiveRecord.setSystemSource(sendRecord.getSystemSource());
        receiveRecord.setSessionId(sendRecord.getSessionId());
        receiveRecord.setSmsSerial(aiSmsReplyMsg.getInboundId());
        receiveRecord.setStrategyTemplateCode(sendRecord.getStrategyTemplateCode());
        receiveRecord.setStrategyTemplateName(sendRecord.getStrategyTemplateName());
        receiveRecord.setUid(sendRecord.getUid());
        receiveRecord.setReceivePhone(sendRecord.getReceivePhone());
        receiveRecord.setSendTargetCode(sendRecord.getSendTargetCode());
        receiveRecord.setSendTargetName(sendRecord.getSendTargetName());
        //回复的短信不需要存通知中心短信模板，避免歧义
        //receiveRecord.setTemplateCode(sendRecord.getTemplateCode());
        //receiveRecord.setTemplateName(sendRecord.getTemplateName());
        receiveRecord.setSmsContext(aiSmsReplyMsg.getContent());
        receiveRecord.setMessageLength(StringUtils.isNotBlank(aiSmsReplyMsg.getContent()) ? aiSmsReplyMsg.getContent().length() : 0);
        receiveRecord.setSendOrReveivedTime(aiSmsReplyMsg.getDeliverAt());
        receiveRecord.setSendRole(SendRoleEnum.RECEIVE.name());
        receiveRecord.setCallRoundNum(sendRecord.getCallRoundNum());
        receiveRecord.setSupplier(aiSmsReplyMsg.getChannel());
        //nlu延时任务中使用
        receiveRecord.setSendRecordSmsSerial(sendRecord.getSmsSerial());
        receiveRecord.setMsgId(sendRecord.getMsgId());
        //回复超时
        if (aiSmsReplyMsg.getDeliverAt().after(session.getRepayDeadline())) {
            //不必要了
            receiveRecord.setNluStatus(NluStatusEnum.UNNECESSARY.name());
            receiveRecord.setNluStatusDesc(EndReasonEnum.REPLY_TIME_OUT.getDesc());
            //回收超时
            receiveRecord.setEndReason(EndReasonEnum.REPLY_TIME_OUT.name());
        } else {
            //回复未超时，再看当前发送记录下的回复记录是否已经nlu过了
            String sendNluDone = sendRecord.getSendNluDone();
            if (!YESNOEnum.NO.name().equals(sendNluDone)) {
                //不必要了,正在nlu或者已经nlu过了才回复
                receiveRecord.setNluStatus(NluStatusEnum.UNNECESSARY.name());
                receiveRecord.setNluStatusDesc(EndReasonEnum.NLU_CURRENT_REPLY_END.getDesc());
                receiveRecord.setEndReason(EndReasonEnum.NLU_CURRENT_REPLY_END.name());
            } else if (StringUtils.isBlank(aiSmsReplyMsg.getContent())) {
                //不必要了，回复内容是空的
                receiveRecord.setNluStatus(NluStatusEnum.UNNECESSARY.name());
                receiveRecord.setNluStatusDesc(EndReasonEnum.REPLY_CONTENT_IS_BLACK.getDesc());
                receiveRecord.setEndReason(EndReasonEnum.REPLY_CONTENT_IS_BLACK.name());
            } else {
                //初始化
                receiveRecord.setNluStatus(NluStatusEnum.NLU_INIT.name());
            }
        }
        receiveRecord.setTenent(sendRecord.getTenent());
        log.info("保存回复记录;{}", JSON.toJSONString(receiveRecord));
        aiSmsRecordRepository.save(receiveRecord);
        aiSmsSessionRepository.updateReceiveCount(session.getId());
        return receiveRecord;

    }

    /**
     * 查询发送记录
     *
     * @param msgId 消息id
     * @return 短信发送记录
     */
    private AiSmsRecord getSendRecord(String msgId) {
        return aiSmsRecordRepository.getSendRecord(msgId);
    }


    /**
     * nlu处理
     *
     * @param replyNluMqMsg nlu延迟消息
     */
    public void handReplyDelayNlu(ReplyNluMqMsg replyNluMqMsg) throws IOException {
        // 1、找需要nlu的短信发送记录
        String smsSerial = replyNluMqMsg.getSmsSerial();
        AiSmsRecord aiSmsRecord = aiSmsRecordRepository.queryBySmsSerial(smsSerial);
        log.info("发送记录:{}", JSON.toJSONString(aiSmsRecord));
        if (!YESNOEnum.NO.name().equals(aiSmsRecord.getSendNluDone())) {
            log.info("当前发送记录对应的回复记录正在或者已完成nlu");
            return;
        }
        AiSmsSession session = aiSmsSessionRepository.getBySessionId(aiSmsRecord.getSessionId());
        lockSendNluDoneFlag(aiSmsRecord);
        List<AiSmsRecord> needToNluRecords = aiSmsRecordRepository.queryBySendRecordSmsSerial(smsSerial);
        log.info("当前发送记录下的nlu为初始化状态的回复记录有:{}", JSON.toJSONString(needToNluRecords));

        if (CollectionUtils.isNotEmpty(needToNluRecords)) {
            //记录nlu识别结果
            List<String> nluResults = new ArrayList<>();
            //nlu识别配置
            NluFlowControlConfig repayNluConfig = replyNluMqMsg.getReplyNluConfig();
            String invokeNluType = repayNluConfig.getInvokeNluType();
            String nluName = configs.getNluTenentList().get(session.getTenent()).get(session.getNluCode());
            //初始化nlu模型会话sId
            String nluInitSid = getNluInitSid(session.getNluCode());
            if (BatchOrSingleEnum.SINGLE.name().equals(invokeNluType)) {
                nluResults = singleNlu(nluInitSid, repayNluConfig.getNluLimitCount(), session.getNluCode(), nluName, needToNluRecords);
            } else if (BatchOrSingleEnum.BATCH.name().equals(invokeNluType)) {
                nluResults = batchNlu(nluInitSid, repayNluConfig.getNluLimitCount(), session.getNluCode(), nluName, needToNluRecords);
            }
            AiSmsStrategyTemplate aiSmsStrategyTemplate = aiSmsStrategyTemplateBORepository.getByTemplateCode(session.getStrategyTemplateCode());
            //执行交互式短信发送经营计划回复客户
            this.reply(session.getSessionId(), session.getUid(), session.getReceivePhone(), nluResults, aiSmsStrategyTemplate.getBizKey());

        }
    }

    /**
     * 初始化nlu模型会话sId
     *
     * @param nluCode 模型机器人code
     * @return 初始化nlu模型会话sId
     */
    private String getNluInitSid(String nluCode) throws IOException {
        NluIdentifyResponse nluIdentifyResponse = jieTongSupplierClient.nluIdentify("", "start", nluCode);
        return Objects.nonNull(nluIdentifyResponse) && Objects.nonNull(nluIdentifyResponse.getResponseInfo()) && Objects.nonNull(nluIdentifyResponse.getResponseInfo().getResult()) ? nluIdentifyResponse.getResponseInfo().getResult().getSid() : "";

    }

    private void lockSendNluDoneFlag(AiSmsRecord aiSmsRecord) {
        AiSmsRecord updateRecord = new AiSmsRecord();
        updateRecord.setId(aiSmsRecord.getId());
        updateRecord.setSendNluDone(YESNOEnum.YES.name());
        aiSmsRecordRepository.updateById(updateRecord);
    }

    /**
     * 汇总（批量）识别
     *
     * @param nluSid         nlu模型会话id
     * @param nluLimitCount  nlu限制短信条数
     * @param nluCode        nlu模型机器人code
     * @param nluName        nlu模型机器人名称
     * @param receiveRecords 待nlu识别的短信记录
     * @return nlu识别结果
     */
    private List<String> batchNlu(String nluSid, Integer nluLimitCount, String nluCode, String nluName, List<AiSmsRecord> receiveRecords) throws IOException {
        List<String> contents = receiveRecords.stream().limit(nluLimitCount).map(AiSmsRecord::getSmsContext).collect(Collectors.toList());
        String allContent = StringUtils.join(contents, ",");
        NluIdentifyResponse nluIdentifyResponse = jieTongSupplierClient.nluIdentify(nluSid, allContent, nluCode);
        AiSmsRecord nluRecord = new AiSmsRecord();
        nluRecord.setNluCode(nluCode);
        nluRecord.setNluName(nluName);
        List<String> nluResult = setNluResult(nluRecord, nluIdentifyResponse);

        AiSmsRecord updateRecord;
        for (int i = 0; i < receiveRecords.size(); i++) {
            updateRecord = new AiSmsRecord();
            AiSmsRecord receiveRecord = receiveRecords.get(i);
            updateRecord.setId(receiveRecord.getId());
            if (i < nluLimitCount) {
                updateRecord.setNluStatus(nluRecord.getNluStatus());
                updateRecord.setNluStatusDesc(nluRecord.getNluStatusDesc());
                updateRecord.setNluSid(nluRecord.getNluSid());
                updateRecord.setNluCode(nluRecord.getNluCode());
                updateRecord.setNluName(nluRecord.getNluName());
                updateRecord.setNluResult(nluRecord.getNluResult());
                updateRecord.setStandardQuestion(nluRecord.getStandardQuestion());
            } else {
                updateRecord.setNluStatus(NluStatusEnum.UNNECESSARY.name());
                updateRecord.setNluStatusDesc(EndReasonEnum.NLU_EXCEED_LIMIT.getDesc());
                updateRecord.setEndReason(EndReasonEnum.NLU_EXCEED_LIMIT.name());
            }
            aiSmsRecordRepository.updateById(updateRecord);
        }

        sendBathNluEvent(nluLimitCount, receiveRecords, allContent, nluRecord);

        return nluResult;

    }

    /**
     * nlu批量识别模式下nlu事件消息
     * @param nluLimitCount 流控配置Y规则
     * @param receiveRecords 客户回复的短信
     * @param allContent  短信内容
     * @param nluRecord 识别结果
     */
    private void sendBathNluEvent(Integer nluLimitCount, List<AiSmsRecord> receiveRecords, String allContent, AiSmsRecord nluRecord) {
        List<String> smsSerials=new ArrayList<>();
        for (int i = 0; i < receiveRecords.size(); i++){
            AiSmsRecord aiSmsRecord = receiveRecords.get(i);
            if (i < nluLimitCount) {
                smsSerials.add(aiSmsRecord.getSmsSerial());
            }else{
                AiSmsNluEvent aiSmsNluEvent = AiSmsNluEvent.builder()
                        .uid(aiSmsRecord.getUid())
                        .smsSerials(aiSmsRecord.getSmsSerial())
                        .smsContents(aiSmsRecord.getSmsContext())
                        .nluResult("")
                        .standardQuestion("")
                        .build();
                aiSmsProducer.sendAiCallResultEvent(aiSmsNluEvent);
            }
        }
        AiSmsNluEvent aiSmsNluEvent = AiSmsNluEvent.builder()
                .uid(receiveRecords.get(0).getUid())
                .smsSerials(StringUtils.join(smsSerials, ","))
                .smsContents(allContent)
                .nluResult(StringUtils.isNotBlank(nluRecord.getNluResult()) && !"[]".equals(nluRecord.getNluResult()) ? nluRecord.getNluResult():"")
                .standardQuestion(StringUtils.isNotBlank(nluRecord.getStandardQuestion()) && !"[]".equals(nluRecord.getStandardQuestion()) ? nluRecord.getStandardQuestion():"")
                .build();
        aiSmsProducer.sendAiCallResultEvent(aiSmsNluEvent);
    }

    /**
     * 单条识别
     *
     * @param nluSid         nlu模型会话id
     * @param nluLimitCount  nlu限制短信条数
     * @param nluCode        nlu模型机器人code
     * @param nluName        nlu模型机器人名称
     * @param receiveRecords 待nlu识别的短信记录
     * @return nlu识别结果
     */
    private List<String> singleNlu(String nluSid, Integer nluLimitCount, String nluCode, String nluName, List<AiSmsRecord> receiveRecords) throws IOException {
        List<String> nluResults = new ArrayList<>();
        AiSmsRecord updateRecord;
        for (int i = 0; i < receiveRecords.size(); i++) {
            AiSmsRecord receiveRecord = receiveRecords.get(i);
            updateRecord = new AiSmsRecord();
            updateRecord.setId(receiveRecord.getId());
            if (i < nluLimitCount) {
                NluIdentifyResponse nluIdentifyResponse = jieTongSupplierClient.nluIdentify(nluSid, receiveRecord.getSmsContext(), nluCode);
                log.info("识别内容:{},识别结果:{}", receiveRecord.getSmsContext(), JSON.toJSONString(nluIdentifyResponse));
                updateRecord.setNluCode(nluCode);
                updateRecord.setNluName(nluName);
                List<String> nluResult = setNluResult(updateRecord, nluIdentifyResponse);
                nluSid = updateRecord.getNluSid();
                nluResults.addAll(nluResult);
            } else {
                updateRecord.setNluStatus(NluStatusEnum.UNNECESSARY.name());
                updateRecord.setNluStatusDesc(EndReasonEnum.NLU_EXCEED_LIMIT.getDesc());
                updateRecord.setEndReason(EndReasonEnum.NLU_EXCEED_LIMIT.name());
            }
            aiSmsRecordRepository.updateById(updateRecord);

            //发送nlu识别结果事件
            AiSmsNluEvent aiSmsNluEvent = AiSmsNluEvent.builder()
                    .uid(receiveRecord.getUid())
                    .smsSerials(receiveRecord.getSmsSerial())
                    .smsContents(receiveRecord.getSmsContext())
                    .nluResult(StringUtils.isNotBlank(updateRecord.getNluResult()) && !"[]".equals(updateRecord.getNluResult()) ? updateRecord.getNluResult():"")
                    .standardQuestion(StringUtils.isNotBlank(updateRecord.getStandardQuestion()) && !"[]".equals(updateRecord.getStandardQuestion()) ? updateRecord.getStandardQuestion():"")
                    .build();
            aiSmsProducer.sendAiCallResultEvent(aiSmsNluEvent);

        }

        return nluResults;
    }

    /**
     * 根据nlu返回状态，设置nlu状态、及结果
     *
     * @param updateRecord        nlu结果更新实体
     * @param nluIdentifyResponse nlu接口响应实体
     * @return 标准为
     */
    private List<String> setNluResult(AiSmsRecord updateRecord, NluIdentifyResponse nluIdentifyResponse) {
        List<String> nluResult = Collections.emptyList();
        if (Objects.nonNull(nluIdentifyResponse) && Objects.nonNull(nluIdentifyResponse.getResponseInfo()) && Objects.nonNull(nluIdentifyResponse.getResponseInfo().getResCode()) && "0".equals(nluIdentifyResponse.getResponseInfo().getResCode())) {
            updateRecord.setNluStatus(NluStatusEnum.NLU_SUCCESS.name());
            updateRecord.setNluSid(Objects.nonNull(nluIdentifyResponse.getResponseInfo().getResult()) ? nluIdentifyResponse.getResponseInfo().getResult().getSid() : "");
            NluResultBo nluResultBo = setNluResult(nluIdentifyResponse.getResponseInfo().getResult());
            nluResult = nluResultBo.getLastHitConditions();
            updateRecord.setNluResult(JSON.toJSONString(nluResult));
            NluStandardQuestion standardQuestion = nluService.getStandardQuestion(nluResultBo);
            if (standardQuestion.getQueryStandardQuestionSuccess()) {
                nluResult = standardQuestion.getStandardQuestion();
                updateRecord.setStandardQuestion(JSON.toJSONString(standardQuestion.getStandardQuestion()));
            }
        } else {
            updateRecord.setNluStatus(NluStatusEnum.NLU_FAIL.name());
            String nluStatusDesc = Objects.nonNull(nluIdentifyResponse) && Objects.nonNull(nluIdentifyResponse.getResponseInfo()) && Objects.nonNull(nluIdentifyResponse.getResponseInfo().getResMessage()) ? nluIdentifyResponse.getResponseInfo().getResMessage() : "";
            updateRecord.setNluStatusDesc(nluStatusDesc);
        }
        return nluResult;
    }


    private NluResultBo setNluResult(NluIdentifyResponse.ResponseInfoDTO.ResultDTO result) {
        List<String> lastHitConditions = new ArrayList<>();
        List<String> lastHitIds = new ArrayList<>();
        if (Objects.nonNull(result) && CollectionUtils.isNotEmpty(result.getResults())) {
            result.getResults().stream().filter(resultsDTO ->
                    Objects.nonNull(resultsDTO) && Objects.nonNull(resultsDTO.getIntention()) && StringUtils.isNotBlank(resultsDTO.getIntention().getLastHitCondition()) && StringUtils.isNotBlank(resultsDTO.getIntention().getLastHitId())
            ).forEach(resultsDTO -> {
                lastHitConditions.add(resultsDTO.getIntention().getLastHitCondition());
                lastHitIds.add(resultsDTO.getIntention().getLastHitId());
            });
        }
        return NluResultBo.builder().lastHitConditions(lastHitConditions).lastHitIds(lastHitIds).build();
    }


    /**
     * 获取模板参与列表
     *
     * @param paramsList 参数
     * @param content    短信模板
     * @return 模板参与列表
     */
    public List<KeyValueItem> convertSmsParams(String paramsList, String content) {
        return ParamUtils.fetchParamKeys(paramsList, content).stream().distinct().map(key -> new KeyValueItem(key, key)
        ).collect(Collectors.toList());
    }


}

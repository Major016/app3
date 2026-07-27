package cn.caijiajia.collectioncore.listener;

import cn.caijiajia.campaignconf.common.cockpit.constant.DeletedEnum;
import cn.caijiajia.collectioncore.common.req.AiCallAssistRequest;
import cn.caijiajia.collectioncore.common.req.AiCallQueryResultRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendGetwayRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendRequestV2;
import cn.caijiajia.collectioncore.common.req.aibot.SystemPromptInfo;
import cn.caijiajia.collectioncore.common.req.aibot.UserPromptInfo;
import cn.caijiajia.collectioncore.common.resp.AiCallAssistResp;
import cn.caijiajia.collectioncore.common.resp.AiCallSendGetWayResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.config.structmap.RobotDispatcherMapper;
import cn.caijiajia.collectioncore.domain.bo.AiCallMobileInfoBo;
import cn.caijiajia.collectioncore.domain.bo.ParamExecuteContext;
import cn.caijiajia.collectioncore.domain.enums.*;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBaseInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreInfo;
import cn.caijiajia.collectioncore.producer.AiCallProducer;
import cn.caijiajia.collectioncore.repository.AiCallRecordBORepository;
import cn.caijiajia.collectioncore.repository.AiCallTemplateBORepository;
import cn.caijiajia.collectioncore.repository.AiTimbreRepository;
import cn.caijiajia.collectioncore.service.aibot.AiRobotGrayReleaseService;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.feign.CallAssistFeignClient;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.util.ConnectRateExtendInfoHelper;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.collectioncore.util.DynamicParamsUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.robotdispatcher.common.req.SingleImportReq;
import cn.caijiajia.robotdispatcher.common.resp.SingleImportResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.math.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 贷后ai外呼任务推送动作流量削峰监听
 *
 * @author liuxiang2640
 * @date 2024/10/9
 */
@Component
@Slf4j
public class DhAiCallTaskFlowPeakShavingListener {

    private static final String INTERNAL_STAFF_SELF_MOBILE_KEY = "brMobile";
    private static final String INTERNAL_STAFF_THIRD_MOBILE_KEY = "sfMobile";
    private static final String USER_RELATION_SELF = "USER_RELATION_SELF";

    private final ScheduledExecutorService dhAiCallTaskRetryExecutor = Executors.newSingleThreadScheduledExecutor();


    @Resource
    private CollectionCoreService collectionCoreService;
    @Resource
    private Configs config;
    @Resource
    private AiCallProducer aiCallProducer;
    @Resource(name = "dhAiCallTaskPushSupplierExecutor")
    private ThreadPoolTaskExecutor dhAiCallTaskPushSupplierExecutor;
    @Resource
    private AiCallRecordBORepository aiCallRecordBORepository;
    @Resource
    private AiCallTemplateBORepository aiCallTemplateBORepository;
    @Resource
    private AiCallRecordMapper aiCallRecordMapper;
    @Resource
    private CallAssistFeignClient callAssistFeignClient;
    @Resource
    private CollectionGatewayAdaptor collectionGatewayAdaptor;
    @Resource
    private AiTimbreRepository aiTimbreRepository;
    @Resource
    private SwitchConfigs switchConfigs;
    @Resource
    private cn.caijiajia.robotdispatcher.feignclient.AiCallFeignClient robotdispatcherAiCallFeignClient;
    @Resource
    private RobotDispatcherMapper robotDispatcherMapper;

    @Autowired
    private ConnectRateExtendInfoHelper connectRateExtendInfoHelper;

    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;

    @Autowired
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;

    @Autowired
    private AiRobotGrayReleaseService aiRobotGrayReleaseService;

    /**
     * 贷后AI外呼任务推送削峰平稳消费
     *
     * @param msg 消息
     */
    public void consume(@Payload AiCallSendRequestV2 msg) {
        dhAiCallTaskPushSupplierExecutor.execute(() ->
        {
            try {
                this.dhAiCallTaskPush(msg);
            } catch (Exception e) {
                log.warn("DhAiCallTaskFlowPeakShavingListener.consume fail,msg,{}", JSON.toJSONString(msg), e);
            }
        });
    }

    /**
     * 外呼任务组装推送，内部处理各种异常，异常状态落地
     *
     * @param aiCallSendReq 请求参数
     */
    private void dhAiCallTaskPush(AiCallSendRequestV2 aiCallSendReq) {
        log.info("DhAiCallTaskFlowPeakShavingListener, 接受消息内容为：{}", JSONObject.toJSONString(aiCallSendReq));
        String bizSerial = aiCallSendReq.getActionSerial();
        String uid = aiCallSendReq.getUid();
        String caseNumber = aiCallSendReq.getCaseNumber();
        AiCallTemplate aiCallTemplate = getAiCallTemplate(aiCallSendReq.getTemplateCode(), bizSerial);
        if (aiCallTemplate == null) {
            log.warn("bizSerial,{}获取模板异常，结束推送流程", uid);
            return;
        }
        //上游传参使用透传手机号
        if (aiCallTemplate.getOutbondTarget().equals("EXTERNAL_PARAM") && StringUtils.isBlank(aiCallSendReq.getPhoneNumber())) {
            log.warn("上游透传手机号为空bizSerial:{}", bizSerial);
            return;
        }
        AiCallRecord aiCallRecordAdd = initAiCallRecord(aiCallSendReq, bizSerial, uid, caseNumber, aiCallTemplate);
        String mobile = null;
        //获取手机号
        if (aiCallTemplate.getOutbondTarget().equals("EXTERNAL_PARAM")) {
            mobile = aiCallSendReq.getPhoneNumber();
            aiCallRecordAdd.setUserRelation("EXTERNAL_PARAM");
        } else {
            AiCallMobileInfoBo mobileInfo = getAiCallMobileInfo(bizSerial, uid, aiCallTemplate, aiCallRecordAdd);
            mobile = mobileInfo != null ? mobileInfo.getMobile() : null;
        }
        log.info("手机号mobile:{}", mobile);
        if (StringUtils.isBlank(mobile)) {
            log.warn("bizSerial,{}获取手机号异常，结束推送流程", bizSerial);
            collectionCoreService.sendCallResult(aiCallRecordAdd);
            return;
        }
        aiCallRecordAdd.setMobile(mobile);
        //呼叫辅助策略
        AllowCallEnum allowCall = isAllowCall(bizSerial, uid, aiCallTemplate, aiCallRecordAdd, mobile, aiCallSendReq.getRetryCount());
        if (AllowCallEnum.RETRY == allowCall) {
            log.warn("bizSerial,{}呼叫辅助需要重试，发起异步重新推送流程", bizSerial);
            aiCallSendReq.setRetryCount(aiCallSendReq.getRetryCount() == null ? 1 : aiCallSendReq.getRetryCount() + 1);
            submitRetryCall(aiCallSendReq);
            return;
        }
        if (AllowCallEnum.REJECT == allowCall) {
            log.warn("bizSerial,{}呼叫辅助拦截，结束推送流程", bizSerial);
            collectionCoreService.sendCallResult(aiCallRecordAdd);
            return;
        }
        //外呼时段
        if (!inCallTime(bizSerial, aiCallRecordAdd)) {
            log.warn("bizSerial,{}非外呼时段，结束推送流程", bizSerial);
            collectionCoreService.sendCallResult(aiCallRecordAdd);
            return;
        }
        //uid黑名单
        if (uidIsBlack(bizSerial, uid, aiCallRecordAdd)) {
            log.warn("bizSerial,{}；uid,{};uid黑名单，结束推送流程", bizSerial, uid);
            collectionCoreService.sendCallResult(aiCallRecordAdd);
            return;
        }
        //手机号黑名单
        if (mobileIsBlack(bizSerial, uid, aiCallRecordAdd, mobile)) {
            log.warn("bizSerial,{}；uid,{}手机号黑名单，结束推送流程", bizSerial, uid);
            collectionCoreService.sendCallResult(aiCallRecordAdd);
            return;
        }
        //模板扩展参数输入项获取
        Map<String, String> param = getTemplateParam(bizSerial, uid, aiCallTemplate, aiCallRecordAdd, aiCallSendReq.getAiDecision());
        if (StringUtils.isNotBlank(aiCallTemplate.getParamList()) && param == null) {
            log.warn("bizSerial,{}；uid,{}；获取模板扩展参数异常，结束推送流程", bizSerial, uid);
            collectionCoreService.sendCallResult(aiCallRecordAdd);
            return;
        }
        //获取联系人姓名
        String uidName = this.getUidName(uid, aiCallRecordAdd, bizSerial);
        if (StringUtils.isBlank(uidName)) {
            log.warn("bizSerial,{}；uid,{}；获取用户姓名异常，结束推送流程", bizSerial, uid);
            collectionCoreService.sendCallResult(aiCallRecordAdd);
            return;
        }
        //查询contId,转人工需要
        Long contId = collectionCoreService.getContId(caseNumber, mobile);
        aiCallRecordAdd.setContId(contId);
        //初始化落地外呼流水记录
        log.info("初始化记录,{}", JSON.toJSONString(aiCallRecordAdd));
        int save = aiCallRecordMapper.save(aiCallRecordAdd);
        log.info("save value {}", save);

        //音色校验
        String audioKey = aiCallSendReq.getAudioKey();
        if (StringUtils.isNotBlank(aiCallTemplate.getChannelCode()) && aiCallTemplate.getChannelCode().startsWith("shuhe") && StringUtils.isBlank(audioKey)) {
            // 处理透传参数
            String aiRobotId = aiCallTemplate.getChannelTemplateCode();
            // 查询机器人基础信息
            Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
            condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
            if (aiRobotBaseInfo != null) {
                // 调灰度服务获取机器人版本信息
                AiRobotVersionInfo aiRobotVersionInfo = aiRobotGrayReleaseService.selectRobotVersion(uid, aiRobotId);
                String aiRobotTimbreKey = aiRobotVersionInfo.getAiRobotTimbreKey();
                aiCallSendReq.setAudioKey(aiRobotTimbreKey);
            }
        }
        if (StringUtils.isNotBlank(aiCallSendReq.getAudioKey()) && switchConfigs.getAiTimbreSwitch() == 1) {
            aiTimbreRepository.addAiCallRecordTimbre(aiCallSendReq.getActionSerial(), aiCallSendReq.getAudioKey(), aiCallSendReq.getAudioSpeed(), aiCallSendReq.getAudioVolume(), AiCallTenantEnum.DH.name());
            AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoByAudioKey(aiCallSendReq.getAudioKey(), AiTimbreInfo.STATUS_ONLINE);
            if (Objects.isNull(aiTimbreInfo)) {
                log.warn("贷后AI外呼，音色错误，audioKey,{}，orderId,{}", aiCallSendReq.getAudioKey(), aiCallSendReq.getTaskId());
                aiCallSendReq.setAudioKey(null);
                aiCallSendReq.setAudioSpeed(null);
                aiCallSendReq.setAudioVolume(null);
                aiCallSendReq.setTtsChannel(null);
                aiCallSendReq.setTtsChannelProperties(null);
            } else {
                if (Objects.nonNull(aiCallSendReq.getAudioSpeed())) {
                    if (aiCallSendReq.getAudioSpeed() < -500 || aiCallSendReq.getAudioSpeed() > 500) {
                        log.warn("贷后AI外呼，语速错误，audioSpeed,{}，actionSerial,{}", aiCallSendReq.getAudioSpeed(), aiCallSendReq.getActionSerial());
                        aiCallSendReq.setAudioSpeed(null);
                    }
                }
                if (Objects.nonNull(aiCallSendReq.getAudioVolume())) {
                    if (aiCallSendReq.getAudioVolume() < 0 || aiCallSendReq.getAudioVolume() > 100) {
                        log.warn("贷后AI外呼，音量错误，audioVolume,{}，actionSerial,{}", aiCallSendReq.getAudioVolume(), aiCallSendReq.getActionSerial());
                        aiCallSendReq.setAudioVolume(null);
                    }
                }
                aiCallSendReq.setTtsChannel(aiTimbreInfo.getType());
                aiCallSendReq.setTimbreMode(aiTimbreInfo.getTimbreMode());
                aiCallSendReq.setTtsChannelProperties(config.getTtsPropertiesConf().get(aiTimbreInfo.getType()));
            }
        }
        //推送供应商
        AiCallSendGetWayResp aiCallSendGetWayResp = pushSupplier(bizSerial, uid, caseNumber, aiCallTemplate, mobile, param, uidName, contId, aiCallRecordAdd.getPhoneCircuitPrefix(), aiCallRecordAdd.getCallingNumber(),
                aiCallSendReq.getAudioKey(), aiCallSendReq.getAudioSpeed(), aiCallSendReq.getAudioVolume(), aiCallSendReq.getTtsChannel(),aiCallSendReq.getTtsChannelProperties(),aiCallSendReq.getTimbreMode(),aiCallRecordAdd.getId());
        //推送结果处理
        boolean pushSuccess = aiCallSendGetWayResp != null && aiCallSendGetWayResp.getCode() == 200;
        AiCallRecord updateRecord = new AiCallRecord();
        updateRecord.setId(aiCallRecordAdd.getId());
        if (pushSuccess) {
            updateRecord.setCallStatus(CallStatus.WAITING.name());
            updateRecord.setStatusDetail(StatusDetail.SUCCESS.name());
        } else {
            updateRecord.setExecStatus(ExecStatus.FAIL.name());
            updateRecord.setCallStatus(CallStatus.ERROR.name());
            updateRecord.setStatusDetail(StatusDetail.ERROR_CORE.name());
        }
        aiCallRecordMapper.updateByPrimaryKey(updateRecord);
        if (pushSuccess) {
            AiCallQueryResultRequest aiCallQueryResultRequest = AiCallQueryResultRequest.builder()
                    .bizSerial(bizSerial)
                    .templateCode(aiCallTemplate.getChannelTemplateCode())
                    .channelAccount(aiCallTemplate.getChannelAccount())
                    .build();
            aiCallProducer.sendCallBackTimeOutListeningMsg(aiCallQueryResultRequest, AiCallTenantEnum.DH.name());
        } else {
            //推送失败，发送外呼结果事件
            aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
            aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
            aiCallRecordAdd.setStatusDetail(StatusDetail.ERROR_CORE.name());
            collectionCoreService.sendCallResult(aiCallRecordAdd);
        }
    }

    /**
     * 外呼任务推送供应商
     *
     * @param bizSerial          任务流水号
     * @param uid                客户uid
     * @param caseNumber         贷后ares客户号
     * @param aiCallTemplate     模板
     * @param mobile             手机号
     * @param param              案件参数
     * @param uidName            客户姓名
     * @param contId             贷后ares contId
     * @param phoneCircuitPrefix 线路前缀
     * @param callingNumber      主叫号码
     * @return 推送结果
     */
    private AiCallSendGetWayResp pushSupplier(String bizSerial, String uid, String caseNumber, AiCallTemplate aiCallTemplate, String mobile, Map<String, String> param, String uidName,
                                              Long contId, String phoneCircuitPrefix, String callingNumber, String audioKey, Integer audioSpeed, Integer audioVolume, String ttsChannel,
                                              Map<String, Object> ttsChannelProperties,String timbreMode,Long id) {
        AiCallSendGetwayRequest aiCallSendGetwayRequest = AiCallSendGetwayRequest.builder()
                .templateCode(aiCallTemplate.getChannelTemplateCode())
                .channelAccount(aiCallTemplate.getChannelAccount())
                .bizSerial(bizSerial)
                .mobile(mobile)
                .uid(uid)
                .name(uidName)
                .caseNumber(caseNumber)
                .contId(contId)
                .outbondTarget(config.getOutboundObject().get(aiCallTemplate.getOutbondTarget()))
                .properties(param)
                .phoneCircuitPrefix(phoneCircuitPrefix)
                .callingNumber(callingNumber)
                .audioKey(audioKey)
                .audioVolume(audioVolume)
                .audioSpeed(audioSpeed)
                .ttsChannel(ttsChannel)
                .ttsChannelProperties(ttsChannelProperties)
                .build();
        AiCallSendGetWayResp aiCallSendGetWayResp = null;

        // 判断是否为数禾自研供应商(channelCode 以 shuhe 开头)
        if (StringUtils.isNotBlank(aiCallTemplate.getChannelCode()) && aiCallTemplate.getChannelCode().startsWith("shuhe")) {
            log.info("贷后AI外呼任务推送，使用数禾自研供应商，channelCode:{},bizSerial:{}", aiCallTemplate.getChannelCode(), bizSerial);
            if(StringUtils.isNotBlank(ttsChannel) && StringUtils.isNotBlank(audioKey)){
                aiCallSendGetwayRequest.setAudioKey(ttsChannel + "_"+ timbreMode + "_"+ audioKey);
            }

            try {
                // 转换请求对象
                SingleImportReq singleImportReq = robotDispatcherMapper.toSingleImportReq(aiCallSendGetwayRequest);
                log.info("数禾自研供应商请求参数,channelCode:{},bizSerial:{},singleImportReq:{}",
                        aiCallTemplate.getChannelCode(), bizSerial, JSON.toJSONString(singleImportReq));

                // 处理透传参数
                String aiRobotId = aiCallTemplate.getChannelTemplateCode();

                // 查询机器人基础信息
                Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
                condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
                AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);

                if (aiRobotBaseInfo != null) {
                    // 调灰度服务获取机器人版本信息
                    AiRobotVersionInfo aiRobotVersionInfo = aiRobotGrayReleaseService.selectRobotVersion(uid, aiRobotId);
                    Long aiRobotVersionId = aiRobotVersionInfo.getId();
                    singleImportReq.setTenant(aiRobotVersionInfo.getTenant());// 租户
                    singleImportReq.setPlatform(aiRobotVersionInfo.getPlatform());// 平台
                    singleImportReq.setAgentId(aiRobotVersionInfo.getAgentId());// 智能体

                    Map<String, String> properties = singleImportReq.getProperties();

                    JSONObject aiRobotCharacter = JSON.parseObject(aiRobotVersionInfo.getAiRobotCharacter());


                    if (NumberUtils.INTEGER_ONE.equals(aiRobotBaseInfo.getDataFlag())) {

                        //用户提示词
                        UserPromptInfo userPromptInfo = JSON.parseObject(aiRobotVersionInfo.getUserPromptInfo(), UserPromptInfo.class);

                        //系统提示词
                        SystemPromptInfo systemPromptInfo = JSON.parseObject(aiRobotVersionInfo.getSystemPromptInfo(), SystemPromptInfo.class);


                        //所有的用户参数
                        List<String> allParamList = JSON.parseArray(Optional.ofNullable(aiRobotVersionInfo.getUserData()).orElse("[]"), String.class);

                        //用户真实配置的参数key
                        Set<String> userConfigParamKeys = DynamicParamsUtil.getParamKeys(userPromptInfo.getOpeningSpeech(), userPromptInfo.getDialogueProcess(),systemPromptInfo.getOpeningSpeech(),systemPromptInfo.getProcessPrompt());

                        //机器人真实所用的参数列表,包含textengine需要实现系统参数(textengine 引用collectioncore_ai_template_params_config这个配置自己过滤需要实现的系统参数)
                        properties.put("aiRobotParams", JSON.toJSONString(userConfigParamKeys.stream()
                                .filter(params ->  !Optional.ofNullable(config.getAiCallTemplateParamsConfig()
                                        .getSystemIgnoreParams()).orElseGet(ArrayList::new).contains(params))
                                .filter(allParamList::contains).collect(Collectors.toList())));

                        //系统提示词-分段flag 0: 不分段 1: 分段
                        properties.put("systemPromptStageFlag", systemPromptInfo.getStageFlag());

                        //机器人uuid
                        properties.put("aiRobotId",aiRobotVersionInfo.getAiRobotId());

                        //机器人版本主键
                        properties.put("aiRobotVersionId",aiRobotVersionInfo.getId().toString());


                    } else {
                        // 机器人性格
                        properties.put("personalityType", aiRobotCharacter.get("personalityType").toString());
                        // 机器人职业
                        properties.put("occupation", aiRobotCharacter.get("occupation").toString());
                        // 机器人情绪
                        properties.put("emotions", aiRobotCharacter.get("emotion").toString());
                        // 机器人对话规则
                        properties.put("robotDialogueRule", aiRobotVersionInfo.getAiRobotDialogueProcess());
                        // 机器人对话限制
                        properties.put("aiRobotDialogueLimit", aiRobotVersionInfo.getAiRobotDialogueLimit());
                        // 机器人特殊场景
                        properties.put("aiRobotSpecialScene", aiRobotVersionInfo.getAiRobotSpecialScene());
                    }

                    // 新老数据Flag  0-老版本数据，1-新版本数据
                    properties.put("dataFlag", aiRobotBaseInfo.getDataFlag().toString());

                    // 总结模型id
                    properties.put("summaryId", aiRobotVersionInfo.getSummaryId());
                    // 对话模型id
                    properties.put("llmId", aiRobotVersionInfo.getLlmId());
                    // 机器人的外呼类型
                    properties.put("robotBusinessType", aiRobotVersionInfo.getBusinessType());


                    String outboundTarget = singleImportReq.getOutbondTarget();
                    if (AiTaskOutboundObjectTypeEnum.PHONE_TYPE_REGISTER_PHONE.getDesc().equals(outboundTarget)) {
                        singleImportReq.setOutbondTarget("BR");
                    } else {
                        singleImportReq.setOutbondTarget("SF");
                    }

                    // 更新机器人版本id
                    AiCallRecord updateRecord = new AiCallRecord();
                    updateRecord.setId(id);
                    updateRecord.setRobotVersionId(aiRobotVersionId);
                    aiCallRecordMapper.updateByPrimaryKey(updateRecord);
                }

                // 调用 robotdispatcher 接口
                SingleImportResp singleImportResp = robotdispatcherAiCallFeignClient.singleImport(singleImportReq);
                log.info("数禾自研供应商响应结果,channelCode:{},bizSerial:{},singleImportResp:{}",
                        aiCallTemplate.getChannelCode(), bizSerial, JSON.toJSONString(singleImportResp));

                // 转换响应对象
                aiCallSendGetWayResp = robotDispatcherMapper.toAiCallSendGetWayResp(singleImportResp);

            } catch (Exception e) {
                log.error("贷后AI外呼任务推送，调用数禾自研供应商异常，channelCode:{},bizSerial:{}",
                        aiCallTemplate.getChannelCode(), bizSerial, e);
            }
        } else {
            // 使用原有的网关逻辑
            try {
                aiCallSendGetWayResp = collectionGatewayAdaptor.sendMsg(aiCallTemplate.getChannelCode(),
                        AiChannelApiEnum.AI_CALL_SEND, JSON.toJSONString(aiCallSendGetwayRequest), AiCallSendGetWayResp.class);
            } catch (Exception e) {
                log.error("贷后AI外呼任务推送，调用网关异常，bizSerial,{}", bizSerial, e);
            }
        }
        return aiCallSendGetWayResp;
    }

    /**
     * 获取uid对应的名字
     *
     * @param uid             uid
     * @param aiCallRecordAdd 任务流水
     * @param bizSerial       流水号
     * @return 获取uid对应的名字
     */
    private String getUidName(String uid, AiCallRecord aiCallRecordAdd, String bizSerial) {
        //获取联系人姓名
        try {
            String name = collectionCoreService.getName(uid);
            if (StringUtils.isBlank(name)) {
                aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
                aiCallRecordAdd.setStatusDetail(StatusDetail.GET_UID_NAME_FAIL.name());
                aiCallRecordMapper.save(aiCallRecordAdd);
            }
            return name;
        } catch (Exception e) {
            log.warn("getName exception,uid:{};bizSerial,{}", uid, bizSerial, e);
            aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
            aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
            aiCallRecordAdd.setStatusDetail(StatusDetail.GET_UID_NAME_FAIL.name());
            aiCallRecordMapper.save(aiCallRecordAdd);
        }
        return null;
    }

    /**
     * 获取模板参数
     *
     * @param bizSerial       流水号
     * @param uid             用户uid
     * @param aiCallTemplate  模板
     * @param aiCallRecordAdd 外呼记录
     * @param aiDecision 是否为大小脑 true 是;null or false 不是
     * @return 模板参数
     */
    private Map<String, String> getTemplateParam(String bizSerial, String uid, AiCallTemplate aiCallTemplate, AiCallRecord aiCallRecordAdd, Boolean aiDecision) {
        //短信模板配置的参数
        Map<String, String> param = new HashMap<>();
        if (StringUtils.isNotBlank(aiCallTemplate.getParamList())) {
            try {
                List<String> paramKeys = Arrays.asList(aiCallTemplate.getParamList().split(","));
                param = collectionCoreService.getParam(paramKeys, bizSerial, ParamExecuteContext.builder()
                        .bizSerial(bizSerial)
                        .aiDecision(aiDecision)
                        .uid(uid)
                        .mobile(aiCallRecordAdd.getMobile())
                        .tenant(aiCallTemplate.getTenant())
                        .aiCallTemplateCode(aiCallTemplate.getTemplateCode())
                        .build());
                aiCallRecordAdd.setParam(JSON.toJSONString(param));
                if (param == null) {
                    aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                    aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
                    aiCallRecordAdd.setStatusDetail(StatusDetail.GET_TASK_PARAM_FAIL.name());
                    aiCallRecordMapper.save(aiCallRecordAdd);
                    return null;
                }
                for (String paramKey : paramKeys) {
                    //因为供应商对模板中的参数都是强校验，如果为空则接口就报错了，所以此处快速失败原则
                    if (StringUtils.isBlank(param.get(paramKey))) {
                        aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                        aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
                        aiCallRecordAdd.setStatusDetail(StatusDetail.GET_TASK_PARAM_FAIL.name());
                        aiCallRecordMapper.save(aiCallRecordAdd);
                        return null;
                    }
                }
            } catch (Exception e) {
                log.warn("贷后获取案件扩展参数失败,bizSerial,{}", bizSerial, e);
                aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
                aiCallRecordAdd.setStatusDetail(StatusDetail.GET_TASK_PARAM_FAIL.name());
                aiCallRecordMapper.save(aiCallRecordAdd);
                return null;
            }
        }
        return param;
    }

    /**
     * 获取手机号
     *
     * @param bizSerial       流水号
     * @param uid             用户uid
     * @param aiCallTemplate  模板
     * @param aiCallRecordAdd 任务记录
     * @return 手机号信息
     */
    private AiCallMobileInfoBo getAiCallMobileInfo(String bizSerial, String uid, AiCallTemplate aiCallTemplate, AiCallRecord aiCallRecordAdd) {
        AiCallMobileInfoBo internalStaffMobileInfo = getInternalStaffMobileInfo(uid, aiCallTemplate);
        if (Objects.nonNull(internalStaffMobileInfo)) {
            aiCallRecordAdd.setUserRelation(internalStaffMobileInfo.getUserRelation());
            return internalStaffMobileInfo;
        }

        AiCallMobileInfoBo mobileInfo;
        boolean isGray = grayCheck();
        try {
            if(isGray) {
                mobileInfo = collectionCoreService.getMobileInfoV2(uid, aiCallTemplate.getOutbondTarget());
            } else {
                mobileInfo = collectionCoreService.getMobileInfo(uid, aiCallTemplate.getOutbondTarget());
            }
        } catch (Exception e) {
            log.error("getMobileInfo exception,uid:{};bizSerial,{}, isGray:{}", uid, bizSerial, isGray, e);
            aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
            aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
            aiCallRecordAdd.setStatusDetail(StatusDetail.GET_UID_PHONE_FAIL.name());
            aiCallRecordMapper.save(aiCallRecordAdd);
            return null;
        }
        aiCallRecordAdd.setUserRelation(mobileInfo.getUserRelation());
        return mobileInfo;
    }

    /**
     * 获取内部员工测试手机号。
     *
     * @param uid            用户uid
     * @param aiCallTemplate 模板
     * @return 手机号信息
     */
    private AiCallMobileInfoBo getInternalStaffMobileInfo(String uid, AiCallTemplate aiCallTemplate) {
        Map<String, String> internalStaffVariate = Optional.ofNullable(config.getAiInternalStaffVariate())
                .map(aiInternalStaffVariate -> aiInternalStaffVariate.get(uid))
                .orElse(null);
        if (Objects.isNull(internalStaffVariate) || Objects.isNull(aiCallTemplate)) {
            return null;
        }

        boolean self = AiTaskOutboundObjectTypeEnum.PHONE_TYPE_REGISTER_PHONE.getCode().equals(aiCallTemplate.getOutbondTarget());
        return AiCallMobileInfoBo.builder()
                .mobile(internalStaffVariate.get(self ? INTERNAL_STAFF_SELF_MOBILE_KEY : INTERNAL_STAFF_THIRD_MOBILE_KEY))
                .userRelation(self ? USER_RELATION_SELF : aiCallTemplate.getOutbondTarget())
                .build();
    }

    private boolean grayCheck() {
        Integer grayScale = config.getAiCallDhMobileV2();
        if (grayScale == null || grayScale == 0) {
            return false;
        }
        if (grayScale == 100) {
            return true;
        }
        return RandomUtils.nextInt(100) < grayScale;
    }

    /**
     * 手机号黑名单
     *
     * @param bizSerial       流水号
     * @param uid             用户uid
     * @param aiCallRecordAdd 外呼记录
     * @param mobile          手机号
     * @return 是否手机号黑名单
     */
    private boolean mobileIsBlack(String bizSerial, String uid, AiCallRecord aiCallRecordAdd, String mobile) {
        //手机号黑名单校验
        boolean mobileIsOnTheBlacklist = collectionCoreService.mobileIsOnTheBlacklist(mobile);
        if (mobileIsOnTheBlacklist) {
            log.warn("uid,{}命中手机号黑名单 bizSerial:{}", uid, bizSerial);
            aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
            aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
            aiCallRecordAdd.setStatusDetail(StatusDetail.BLACKLIST_MOBILE.name());
            aiCallRecordMapper.save(aiCallRecordAdd);
        }
        return mobileIsOnTheBlacklist;
    }

    /**
     * uid黑名单
     *
     * @param bizSerial       流水号
     * @param uid             用户uid
     * @param aiCallRecordAdd 外呼记录
     * @return uid黑名单
     */
    private boolean uidIsBlack(String bizSerial, String uid, AiCallRecord aiCallRecordAdd) {
        //uid黑名单校验
        boolean uidIsOnTheBlacklist = collectionCoreService.uidIsOnTheBlacklist(uid);
        if (uidIsOnTheBlacklist) {
            log.warn("uid命中用户黑名单,uid,{}; bizSerial:{}", uid, bizSerial);
            aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
            aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
            aiCallRecordAdd.setStatusDetail(StatusDetail.BLACKLIST_UID.name());
            aiCallRecordMapper.save(aiCallRecordAdd);
        }
        return uidIsOnTheBlacklist;
    }

    /**
     * 是否在外呼时段
     *
     * @param bizSerial       流水号
     * @param aiCallRecordAdd 外呼记录
     * @return 是否在外呼时段
     */
    private boolean inCallTime(String bizSerial, AiCallRecord aiCallRecordAdd) {
        //外呼时段校验
        boolean inRange = collectionCoreService.withinTheOutboundCallTimeRange();
        if (!inRange) {
            log.warn("不在外呼时段 bizSerial:{}", bizSerial);
            aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
            aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
            aiCallRecordAdd.setStatusDetail(StatusDetail.ILLEGAL_PERIOD.name());
            aiCallRecordMapper.save(aiCallRecordAdd);
        }
        return inRange;
    }

    /**
     * 策略是否允许外呼
     *
     * @param bizSerial       流水号
     * @param uid             用户id
     * @param aiCallTemplate  模板
     * @param aiCallRecordAdd 外呼记录
     * @param mobile          手机号
     * @return 策略是否允许外呼
     */
    private AllowCallEnum isAllowCall(String bizSerial, String uid, AiCallTemplate aiCallTemplate, AiCallRecord aiCallRecordAdd, String mobile, Integer retryCount) {
        //执行呼叫辅助策略
        Map<String, Boolean> callAssistSwitch = config.getCallAssistSwitch();
        if (null != callAssistSwitch && callAssistSwitch.get(aiCallTemplate.getChannelCode())) {
            AiCallAssistRequest aiCallAssistRequest = this.buildCallAssistVo(bizSerial, uid, mobile, aiCallTemplate.getChannelCode());
            AiCallAssistResp aiCallAssistResp = null;
            try {
                log.info("V3 aiCallAssist req:{}", JSON.toJSONString(aiCallAssistRequest));
                aiCallAssistResp = callAssistFeignClient.aiCallAssist(aiCallAssistRequest);
                log.info("V3 aiCallAssist response:{}", JSON.toJSONString(aiCallAssistResp));
            } catch (Exception e) {
                log.warn("调用callAssist呼叫辅助接口异常;bizSerial,{}", bizSerial, e);
                if(retryCount != null && retryCount > 1) {
                    log.warn("呼叫辅助重试超过3次:{}", JSON.toJSONString(aiCallAssistResp));
                    aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                    aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
                    aiCallRecordAdd.setStatusDetail(StatusDetail.NOT_ALLOW_CALL.name());
                    aiCallRecordMapper.save(aiCallRecordAdd);
                    return AllowCallEnum.REJECT;
                }
                // 可以重试
                return AllowCallEnum.RETRY;
            }
            if(Objects.isNull(aiCallAssistResp) || Objects.isNull(aiCallAssistResp.getIsAllowCall())) {
                log.warn("呼叫辅助无结果:{}", JSON.toJSONString(aiCallAssistResp));
                if(retryCount != null && retryCount > 1) {
                    log.warn("呼叫辅助重试超过3次:{}", JSON.toJSONString(aiCallAssistResp));
                    aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                    aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
                    aiCallRecordAdd.setStatusDetail(StatusDetail.NOT_ALLOW_CALL.name());
                    aiCallRecordMapper.save(aiCallRecordAdd);
                    return AllowCallEnum.REJECT;
                }
                // 可以重试
                return AllowCallEnum.RETRY;
            }
            //策略显式允许外呼才进行任务推送
            if (Objects.nonNull(aiCallAssistResp) && Objects.nonNull(aiCallAssistResp.getIsAllowCall()) && aiCallAssistResp.getIsAllowCall()) {
                aiCallRecordAdd.setPhoneCircuitPrefix(aiCallAssistResp.getPhoneCircuitPrefix());
                aiCallRecordAdd.setCallingNumber(aiCallAssistResp.getCallingNumber());
            } else {
                log.warn("呼叫辅助拦截:{}", JSON.toJSONString(aiCallAssistResp));
                aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
                aiCallRecordAdd.setStatusDetail(StatusDetail.NOT_ALLOW_CALL.name());
                aiCallRecordMapper.save(aiCallRecordAdd);
                return AllowCallEnum.REJECT;
            }
        }
        return AllowCallEnum.ALLOW;
    }

    private AiCallRecord initAiCallRecord(AiCallSendRequestV2 aiCallSendReq, String bizSerial, String uid, String caseNumber, AiCallTemplate aiCallTemplate) {
        //初始化外呼记录
        AiCallRecord aiCallRecordAdd = AiCallRecord.builder()
                .uid(uid)
                .outboundObject(aiCallTemplate.getOutbondTarget())
                .bizPlanSerial(aiCallSendReq.getBizSerial())
                .bizSerial(bizSerial)
                .callSerial(bizSerial)
                .actionMode(AiCallTaskPushTypeEnum.OUTBOUNDCALL_SEND.name())
                .templateCode(aiCallTemplate.getTemplateCode())
                .templateName(aiCallTemplate.getTemplateName())
                .taskId(aiCallSendReq.getTaskId())
                .channelCode(aiCallTemplate.getChannelCode())
                .channelName(aiCallTemplate.getChannelName())
                .tenant("HB")
                .delFlag(true)
                .caseNumber(caseNumber)
                .execStatus(ExecStatus.PROCESSING.name())
                .build();
        return aiCallRecordAdd;
    }

    private AiCallTemplate getAiCallTemplate(String templateCode, String bizSerial) {
        //1、幂等校验-查询该流水号在record里面是否存在
        AiCallRecord aiCallRecord = aiCallRecordBORepository.queryRecordByBizSerial(bizSerial);
        if (aiCallRecord != null) {
            log.warn("贷后，推送记录已存在;bizSerial:{}", bizSerial);
            return null;
        }
        //模板信息校验
        AiCallTemplate aiCallTemplate = aiCallTemplateBORepository.queryTemplateByCode(templateCode, TemplateStatus.ENABLE);
        if (Objects.isNull(aiCallTemplate) || StringUtils.isBlank(aiCallTemplate.getChannelCode())
                || StringUtils.isBlank(aiCallTemplate.getChannelTemplateCode())) {
            log.warn("贷后，模板不存在或信息不完整;bizSerial:{},aiCallTemplate:{}", bizSerial, JSON.toJSONString(aiCallTemplate));
            return null;
        }
        return aiCallTemplate;
    }

    public AiCallAssistRequest buildCallAssistVo(String bizSerial, String uid, String phone, String channelCode) {
        String outBoundScenes = config.getChannelApiMapping().get(channelCode).get("outBoundScenes");
        AiCallAssistRequest callAssistVo = new AiCallAssistRequest();
        callAssistVo.setBizCode("postLoan");
        callAssistVo.setBizSerial(bizSerial);
        callAssistVo.setOutBoundScenes(outBoundScenes);
        callAssistVo.setOutBoundTime(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
        callAssistVo.setUid(uid);
        callAssistVo.setOperator(outBoundScenes);
        callAssistVo.setPhone(phone);
        Map<String, Object> extendInfo = new HashMap();
        extendInfo.put("bizScenes", outBoundScenes);
        // REQ-34649：透传贷后线路接通率（dh_line_callanswer_rate_off / _1h）
        connectRateExtendInfoHelper.putDhRates(extendInfo);
        callAssistVo.setExtendInfo(extendInfo);
        return callAssistVo;
    }

    private void submitRetryCall(AiCallSendRequestV2 msg) {
        dhAiCallTaskRetryExecutor.schedule(() -> {
            log.info("DxAiCallTaskFlowPeakShavingListener, 提交重试任务:{}", JSON.toJSONString(msg));
            aiCallProducer.aiCallTaskFlowPeakShaving(msg, AiCallTenantEnum.DH.name());

        }, 60 * 1000, TimeUnit.MILLISECONDS);
    }


}

package cn.caijiajia.collectioncore.listener;

import cn.caijiajia.campaignconf.common.cockpit.constant.DeletedEnum;
import cn.caijiajia.collectioncore.common.req.AiCallQueryResultRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendGetwayRequest;
import cn.caijiajia.collectioncore.common.req.DxAiCallTaskPushActionRequest;
import cn.caijiajia.collectioncore.common.req.aibot.SystemPromptInfo;
import cn.caijiajia.collectioncore.common.req.aibot.UserPromptInfo;
import cn.caijiajia.collectioncore.common.resp.AiCallSendGetWayResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.config.structmap.RobotDispatcherMapper;
import cn.caijiajia.collectioncore.domain.bo.ParamExecuteContext;
import cn.caijiajia.collectioncore.domain.enums.*;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBaseInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallTaskLog;
import cn.caijiajia.collectioncore.producer.AiCallProducer;
import cn.caijiajia.collectioncore.repository.AiCallTemplateBORepository;
import cn.caijiajia.collectioncore.repository.AiTimbreRepository;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallRecordRepository;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallTaskLogRepository;
import cn.caijiajia.collectioncore.service.aibot.AiRobotGrayReleaseService;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.aicall.dx.DxAiCallService;
import cn.caijiajia.collectioncore.service.supplier.client.JieTongSupplierClient;
import cn.caijiajia.collectioncore.util.AESUtil;
import cn.caijiajia.collectioncore.util.DynamicParamsUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.robotdispatcher.common.req.SingleImportReq;
import cn.caijiajia.robotdispatcher.common.resp.SingleImportResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 电销ai外呼任务推送动作流量削峰监听
 * @author liuxiang2640
 * @date 2024/9/9
 */
@Component
@Slf4j
public class DxAiCallTaskFlowPeakShavingListener {

    @Resource
    private DxAiCallTaskLogRepository dxAiCallTaskLogRepository;
    @Resource
    private AiCallTemplateBORepository aiCallTemplateRepository;
    @Resource
    private CollectionCoreService collectionCoreService;
    @Resource
    private DxAiCallRecordRepository dxAiCallRecordRepository;
    @Resource
    private JieTongSupplierClient jieTongSupplierClient;
    @Resource
    private Configs config;
    @Resource
    private AiCallProducer aiCallProducer;
    @Resource(name = "dxAiCallTaskPushJieTongExecutor")
    private ThreadPoolTaskExecutor dxAiCallTaskPushJieTongExecutor;
    @Resource
    private DxAiCallService dxAiCallService;
    @Resource
    private AiTimbreRepository aiTimbreRepository;
    @Resource
    private SwitchConfigs switchConfigs;
    @Resource
    private cn.caijiajia.robotdispatcher.feignclient.AiCallFeignClient robotdispatcherAiCallFeignClient;
    @Resource
    private RobotDispatcherMapper robotDispatcherMapper;
    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;
    @Autowired
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;
    @Autowired
    private AiRobotGrayReleaseService aiRobotGrayReleaseService;

    /**
     * 电销AI外呼任务推送削峰平稳消费
     * @param msg 消息
     */
    public void consume(@Payload DxAiCallTaskPushActionRequest msg) {
        dxAiCallTaskPushJieTongExecutor.execute(()->
        {
           try{
               this.dxAiCallTaskPush(msg);
           } catch (Exception e){
               log.warn("DxAiCallTaskFlowPeakShavingListener.consume fail,msg,{}",JSON.toJSONString(msg),e);
           }
        });
    }

    private void dxAiCallTaskPush(DxAiCallTaskPushActionRequest msg) {
        log.info("DxAiCallTaskFlowPeakShavingListener, 接受消息内容为：{}", JSONObject.toJSONString(msg));
        //通知中心推送的名单流水存在性校验
        String orderId = msg.getOrderId();
        String bizSerial = msg.getActionSerial();
        DxAiCallTaskLog taskLog = dxAiCallTaskLogRepository.getByOrderId(orderId);
        log.info("orderId,{};taskLog,{}", orderId, JSON.toJSONString(taskLog));
        if (taskLog == null) {
            log.warn("DxAiCallTaskFlowPeakShavingListener,orderId,{}未能找到案件推送流水记录，忽略", orderId);
            return;
        }
        //外呼记录存在性校验
        DxAiCallRecord existedAiCallRecord = dxAiCallRecordRepository.queryRecordByBizSerial(bizSerial);
        if (existedAiCallRecord != null) {
            log.warn("bizSerial{}案件记录已存在，幂等处理，忽略", bizSerial);
            return;
        }
        //模板校验
        AiCallTemplate aiCallTemplate = aiCallTemplateRepository.queryTemplateByCode(msg.getTemplateCode(), TemplateStatus.ENABLE);
        if (Objects.isNull(aiCallTemplate) || !AiCallTenantEnum.DX.name().equals(aiCallTemplate.getTenant())
                || StringUtils.isBlank(aiCallTemplate.getChannelCode())
                || StringUtils.isBlank(aiCallTemplate.getChannelTemplateCode())) {
            log.warn("电销AI外呼，模板错误，templateCode,{}，orderId,{}", msg.getTemplateCode(), msg.getOrderId());
            return;
        }
        // 音色为空 使用机器人音色
        if (StringUtils.isNotBlank(aiCallTemplate.getChannelCode())
                && aiCallTemplate.getChannelCode().startsWith("shuhe")
                && StringUtils.isBlank(msg.getAudioKey())){
            log.warn("电销AI坐席外呼，音色为空，templateCode,{}，orderId,{}", msg.getTemplateCode(), msg.getOrderId());
            // 处理透传参数
            String aiRobotId = aiCallTemplate.getChannelTemplateCode();
            // 查询机器人基础信息
            Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
            condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
            if (aiRobotBaseInfo != null) {
                // 调灰度服务获取机器人版本信息
                AiRobotVersionInfo aiRobotVersionInfo = aiRobotGrayReleaseService.selectRobotVersion(taskLog.getUid(),aiRobotId);
                String aiRobotTimbreKey = aiRobotVersionInfo.getAiRobotTimbreKey();
                msg.setAudioKey(aiRobotTimbreKey);
            }
        }
            //音色校验
        if (StringUtils.isNotBlank(msg.getAudioKey()) && switchConfigs.getAiTimbreSwitch() == 1) {
            aiTimbreRepository.addAiCallRecordTimbre(msg.getActionSerial(), msg.getAudioKey(), msg.getAudioSpeed(), msg.getAudioVolume(), AiCallTenantEnum.DX.name());
            AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoByAudioKey(msg.getAudioKey(), AiTimbreInfo.STATUS_ONLINE);
            if (Objects.isNull(aiTimbreInfo)) {
                log.warn("电销AI外呼，音色错误，audioKey,{}，orderId,{}", msg.getAudioKey(), msg.getOrderId());
                msg.setAudioKey(null);
                msg.setAudioSpeed(null);
                msg.setAudioVolume(null);
                msg.setTtsChannel(null);
                msg.setTtsChannelProperties(null);
            } else {
                if (Objects.nonNull(msg.getAudioSpeed())) {
                    if (msg.getAudioSpeed() < -500 || msg.getAudioSpeed() > 500) {
                        log.warn("电销AI外呼，语速错误，audioSpeed,{}，orderId,{}", msg.getAudioSpeed(), msg.getOrderId());
                        msg.setAudioSpeed(null);
                    }
                }
                if (Objects.nonNull(msg.getAudioVolume())) {
                    if (msg.getAudioVolume() < 0 || msg.getAudioVolume() > 100) {
                        log.warn("电销AI外呼，音量错误，audioVolume,{}，orderId,{}", msg.getAudioVolume(), msg.getOrderId());
                        msg.setAudioVolume(null);
                    }
                }
                msg.setTtsChannel(aiTimbreInfo.getType());
                msg.setTimbreMode(aiTimbreInfo.getTimbreMode());
                msg.setTtsChannelProperties(config.getTtsPropertiesConf().get(aiTimbreInfo.getType()));
            }
        }

        //初始化外呼记录
        DxAiCallRecord dxAiCallRecord = initDxAiCallRecord(taskLog, msg, aiCallTemplate);
        if (ExecStatus.FAIL.name().equals(dxAiCallRecord.getExecStatus()) || dxAiCallRecord.getId() == null){
            //策略不允许外呼或获取扩展参数输入项失败或已存在该外呼任务(幂等控制)
            log.warn("电销外呼任务bizSerial,{},结束推送流程",bizSerial);
            //有终态回调触达平台
            dxAiCallService.callbackMessageCore(null,dxAiCallRecord, null);
            return;
        }
        AiCallSendGetWayResp aiCallSendGetWayResp = pushSupplier(msg, taskLog, aiCallTemplate, dxAiCallRecord);
        DxAiCallRecord updateRecord=new DxAiCallRecord();
        updateRecord.setId(dxAiCallRecord.getId());
        boolean pushSuccess = aiCallSendGetWayResp != null && aiCallSendGetWayResp.getCode() == 200;
        if (pushSuccess) {
            updateRecord.setCallStatus(CallStatus.WAITING.name());
            updateRecord.setStatusDetail(StatusDetail.SUCCESS.name());
        } else {
            updateRecord.setExecStatus(ExecStatus.FAIL.name());
            updateRecord.setCallStatus(CallStatus.ERROR.name());
            updateRecord.setStatusDetail(StatusDetail.ERROR_CORE.name());
            //有终态回调触达平台
            dxAiCallRecord.setStatusDetail(StatusDetail.ERROR_CORE.name());
            dxAiCallService.callbackMessageCore(null,dxAiCallRecord, null);
        }
        dxAiCallRecordRepository.updateByPrimaryKey(updateRecord);

        if(pushSuccess){
            AiCallQueryResultRequest aiCallQueryResultRequest = AiCallQueryResultRequest.builder()
                    .bizSerial(bizSerial)
                    .templateCode(aiCallTemplate.getChannelTemplateCode())
                    .channelAccount(aiCallTemplate.getChannelAccount())
                    .build();
            aiCallProducer.sendCallBackTimeOutListeningMsg(aiCallQueryResultRequest,AiCallTenantEnum.DX.name());
        }
    }

    /**
     * 外呼任务推送供应商（统一入口，根据 channelCode 路由到自研或捷通）
     * @param msg 请求参数
     * @param taskLog 名单流水
     * @param aiCallTemplate 模板
     * @param dxAiCallRecord 外呼任务流水
     * @return 响应信息
     */
    private AiCallSendGetWayResp pushSupplier(DxAiCallTaskPushActionRequest msg,
                                               DxAiCallTaskLog taskLog,
                                               AiCallTemplate aiCallTemplate,
                                               DxAiCallRecord dxAiCallRecord) {
        if (StringUtils.isNotBlank(aiCallTemplate.getChannelCode())
                && aiCallTemplate.getChannelCode().startsWith("shuhe")) {
            log.info("电销AI外呼任务推送，使用数禾自研供应商，channelCode:{},bizSerial:{}",
                    aiCallTemplate.getChannelCode(), dxAiCallRecord.getBizSerial());
            return pushShuHe(msg, taskLog, aiCallTemplate, dxAiCallRecord);
        } else {
            return pushJieTong(msg, taskLog, aiCallTemplate, dxAiCallRecord);
        }
    }

    /**
     * 推送电销任务到数禾自研供应商（robotdispatcher）
     * @param msg 请求参数
     * @param taskLog 名单流水
     * @param aiCallTemplate 模板
     * @param dxAiCallRecord 外呼任务流水
     * @return 响应信息
     */
    private AiCallSendGetWayResp pushShuHe(DxAiCallTaskPushActionRequest msg,
                                            DxAiCallTaskLog taskLog,
                                            AiCallTemplate aiCallTemplate,
                                            DxAiCallRecord dxAiCallRecord) {
        try {
            // 1. 组装网关请求（手机号无需 AES 加密，直接使用明文）
            AiCallSendGetwayRequest aiCallSendGetwayRequest = AiCallSendGetwayRequest.builder()
                    .bizSerial(dxAiCallRecord.getBizSerial())
                    .templateCode(aiCallTemplate.getChannelTemplateCode())
                    .mobile(dxAiCallRecord.getMobile())
                    .uid(dxAiCallRecord.getUid())
                    .name(taskLog.getCusName())
                    // 电销固定值
                    .caseNumber("DX")
                    .outbondTarget(config.getOutboundObject().get(aiCallTemplate.getOutbondTarget()))
                    .properties(JSON.parseObject(dxAiCallRecord.getParam()))
                    .phoneCircuitPrefix(msg.getPhoneCircuitPrefix())
                    .callingNumber(msg.getCallingNumber())
                    .audioKey(msg.getAudioKey())
                    .audioSpeed(msg.getAudioSpeed())
                    .audioVolume(msg.getAudioVolume())
                    .ttsChannel(msg.getTtsChannel())
                    .ttsChannelProperties(msg.getTtsChannelProperties())
                    .build();
            if(StringUtils.isBlank(aiCallSendGetwayRequest.getName())&& Objects.nonNull(aiCallSendGetwayRequest.getProperties().get("DXkhname"))){
                aiCallSendGetwayRequest.setName(aiCallSendGetwayRequest.getProperties().get("DXkhname").toString());
            }
            // 2. 转换为 SingleImportReq
            SingleImportReq singleImportReq = robotDispatcherMapper.toSingleImportReq(aiCallSendGetwayRequest);

            // 3. 处理 audioKey 拼接（ttsChannel_timbreMode_audioKey）
            if (StringUtils.isNotBlank(msg.getTtsChannel()) && StringUtils.isNotBlank(msg.getAudioKey())) {
                singleImportReq.setAudioKey(msg.getTtsChannel() + "_" + msg.getTimbreMode() + "_" + msg.getAudioKey());
            }

            log.info("数禾自研供应商请求参数,channelCode:{},bizSerial:{},singleImportReq:{}",
                    aiCallTemplate.getChannelCode(), dxAiCallRecord.getBizSerial(), JSON.toJSONString(singleImportReq));

            // 4. 查询机器人基础信息及灰度版本
            String aiRobotId = aiCallTemplate.getChannelTemplateCode();
            Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
            condition.and()
                    .andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId)
                    .andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);

            if (aiRobotBaseInfo != null) {
                AiRobotVersionInfo aiRobotVersionInfo =
                        aiRobotGrayReleaseService.selectRobotVersion(dxAiCallRecord.getUid(), aiRobotId);
                // 更新版本号
                DxAiCallRecord updateRecord=new DxAiCallRecord();
                updateRecord.setId(dxAiCallRecord.getId());
                updateRecord.setRobotVersionId(aiRobotVersionInfo.getId());
                dxAiCallRecordRepository.updateByPrimaryKey(updateRecord);

                singleImportReq.setTenant(aiRobotVersionInfo.getTenant());
                singleImportReq.setPlatform(aiRobotVersionInfo.getPlatform());
                singleImportReq.setAgentId(aiRobotVersionInfo.getAgentId());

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
                    Set<String> userConfigParamKeys = DynamicParamsUtil.getParamKeys(userPromptInfo.getOpeningSpeech(), userPromptInfo.getDialogueProcess(),systemPromptInfo.getProcessPrompt());

                    //机器人真实所用的参数列表,包含textengine需要实现系统参数(textengine 引用collectioncore_ai_template_params_config这个配置自己过滤需要实现的系统参数)
                    properties.put("aiRobotParams", JSON.toJSONString(userConfigParamKeys.stream()
                                    .filter(param ->  !Optional.ofNullable(config.getAiCallTemplateParamsConfig()
                                            .getSystemIgnoreParams()).orElseGet(ArrayList::new).contains(param))
                            .filter(allParamList::contains).collect(Collectors.toList())));

                    //系统提示词-分段flag 0: 不分段 1: 分段
                    properties.put("systemPromptStageFlag", systemPromptInfo.getStageFlag());

                    //机器人uuid
                    properties.put("aiRobotId",aiRobotVersionInfo.getAiRobotId());

                    //机器人版本主键
                    properties.put("aiRobotVersionId",aiRobotVersionInfo.getId().toString());

                }else{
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

                // outbondTarget 映射
                String outboundTarget = singleImportReq.getOutbondTarget();
                if (AiTaskOutboundObjectTypeEnum.PHONE_TYPE_REGISTER_PHONE.getDesc().equals(outboundTarget)) {
                    singleImportReq.setOutbondTarget("BR");
                } else {
                    singleImportReq.setOutbondTarget("SF");
                }
            }

            // 5. 调用 robotdispatcher 接口
            SingleImportResp singleImportResp = robotdispatcherAiCallFeignClient.singleImport(singleImportReq);
            log.info("数禾自研供应商响应结果,channelCode:{},bizSerial:{},singleImportResp:{}",
                    aiCallTemplate.getChannelCode(), dxAiCallRecord.getBizSerial(), JSON.toJSONString(singleImportResp));

            return robotDispatcherMapper.toAiCallSendGetWayResp(singleImportResp);
        } catch (Exception e) {
            log.error("电销AI外呼任务推送，调用数禾自研供应商异常，channelCode:{},bizSerial:{}",
                    aiCallTemplate.getChannelCode(), dxAiCallRecord.getBizSerial(), e);
            return null;
        }
    }

    /**
     * 推送电销任务给捷通
     * @param msg 请求参数
     * @param taskLog 名单流水
     * @param aiCallTemplate 模板编号
     * @param dxAiCallRecord 外呼任务流水
     * @return 响应信息
     */
    private AiCallSendGetWayResp pushJieTong(DxAiCallTaskPushActionRequest msg, DxAiCallTaskLog taskLog, AiCallTemplate aiCallTemplate, DxAiCallRecord dxAiCallRecord) {
        //调用捷通接口推送案件
        AiCallSendGetwayRequest aiCallSendGetwayRequest = AiCallSendGetwayRequest.builder()
                .bizSerial(dxAiCallRecord.getBizSerial())
                .templateCode(aiCallTemplate.getChannelTemplateCode())
                .mobile(AESUtil.AESEncode(dxAiCallRecord.getMobile(), config.getAiCallConfig().getAesPwd()))
                .uid(dxAiCallRecord.getUid())
                .name(taskLog.getCusName())
                //捷通这个字段必须，电销无该字段给个默认值
                .caseNumber("DX")
                .outbondTarget(config.getOutboundObject().get(aiCallTemplate.getOutbondTarget()))
                .properties(JSON.parseObject(dxAiCallRecord.getParam()))
                .phoneCircuitPrefix(msg.getPhoneCircuitPrefix())
                .callingNumber(msg.getCallingNumber())
                .audioKey(msg.getAudioKey())
                .audioSpeed(msg.getAudioSpeed())
                .audioVolume(msg.getAudioVolume())
                .ttsChannel(msg.getTtsChannel())
                .ttsChannelProperties(msg.getTtsChannelProperties())
                .build();
        return jieTongSupplierClient.singleAiCallTaskPush(aiCallSendGetwayRequest, AiCallTenantEnum.DX.name());
    }


    /**
     * 初始化外呼记录
     * @param taskLog 通知中心名单推送的记录流水
     * @param msg 外呼任务消息
     * @param aiCallTemplate 外呼模板
     * @return 初始化的外呼记录
     */
    private DxAiCallRecord initDxAiCallRecord(DxAiCallTaskLog taskLog,DxAiCallTaskPushActionRequest msg,AiCallTemplate aiCallTemplate) {

        DxAiCallRecord aiCallRecordAdd = DxAiCallRecord.builder()
                .orderId(msg.getOrderId())
                .uid(taskLog.getUid())
                .mobile(taskLog.getPhone())
                .bizPlanSerial(msg.getBizSerial())
                .bizSerial(msg.getActionSerial())
                .callSerial(msg.getActionSerial())
                .taskId(msg.getTaskId())
                .actionMode(AiCallTaskPushTypeEnum.OUTBOUNDCALL_SEND.name())
                .templateCode(aiCallTemplate.getTemplateCode())
                .templateName(aiCallTemplate.getTemplateName())
                .channelCode(aiCallTemplate.getChannelCode())
                .channelName(aiCallTemplate.getChannelName())
                .outboundObject(aiCallTemplate.getOutbondTarget())
                .phoneCircuitPrefix(msg.getPhoneCircuitPrefix())
                .callingNumber(msg.getCallingNumber())
                .callBackMessageCenter(0)
                .build();
        if (!msg.getIsAllowCall()){
            aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
            aiCallRecordAdd.setStatusDetail(StatusDetail.NOT_ALLOW_CALL.name());
            dxAiCallRecordRepository.save(aiCallRecordAdd);
            return aiCallRecordAdd;
        }
        //短信模板配置的参数
        Map<String, String> param=new HashMap<>();
        if(StringUtils.isNotBlank(aiCallTemplate.getParamList())){
            try{
                List<String> paramKeys = Arrays.asList(aiCallTemplate.getParamList().split(","));
                param = collectionCoreService.getParam(paramKeys, msg.getBizSerial(), ParamExecuteContext.builder()
                        .uid(taskLog.getUid())
                        .mobile(taskLog.getPhone())
                        .tenant(aiCallTemplate.getTenant())
                        .aiCallTemplateCode(aiCallTemplate.getTemplateCode())
                        .build());
                aiCallRecordAdd.setParam(JSON.toJSONString(param));
                if (param == null){
                    aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                    aiCallRecordAdd.setStatusDetail(StatusDetail.GET_TASK_PARAM_FAIL.name());
                    dxAiCallRecordRepository.save(aiCallRecordAdd);
                    return aiCallRecordAdd;
                }
                for (String paramKey : paramKeys) {
                    //因为供应商对模板中的参数都是强校验，如果为空则接口就报错了，所以此处快速失败原则
                    if(StringUtils.isBlank(param.get(paramKey))){
                        aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                        aiCallRecordAdd.setStatusDetail(StatusDetail.GET_TASK_PARAM_FAIL.name());
                        dxAiCallRecordRepository.save(aiCallRecordAdd);
                        return aiCallRecordAdd;
                    }
                }
            } catch (Exception e){
                log.warn("获取案件扩展参数失败,orderId,{}",msg.getOrderId(),e);
                aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                aiCallRecordAdd.setStatusDetail(StatusDetail.GET_TASK_PARAM_FAIL.name());
                dxAiCallRecordRepository.save(aiCallRecordAdd);
                return aiCallRecordAdd;
            }
        }
        aiCallRecordAdd.setParam(JSON.toJSONString(param));
        aiCallRecordAdd.setExecStatus(ExecStatus.PROCESSING.name());
        dxAiCallRecordRepository.save(aiCallRecordAdd);
        return aiCallRecordAdd;
    }


}

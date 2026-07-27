package cn.caijiajia.collectioncore.service.aibot;

import cn.caijiajia.campaignconf.common.cockpit.constant.DeletedEnum;
import cn.caijiajia.collectioncore.common.req.AiCallAssistRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendGetwayRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendRequestV2;
import cn.caijiajia.collectioncore.common.req.aibot.SystemPromptInfo;
import cn.caijiajia.collectioncore.common.req.aibot.UserPromptInfo;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotCallTestReq;
import cn.caijiajia.collectioncore.common.resp.AiCallAssistResp;
import cn.caijiajia.collectioncore.common.resp.AiCallSendGetWayResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotCallStartResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.config.structmap.RobotDispatcherMapper;
import cn.caijiajia.collectioncore.domain.bo.AiCallMobileInfoBo;
import cn.caijiajia.collectioncore.domain.bo.ParamExecuteContext;
import cn.caijiajia.collectioncore.domain.enums.*;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotVersionStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBaseInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.dxaicll.DxAiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.collectioncore.repository.AiCallRecordBORepository;
import cn.caijiajia.collectioncore.repository.AiCallTemplateBORepository;
import cn.caijiajia.collectioncore.repository.AiCallTemplateParamsBoRepository;
import cn.caijiajia.collectioncore.repository.AiTimbreRepository;
import cn.caijiajia.collectioncore.service.FetchKeyService;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.feign.CallAssistFeignClient;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.collectioncore.util.DynamicParamsUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.robotdispatcher.common.req.SingleImportReq;
import cn.caijiajia.robotdispatcher.common.resp.SingleImportResp;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.math.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.common.resp.ResultDto.CODE_FAIL;

/**
 * 外呼机器人测试服务
 * 创建日期：2026/04/13
 * 作者：pf
 */
@Service
@Slf4j
public class AiRobotManageCallTestService {
    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;
    @Autowired
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;
    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;
    @Autowired
    private DxAiCallRecordMapper dxAiCallRecordMapper;
    @Resource
    private CollectionCoreService collectionCoreService;
    @Resource
    private Configs config;
    @Resource
    private AiCallRecordBORepository aiCallRecordBORepository;
    @Resource
    private AiCallTemplateBORepository aiCallTemplateBORepository;

    @Resource
    private AiCallTemplateParamsBoRepository aiCallTemplateParamsBoRepository;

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
    private UserFeignClient userFeignClient;


    @Resource
    private FetchKeyService fetchKeyService;


    /**
     * 外呼机器人测试发起接口（新增）
     * @param aiRobotCallTestReq 外呼请求参数
     * @return 结果DTO 返回taskRecordNo(biz_serial)
     */
    public ResultDto<AiRobotCallStartResp> testCall(AiRobotCallTestReq aiRobotCallTestReq) {
        try {
            AiRobotCallStartResp aiRobotCallStartResp = new AiRobotCallStartResp();
            String aiRobotId = aiRobotCallTestReq.getAiRobotId();
            Integer version = aiRobotCallTestReq.getVersion();
            String mobile = aiRobotCallTestReq.getMobile();

            // 查询机器人基础信息
            Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
            condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);

            // 查询机器人版本信息
            Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
            versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);

            // 机器人版本信息表主键id
            Long robotVersionId = aiRobotBaseInfo.getId();


            String  taskRecordNo = UUID.randomUUID().toString();
            String actionSerial = UUID.randomUUID().toString();
            String templateCode = aiRobotBaseInfo.getAiRobotId()+"_"+version;
            String uid = "ai_test";


            UserRegistryResp userRegistryInfoResp =userFeignClient.getUserRegistryByMobile(mobile);
            if(userRegistryInfoResp != null){
                uid = userRegistryInfoResp.getUid();
            }

            AiCallSendRequestV2 aiCallSendReq = AiCallSendRequestV2.builder()
                    .bizSerial(taskRecordNo)
                    .actionSerial(actionSerial)
                    .templateCode(templateCode)
                    .taskId("ai_test")
                    .phoneNumber(mobile)
                    .uid(uid)
                    .caseNumber("test")
                    .audioKey(aiRobotVersionInfo.getAiRobotTimbreKey())
                    .build();
            boolean result = dhAiCallTaskPush(aiCallSendReq, aiRobotCallTestReq, aiRobotVersionInfo, aiRobotBaseInfo);

            if(result){
                aiRobotVersionInfo.setStatus(AiRobotVersionStatus.IN_TEST.getCode());
                aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
            }else {
                return new ResultDto<>(CODE_FAIL, "呼叫失败");
            }

            aiRobotCallStartResp.setTaskRecordNo(taskRecordNo);
            return new ResultDto<>(200, "已呼叫", aiRobotCallStartResp);
        } catch (Exception e) {
            log.error("测试外呼机器人测试发起失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL,  "呼叫失败:"+e.getMessage());
        }
    }

    /**
     * 外呼任务组装推送，内部处理各种异常，异常状态落地
     *
     * @param aiCallSendReq 请求参数
     */
    private boolean dhAiCallTaskPush(AiCallSendRequestV2 aiCallSendReq, AiRobotCallTestReq aiRobotCallTestReq, AiRobotVersionInfo aiRobotVersionInfo, AiRobotBaseInfo aiRobotBaseInfo) {
        log.info("测试AiRobotManageCallTestService, 接受消息内容为：{}", JSONObject.toJSONString(aiCallSendReq));

        String callingNumber = aiRobotCallTestReq.getCallingNumber();
        String phoneCircuitPrefix = aiRobotCallTestReq.getPhoneCircuitPrefix();
        Map<String, String> param = aiRobotCallTestReq.getProperties();

        String bizSerial = aiCallSendReq.getActionSerial();
        String uid = aiCallSendReq.getUid();
        String caseNumber = aiCallSendReq.getCaseNumber();
        String templateCode = aiCallSendReq.getTemplateCode();
        String tenant =aiRobotVersionInfo.getTenant();
        AiCallRecord aiCallRecordAdd = initAiCallRecord(aiCallSendReq, bizSerial,caseNumber);

        aiCallRecordAdd.setTenant( tenant);
        aiCallRecordAdd.setCallingNumber(callingNumber);
        aiCallRecordAdd.setPhoneCircuitPrefix(phoneCircuitPrefix);
        aiCallRecordAdd.setParam(JSON.toJSONString(param));

        String mobile = aiCallSendReq.getPhoneNumber();

        log.info("手机号mobile:{}", mobile);
        aiCallRecordAdd.setMobile(mobile);
        aiCallRecordAdd.setRobotVersionId(aiRobotVersionInfo.getId());

        //获取联系人姓名
        String  uidName = param.get("name");
        if(StringUtils.isBlank( uidName)){
            uidName = this.getUidName(uid, aiCallRecordAdd, bizSerial);
        }

        //初始化落地外呼流水记录
        log.info("初始化记录测试,{}", JSON.toJSONString(aiCallRecordAdd));

        int save = 0;
        if(AiCallTenantEnum.DH.name().equals( tenant)){
            save = aiCallRecordMapper.save(aiCallRecordAdd);
        }else{
            DxAiCallRecord aiCallRecordAddDx = new DxAiCallRecord();
            BeanUtils.copyProperties(aiCallRecordAdd, aiCallRecordAddDx);
            aiCallRecordAddDx.setOutboundObject("EXTERNAL_PARAM");
            save = dxAiCallRecordMapper.save(aiCallRecordAddDx);
        }

        log.info("save value {}", save);
        //音色校验
        if (StringUtils.isNotBlank(aiCallSendReq.getAudioKey()) && switchConfigs.getAiTimbreSwitch() == 1) {
            aiTimbreRepository.addAiCallRecordTimbre(aiCallSendReq.getActionSerial(), aiCallSendReq.getAudioKey(), aiCallSendReq.getAudioSpeed(), aiCallSendReq.getAudioVolume(), tenant);
            AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoByAudioKey(aiCallSendReq.getAudioKey(), AiTimbreInfo.STATUS_ONLINE);
            if (Objects.isNull(aiTimbreInfo)) {
                log.warn(" 测试贷后AI外呼，音色错误，audioKey,{}，orderId,{}", aiCallSendReq.getAudioKey(), aiCallSendReq.getTaskId());
                aiCallSendReq.setAudioKey(null);
                aiCallSendReq.setAudioSpeed(null);
                aiCallSendReq.setAudioVolume(null);
                aiCallSendReq.setTtsChannel(null);
                aiCallSendReq.setTtsChannelProperties(null);
            } else {
                if (Objects.nonNull(aiCallSendReq.getAudioSpeed())) {
                    if (aiCallSendReq.getAudioSpeed() < -500 || aiCallSendReq.getAudioSpeed() > 500) {
                        log.warn("测试贷后AI外呼，语速错误，audioSpeed,{}，actionSerial,{}", aiCallSendReq.getAudioSpeed(), aiCallSendReq.getActionSerial());
                        aiCallSendReq.setAudioSpeed(null);
                    }
                }
                if (Objects.nonNull(aiCallSendReq.getAudioVolume())) {
                    if (aiCallSendReq.getAudioVolume() < 0 || aiCallSendReq.getAudioVolume() > 100) {
                        log.warn("测试贷后AI外呼，音量错误，audioVolume,{}，actionSerial,{}", aiCallSendReq.getAudioVolume(), aiCallSendReq.getActionSerial());
                        aiCallSendReq.setAudioVolume(null);
                    }
                }
                aiCallSendReq.setTtsChannel(aiTimbreInfo.getType());
                aiCallSendReq.setTimbreMode(aiTimbreInfo.getTimbreMode());
                aiCallSendReq.setTtsChannelProperties(config.getTtsPropertiesConf().get(aiTimbreInfo.getType()));
            }
        }
        //推送供应商
        AiCallSendGetWayResp aiCallSendGetWayResp = pushSupplier(bizSerial, uid, caseNumber, mobile, param,uidName, aiCallRecordAdd.getPhoneCircuitPrefix(), aiCallRecordAdd.getCallingNumber(),
                aiCallSendReq.getAudioKey(), aiCallSendReq.getAudioSpeed(), aiCallSendReq.getAudioVolume(), aiCallSendReq.getTtsChannel(),
                aiCallSendReq.getTtsChannelProperties(),aiCallRecordAdd.getChannelCode(),templateCode,
                aiRobotVersionInfo, aiCallSendReq.getTimbreMode(), aiRobotBaseInfo.getDataFlag());
        //推送结果处理
        boolean pushSuccess = aiCallSendGetWayResp != null && aiCallSendGetWayResp.getCode() == 200;
        AiCallRecord updateRecord = new AiCallRecord();
        updateRecord.setId(aiCallRecordAdd.getId());
        boolean flag = false;
        if (pushSuccess) {
            flag = true;
            updateRecord.setCallStatus(CallStatus.WAITING.name());
            updateRecord.setStatusDetail(StatusDetail.SUCCESS.name());
        } else {
            updateRecord.setExecStatus(ExecStatus.FAIL.name());
            updateRecord.setCallStatus(CallStatus.ERROR.name());
            updateRecord.setStatusDetail(StatusDetail.ERROR_CORE.name());
        }
        aiCallRecordMapper.updateByPrimaryKey(updateRecord);
        return flag;
    }

    /**
     * 外呼任务推送供应商
     *
     * @param bizSerial          任务流水号
     * @param uid                客户uid
     * @param caseNumber         贷后ares客户号
     * @param mobile             手机号
     * @param param              案件参数
     * @param uidName            客户姓名
     * @param phoneCircuitPrefix 线路前缀
     * @param callingNumber      主叫号码
     *  @param channelCode       模板渠道账号
     *  @param dataFlag          模板渠道账号
     * @return 推送结果
     */
    private AiCallSendGetWayResp pushSupplier(String bizSerial, String uid, String caseNumber,String mobile, Map<String, String> param, String uidName,String phoneCircuitPrefix, String callingNumber, String audioKey, Integer audioSpeed, Integer audioVolume, String ttsChannel
            , Map<String, Object> ttsChannelProperties, String channelCode, String templateCode, AiRobotVersionInfo aiRobotVersionInfo, String timbreMode, Integer dataFlag) {


        //默认本人
        String outbondTarget = config.getOutboundObject().get(AiTaskOutboundObjectTypeEnum.PHONE_TYPE_REGISTER_PHONE.getCode());

        //业务类型包含三方
        if (StringUtils.defaultString(aiRobotVersionInfo.getBusinessType()).contains("SF")) {
            outbondTarget = config.getOutboundObject().get(AiTaskOutboundObjectTypeEnum.PHONE_TYPE_CONTACTS_1.getCode());
        }

        AiCallSendGetwayRequest aiCallSendGetwayRequest = AiCallSendGetwayRequest.builder()
                .templateCode(templateCode)
                .channelAccount("test")
                .bizSerial(bizSerial)
                .mobile(mobile)
                .uid(uid)
                .name(uidName)
                .caseNumber(caseNumber)
                .outbondTarget(outbondTarget)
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
        if (StringUtils.isNotBlank(channelCode) && channelCode.startsWith("shuhe")) {
            log.info("测试贷后AI外呼任务推送，使用数禾自研供应商，channelCode:{},bizSerial:{}", channelCode, bizSerial);
            if(StringUtils.isNotBlank(ttsChannel) && StringUtils.isNotBlank(audioKey)){
                aiCallSendGetwayRequest.setAudioKey(ttsChannel + "_"+ timbreMode +"_"+ audioKey);
            }
            try {
                // 转换请求对象
                SingleImportReq singleImportReq = robotDispatcherMapper.toSingleImportReq(aiCallSendGetwayRequest);
                log.info("测试数禾自研供应商请求参数,channelCode:{},bizSerial:{},singleImportReq:{}",
                        channelCode, bizSerial, JSON.toJSONString(singleImportReq));

                // 查询机器人基础信息
                // 调灰度服务获取机器人版本信息
                singleImportReq.setTenant(aiRobotVersionInfo.getTenant());// 租户
                singleImportReq.setPlatform(aiRobotVersionInfo.getPlatform());// 平台
                singleImportReq.setAgentId(aiRobotVersionInfo.getAgentId());// 智能体

                Map<String, String> properties = singleImportReq.getProperties();

                JSONObject aiRobotCharacter = JSON.parseObject(aiRobotVersionInfo.getAiRobotCharacter());


                if (NumberUtils.INTEGER_ONE.equals(dataFlag)) {
                    //用户提示词
                    UserPromptInfo userPromptInfo = JSON.parseObject(aiRobotVersionInfo.getUserPromptInfo(), UserPromptInfo.class);

                    //系统提示词
                    SystemPromptInfo systemPromptInfo = JSON.parseObject(aiRobotVersionInfo.getSystemPromptInfo(), SystemPromptInfo.class);

                    //所有的用户参数
                    List<String> allParamList = JSON.parseArray(Optional.ofNullable(aiRobotVersionInfo.getUserData()).orElse("[]"), String.class);

                    //用户真实配置的参数key
                    Set<String> userConfigParamKeys = DynamicParamsUtil.getParamKeys(userPromptInfo.getOpeningSpeech(), userPromptInfo.getDialogueProcess(),systemPromptInfo.getProcessPrompt());

                    //机器人真实所用的参数列表,包含textengine需要实现系统参数(textengine 引用collectioncore_ai_template_params_config这个配置自己过滤需要实现的系统参数)
                    List<String> aiRobotParams = userConfigParamKeys.stream()
                            .filter(params -> !Optional.ofNullable(config.getAiCallTemplateParamsConfig().getSystemIgnoreParams())
                                    .orElseGet(ArrayList::new).contains(params))
                            .filter(allParamList::contains).collect(Collectors.toList());

                    properties.put("aiRobotParams", JSON.toJSONString(aiRobotParams));

                    if(CollectionUtils.isNotEmpty(aiRobotParams)){
                        //根据模板号，获取模板相关的参数, 页面测试方式因为不会填写系统参数，所以直接调用底层方法  fetchKeyService
                        Map<String, String> systemParamsMap = Optional.ofNullable(aiCallTemplateParamsBoRepository.queryTemplateParamsByKeys(aiRobotParams))
                                .orElse(Collections.emptyList()).stream()
                                .filter(aiCallTemplateParams -> FetchValueSource.SYSTEM_TYPE.name()
                                        .equalsIgnoreCase(aiCallTemplateParams.getFetchValueSource())).collect(Collectors.toMap(AiCallTemplateParams::getParamKey, AiCallTemplateParams::getFeatureKey, (o, n) -> n));

                        properties.putAll(fetchKeyService.getValue(FetchValueSource.SYSTEM_TYPE.name(), systemParamsMap,
                                ParamExecuteContext.builder()
                                        .uid(uid)
                                        .mobile(mobile)
                                        .tenant(aiRobotVersionInfo.getTenant())
                                        .aiCallTemplateCode(templateCode)
                                        .outParams(properties)
                                        .build()));
                    }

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
                properties.put("dataFlag", dataFlag.toString());

                // 总结模型id
                properties.put("summaryId", aiRobotVersionInfo.getSummaryId());
                // 对话模型id
                properties.put("llmId", aiRobotVersionInfo.getLlmId());
                // 机器人的外呼类型
                properties.put("robotBusinessType", aiRobotVersionInfo.getBusinessType());

                String outboundTarget = singleImportReq.getOutbondTarget();
                if (AiTaskOutboundObjectTypeEnum.PHONE_TYPE_REGISTER_PHONE.getDesc().equals(outboundTarget)) {
                    singleImportReq.setOutbondTarget("BR");
                }else{
                    singleImportReq.setOutbondTarget("SF");
                }

                // 调用 robotdispatcher 接口
                SingleImportResp singleImportResp = robotdispatcherAiCallFeignClient.test(singleImportReq);
                log.info("测试数禾自研供应商响应结果,channelCode:{},bizSerial:{},singleImportResp:{}",
                        channelCode, bizSerial, JSON.toJSONString(singleImportResp));

                // 转换响应对象
                aiCallSendGetWayResp = robotDispatcherMapper.toAiCallSendGetWayResp(singleImportResp);
            } catch (Exception e) {
                log.error("测试贷后AI外呼任务推送，调用数禾自研供应商异常，channelCode:{},bizSerial:{}",
                        channelCode, bizSerial, e);
            }
        } else {
            // 使用原有的网关逻辑
            try {
                aiCallSendGetWayResp = collectionGatewayAdaptor.sendMsg(channelCode,
                        AiChannelApiEnum.AI_CALL_SEND, JSON.toJSONString(aiCallSendGetwayRequest), AiCallSendGetWayResp.class);
            } catch (Exception e) {
                log.error("测试贷后AI外呼任务推送，调用网关异常，bizSerial,{}", bizSerial, e);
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
                name ="ai_test";
            }
            return name;
        } catch (Exception e) {
            log.warn("test getName exception,uid:{};bizSerial,{}", uid, bizSerial, e);
        }
        return "ai_test";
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
        AiCallMobileInfoBo mobileInfo;
        boolean isGray = grayCheck();
        try {
            if(isGray) {
                mobileInfo = collectionCoreService.getMobileInfoV2(uid, aiCallTemplate.getOutbondTarget());
            } else {
                mobileInfo = collectionCoreService.getMobileInfo(uid, aiCallTemplate.getOutbondTarget());
            }
        } catch (Exception e) {
            log.error("测试getMobileInfo exception,uid:{};bizSerial,{}, isGray:{}", uid, bizSerial, isGray, e);
            aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
            aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
            aiCallRecordAdd.setStatusDetail(StatusDetail.GET_UID_PHONE_FAIL.name());
            aiCallRecordMapper.save(aiCallRecordAdd);
            return null;
        }
        aiCallRecordAdd.setUserRelation(mobileInfo.getUserRelation());
        return mobileInfo;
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
            log.warn("测试uid,{}命中手机号黑名单 bizSerial:{}", uid, bizSerial);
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
            log.warn("测试uid命中用户黑名单,uid,{}; bizSerial:{}", uid, bizSerial);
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
            log.warn("测试不在外呼时段 bizSerial:{}", bizSerial);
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
                log.info("测试V3 aiCallAssist req:{}", JSON.toJSONString(aiCallAssistRequest));
                aiCallAssistResp = callAssistFeignClient.aiCallAssist(aiCallAssistRequest);
                log.info("测试V3 aiCallAssist response:{}", JSON.toJSONString(aiCallAssistResp));
            } catch (Exception e) {
                log.warn("测试调用callAssist呼叫辅助接口异常;bizSerial,{}", bizSerial, e);
                if(retryCount != null && retryCount > 1) {
                    log.warn("测试呼叫辅助重试超过3次:{}", JSON.toJSONString(aiCallAssistResp));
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
                log.warn("测试呼叫辅助无结果:{}", JSON.toJSONString(aiCallAssistResp));
                if(retryCount != null && retryCount > 1) {
                    log.warn("测试呼叫辅助重试超过3次:{}", JSON.toJSONString(aiCallAssistResp));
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
                log.warn("测试呼叫辅助拦截:{}", JSON.toJSONString(aiCallAssistResp));
                aiCallRecordAdd.setExecStatus(ExecStatus.FAIL.name());
                aiCallRecordAdd.setCallStatus(CallStatus.ERROR.name());
                aiCallRecordAdd.setStatusDetail(StatusDetail.NOT_ALLOW_CALL.name());
                aiCallRecordMapper.save(aiCallRecordAdd);
                return AllowCallEnum.REJECT;
            }
        }
        return AllowCallEnum.ALLOW;
    }
    /**
     * 初始化AI外呼记录对象
     * <p>
     * 根据AI外呼发送请求、业务流水号和案件号构建AI外呼记录对象，
     * 设置默认的渠道信息、租户标识和执行状态等基础数据。
     * </p>
     *
     * @param aiCallSendReq AI外呼发送请求对象V2，包含用户ID、模板编码、任务ID等信息
     * @param bizSerial 业务流水号，用于唯一标识一次外呼业务
     * @param caseNumber 案件号，关联的具体案件编号
     * @return AiCallRecord 返回构建好的AI外呼记录对象，初始状态为处理中
     */
    private AiCallRecord initAiCallRecord(AiCallSendRequestV2 aiCallSendReq, String bizSerial,String caseNumber) {
        //初始化外呼记录
        AiCallRecord aiCallRecordAdd = AiCallRecord.builder()
                .uid(aiCallSendReq.getUid())
                .outboundObject(AiTaskOutboundObjectTypeEnum.PHONE_TYPE_REGISTER_PHONE.getCode())
                .bizPlanSerial(aiCallSendReq.getBizSerial())
                .bizSerial(bizSerial)
                .callSerial(bizSerial)
                .actionMode(AiCallTaskPushTypeEnum.AITEST_SEND.name())
                .templateCode(aiCallSendReq.getTemplateCode())
                .templateName(aiCallSendReq.getTemplateCode())
                .taskId(aiCallSendReq.getTaskId())
                .channelCode("shuhe_test")
                .channelName("数禾_测试")
                .tenant("HB")
                .delFlag(true)
                .caseNumber(caseNumber)
                .execStatus(ExecStatus.PROCESSING.name())
                .build();
        return aiCallRecordAdd;
    }

    /**
     * 获取AI外呼模板信息
     * <p>
     * 根据模板编码和业务流水号获取AI外呼模板信息，包含幂等性校验和模板完整性校验。
     * 如果业务流水号已存在或模板信息不完整，则返回null。
     * </p>
     *
     * @param templateCode 模板编码，用于查询对应的AI外呼模板
     * @param bizSerial 业务流水号，用于幂等性校验，防止重复推送
     * @return AiCallTemplate 返回AI外呼模板对象；如果记录已存在或模板不存在/信息不完整则返回null
     */
    private AiCallTemplate getAiCallTemplate(String templateCode, String bizSerial) {
        // 幂等校验-查询该流水号在record里面是否存在
        AiCallRecord aiCallRecord = aiCallRecordBORepository.queryRecordByBizSerial(bizSerial);
        if (aiCallRecord != null) {
            log.warn("测试贷后，推送记录已存在;bizSerial:{}", bizSerial);
            return null;
        }

        // 模板信息校验
        AiCallTemplate aiCallTemplate = aiCallTemplateBORepository.queryTemplateByCode(templateCode, TemplateStatus.ENABLE);
        if (Objects.isNull(aiCallTemplate) || StringUtils.isBlank(aiCallTemplate.getChannelCode())
                || StringUtils.isBlank(aiCallTemplate.getChannelTemplateCode())) {
            log.warn("测试贷后，模板不存在或信息不完整;bizSerial:{},aiCallTemplate:{}", bizSerial, JSON.toJSONString(aiCallTemplate));
            return null;
        }
        return aiCallTemplate;
    }
    /**
     * 构建AI外呼辅助请求对象
     * <p>
     * 根据业务流水号、用户ID、手机号和渠道编码构建AI外呼辅助请求对象，
     * 包含 outbound 场景配置、时间戳等扩展信息。
     * </p>
     *
     * @param bizSerial 业务流水号，用于唯一标识一次外呼请求
     * @param uid 用户ID，标识被呼叫的用户
     * @param phone 手机号码，外呼的目标号码
     * @param channelCode 渠道编码，用于获取对应的 outbound 场景配置
     * @return AiCallAssistRequest 返回构建好的AI外呼辅助请求对象，包含业务代码、流水号、场景信息等
     */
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
        callAssistVo.setExtendInfo(extendInfo);
        return callAssistVo;
    }
}

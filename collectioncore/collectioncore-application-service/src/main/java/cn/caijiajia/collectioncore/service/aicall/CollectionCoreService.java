package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.common.req.cycle.AiBatchSmsCallbackDetail;
import cn.caijiajia.collectioncore.common.resp.AiCallCancelResp;
import cn.caijiajia.collectioncore.common.resp.AiCallSendResp;
import cn.caijiajia.collectioncore.common.resp.AiCallTaskPushResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.vo.CancelRequest;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.config.structmap.AiCallChatLogStructMapper;
import cn.caijiajia.collectioncore.config.structmap.AiCallRecordStructMapper;
import cn.caijiajia.collectioncore.config.structmap.AiSmsCallbackLogStructMapper;
import cn.caijiajia.collectioncore.domain.bo.*;
import cn.caijiajia.collectioncore.domain.constants.DistributedConstants;
import cn.caijiajia.collectioncore.domain.enums.*;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleQualityTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusStringEnum;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChatLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallStopRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.*;
import cn.caijiajia.collectioncore.process.AiCallSendContext;
import cn.caijiajia.collectioncore.producer.AiCallProducer;
import cn.caijiajia.collectioncore.repository.*;
import cn.caijiajia.collectioncore.service.FetchKeyService;
import cn.caijiajia.collectioncore.service.feign.CollectionFeignClient;
import cn.caijiajia.collectioncore.service.feign.ListhubClient;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.service.supplier.client.JieTongSupplierClient;
import cn.caijiajia.collectioncore.util.AESUtil;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerContactDto;
import cn.caijiajia.customercenter.feignclient.CustomerContactFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.personas.common.req.QueryLatestForm;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.ConstactResponse;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.robotdispatcher.common.req.CancelCallReq;
import cn.caijiajia.robotdispatcher.feignclient.AiCallFeignClient;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/12 14:41
 */
@Slf4j
@Service
public class CollectionCoreService {

    @Autowired
    private AiCallTemplateBORepository aiCallTemplateBORepository;

    @Autowired
    private AiCallRecordBORepository aiCallRecordBORepository;

    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;


    @Autowired
    private AiCallStopRecordMapper aiCallStopRecordMapper;

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private AiCallProducer aiCallProducer;

    @Autowired
    private AiCallChatLogMapper aiCallChatLogMapper;

    @Autowired
    private OssService ossService;

    @Autowired
    private Configs config;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private AiCallFeignClient robotdispatcherAiCallFeignClient;


    @Value("${collection.oss.bucketName}")
    private String bucketName;

    @Resource
    private DistributedLock distributedLock;

    @Resource(name = "aiCallSendExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    @Autowired
    private AiCallRecordPushRepository aiCallRecordPushRepository;

    @Autowired
    private ListhubClient listhubClient;

    @Autowired
    private PersonasFeignClient personasFeignClient;

    @Autowired
    private CollectionFeignClient collectionFeignClient;
    @Autowired
    private AiCallChatLogStructMapper aiCallChatLogStructMapper;

    @Autowired
    private AiCallRecordService aiCallRecordService;


    @Resource(name = "agentsAiTaskPushExecutor")
    private ThreadPoolTaskExecutor agentsAiTaskPushExecutor;

    @Resource
    private AgentsAiCallTaskPushLogRepository agentsAiCallTaskPushLogRepository;
    @Resource
    private Configs configs;
    @Resource
    private AiCallTemplateParamsBoRepository aiCallTemplateParamsBoRepository;
    @Resource
    private FetchKeyService fetchKeyService;
    @Resource
    private JieTongSupplierClient jieTongClient;

    @Autowired
    private AiCallRecordStructMapper aiCallRecordStructMapper;

    @Autowired
    private AiSmsCallbackLogStructMapper aiSmsCallbackLogStructMapper;

    @Autowired
    private AiSmsCallbackLogBoRepository aiSmsCallbackLogBoRepository;

    @Autowired
    private FeatureQueryApiService featureQueryApiService;
    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Autowired
    private CustomerContactFeignClientProxy contactFeignClientProxy;

    @Autowired
    private CustomerContactFeignClient customerFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;



    public AiCallSendResp send(String bizPlanSerial, String bizserial, String templateCode, String uid, String taskId, String caseNumber, String phoneNumber) {
        ExecStatus execStatus = ExecStatus.PROCESSING;
        StatusDetail statusDetail = StatusDetail.SUCCESS;
        Boolean isStartBizFlow = Boolean.TRUE;
        AiCallSendResp aiCallSendResp = AiCallSendResp.builder()
                .bizserial(bizserial).templateCode(templateCode).uid(uid).taskId(taskId).build();
        AiCallSendContext aiCallSendContext = AiCallSendContext.builder()
                .bizSerial(bizserial)
                .taskId(taskId)
                .templateCode(templateCode)
                .uid(uid)
                .mobile(phoneNumber)
                .build();
        //step1  先查询该流水号在record里面是否存在
        AiCallRecord aiCallRecord = aiCallRecordBORepository.queryRecordByBizSerial(bizserial);
        AiCallTemplate aiCallTemplate = aiCallTemplateBORepository.queryTemplateByCode(aiCallSendContext.getTemplateCode(), TemplateStatus.ENABLE);
        if (Objects.isNull(aiCallTemplate)) {
            log.error("AI外呼，未查询到可用模板异常 bizserial:{},uid:{},templateCode:{}", bizserial, uid, templateCode);
            execStatus = ExecStatus.FAIL;
            statusDetail = StatusDetail.SYSTEM_ERROR;
            aiCallSendResp.setExecStatus(execStatus.getCode());
            aiCallSendResp.setStatusDetail(statusDetail.getCode());
            return aiCallSendResp;
        }
        if (StringUtils.isBlank(aiCallTemplate.getChannelCode()) || StringUtils.isBlank(aiCallTemplate.getChannelTemplateCode())) {
            log.error("AI外呼，未查询到渠道code或渠道模板号  bizserial:{},uid:{},templateCode:{}", bizserial, uid, templateCode);
            execStatus = ExecStatus.FAIL;
            statusDetail = StatusDetail.SYSTEM_ERROR;
            aiCallSendResp.setExecStatus(execStatus.getCode());
            aiCallSendResp.setStatusDetail(statusDetail.getCode());
            return aiCallSendResp;
        }
        aiCallSendContext.setAiCallTemplate(aiCallTemplate);
        if (Objects.isNull(aiCallRecord)) {
            Date date = new Date();
            //初始化外呼记录
            AiCallRecord aiCallRecordAdd = AiCallRecord.builder()
                    .uid(uid)
                    .outboundObject(aiCallTemplate.getOutbondTarget())
                    .bizPlanSerial(bizPlanSerial)
                    .bizSerial(bizserial)
                    .callSerial(bizserial)
                    .actionMode(AiCallTaskPushTypeEnum.OUTBOUNDCALL_SEND.name())
                    .templateCode(templateCode)
                    .templateName(aiCallTemplate.getTemplateName())
                    .taskId(taskId)
                    .execStatus(execStatus.name())
                    .statusDetail(statusDetail.name())
                    .channelCode(aiCallTemplate.getChannelCode())
                    .channelName(aiCallTemplate.getChannelName())
                    .tenant("HB")
                    .delFlag(true)
                    .caseNumber(caseNumber)
                    .updatedAt(date)
                    .createdAt(date)
                    .build();
            aiCallRecordMapper.save(aiCallRecordAdd);
            aiCallSendContext.setExecModel(ExecModel.NORMAL);
            aiCallSendContext.setAiCallTemplate(aiCallTemplate);
            aiCallSendContext.setAiCallRecord(aiCallRecordAdd);

        } else {
            //外呼记录不为空，判断状态，如果execStatus=success则直接返回,不用发起流程
            if (aiCallRecord.getExecStatus().equals(ExecStatus.PROCESSING.name())
                    && (aiCallRecord.getCallStatus().equals(CallStatus.WAITING.name()) || aiCallRecord.getCallStatus().equals(CallStatus.CALLING.name()))) {
                aiCallSendContext.setExecModel(ExecModel.QUERY);
                aiCallSendContext.setAiCallRecord(aiCallRecord);
                aiCallSendContext.setExecStatus(StringUtils.isBlank(aiCallRecord.getExecStatus()) ? null : ExecStatus.valueOf(aiCallRecord.getExecStatus()));
                aiCallSendContext.setStatusDetail(StringUtils.isBlank(aiCallRecord.getStatusDetail()) ? null : StatusDetail.valueOf(aiCallRecord.getStatusDetail()));
                aiCallSendContext.setCallStatus(StringUtils.isBlank(aiCallRecord.getCallStatus()) ? null : CallStatus.valueOf(aiCallRecord.getCallStatus()));
            } else {
                aiCallSendResp.setExecStatus(StringUtils.isBlank(aiCallRecord.getExecStatus()) ? null : ExecStatus.valueOf(aiCallRecord.getExecStatus()).getCode());
                aiCallSendResp.setCallStatus(StringUtils.isBlank(aiCallRecord.getCallStatus()) ? null : CallStatus.valueOf(aiCallRecord.getCallStatus()).getCode());
                aiCallSendResp.setStatusDetail(StringUtils.isBlank(aiCallRecord.getStatusDetail()) ? null : StatusDetail.valueOf(aiCallRecord.getStatusDetail()).getCode());
                aiCallSendResp.setAnswerStatus(aiCallRecord.getAnswerStatus() == null ? null : AnswerStatus.valueOf(aiCallRecord.getAnswerStatus()).getCode());
                isStartBizFlow = Boolean.FALSE;
                AiCallResultBo aiCallResultBo = AiCallResultBo.builder()
                        .execStatus(StringUtils.isBlank(aiCallRecord.getExecStatus()) ? null : ExecStatus.valueOf(aiCallRecord.getExecStatus()).getCode())
                        .callStatus(StringUtils.isBlank(aiCallRecord.getCallStatus()) ? null : CallStatus.valueOf(aiCallRecord.getCallStatus()).getCode())
                        .statusDetail(StringUtils.isBlank(aiCallRecord.getStatusDetail()) ? null : StatusDetail.valueOf(aiCallRecord.getStatusDetail()).getCode())
                        .answerStatus(aiCallRecord.getAnswerStatus() == null ? null : AnswerStatus.valueOf(aiCallRecord.getAnswerStatus()).getCode())
                        .communicationResult(aiCallRecord.getCommunicationResult())
                        .customTag(aiCallRecord.getCustomTag())
                        .actionSerial(aiCallRecord.getBizSerial())
                        .bizSerial(aiCallRecord.getBizPlanSerial())
                        .taskId(aiCallRecord.getTaskId())
                        .uid(aiCallRecord.getUid())
                        .build();
                if (aiCallRecord.getStatusDetail().equals(StatusDetail.TIMEOUT.name())) {
                    aiCallResultBo.setExecStatus(ExecStatus.SUCCESS.getCode());
                }
                String aiEventCode = config.getAiEventCode();
                aiCallProducer.sendAiCallResultEvent(aiEventCode, aiCallResultBo);
            }

        }
        if (isStartBizFlow) {
            Map<String, Object> facts = new HashMap<>();
            facts.put("execModel", aiCallSendContext.getExecModel().name());
            facts.put("getResult", 0);
            facts.put("isBlackUser", 0);
            facts.put("isBlackMobile", 0);
            facts.put("isIllegalPeriod", 0);
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(config.getBizflowKeyV2())
                    .facts(facts)
                    .bizVersion(config.getBizflowVersion())
                    .bizSerial(bizserial).build();
            Supplier<AiCallSendContext> aiCallSendContext1 = () -> aiCallSendContext;
            taskExecutor.execute(new BizFlowTask(systemPlanExecBo, aiCallSendContext1));
            aiCallSendResp.setExecStatus(execStatus.getCode());
            aiCallSendResp.setStatusDetail(statusDetail.getCode());
        }
        return aiCallSendResp;
    }


    public ResultDto save(String bizPlanSerial, String bizSerial, String templateCode, String uid, String taskId, String caseNumber) {
        //1、 幂等控制， 先查询该流水号在record里面是否存在
        AiCallRecordPush pushRecord = aiCallRecordPushRepository.queryRecordByBizSerial(bizSerial);
        if (pushRecord != null) {
            log.warn("推送记录已存在，bizSerial:{}", bizSerial);
            return new ResultDto<>(2001, "推送记录已存在");
        }

        AiCallTemplate aiCallTemplate = aiCallTemplateBORepository.queryTemplateByCode(templateCode, TemplateStatus.ENABLE);
        if (Objects.isNull(aiCallTemplate)) {
            log.error("模板不存在，templateCode:{}", templateCode);
            return new ResultDto<>(2002, "模板不存在");
        }
        if (StringUtils.isBlank(aiCallTemplate.getChannelCode()) || StringUtils.isBlank(aiCallTemplate.getChannelTemplateCode())) {
            log.error("AI外呼，未查询到渠道code或渠道模板号  bizSerial:{},uid:{},templateCode:{}", bizSerial, uid, templateCode);
            return new ResultDto<>(2003, "未查询到渠道code或渠道模板号");
        }
        if (!"LIST_SEND".equals(aiCallTemplate.getActionMode())) {
            log.error("模板使用错误");
            return new ResultDto<>(2004, "模板使用错误，不是批量推送模式模板");
        }
        AiCallRecordPush aiCallRecordPush = AiCallRecordPush.builder()
                .bizPlanSerial(bizPlanSerial)
                .outboundObject(aiCallTemplate.getOutbondTarget())
                .taskId(taskId)
                .bizSerial(bizSerial)
                .templateCode(templateCode)
                .templateName(aiCallTemplate.getTemplateName())
                .channelCode(aiCallTemplate.getChannelCode())
                .channelName(aiCallTemplate.getChannelName())
                .uid(uid)
                .caseNumber(caseNumber)
                .pushPreStatus(5)
                .pushStatus(CycleStatusStringEnum.INIT.getCode())
                .pushCount(0)
                .build();
        //校验客户黑名单
        boolean uidIsOnTheBlacklist = this.uidIsOnTheBlacklist(uid);
        if (uidIsOnTheBlacklist) {
            log.warn("命中用户黑名单 bizSerial:{}", bizSerial);
            aiCallRecordPush.setPushPreStatus(1);
            aiCallRecordPush.setPushStatus(CycleStatusStringEnum.NEEDLESS.getCode());
            aiCallRecordPushRepository.save(aiCallRecordPush);
            return new ResultDto<>(ErrorResponseConstant.UID_BLACK_LIST_EXCEPTION_CODE, String.format(ErrorResponseConstant.UID_BLACK_LIST_EXCEPTION_MSG, bizSerial));
        }

        //获取外呼手机号等信息
        AiCallMobileInfoBo mobileInfo = this.getMobileInfo(uid, aiCallTemplate.getOutbondTarget());
        aiCallRecordPush.setMobile(mobileInfo.getMobile());
        aiCallRecordPush.setUserRelation(mobileInfo.getUserRelation());

        //校验手机号黑名单
        boolean mobileIsOnTheBlacklist = this.mobileIsOnTheBlacklist(mobileInfo.getMobile());
        if (mobileIsOnTheBlacklist) {
            log.error("命中手机黑名单 bizSerial:{}", bizSerial);
            aiCallRecordPush.setPushPreStatus(2);
            aiCallRecordPush.setPushStatus(CycleStatusStringEnum.NEEDLESS.getCode());
            aiCallRecordPushRepository.save(aiCallRecordPush);
            return new ResultDto<>(ErrorResponseConstant.MOBILE_BLACK_LIST_EXCEPTION_CODE, String.format(ErrorResponseConstant.MOBILE_BLACK_LIST_EXCEPTION_MSG, bizSerial));
        }

        //查询contId
        Long contId = this.getContId(caseNumber, mobileInfo.getMobile());
        aiCallRecordPush.setContId(contId);

        AiCallSendGetwayRequest requestParam = AiCallSendGetwayRequest.builder()
                .templateCode(aiCallTemplate.getChannelTemplateCode())
                .bizSerial(bizSerial)
                .mobile(AESUtil.AESEncode(aiCallRecordPush.getMobile(), config.getAiCallTaskPushMapping().get(aiCallTemplate.getChannelCode()).getAesPwd()))
                .uid(uid)
                .name(this.getName(uid))
                .channelAccount(aiCallTemplate.getChannelAccount())
                .caseNumber(caseNumber)
                .contId(aiCallRecordPush.getContId())
                .outbondTarget(config.getOutboundObject().get(aiCallTemplate.getOutbondTarget()))
                .build();
        if (StringUtils.isNotBlank(aiCallTemplate.getParamList())) {
            Map<String, String> param = this.getParam(Arrays.asList(aiCallTemplate.getParamList().split(",")), bizSerial,
                    ParamExecuteContext.builder()
                            .uid(uid)
                            .mobile(mobileInfo.getMobile())
                            .tenant(aiCallTemplate.getTenant())
                            .aiCallTemplateCode(aiCallTemplate.getTemplateCode())
                            .build());
            requestParam.setProperties(param);
            //遍历param
            for (Map.Entry<String, String> entry : param.entrySet()) {
                if (StringUtils.isBlank(entry.getValue())) {
                    log.warn("获取案件扩展参数失败,orderId,{}", bizSerial);
                    aiCallRecordPush.setPushPreStatus(6);
                    aiCallRecordPush.setPushStatus(CycleStatusStringEnum.NEEDLESS.getCode());
                    break;
                }
            }
        }
        //保存接口请求参数
        aiCallRecordPush.setParam(JSON.toJSONString(requestParam));

        aiCallRecordPushRepository.save(aiCallRecordPush);

        return new ResultDto();
    }


    /**
     * 查询用户名
     *
     * @param uid
     * @return
     */
    public String getName(String uid) {
        UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder()
                .uid(uid)
                .build();
        List<UserApplyInfoResp> userApplyInfoResps;
        if (configs.getCustomerCardSwitch() == 1) {
            userApplyInfoResps = customerFeignClientProxy.getUserApplyInfo(userApplyInfoReq);
        } else {
            userApplyInfoResps = personasFeignClient.getUserApplyInfo(userApplyInfoReq);
        }
        log.info("uid,{};userApplyInfoResps,{}", uid, JSON.toJSONString(userApplyInfoResps));
        return userApplyInfoResps.get(0).getName();
    }

    /**
     * 查询扩展实时参数
     *
     * @param paramList
     * @param uid
     * @return
     */
    public Map<String, String> getParam(List<String> paramList, String uid, String bizSerial) {
        return getParam(paramList, bizSerial, ParamExecuteContext.builder()
                .uid(uid)
                .build());
    }

    /**
     * getParam
     *
     * @param paramList      paramList
     * @param bizSerial      bizSerial
     * @param executeContext executeContext
     * @return Map<String, String>
     */
    public Map<String, String> getParam(List<String> paramList, String bizSerial, ParamExecuteContext executeContext) {
        Map<String, String> paramMap = new HashMap<>();
        if (CollectionUtils.isEmpty(paramList) || executeContext == null || StringUtils.isBlank(executeContext.getUid())) {
            return paramMap;
        }
        //内部员工测试变量赋值
        Map<String, String> variateMap = configs.getAiInternalStaffVariate().get(executeContext.getUid());
        if (variateMap != null) {
            log.info("内部员工uid:{}", executeContext.getUid());
            //根据模板号，获取模板相关的参数
            List<AiCallTemplateParams> aiCallTemplateParamsList = aiCallTemplateParamsBoRepository.queryTemplateParamsByKeys(paramList);
            aiCallTemplateParamsList.stream()
                    .filter(item -> !isSystemTypeParam(item))
                    .forEach(param -> paramMap.put(param.getParamKey(), variateMap.get(param.getParamKey())));

            this.setSystemTypeParamValue(paramMap, aiCallTemplateParamsList, executeContext);

        } else {
            executeContext.setOutParams(paramMap);
            setRealTimeParamValue(paramList, paramMap, bizSerial, executeContext);
        }
        return paramMap;
    }

    /**
     * 调用魔方或标签平台获取扩展实时参数
     *
     * @param paramList
     * @param uid
     * @param paramMap
     */
    public void setRealTimeParamValue(List<String> paramList, String uid, Map<String, String> paramMap, String bizSerial) {
        setRealTimeParamValue(paramList, paramMap, bizSerial, ParamExecuteContext.builder()
                .uid(uid)
                .outParams(paramMap)
                .build());
    }

    /**
     * setRealTimeParamValue
     * @param paramList      paramList
     * @param paramMap       paramMap
     * @param bizSerial      bizSerial
     * @param executeContext executeContext
     */
    public void setRealTimeParamValue(List<String> paramList, Map<String, String> paramMap, String bizSerial,
                                      ParamExecuteContext executeContext) {
        ParamExecuteContext context = executeContext == null ? ParamExecuteContext.builder().outParams(paramMap).build() : executeContext;
        //根据模板号，获取模板相关的参数
        List<AiCallTemplateParams> aiCallTemplateParamsList = aiCallTemplateParamsBoRepository.queryTemplateParamsByKeys(paramList);
        //对接特征sdk新方法
        if (switchConfigs.getAiCallParamSdkSwitch()) {
            List<AiCallTemplateParams> featureParamsList = aiCallTemplateParamsList.stream()
                    .filter(item -> !isSystemTypeParam(item))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(featureParamsList)) {
                setParamFromNewSdk(featureParamsList, context.getUid(), paramMap, bizSerial);
            }
            setSystemTypeParamValue(paramMap, aiCallTemplateParamsList, context);
            return;
        }
        setParamValueFromOldSdk(paramMap, aiCallTemplateParamsList, context);
    }

    private void setParamValueFromOldSdk(Map<String, String> paramMap, List<AiCallTemplateParams> aiCallTemplateParamsList,
                                         ParamExecuteContext executeContext) {
        Map<String, String> paramMapMagic = new HashMap<>();
        Map<String, String> paramMapFetureHub = new HashMap<>();
        Map<String, String> paramMapSystemType = new HashMap<>();
        //根据不同的数据来源，选择不同的取数
        aiCallTemplateParamsList.forEach(item -> {
            if (FetchValueSource.MAGIC.name().equals(item.getFetchValueSource())) {
                paramMapMagic.put(item.getParamKey(), item.getFeatureKey());
            } else if (isSystemTypeParam(item)) {
                paramMapSystemType.put(item.getParamKey(), item.getFeatureKey());
            } else {
                paramMapFetureHub.put(item.getParamKey(), item.getFeatureKey());
            }
        });
        if (MapUtils.isNotEmpty(paramMapMagic)) {
            paramMap.putAll(fetchKeyService.getValue(FetchValueSource.MAGIC.name(), paramMapMagic, executeContext.getUid()));
        }
        if (MapUtils.isNotEmpty(paramMapFetureHub)) {
            paramMap.putAll(fetchKeyService.getValue(FetchValueSource.FEATURE_HUB.name(), paramMapFetureHub, executeContext.getUid()));
        }
        if (MapUtils.isNotEmpty(paramMapSystemType)) {
            executeContext.setOutParams(paramMap);
            paramMap.putAll(fetchKeyService.getValue(FetchValueSource.SYSTEM_TYPE.name(), paramMapSystemType, executeContext));
        }
    }


    /**
     * 设置系统参数
     * @param paramMap paramMap
     * @param aiCallTemplateParamsList aiCallTemplateParamsList
     * @param executeContext executeContext
     */
    private void setSystemTypeParamValue(Map<String, String> paramMap, List<AiCallTemplateParams> aiCallTemplateParamsList,
                                         ParamExecuteContext executeContext) {
        Map<String, String> paramMapSystemType = aiCallTemplateParamsList.stream()
                .filter(this::isSystemTypeParam)
                .collect(Collectors.toMap(AiCallTemplateParams::getParamKey, AiCallTemplateParams::getFeatureKey, (o, n) -> n));
        if (MapUtils.isNotEmpty(paramMapSystemType)) {
            executeContext.setOutParams(paramMap);
            paramMap.putAll(fetchKeyService.getValue(FetchValueSource.SYSTEM_TYPE.name(), paramMapSystemType, executeContext));
        }
    }

    /**
     * isSystemTypeParam
     *
     * @param item item
     * @return boolean
     */
    private boolean isSystemTypeParam(AiCallTemplateParams item) {
        return FetchValueSource.SYSTEM_TYPE.name().equals(item.getFetchValueSource());
    }

    private void setParamFromNewSdk(List<AiCallTemplateParams> aiCallTemplateParamsList, String uid, Map<String, String> paramMap, String bizSerial) {
        List<String> featureKeyList = aiCallTemplateParamsList.stream().map(AiCallTemplateParams::getFeatureKey).collect(Collectors.toList());
        Map<String, Object> param = new HashMap<>();
        param.put("uid", uid);
        FetchFeatureReq fetchFeatureReq = FetchFeatureReq.builder()
                .callerInfo(CallerInfoReq.builder().callerType(CallerTypeEnum.SYSTEM).callerStatus(CallerStatusEnum.NORMAL_RUN).build())// 仔细看
                .bizSerial(bizSerial)
                .param(param)
                .featureKeyList(featureKeyList)
                .uid(uid)
                .build();
        Map<String, FetchFeatureResultResp> featureKeyValue = this.getFeatureKeyValue(aiCallTemplateParamsList, fetchFeatureReq);
        if (featureKeyValue != null) {
            for (AiCallTemplateParams aiCallTemplateParam : aiCallTemplateParamsList) {
                FetchFeatureResultResp fetchFeatureResultResp = featureKeyValue.get(aiCallTemplateParam.getFeatureKey());
                boolean featureHasValue = fetchFeatureResultResp != null && fetchFeatureResultResp.getResult() != null && !"".equals(fetchFeatureResultResp.getResult().toString()) && !"D#999".equals(fetchFeatureResultResp.getResult().toString());
                if (aiCallTemplateParam.getRequired()) {
                    paramMap.put(aiCallTemplateParam.getParamKey(), featureHasValue ? fetchFeatureResultResp.getResult().toString() : "");
                } else {
                    paramMap.put(aiCallTemplateParam.getParamKey(), featureHasValue ? fetchFeatureResultResp.getResult().toString() : aiCallTemplateParam.getDefaultValue());
                }
            }
        }

    }

    /**
     * 根据特征请求获取特征值
     * 该方法尝试从特征查询API获取特征值，并允许重试多次直到获取正确的结果
     * 如果在最大重试次数内无法获取正确的结果，最终返回可能为null的结果
     *
     * @param aiCallTemplateParamsList AI调用模板参数列表，用于校验特征值是否正确
     * @param fetchFeatureReq          获取特征的请求对象
     * @return 返回一个映射，键为特征名，值为特征结果响应对象
     */
    public Map<String, FetchFeatureResultResp> getFeatureKeyValue(List<AiCallTemplateParams> aiCallTemplateParamsList, FetchFeatureReq fetchFeatureReq) {
        // 记录获取特征值的请求参数
        log.info("getFeatureKeyValue调用特征sdk,请求参数:{}", JSON.toJSONString(fetchFeatureReq));

        // 获取最大重试次数和每次重试前的休眠时间
        Integer maxRetryNum = configs.getFetchFeatureResultMaxRetryNum();
        Long fetchFeatureResultSleepTime = configs.getFetchFeatureResultSleepTime();

        Map<String, FetchFeatureResultResp> result = null;

        // 循环尝试获取特征值，直到成功或达到最大重试次数
        for (int currentNum = 1; currentNum <= maxRetryNum; currentNum++) {
            // 调用特征查询API获取特征值
            result = featureQueryApiService.fetchFeatureValues(fetchFeatureReq);

            // 记录当前重试次数、最大重试次数和查询结果
            log.info("getFeatureKeyValue,当前重试次数:{},最大重试次数:{}, 查询结果:{}",
                    currentNum, maxRetryNum, JSON.toJSONString(result));

            // 如果特征值正确，则返回结果
            if (!featureKeyValueNotRight(aiCallTemplateParamsList, result)) {
                return result;
            }

            // 如果当前重试次数小于最大重试次数，则休眠后继续尝试
            if (currentNum < maxRetryNum) {
                log.warn("特征值不正确，开始休眠一秒，等待重试");
                safeSleep(fetchFeatureResultSleepTime);
            }
        }

        // 如果所有重试都未能获取正确的特征值，返回最终结果（可能为null）
        return result;
    }

    /**
     * 安全休眠方法，确保线程中断状态被正确处理
     */
    private void safeSleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断状态
            log.error("线程休眠被中断", e);
        }
    }


    /**
     * 检查特征键值对是否不正确
     * 此方法用于判断给定的特征键值对列表中是否存在任何一个特征键对应的值是不正确的
     * 特征值被视为不正确的情况包括：为空、为null、为空字符串或为特定的错误代码"D#999"
     *
     * @param aiCallTemplateParamsList 特征键值对列表，包含多个AiCallTemplateParams对象
     * @param result 包含特征键对应结果的映射，键为特征键，值为FetchFeatureResultResp对象
     * @return boolean 如果发现任何特征键的值不正确，则返回true；否则返回false
     */
    public boolean featureKeyValueNotRight(List<AiCallTemplateParams> aiCallTemplateParamsList, Map<String, FetchFeatureResultResp> result) {
        // 初始化特征键值对不正确的标志为false
        boolean featureKeyValueNotRightFlag = false;

        // 遍历特征键值对列表
        for (AiCallTemplateParams aiCallTemplateParam : aiCallTemplateParamsList) {
            // 根据特征键获取对应的FetchFeatureResultResp对象
            FetchFeatureResultResp fetchFeatureResultResp = result.get(aiCallTemplateParam.getFeatureKey());

            // 检查特征值是否不正确，包括为空、为null、为空字符串或为错误代码"D#999"
            if (fetchFeatureResultResp == null
                    || fetchFeatureResultResp.getResult() == null
                    || "".equals(fetchFeatureResultResp.getResult().toString())
                    || "D#999".equals(fetchFeatureResultResp.getResult().toString())) {
                // 如果特征值不正确，记录警告日志，并设置特征键值对不正确的标志为true，然后跳出循环
                log.warn("特征值不正确，featureKey:{},featureValue:{}", aiCallTemplateParam.getFeatureKey(), JSON.toJSONString(fetchFeatureResultResp));
                featureKeyValueNotRightFlag = true;
                break;
            }
        }

        // 返回特征键值对不正确的标志
        return featureKeyValueNotRightFlag;
    }


    /**
     * 查询号码 , 先查询本人手机号
     *
     * @param uid 用户ID
     * @param outboundTarget 呼叫对象类型
     * @return AiCallMobileInfoBo
     */
    public AiCallMobileInfoBo getMobileInfoV2(String uid, String outboundTarget) {
        if(AiTaskOutboundObjectTypeEnum.PHONE_TYPE_REGISTER_PHONE.getCode().equals(outboundTarget)) {
            UserVo userInfo = userFeignClient.getUserInfo(uid);
            log.info("getMobileInfoV2,查询用户信息,uid:{}", uid);
            //状态为非CLOSED，非CHANGE_MOBILE，非API_REPLACE 的有效用户
            if (userInfo == null || !userInfo.getUserAvailable()) {
                log.error("userFeignClient_getUserInfo,用户数据异常uid:{}", uid);
                throw new CjjServerException(ErrorResponseConstant.CAN_NOT_FETCH_USERINFO_EXCEPTION_CODE, String.format(ErrorResponseConstant.CAN_NOT_FETCH_USERINFO_EXCEPTION_MSG, uid));
            }
            return AiCallMobileInfoBo.builder()
                    .mobile(userInfo.getMobile())
                    .userRelation("USER_RELATION_SELF")
                    .build();
        }
        List<CustomerContactDto> phoneList = getContactInfoV2(uid);
        if (CollectionUtils.isEmpty(phoneList)) {
            log.error("getContactInfoV2查询数据为空uid:{}", uid);
            throw new CjjServerException(ErrorResponseConstant.CAN_NOT_FETCH_USERINFO_EXCEPTION_CODE, String.format(ErrorResponseConstant.CAN_NOT_FETCH_USERINFO_EXCEPTION_MSG, uid));
        }
        CustomerContactDto constactResponse = null;
        ContactOrderEnum contactOrderEnum = null;
        for (CustomerContactDto contact : phoneList) {
            if (contact.getContactOrder() == null) {
                continue;
            }
            contactOrderEnum = ContactOrderEnum.getInstance(contact.getContactOrder());
            if (contactOrderEnum != null && outboundTarget.equals(contactOrderEnum.getCode())) {
               constactResponse = contact;
               log.info("getMobileInfoV2,查询用户联系人信息,uid:{} constactResponse:{}", uid, JSON.toJSONString(contact));
               break;
           }
        }

        if (constactResponse == null) {
            log.error("getContactInfoV2联系人数据异常uid:{}", uid);
            throw new CjjServerException(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_CODE, String.format(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_MSG, uid));
        }
        String mobile = constactResponse.getContactMobile();
        String userRelation = contactOrderEnum.getCode();
        if (StringUtils.isBlank(mobile)) {
            log.error("getContactInfoV2联系人数据异常uid:{}", uid);
            throw new CjjServerException(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_CODE, String.format(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_MSG, uid));
        }
        return AiCallMobileInfoBo.builder().mobile(mobile).userRelation(userRelation).serviceId(null).build();
    }



    /**
     * 查询号码
     *
     * @param uid
     * @param outboundTarget
     * @return
     */
    public AiCallMobileInfoBo getMobileInfo(String uid, String outboundTarget) {
        List<ConstactResponse> phoneList = getContactInfo(uid);
        if (CollectionUtils.isEmpty(phoneList)) {
            throw new CjjServerException(ErrorResponseConstant.CAN_NOT_FETCH_USERINFO_EXCEPTION_CODE, String.format(ErrorResponseConstant.CAN_NOT_FETCH_USERINFO_EXCEPTION_MSG, uid));
        }
        ConstactResponse constactResponse = this.filterByType(outboundTarget, phoneList);
        if (constactResponse == null) {
            throw new CjjServerException(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_CODE, String.format(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_MSG, uid));
        }
        String mobile = constactResponse.getPhone();
        String userRelation = constactResponse.getUseRelation();
        String serviceId = String.valueOf(constactResponse.getId());
        if (StringUtils.isBlank(mobile)) {
            throw new CjjServerException(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_CODE, String.format(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_MSG, uid));
        }
        return AiCallMobileInfoBo.builder().mobile(mobile).userRelation(userRelation).serviceId(serviceId).build();
    }

    /**
     * 联系人列表
     *
     * @param uid uid
     * @return 联系人列表
     */
    public List<ConstactResponse> getContactInfo(String uid) {
        List<ConstactResponse> result = Collections.emptyList();
        QueryLatestForm queryLatestForm = new QueryLatestForm();
        queryLatestForm.setUids(Lists.newArrayList(uid));
        queryLatestForm.setQuerySystem("collectioncore");
        queryLatestForm.setUseScene("AI_CALL");
        Map<String, List<ConstactResponse>> stringListMap;
        if (configs.getCustomerCardSwitch() == 1) {
            stringListMap = contactFeignClientProxy.queryLatest(queryLatestForm);
        } else {
            stringListMap = personasFeignClient.queryLatest(queryLatestForm);
        }
        log.info("personasFeignClient.queryLatest req:{},response:{}", JSON.toJSONString(queryLatestForm), JSON.toJSONString(stringListMap));
        if (Objects.nonNull(stringListMap) && stringListMap.size() > 0) {
            result = stringListMap.get(uid);
        }
        return result;
    }


    /**
     * 联系人列表V2
     *
     * @param uid uid
     * @return 联系人列表
     */
    public List<CustomerContactDto> getContactInfoV2(String uid) {
        List<CustomerContactDto> result = Collections.emptyList();
        ResponseData<List<CustomerContactDto>> queryContactInfo = customerFeignClient.queryContactInfo(uid, null, false);

        log.info("customerFeignClient.queryContactInfo req:{},response:{}", uid, JSON.toJSONString(queryContactInfo));
        if (Objects.nonNull(queryContactInfo) && queryContactInfo.getData() != null && !queryContactInfo.getData().isEmpty()) {
            result =  queryContactInfo.getData();
        }
        return result;
    }


    public ConstactResponse filterByType(String type, List<ConstactResponse> phoneList) {
        return phoneList.stream()
                .filter(contactResponse -> type.equals(contactResponse.getPhoneType()))
                .findFirst().orElse(null);

    }


    public ResultDto cancel(AiCallCancelRequest aiCallCancelRequest) {
        ResultDto resultDto = new ResultDto();
        taskExecutor.execute(new CancelTask(aiCallCancelRequest));
        return resultDto;

    }

    public ResultDto aiCallBack(List<AiBatchCallTaskDetail> aiBatchCallBackRequests) {
        for (AiBatchCallTaskDetail aiBatchCallBackRequest : aiBatchCallBackRequests) {
            handleSingle(aiBatchCallBackRequest);
        }
        return new ResultDto();
    }

    private void handleSingle(AiBatchCallTaskDetail aiBatchCallTaskDetail) {
        String bizSerial = aiBatchCallTaskDetail.getBizSerial();
        String callSerial = aiBatchCallTaskDetail.getCallSerial();
        AICallTaskPushBo pushLog = getPushLog(bizSerial);
        //校验推送记录是否存在
        if (pushLog == null) {
            log.warn("bizSerial:{} 不存在推送记录，非法数据，忽略", bizSerial);
            return;
        }
        //校验该通话务是否已经回调
        AiCallRecord existCallRecord = aiCallRecordBORepository.queryByCallSerial(callSerial);
        if (existCallRecord != null) {
            log.warn("案件流水号bizSerial:{},外呼轮次callSerial:{}的话务结果已回调,忽略", bizSerial, callSerial);
            return;
        }
        AiCallRecord aiCallRecordAdd = AiCallRecord.builder()
                .uid(pushLog.getUid())
                .bizPlanSerial(pushLog.getBizPlanSerial())
                .outboundObject(pushLog.getOutboundObject())
                .bizSerial(bizSerial)
                .templateCode(pushLog.getTemplateCode())
                .templateName(pushLog.getTemplateName())
                .channelCode(pushLog.getChannelCode())
                .channelName(pushLog.getChannelName())
                .mobile(pushLog.getMobile())
                .taskId(pushLog.getTaskId())
                .param(pushLog.getParam())
                .execStatus(ExecStatus.SUCCESS.name())
                .statusDetail(StatusDetail.valueOf(aiBatchCallTaskDetail.getStatus()).name())
                .callStatus(CallStatus.valueOf(aiBatchCallTaskDetail.getStatus()).name())
                .answerStatus(aiBatchCallTaskDetail.getAnswerStatus())
                .callTime(DateUtil.convertStrToDate(aiBatchCallTaskDetail.getCallTime()))
                .answerTime(DateUtil.convertStrToDate(aiBatchCallTaskDetail.getAnswerTime()))
                .hangupTime(DateUtil.convertStrToDate(aiBatchCallTaskDetail.getHangupTime()))
                .duration(aiBatchCallTaskDetail.getDuration())
                .communicationResult(aiBatchCallTaskDetail.getCommunicationResult())
                .customTag(aiBatchCallTaskDetail.getCustomTag())
                .recordUrl(StringUtils.isNotEmpty(aiBatchCallTaskDetail.getRecordUrl()) ? aiBatchCallTaskDetail.getRecordUrl() : null)
                .hangupPoint(aiBatchCallTaskDetail.getHangupPoint())
                .tenant("HB")
                .delFlag(true)
                .userRelation(pushLog.getUserRelation())
                .caseNumber(pushLog.getCaseNumber())
                .contId(pushLog.getContId())
                .callSerial(callSerial)
                .realityPhoneCircuitPrefix(aiBatchCallTaskDetail.getPhoneCircuitPrefix() == null ? "" : aiBatchCallTaskDetail.getPhoneCircuitPrefix())
                .actionMode(AiCallTaskPushTypeEnum.LIST_SEND.name())
                .realityCallingNumber(aiBatchCallTaskDetail.getCallingNumber() == null ? "" : aiBatchCallTaskDetail.getCallingNumber())
                .transferType(aiBatchCallTaskDetail.getTransferType())
                .createdAt(pushLog.getPushTime()) //适应页面使用该字段当作推送时间
                .build();
        List<AiCallChatLog> chatLogs = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(aiBatchCallTaskDetail.getChatLogs())) {
            chatLogs = aiBatchCallTaskDetail.getChatLogs().stream()
                    .map(chatLog -> aiCallChatLogStructMapper.mapAiCallChatLogByChatLog(chatLog))
                    .collect(Collectors.toList());
        }
        aiCallRecordService.save(aiCallRecordAdd, chatLogs);
        aiCallProducer.sendAiCallBckMsg(AiCallBackBo.builder().uid(pushLog.getUid()).callCode(aiBatchCallTaskDetail.getCommunicationResult()).callTime(DateUtil.convertStrToDate(aiBatchCallTaskDetail.getCallTime())).build());
    }

    private AICallTaskPushBo getPushLog(String bizSerial) {
        //AI二期推送表
        AiCallRecordPush aiCallRecordPush = aiCallRecordPushRepository.queryRecordByBizSerial(bizSerial);
        if (Objects.nonNull(aiCallRecordPush)) {
            AICallTaskPushBo aiCallTaskPushBo = aiCallRecordStructMapper.mapPushBoByAiCallRecordPush(aiCallRecordPush);
            AiCallSendGetwayRequest aiCallSendGetwayRequest = JSON.parseObject(aiCallRecordPush.getParam(), AiCallSendGetwayRequest.class);
            aiCallTaskPushBo.setParam(JSON.toJSONString(aiCallSendGetwayRequest.getProperties()));
            aiCallTaskPushBo.setPushTime(aiCallRecordPush.getUpdatedAt());
            return aiCallTaskPushBo;
        }

        //AI三期推送表
        AgentsAiCallTaskPushLog agentsAiCallTaskPushLog = agentsAiCallTaskPushLogRepository.queryRecordByBizSerial(bizSerial);
        if (Objects.nonNull(agentsAiCallTaskPushLog)) {
            AICallTaskPushBo aiCallTaskPushBo = aiCallRecordStructMapper.mapPushBoByAgentsAiCallTaskPushLog(agentsAiCallTaskPushLog);
            aiCallTaskPushBo.setBizPlanSerial(UUID.randomUUID().toString());
            aiCallTaskPushBo.setTaskId(String.valueOf(aiCallTaskPushBo.getId()));
            aiCallTaskPushBo.setPushTime(agentsAiCallTaskPushLog.getUpdatedAt());
            return aiCallTaskPushBo;
        }

        return null;
    }

    public ResultDto agentsAiCallTaskSend(AgentsAiCallTaskPushRequest pushRequest) {
        ResultDto<Object> result = new ResultDto<>();
        //1、 幂等控制
        String batchNo = pushRequest.getBatchNo();
        Integer count = agentsAiCallTaskPushLogRepository.existingPushRecords(batchNo);
        if (count != null && count > 0) {
            log.warn("推送记录已存在,无需再推，batchNo:{}", batchNo);
            return new ResultDto<>(ResultDto.CODE_SUCCESS, "推送记录已存在,无需再推");
        }
        //2、外呼时间限制
        boolean inCallTimeRange = this.withinTheOutboundCallTimeRange();
        if (!inCallTimeRange) {
            log.warn("非外呼时间");
            return new ResultDto<>(2005, "batchNo:" + batchNo + "，非外呼时间");
        }
        AiCallTemplate aiCallTemplate = aiCallTemplateBORepository.queryTemplateByCode(pushRequest.getTemplateCode(), TemplateStatus.ENABLE);
        //1、初始化落表
        List<AgentsAiCallTaskPushLog> needToPushList = this.init(pushRequest, aiCallTemplate);

        if (CollectionUtils.isEmpty(needToPushList)) {
            return result;
        }
        //理论上从当前点可异步处理，但为了控制调用方频率，此处同步处理推送捷通后再返回
        //2、推送数据
        AiCallTaskPushResp resp = jieTongClient.pushAgentsAiCallTask(aiCallTemplate.getChannelTemplateCode(), pushRequest, needToPushList, config.getAiCallTaskPushMapping().get(aiCallTemplate.getChannelCode()));
        //3、更新状态
        this.updatePushStatus(resp, needToPushList);
        return result;
    }


    private void updatePushStatus(AiCallTaskPushResp resp, List<AgentsAiCallTaskPushLog> agentsAiCallTask) {
        //成功
        if (resp != null && "000".equals(resp.getCode()) && CollectionUtils.isEmpty(resp.getData())) {
            agentsAiCallTaskPushLogRepository.updatePushStatus(CycleStatusStringEnum.SUCCESS, agentsAiCallTask);
        } else {
            //失败
            Map<String, AiCallTaskPushResp.FailData> failDataMap = null;
            if (null != resp && CollectionUtils.isNotEmpty(resp.getData())) {
                failDataMap = resp.getData().stream().collect(Collectors.toMap(AiCallTaskPushResp.FailData::getBizSerial, Function.identity(), (key1, key2) -> key1));
            }
            Map<String, AiCallTaskPushResp.FailData> finalFailDataMap = failDataMap;
            log.info("failDataMap:{}", JSON.toJSONString(finalFailDataMap));
            List<AgentsAiCallTaskPushLog> updatePushLogs = agentsAiCallTask.stream().map(pushLog ->
                    AgentsAiCallTaskPushLog.builder()
                            .id(pushLog.getId())
                            .pushStatus(finalFailDataMap != null && null == finalFailDataMap.get(pushLog.getBizSerial()) ? CycleStatusStringEnum.SUCCESS.getCode() : CycleStatusStringEnum.FAIL.getCode())
                            .pushStatusDetail(finalFailDataMap != null && null != finalFailDataMap.get(pushLog.getBizSerial()) ? finalFailDataMap.get(pushLog.getBizSerial()).getFailureReason() : null)
                            .build()
            ).collect(Collectors.toList());
            agentsAiCallTaskPushLogRepository.updateListByPrimaryKey(updatePushLogs);
        }

    }


    private List<AgentsAiCallTaskPushLog> init(AgentsAiCallTaskPushRequest taskPushRequest, AiCallTemplate aiCallTemplate) {
        List<AgentsAiCallTaskPushRequest.AgentsAiCallTask> agentsAiCallTaskList = taskPushRequest.getAgentsAiCallTaskList();
        int size = agentsAiCallTaskList.size();
        log.info("batchNo:{},任务数:{}", taskPushRequest.getBatchNo(), size);
        List<AgentsAiCallTaskPushLog> pushLogContainers = new ArrayList<>(size);
        CountDownLatch latch = new CountDownLatch(size);
        long start = System.currentTimeMillis();
        agentsAiCallTaskList.forEach(agentsAiCallTaskDetail ->
                agentsAiTaskPushExecutor.execute(() -> assemblyParameters(taskPushRequest.getBatchNo(),
                        taskPushRequest.getStaffNo(),
                        taskPushRequest.getConcurrencyNum(),
                        agentsAiCallTaskDetail,
                        aiCallTemplate,
                        pushLogContainers,
                        latch)
                ));
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("组装参数中断", e);
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, ErrorResponseConstant.SYSTEM_ERROR_MSG);
        }
        long end = System.currentTimeMillis();
        log.info("线程池执行任务明细参数组装时间:{}ms", end - start);
        initPushLog(pushLogContainers);
        return pushLogContainers.stream().filter(pushLog -> 5 == pushLog.getPushPreStatus()).collect(Collectors.toList());
    }

    private void initPushLog(List<AgentsAiCallTaskPushLog> pushLogContainers) {
        agentsAiCallTaskPushLogRepository.batchSave(pushLogContainers);
    }

    private void  assemblyParameters(String batchNo, String staffNo, Integer concurrencyNum, AgentsAiCallTaskPushRequest.AgentsAiCallTask agentsAiCallTask, AiCallTemplate aiCallTemplate, List<AgentsAiCallTaskPushLog> pushListContainers, CountDownLatch latch) {
        String uid = agentsAiCallTask.getUid();
        String outboundTarget = aiCallTemplate.getOutbondTarget();
        String caseNumber = agentsAiCallTask.getCaseNumber();
        String bizSerial = UUID.randomUUID().toString();
        AgentsAiCallTaskPushLog pushLog = AgentsAiCallTaskPushLog.builder()
                .batchNo(batchNo)
                .staffNo(staffNo)
                .concurrencyNum(concurrencyNum)
                .bizSerial(bizSerial)
                .templateCode(aiCallTemplate.getTemplateCode())
                .templateName(aiCallTemplate.getTemplateName())
                .channelCode(aiCallTemplate.getChannelCode())
                .channelName(aiCallTemplate.getChannelName())
                .outboundObject(outboundTarget)
                .caseNumber(caseNumber)
                .uid(uid)
                .pushPreStatus(5)
                .pushStatus(CycleStatusStringEnum.INIT.getCode())
                .build();
        try {
            boolean uidIsOnTheBlacklist = this.uidIsOnTheBlacklist(uid);
            if (uidIsOnTheBlacklist) {
                pushLog.setPushPreStatus(1);
                pushLog.setPushStatus(CycleStatusStringEnum.NEEDLESS.getCode());
                pushListContainers.add(pushLog);
                return;
            }

            AiCallMobileInfoBo mobileInfo = this.getMobileInfo(uid, outboundTarget);
            String mobile = mobileInfo.getMobile();
            pushLog.setMobile(mobile);
            pushLog.setUserRelation(mobileInfo.getUserRelation());
            pushLog.setName(this.getName(uid));

            boolean mobileIsOnTheBlacklist = this.mobileIsOnTheBlacklist(mobile);
            if (mobileIsOnTheBlacklist) {
                pushLog.setPushPreStatus(2);
                pushLog.setPushStatus(CycleStatusStringEnum.NEEDLESS.getCode());
                pushListContainers.add(pushLog);
                return;
            }

            Map<String, String> param = this.getParam(Arrays.asList(aiCallTemplate.getParamList().split(",")), bizSerial,
                    ParamExecuteContext.builder()
                            .uid(uid)
                            .mobile(mobile)
                            .tenant(aiCallTemplate.getTenant())
                            .aiCallTemplateCode(aiCallTemplate.getTemplateCode())
                            .build());
            pushLog.setParam(JSON.toJSONString(param));
            //遍历param
            for (Map.Entry<String, String> entry : param.entrySet()) {
                if (StringUtils.isBlank(entry.getValue())) {
                    log.warn("获取案件扩展参数失败,orderId,{}", bizSerial);
                    pushLog.setPushPreStatus(6);
                    pushLog.setPushStatus(CycleStatusStringEnum.NEEDLESS.getCode());
                    pushListContainers.add(pushLog);
                    return;
                }
            }

            Long contId = this.getContId(caseNumber, mobile);
            pushLog.setContId(contId);

            pushListContainers.add(pushLog);
        } catch (Exception e) {
            log.warn("assemblyParameters exception", e);
            pushLog.setPushPreStatus(4);
            pushLog.setPushStatus(CycleStatusStringEnum.NEEDLESS.getCode());
            pushListContainers.add(pushLog);
        } finally {
            latch.countDown();
        }
    }


    /**
     * 获取 Cont ID
     *
     * @param caseNumber 客户号
     * @param mobile     手机号
     * @return 联系人id
     */
    public Long getContId(String caseNumber, String mobile) {
        Long contId = null;
        if (StringUtils.isAnyBlank(caseNumber, mobile)) {
            return contId;
        }
        try {
            log.info("getContIdByServiceId request caseNumber:{},mobile:{}", caseNumber, mobile);
            contId = collectionFeignClient.getContIdByServiceId(caseNumber, mobile);
            log.info("getContIdByServiceId response contId:{};request is  caseNumber:{},mobile:{}", contId, caseNumber, mobile);
        } catch (Exception e) {
            log.warn("invoke ares getContId fail", e);
        }
        return contId;
    }

    /**
     * 是否再智催平台外呼时间限制范围内
     *
     * @return
     */
    public boolean withinTheOutboundCallTimeRange() {
        if (StringUtils.isBlank(config.getCallBeginTime()) || StringUtils.isBlank(config.getCallEndTime())) {
            throw new CjjServerException(ErrorResponseConstant.CALL_TIME_DEFECT_EXCEPTION_CODE, ErrorResponseConstant.CALL_TIME_DEFECT_EXCEPTION_MSG);
        }
        Date now = new Date();
        Date beginDate = DateUtil.convertStrToDate(DateUtil.convertDateToStr(now, DateUtil.DATE_FORMAT) + " " + config.getCallBeginTime());
        Date endDate = DateUtil.convertStrToDate(DateUtil.convertDateToStr(now, DateUtil.DATE_FORMAT) + " " + config.getCallEndTime());
        return DateUtil.compare(now, beginDate) > 0 && DateUtil.compare(now, endDate) < 0;
    }

    /**
     * 当前用户uid是否在名单平台黑名单中
     *
     * @param uid
     * @return
     */
    public boolean uidIsOnTheBlacklist(String uid) {
        String contentRes = listhubClient.queryContentByUid(null, config.getUidConfigCode(), config.getUidDomin(), uid);
        log.info("uid:{},黑名单查询名单平台返回contentRes:{}", uid, contentRes);
        if (StringUtils.isNotBlank(contentRes)) {
            JSONObject contentResObject = JSONObject.parseObject(contentRes);
            Date invalidDate = contentResObject.getDate("invalidDate");
            return invalidDate == null || invalidDate.getTime() >= System.currentTimeMillis();
        }
        return false;
    }

    /**
     * 外呼手机号是否在名单平台黑名单中
     *
     * @param mobile
     * @return
     */
    public boolean mobileIsOnTheBlacklist(String mobile) {
        String contentByMobile = listhubClient.queryContentByUid(null, config.getMobileConfigCode(), config.getMobileDomin(), mobile);
        log.info("mobile:{},黑名单查询名单平台返回contentRes:{}", mobile, contentByMobile);
        if (StringUtils.isNotBlank(contentByMobile)) {
            JSONObject contentResObject = JSONObject.parseObject(contentByMobile);
            Date invalidDate = contentResObject.getDate("invalidDate");
            return invalidDate == null || invalidDate.getTime() >= System.currentTimeMillis();
        }
        return false;
    }

    private class CancelTask implements Runnable {


        private AiCallCancelRequest aiCallCancelRequest;

        private CancelTask(AiCallCancelRequest aiCallCancelRequest) {
            this.aiCallCancelRequest = aiCallCancelRequest;
        }

        @Override
        public void run() {
            List<AiCallRecord> aiCallRecordList = aiCallRecordBORepository.queryRecordByUid(aiCallCancelRequest.getUid());
            if (CollectionUtil.isEmpty(aiCallRecordList)) {
                return;
            }
            AiCallStopStatus status = AiCallStopStatus.CANCELING;
            aiCallRecordList.forEach(item -> {
                AiCallStopRecord aiCallStopRecord = AiCallStopRecord.builder()
                        .status(status.toString())
                        .bizSerial(item.getBizSerial())
                        .cancelBizSerial(aiCallCancelRequest.getActionSerial())//外呼取消流水号
                        .uid(aiCallCancelRequest.getUid())
                        .tenant(AiCallTenantEnum.DH.name())
                        .build();

                AiCallTemplate aiCallTemplate = aiCallTemplateBORepository.queryTemplateByCode(item.getTemplateCode(), null);
                if (Objects.isNull(aiCallTemplate)) {
                    log.error("外呼记录bizSerial:{} 未找到对应的外呼模板!", item.getBizSerial());
                    aiCallStopRecord.setStatus(AiCallStopStatus.FAIL.name());
                    aiCallStopRecordMapper.save(aiCallStopRecord);
                    return;
                }
                aiCallStopRecordMapper.save(aiCallStopRecord);
                CancelRequest cancelRequest = CancelRequest.builder()
                        .bizSerial(item.getBizSerial())
                        .templateCode(aiCallTemplate.getChannelTemplateCode())
                        .channelAccount(aiCallTemplate.getChannelAccount()).build();


                List<CancelRequest> cancelRequestList = Arrays.asList(cancelRequest);

                try {
                    Date date = new Date();
                    aiCallStopRecord.setUpdatedAt(date);
                    // 数禾自研供应商直接调用 cancelCall
                    if (StringUtils.isNotBlank(aiCallTemplate.getChannelCode())
                            && aiCallTemplate.getChannelCode().startsWith("shuhe")) {
                        try {
                            CancelCallReq cancelCallReq = new CancelCallReq();
                            cn.caijiajia.robotdispatcher.common.req.CancelRequest robotdispatcherCancelRequest = new cn.caijiajia.robotdispatcher.common.req.CancelRequest();
                            robotdispatcherCancelRequest.setBizSerial(cancelRequest.getBizSerial());
                            robotdispatcherCancelRequest.setTemplateCode(cancelRequest.getTemplateCode());
                            cancelCallReq.setCancelRequests(Arrays.asList(robotdispatcherCancelRequest));
                            cn.caijiajia.robotdispatcher.common.resp.CancelCallResp robotDispatcherResp =
                                    robotdispatcherAiCallFeignClient.cancelCall(cancelCallReq);

                            log.info("数禾自研供应商取消外呼成功，bizSerial:{},resp:{}", item.getBizSerial(), JSON.toJSONString(robotDispatcherResp));

                            if (robotDispatcherResp != null && robotDispatcherResp.getCode() == 200) {
                                item.setExecStatus(ExecStatus.SUCCESS.name());
                                item.setCallStatus(CallStatus.CANCEL.name());
                                item.setStatusDetail(StatusDetail.CANCEL.name());
                                item.setUpdatedAt(date);
                                aiCallRecordMapper.updateByPrimaryKey(item);
                                aiCallStopRecord.setStatus(AiCallStopStatus.SUCCESS.toString());
                            } else {
                                aiCallStopRecord.setStatus(AiCallStopStatus.FAIL.name());
                            }
                        } catch (Exception exception) {
                            log.warn("数禾自研供应商调用取消外呼接口异常，bizSerial:{}", item.getBizSerial(), exception);
                            aiCallStopRecord.setStatus(AiCallStopStatus.FAIL.name());
                        }
                    } else {
                        // 原有网关逻辑
                        AiCallCancelResp aiCallCancelResp = collectionGatewayAdaptor.sendMsg(aiCallTemplate.getChannelCode(),
                                AiChannelApiEnum.AI_CALL_CANCEL, JSON.toJSONString(cancelRequestList), AiCallCancelResp.class);
                        if (aiCallCancelResp.getCode() == 200 && CollectionUtil.isNotEmpty(aiCallCancelResp.getData())) {
                            if (aiCallCancelResp.getData().get(0).getStatus().equals(AiCallStopStatus.FAIL.name())) {
                                aiCallStopRecord.setStatus(AiCallStopStatus.FAIL.name());
                            } else {
                                item.setExecStatus(ExecStatus.SUCCESS.name());
                                item.setCallStatus(CallStatus.CANCEL.name());
                                item.setStatusDetail(StatusDetail.CANCEL.name());
                                item.setUpdatedAt(date);
                                aiCallRecordMapper.updateByPrimaryKey(item);
                                aiCallStopRecord.setStatus(AiCallStopStatus.SUCCESS.toString());
                            }
                        } else {
                            aiCallStopRecord.setStatus(AiCallStopStatus.FAIL.name());
                        }
                    }
                    aiCallStopRecordMapper.updateByPrimaryKey(aiCallStopRecord);

                } catch (Exception exception) {
                    log.error("AI 外呼，调用网关取消外呼记录异常 bizserial:{}", item.getBizSerial());
                }
            });
        }

    }

    private class BizFlowTask implements Runnable {

        private SystemPlanExecBo systemPlanExecBo;

        private Supplier<AiCallSendContext> aiCallSendContext;

        public BizFlowTask(SystemPlanExecBo systemPlanExecBo, Supplier<AiCallSendContext> aiCallSendContext) {
            this.systemPlanExecBo = systemPlanExecBo;
            this.aiCallSendContext = aiCallSendContext;
        }

        @Override
        public void run() {
            BizflowResp bizflowResp = null;
            try {
                log.info("sendV2调用bizflow入参systemPlanExecBo:{} aiCallSendContext:{}", JSON.toJSONString(systemPlanExecBo), JSON.toJSONString(aiCallSendContext.get()));
                BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, aiCallSendContext);
                bizflowResp = bizSystemBo.getBizflowResp();
            } catch (Exception e) {
                log.error("Bizflow error bizSerial:{}", systemPlanExecBo.getBizSerial(), e);
            } finally {
                //发送处理结果
                AiCallSendContext aiCallSendContext = (AiCallSendContext) bizflowResp.getRequestParam();
                AiCallRecord aiCallRecord = aiCallSendContext.getAiCallRecord();
                aiCallRecord.setExecStatus(aiCallSendContext.getExecStatus() == null ? null : aiCallSendContext.getExecStatus().name());
                aiCallRecord.setCallStatus(aiCallSendContext.getCallStatus() == null ? null : aiCallSendContext.getCallStatus().name());
                aiCallRecord.setStatusDetail(aiCallSendContext.getStatusDetail() == null ? null : aiCallSendContext.getStatusDetail().name());
                aiCallRecord.setAnswerStatus(aiCallSendContext.getAnswerStatus() == null ? null : aiCallSendContext.getAnswerStatus().getCode());
                aiCallRecord.setUpdatedAt(new Date());
                aiCallRecordMapper.updateByPrimaryKey(aiCallRecord);
                if (CollectionUtil.isNotEmpty(aiCallSendContext.getCallChatLogList())) {
                    aiCallSendContext.getCallChatLogList().forEach(ietm -> {
                        aiCallChatLogMapper.save(ietm);
                    });
                }
                if (ExecStatus.FAIL.equals(aiCallSendContext.getExecStatus()) || ExecStatus.SUCCESS.equals(aiCallSendContext.getExecStatus())) {
                    sendCallResult(aiCallRecord);
                }
                aiCallProducer.sendAiCallBckMsg(AiCallBackBo.builder().uid(aiCallRecord.getUid()).callCode(aiCallRecord.getCommunicationResult()).callTime(aiCallRecord.getCallTime()).build());
            }
        }

    }

    public void sendCallResult(AiCallRecord aiCallRecord) {
        AiCallResultBo aiCallResultBo = AiCallResultBo.builder()
                .execStatus(StringUtils.isBlank(aiCallRecord.getExecStatus()) ? null : ExecStatus.valueOf(aiCallRecord.getExecStatus()).getCode())
                .callStatus(StringUtils.isBlank(aiCallRecord.getCallStatus()) ? null : CallStatus.valueOf(aiCallRecord.getCallStatus()).getCode())
                .statusDetail(StringUtils.isBlank(aiCallRecord.getStatusDetail()) ? null : StatusDetail.valueOf(aiCallRecord.getStatusDetail()).getCode())
                .answerStatus(aiCallRecord.getAnswerStatus() == null ? null : AnswerStatus.valueOf(aiCallRecord.getAnswerStatus()).getCode())
                .communicationResult(aiCallRecord.getCommunicationResult())
                .customTag(aiCallRecord.getCustomTag())
                .actionSerial(aiCallRecord.getBizSerial())
                .bizSerial(aiCallRecord.getBizPlanSerial())
                .taskId(aiCallRecord.getTaskId())
                .uid(aiCallRecord.getUid())
                .build();
        String aiEventCode = config.getAiEventCode();
        aiCallProducer.sendAiCallResultEvent(aiEventCode, aiCallResultBo);
    }


    public void obtainSendResult(AiCallRecord aiCallRecord) {
        log.info("obtainSendResult:{}", JSON.toJSONString(aiCallRecord));
        Boolean isSendMsg = !StatusDetail.TIMEOUT.name().equals(aiCallRecord.getStatusDetail());
        AiCallTemplate aiCallTemplate = aiCallTemplateBORepository.queryTemplateByCode(aiCallRecord.getTemplateCode(), null);
        if (Objects.isNull(aiCallTemplate)) {
            log.error("根据模板号template:{},未获取到可用的模板", aiCallRecord.getTemplateCode());
            return;
        }

        AiCallSendContext aiCallSendContext = AiCallSendContext.builder()
                .bizSerial(aiCallRecord.getBizSerial())
                .taskId(aiCallRecord.getTaskId())
                .templateCode(aiCallRecord.getTemplateCode())
                .uid(aiCallRecord.getUid())
                .aiCallTemplate(aiCallTemplate)
                .execModel(ExecModel.QUERY)
                .aiCallRecord(aiCallRecord)
                .execStatus(ExecStatus.PROCESSING)
                .callStatus(aiCallRecord.getCallStatus() == null ? null : CallStatus.valueOf(aiCallRecord.getCallStatus()))
                .statusDetail(StatusDetail.valueOf(aiCallRecord.getStatusDetail()))
                .build();
        Map<String, Object> facts = new HashMap<>();
        facts.put("execModel", aiCallSendContext.getExecModel().name());
        facts.put("getResult", 0);
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(config.getBizflowKeyV2())
                .facts(facts)
                .bizVersion(config.getBizflowVersion())
                .bizSerial(UUID.randomUUID().toString()).build();
        AiCallSendContext aiCallSendContext2 = AiCallSendContext.builder()
                .bizSerial(aiCallRecord.getBizSerial())
                .taskId(aiCallRecord.getTaskId())
                .templateCode(aiCallRecord.getTemplateCode())
                .uid(aiCallRecord.getUid())
                .aiCallTemplate(aiCallTemplate)
                .execModel(ExecModel.QUERY)
                .aiCallRecord(aiCallRecord)
                .execStatus(ExecStatus.PROCESSING)
                .callStatus(aiCallRecord.getCallStatus() == null ? null : CallStatus.valueOf(aiCallRecord.getCallStatus()))
                .statusDetail(StatusDetail.valueOf(aiCallRecord.getStatusDetail()))
                .build();
        Supplier<AiCallSendContext> aiCallSendContext1 = () -> aiCallSendContext2;
        BizflowResp bizflowResp = null;
        try {
            bizflowResp = runBizFlowV2(systemPlanExecBo, aiCallSendContext1);
            log.info("ObtainSendResultJob bizflow执行结果bizflowResp:{}", JSON.toJSONString(bizflowResp));
        } catch (Exception exception) {
            log.error("获取外呼结果异常:{}", aiCallRecord.getBizSerial(), exception);
        } finally {
            //发送处理结果
            aiCallSendContext = (AiCallSendContext) bizflowResp.getRequestParam();
            aiCallRecord = aiCallSendContext.getAiCallRecord();
            aiCallRecord.setExecStatus(aiCallSendContext.getExecStatus() == null ? null : aiCallSendContext.getExecStatus().name());
            aiCallRecord.setCallStatus(aiCallSendContext.getCallStatus() == null ? null : aiCallSendContext.getCallStatus().name());
            aiCallRecord.setStatusDetail(aiCallSendContext.getStatusDetail() == null ? null : aiCallSendContext.getStatusDetail().name());
            aiCallRecord.setAnswerStatus(aiCallSendContext.getAnswerStatus() == null ? null : aiCallSendContext.getAnswerStatus().getCode());
            aiCallRecord.setUpdatedAt(new Date());
            if (aiCallRecord.getExecStatus().equals(ExecStatus.PROCESSING.name())) {
                if (DateUtil.compare(DateUtil.subtractMinutes(new Date(), config.getTimeOut()), aiCallRecord.getCreatedAt()) >= 0 && isSendMsg) {
                    //处理中的状态超过30分钟给经营活动引擎外呼成功的状态，但状态详情为超时
                    aiCallRecord.setStatusDetail(StatusDetail.TIMEOUT.name());
                    aiCallRecordMapper.updateByPrimaryKey(aiCallRecord);
                    //超时视为外呼成功，发送外呼成功消息。但任然要同步结果
                    aiCallRecord.setExecStatus(ExecStatus.SUCCESS.name());
                    sendCallResult(aiCallRecord);
                }
            } else {
                updateAiCallRecord(aiCallRecord);
                if (CollectionUtil.isNotEmpty(aiCallSendContext.getCallChatLogList())) {
                    saveAiCallChatLog(aiCallSendContext.getBizSerial(), aiCallSendContext.getCallChatLogList());
                }
                if (isSendMsg) {
                    sendCallResult(aiCallRecord);
                }
                aiCallProducer.sendAiCallBckMsg(AiCallBackBo.builder().uid(aiCallRecord.getUid()).callCode(aiCallRecord.getCommunicationResult()).callTime(aiCallRecord.getCallTime()).build());
            }
        }
    }


    /**
     * 下载AI录音（供应商连接）到oss桶
     *
     * @param callSerial   一通电话的唯一流水号
     * @param channelCode  供应商编码
     * @param recordUrl    供应商录音下载地址
     * @param folderPrefix 录音下载到oss桶前缀（贷后:aicall 电销：dxaicall ）
     * @return oss桶下该录音的全路径地址
     */
    public String downLoadSoundToOss(String callSerial, String channelCode, String recordUrl, String folderPrefix) {
        log.info("downLoadSoundToOss callSerial,{},channelCode,{},recordUrl,{},folderPrefix,{}", callSerial, channelCode, recordUrl, folderPrefix);

        //数禾自研供应商返回的是 oss://格式的 URL，直接从原 OSS 位置下载后上传到本地
        if (StringUtils.isNotBlank(recordUrl) && recordUrl.startsWith("oss://")) {
            return handleOssUrlDownload(callSerial, recordUrl, folderPrefix, channelCode);
        }

        String domain = config.getEgressHost().get(channelCode);
        if (Objects.isNull(domain)) {
            throw new CjjServerException(ErrorResponseConstant.CHANNEL_WITH_NO_EGRESS, ErrorResponseConstant.CHANNEL_WITH_NO_EGRESS_MSG, channelCode);
        }
        String gatewayUrl = replaceDomainAndPort(domain, recordUrl);
        log.info("录音下载网关地址url:{}", gatewayUrl);
        //根据不同的渠道商，录音存放的地址不同
        String folder = folderPrefix + "/voice/records/" + channelCode + "/" + DateUtils.convert2Str(new Date(), DateUtils.YMD);
        String fileSuffix = StringUtils.substringAfterLast(recordUrl, ".");
        String fileName = callSerial + "_" + System.currentTimeMillis() + "." + fileSuffix;
        if (fileName.contains("?")) {
            fileName = callSerial + "_" + System.currentTimeMillis() + "_" + UUID.randomUUID() + ".wav";
        }
        InputStream inputStream = null;
        try {
            URL url = new URL(gatewayUrl);
            URLConnection connection = url.openConnection();
            inputStream = connection.getInputStream();
            ossService.uploadFile(bucketName, folder, fileName, inputStream, null);
            String recordLocalUrl = folder + "/" + fileName;
            log.info("downLoadSoundToOss recordLocalUrl,{}", recordLocalUrl);
            return recordLocalUrl;
        } catch (Exception e) {
            log.error("downLoadSoundToOss exception callSerial,{},folderPrefix,{}", callSerial, folderPrefix, e);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.warn("downLoadSoundToOss inputStream.close", e);
                }
            }
        }
        return null;
    }

    /**
     * 处理 oss://格式的 URL，从原 OSS 位置下载后上传到本地 bucket
     *
     * @param callSerial   呼叫序列号
     * @param ossUrl       oss://格式的 URL，如 oss://lattebank-callcenteraudio-sit/aicall.shuhe.com/xxx/xxx.mp3
     * @param folderPrefix 录音下载到 oss 桶前缀
     * @param channelCode  渠道商代码
     * @return oss 桶下该录音的全路径地址
     */
    private String handleOssUrlDownload(String callSerial, String ossUrl, String folderPrefix, String channelCode) {
        log.info("处理数禾自研供应商 oss://格式 URL,callSerial:{},ossUrl:{}", callSerial, ossUrl);

        // 解析 oss:// URL: oss://bucketName/path/to/file.mp3
        // 移除 oss://前缀
        String withoutScheme = ossUrl.substring("oss://".length());

        // 分割 bucketName 和 path（第一个/之前是 bucketName）
        int firstSlashIndex = withoutSlashIndex(withoutScheme);
        if (firstSlashIndex == -1) {
            log.error("无效的 oss://URL 格式：{}", ossUrl);
            return null;
        }

        String sourceBucket = withoutScheme.substring(0, firstSlashIndex);
        String sourcePath = withoutScheme.substring(firstSlashIndex + 1);

        // 生成目标文件名
        String folder = folderPrefix + "/voice/records/" + channelCode + "/" + DateUtils.convert2Str(new Date(), DateUtils.YMD);
        String fileSuffix = StringUtils.substringAfterLast(sourcePath, ".");
        String fileName = callSerial + "_" + System.currentTimeMillis() + "." + fileSuffix;
        if (fileName.contains("?")) {
            fileName = callSerial + "_" + System.currentTimeMillis() + "_" + UUID.randomUUID() + ".wav";
        }

        InputStream inputStream = null;
        try {
            // 从源 OSS bucket 下载文件
            log.info("从源 OSS 下载文件，sourceBucket:{},sourcePath:{}", sourceBucket, sourcePath);
            inputStream = ossService.downloadFile(sourceBucket, sourcePath);

            // 上传到本地 bucket
            log.info("上传文件到本地 OSS,bucketName:{},folder:{},fileName:{}", bucketName, folder, fileName);
            ossService.uploadFile(bucketName, folder, fileName, inputStream, null);

            String recordLocalUrl = folder + "/" + fileName;
            log.info("数禾自研供应商 oss 处理成功，recordLocalUrl:{}", recordLocalUrl);
            return recordLocalUrl;
        } catch (Exception e) {
            log.error("处理 oss://URL 失败，callSerial:{},ossUrl:{}", callSerial, ossUrl, e);
            return null;
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.warn("处理 oss://URL inputStream.close", e);
                }
            }
        }
    }

    /**
     * 查找字符串中第一个/的索引
     */
    private int withoutSlashIndex(String str) {
        if (StringUtils.isBlank(str)) {
            return -1;
        }
        return str.indexOf('/');
    }


    /**
     * 贷后的录音下载
     *
     * @param aiCallRecord 外呼记录
     */
    public void dhUpLoadSoundRecord(AiCallRecord aiCallRecord) {
        try {
            String recordLocalUrl = this.downLoadSoundToOss(aiCallRecord.getCallSerial(), aiCallRecord.getChannelCode(), aiCallRecord.getRecordUrl(), "aiCall");
            if (StringUtils.isNotEmpty(recordLocalUrl)) {
                AiCallRecord updateRecord = new AiCallRecord();
                updateRecord.setId(aiCallRecord.getId());
                updateRecord.setRecordLocalUrl(recordLocalUrl);
                aiCallRecordMapper.updateByPrimaryKey(updateRecord);
                //上线默认为true 如有问题则关闭开关
                if (Boolean.TRUE.equals(switchConfigs.getAiRecordSwitch())) {
                    //发送录音到录音库
                    aiCallRecord.setRecordLocalUrl(recordLocalUrl);
                    sendRecordMsg(aiCallRecord);
                }
            }
        } catch (Exception e) {
            log.error("AI外呼，上传录音文件到oss服务异常 bizserial:{}", aiCallRecord.getBizSerial(), e);
        }

    }

    public void downLoadSoundRecord(FileMoveReq fileMoveReq, HttpServletResponse response) {
        InputStream inputStream = ossService.downloadFile(bucketName, fileMoveReq.getOssPath());
        try (OutputStream out = response.getOutputStream()) {
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition", "attachment;;filename=" + URLEncoder.encode("soundRecord.wav", "UTF-8"));
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            log.error("download sound record error", e);
            throw new CjjServerException(ErrorResponseConstant.SOUND_RECORD_DOWN_LOAD_EXCEPTION_CODE, ErrorResponseConstant.SOUND_RECORD_DOWN_LOAD_EXCEPTION_MSG);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                }
            }
        }
    }

    public static void main(String[] args) {
        String url = "https://records.icsoc.net/saas_ali/call/87/20220317/2002468/90/20220317113025-6910064707873300480-114027981-0-13818380654-.mp3";
        String domain = "egress_collectioncore_woyangai_record_download";
        System.out.println(replaceDomainAndPort(domain, url));
    }

    /*
     *访问外网网关配置
     */
    public static String replaceDomainAndPort(String domain, String url) {
        String url_bak = "";
        StringBuffer url1 = null;
        if (url.indexOf("//") != -1) {
            String[] splitTemp = url.split("//");
            url_bak = "http:" + "//" + domain;
            if (splitTemp.length >= 1 && splitTemp[1].indexOf("/") != -1) {
                String[] urlTemp2 = splitTemp[1].split("/");
                url1 = new StringBuffer(url_bak);
                if (urlTemp2.length > 1) {
                    for (int i = 1; i < urlTemp2.length; i++) {
                        StringBuffer bf = new StringBuffer();
                        bf.append("/");
                        bf.append(urlTemp2[i]);
                        url1.append(bf);
                    }
                }
            }
        }
        return url1.toString();
    }

    public List<Long> aiCallChatLogList(String bizSerial) {
        Condition<AiCallChatLog> condition = new Condition<>(AiCallChatLog.class);
        condition.and().andEqual(AiCallChatLog::getBizSerial, bizSerial);
        List<AiCallChatLog> chatLogList = aiCallChatLogMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(chatLogList)) {
            return new ArrayList<>();
        }
        return chatLogList.stream().map(AiCallChatLog::getId).collect(Collectors.toList());
    }

    public void saveAiCallChatLog(String bizSerial, List<AiCallChatLog> callChatLogList) {
        distributedLock.lock(DistributedConstants.AI_CALL_RECORD_LOCK + bizSerial);
        try {
            List<Long> ids = aiCallChatLogList(bizSerial);
            if (CollectionUtils.size(ids) > 0) {
                log.info("删除语句表记录bizSerial:{},ids:{}", bizSerial, JSON.toJSONString(ids));
                aiCallChatLogMapper.deleteByPrimaryKeys(ids);
            }
            callChatLogList.forEach(item -> {
                item.setCallSerial(StringUtils.isNotBlank(item.getCallSerial()) ? item.getCallSerial() : bizSerial);
                aiCallChatLogMapper.save(item);
            });
        } finally {
            distributedLock.unlock(DistributedConstants.AI_CALL_RECORD_LOCK + bizSerial);
        }
    }

    /**
     * http://wiki.caijj.net/pages/viewpage.action?pageId=209292653
     *
     * @param aiCallRecord
     */
    public void sendRecordMsg(AiCallRecord aiCallRecord) {
        RecordMainInfoBo recordMainInfoBo = new RecordMainInfoBo();
        recordMainInfoBo.setCallId(aiCallRecord.getCallSerial());
        recordMainInfoBo.setBucketName(bucketName);
        recordMainInfoBo.setOssUrl(aiCallRecord.getRecordLocalUrl());
        recordMainInfoBo.setSource(CycleQualityTypeEnum.AI.name());
        recordMainInfoBo.setJobType(CycleQualityTypeEnum.AI.name());
        recordMainInfoBo.setApplicationName("collectioncore");
        recordMainInfoBo.setCallType("AICALLOUT");
        recordMainInfoBo.setTenant("DH");
        MoreInformationBo moreInformationBo = MoreInformationBo.builder()
                .uid(aiCallRecord.getUid())
                .callTime(aiCallRecord.getCallTime())
                .beginTime(aiCallRecord.getAnswerTime())
                .endTime(aiCallRecord.getHangupTime())
                .userId(aiCallRecord.getChannelCode())
                .staffRealName(aiCallRecord.getChannelName())
                .staffType("AI_ROBOT")
                .dnis(aiCallRecord.getMobile())
                .ani("NULL")
                .talkLengthSecond(durationToSecond(aiCallRecord.getDuration()))
                .build();
        recordMainInfoBo.setMoreInformation(moreInformationBo);
        aiCallProducer.sendAiRecordMsg(recordMainInfoBo);
    }

    public String durationToSecond(String duration) {
        if (StringUtils.isBlank(duration)) {
            return "";
        }
        StringBuilder durationNew = new StringBuilder();
        if ("00:00:00".equals(duration)) {
            return "0";
        }
        String[] split = duration.split(":");
        int hour = Integer.parseInt(split[0]);
        int min = Integer.parseInt(split[1]);
        int sec = Integer.parseInt(split[2]);
        int zong = hour * 3600 + min * 60 + sec;
        durationNew.append(zong);
        return durationNew.toString();
    }

    public void updateAiCallRecord(AiCallRecord callRecord) {
        log.info("ai外呼获取供应商外呼状态callStatus:{}", callRecord.getCallStatus());
        AiCallRecord aiCallRecord = aiCallRecordMapper.findByPrimaryKey(callRecord.getId());
        log.info("外呼流水记录aiCallRecord:{}", JSON.toJSONString(aiCallRecord));
        //外呼状态不为DONE则去更新话术数据
        if (CallStatus.WAITING.name().equals(aiCallRecord.getCallStatus()) || CallStatus.CALLING.name().equals(aiCallRecord.getCallStatus())) {
            log.info("更新话术数据callRecord:{}", JSON.toJSONString(callRecord));
            aiCallRecordMapper.updateByPrimaryKey(callRecord);
        }
    }

    /**
     * 执行bizflow1.5
     *
     * @param systemPlanExecBo aiCallSendContext
     */
    private BizflowResp runBizFlowV2(SystemPlanExecBo systemPlanExecBo, Supplier<AiCallSendContext> aiCallSendContext) {
        try {
            log.info("ObtainSendResultJob systemPlanExecBo:{} aiCallSendContext:{}", JSON.toJSONString(systemPlanExecBo), JSON.toJSONString(aiCallSendContext.get()));
            BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, aiCallSendContext);
            return bizSystemBo.getBizflowResp();
        } catch (Exception e) {
            log.error("bizflow error bizSerial:{}", systemPlanExecBo.getBizSerial(), e);
        }
        return null;
    }

    public ResultDto aiSmsCallBack(List<AiBatchSmsCallbackDetail> smsDetails) {
        if (CollectionUtils.isNotEmpty(smsDetails)) {
            List<AiBatchSmsCallbackDetail> filterList = smsDetails.stream().filter(item -> CollectionUtils.isEmpty(aiSmsCallbackLogBoRepository.loadByCallSerial(item.getCallSerial()))).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(filterList)) {
                List<AiSmsCallbackLog> aiSmsCallbackLogs = aiSmsCallbackLogStructMapper.mapAiSmsCallbackLogs(filterList);
                aiSmsCallbackLogs.forEach(item -> {
                    AiCallRecordPush aiCallRecordPush = aiCallRecordPushRepository.queryRecordByBizSerial(item.getBizSerial());
                    if (Objects.nonNull(aiCallRecordPush)) {
                        item.setUid(aiCallRecordPush.getUid());
                    }
                });
                aiCallRecordService.batchSaveAiSmsCallback(aiSmsCallbackLogs);
                log.info("save ai sms call back success,start send mq to ares,sms nums[{}]", aiSmsCallbackLogs.size());
                aiSmsCallbackLogs.forEach(item -> {
                    aiCallProducer.sendAiCallBckMsg(AiCallBackBo.builder().uid(item.getUid()).callCode(item.getCommunicationResult()).callTime(item.getSendDate()).build());
                });
            }
        }
        return new ResultDto();
    }

}

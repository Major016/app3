package cn.fintecher.fplms.service.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionchannel.dto.req.lostcontactrepair.QueryVirtualNumberReq;
import cn.caijiajia.collectionchannel.dto.resp.lostcontactrepair.QueryVirtualNumberResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import cn.caijiajia.infoconverter.common.req.FakeMobileGenerateReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.bo.CallAssistBo;
import cn.fintecher.fplms.common.bo.CallRecordBo;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.QConstantConfig;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.constant.ConstantParamCode;
import cn.fintecher.fplms.service.constant.RedisKeyConstant;
import cn.fintecher.fplms.service.dto.CallRecordFileDTO;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.job.ForecastDistributeScheduled;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CallRecordListResponse;
import cn.fintecher.fplms.service.model.response.CallRecordResponse;
import cn.fintecher.fplms.service.model.response.LastAgentInfoResponse;
import cn.fintecher.fplms.service.model.response.VirtualCodeResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import cn.fintecher.fplms.service.service.enums.PhoneUserRelationMapEnum;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.common.constant.AresContstant.CALL_ASSIST_SELF_PHONE_FLAG;
import static cn.fintecher.fplms.common.constant.ErrorResponseConstant.*;
import static cn.fintecher.fplms.common.enums.OutboundSceneEnum.*;


/**
 * The type Plc call record server.
 *
 * @Author tzl
 * @Date 2021 /6/5 15:31
 * @Desc
 */
@Service
public class PlcCallRecordServer {

    private static final long LOST_CONTACT_VIRTUAL_MAPPING_TTL_HOURS = 2L;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private PlcCallRecordHistoryReposittory plcCallRecordHistoryReposittory;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private PlcCaseDaycallRepository plcCaseDaycallRepository;

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private PlcCallNoAnswerRecordRepository plcCallNoAnswerRecordRepository;

    @Autowired
    private LoanInfoRepository loanInfoRepository;

    @Autowired
    private PlcCallRecordExtRepository plcCallRecordExtRepository;

    @Value("${shuhe.xuzhao}")
    private String xuzhuanhao;

    @Autowired
    private OssService ossService;

    @Value("${ares.collection.record.file.bucketName}")
    private String bucketName;

    @Value("${ares.oss.bucketName}")
    private String workPhoneBucketName;

    @Autowired
    private Configs configs;

    @Autowired
    private CallRecordService callRecordService;

    @Autowired
    private PlcMultiCallStatusRepository plcMultiCallStatusRepository;

    @Autowired
    private ForecastDistributeScheduled forecastDistributeScheduled;

    @Autowired
    private PlcCallNoAnswerService plcCallNoAnswerService;

    @Autowired
    private CallAssistService callAssistService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private PhoneCircuitService phoneCircuitService;

    @Resource(name = "phoneCircuitCountTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;
    @Autowired
    private InfoconverterFeignClient infoconverterFeignClient;

    @Autowired
    private PlcRedAlertService plcRedAlertService;

    private static final Logger logger = LoggerFactory.getLogger(PlcCallRecordServer.class);
    @Autowired
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PlcAICallRecordRepository plcAICallRecordRepository;

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private ManualAllotForMajorService manualAllotForMajorService;

    @Autowired
    private MonthAllocatedRecRepository monthAllocatedRecRepository;
    @Autowired
    private MonthAllotRecordService monthAllotRecordService;

    @Autowired
    private PlcCallRecordExtendService plcCallRecordExtendService;
    @Resource
    private ConstantConfigService constantConfigService;
    @Resource
    private CaseInfoSaveService caseInfoSaveService;
    @Autowired
    private CaseFollowupRecordService caseFollowupRecordService;

    @Autowired
    private CollectionChannelFeignClient collectionChannelFeignClient;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private PlcLostContactVirtualIdRepository plcLostContactVirtualIdRepository;

    @Autowired
    private PlcLostContactDetailRepository plcLostContactDetailRepository;

    /**
     * 控制拨号次数
     *
     * @param addCallRecordReq the add call record req
     * @param userModel        the user model
     * @return the call record response
     */
    public CallRecordResponse saveCallRecordNumber(AddCallRecordRequest addCallRecordReq, UserModel userModel) {
        CallRecordResponse callRecordResp = new CallRecordResponse();
        String callId = ShortUUID.generateCallId();
        addCallRecordReq.setCallId(callId);
        callRecordResp.setCallId(callId);
        String contValue = null;
        if(addCallRecordReq.getContId()==0&&StringUtils.isBlank(addCallRecordReq.getBizScenes())){
            addCallRecordReq.setBizScenes("FREE_TEL");
        }
        if (addCallRecordReq.getContId() == 0) {
            contValue = addCallRecordReq.getContPhone();
            addCallRecordReq.setSocialRelation("isNotSelf");
        } else if ("SLFZ".equals(addCallRecordReq.getBizScenes())) {
            addCallRecordReq.setContId(-1);
            contValue = addCallRecordReq.getContPhone();
        } else {
            contValue = personalContactRepository.findById(addCallRecordReq.getContId()).get().getContValue();
            callRecordResp.setContId(addCallRecordReq.getContId());
        }

        String contPhone = addCallRecordReq.getContPhone();
        if (StringUtils.isNotBlank(contPhone) &&
                ((contPhone.startsWith("0") && contPhone.endsWith("114")) || contPhone.equals("12580"))) {
            return callRecordResp;
        }
        // 外呼频次控制
        callOutFrequencyControl(addCallRecordReq, callRecordResp, contValue, userModel.getUserName(),userModel.getSelectTenantCode());
        //设置caseNumber
        callRecordResp.setCaseNumber(addCallRecordReq.getCaseNumber());
        return callRecordResp;
    }


    /**
     * 外呼次数控制新逻辑
     *
     * @param addCallRecordReq
     * @param callRecordResp
     * @param phone
     * @param operator
     * @author xiongzixuan
     */
    private void callOutFrequencyControl(AddCallRecordRequest addCallRecordReq, CallRecordResponse callRecordResp, String phone, String operator,String tenantCode) {
        List<CallAssistBo> callAssistBos = buildCallAssistBos(addCallRecordReq, phone, operator);
        try{
            callAssistBos = callAssistService.callOutFrequencyControl(callAssistBos,addCallRecordReq.getTelService());
        }catch (Exception e){
            if(addCallRecordReq.getCircuit()==3||addCallRecordReq.getCircuit()==2||BizScenesEnum.CALL_BACK.name().equals(addCallRecordReq.getBizScenes())||CircuitTypeEnum.ADJUST.getCode().equals(addCallRecordReq.getCircuitType())
                    || Tenant.isMediationTenant(tenantCode)) {
                throw e;
            }
            //兜底+开关
            if(switchConfigs.getAresCcallassistBound().intValue()==0){
                logger.info("callOutFrequencyControl 兜底逻辑");
                callAssistBos.stream().forEach(this::callOutFrequencyControlV1);
            }else{
                throw e;
            }
        }

        if (callAssistBos.get(0).getIsAllowCall() == null || !callAssistBos.get(0).getIsAllowCall()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, callAssistBos.get(0).getIsAllowCall() == null ? CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG : callAssistBos.get(0).getRefuseMsg());
        }

        // Step 15-22: 失联修复场景 - 查询虚拟号
        if (BizScenesEnum.SLFZ.name().equals(addCallRecordReq.getBizScenes())) {
            // SLFZ: Lost contact repair - query virtual number from Pinan Gateway
            handleLostContactRepairVirtualNumber(addCallRecordReq, callRecordResp, callAssistBos, tenantCode, phone);
            // Add flash SMS setup for SLFZ scenario
            callRecordResp.setIsNeedSendFlashLetter(CommonFlag.NO.name());
        } else if(StringUtils.isNotBlank(addCallRecordReq.getTelService())&& CallServiceType.DUYAN.getCode().equals(addCallRecordReq.getTelService())){
            // DUYAN: Simple virtual code, no flash SMS
            String fakeMobile = numberVirtualCode(phone);
            callRecordResp.setVirtualCode(fakeMobile);
        } else {
            // Standard: Circuit validation and flash SMS setup
            if (switchConfigs.getCircuitSwitch() == 1 && StringUtils.isBlank(callAssistBos.get(0).getPhoneCircuitPrefix())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, CALL_ASSIST_NOT_EXIST_CIRCUIT_PREFIX_MSG);
            }
            /**
             * 云电话外呼时候，允许外呼，但是没有号码是提示错误
             */
            if(callAssistBos.get(0).getIsAllowCall()&&addCallRecordReq.getCircuit()==3&&StringUtils.isBlank(callAssistBos.get(0).getCallingNumber())){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, CALL_ASSIST_CLOUD_MOBILE_NOT_EXIST_CALL_NUMBER_MSG);
            }
            String fakeMobile = numberVirtualCode(phone);
            String phoneCircuitPrefix = callAssistBos.get(0).getPhoneCircuitPrefix();

            callRecordResp.setVirtualCode(phoneCircuitPrefix + "-" + fakeMobile);
            callRecordResp.setCallingNumber(callAssistBos.get(0).getCallingNumber());
            callRecordResp.setBusinessCode(callAssistBos.get(0).getBusinessCode());
            // 获取闪信模板号
            String flashLetterTemplateNo = constantConfigService.tyrGetFlashLetterTemplateNo(phoneCircuitPrefix);
            // 是否需要发送闪信：YES-是，NO-否
            String isNeedSendFlashLetter = StringUtils.isBlank(flashLetterTemplateNo) ? CommonFlag.NO.name() : CommonFlag.YES.name();
            // 组装闪信字段
            callRecordResp.setIsNeedSendFlashLetter(isNeedSendFlashLetter);
            // 闪信短信模板
            callRecordResp.setFlashLetterTemplateNo(flashLetterTemplateNo);
        }

        // Apply fallback message handling to all scenarios
        if(StringUtils.isNotBlank(callAssistBos.get(0).getFallBackMsg())){
            String msg="话务策略调用失败，将采用兜底的默认进行外呼！";
            if(StringUtils.isNotBlank(callAssistBos.get(0).getBusinessCode())){
                String constantName = constantConfigRepository.findParamNameByParamCodeAndParentParamCode(callAssistBos.get(0).getBusinessCode());
                msg = "话务策略调用失败，将采用兜底的"+constantName+"进行外呼！";
            }
            callRecordResp.setMsg(msg);
        }
    }

    /**
     * Step 15-22: 处理失联修复虚拟号获取
     *
     * 时序图步骤：
     * 15. ares → callStrategy: 调用话务辅助策略
     * 16. callStrategy → ares: 返回是否可拨打、外显号码等
     * 17-22. 向collectionchannel查询虚拟号 (此处处理)
     *       collectionchannel → gw → thirdParty(平安金服) → 返回虚拟号
     *
     * @param addCallRecordReq 外呼请求
     * @param callRecordResp 外呼响应
     * @param callAssistBos 话务辅助结果
     */
    private void handleLostContactRepairVirtualNumber(AddCallRecordRequest addCallRecordReq,
                                                     CallRecordResponse callRecordResp,
                                                     List<CallAssistBo> callAssistBos,
                                                     String tenantCode,
                                                      String phone) {
        try {
            // Step 15-22: 查询虚拟号
            // 入参：虚拟Id（从请求中直接获取）
            //       外显号码(话务辅助策略返回callingNumber)

            String callingNumber = callAssistBos.get(0).getCallingNumber();

            if (StringUtils.isBlank(phone)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "失联修复虚拟Id为空");
            }

            // Build request to query virtual number from Pinan Gateway via collectionchannel
            QueryVirtualNumberReq queryReq = new QueryVirtualNumberReq();
            queryReq.setTenantCode(tenantCode);
            queryReq.setVirtualId(phone);
            queryReq.setShowNumber(callingNumber);

            logger.info("失联修复虚拟号查询请求: virtualId={}, callingNumber={}", phone, callingNumber);

            // Call collectionchannel to get virtual number
            QueryVirtualNumberResp virtualNumberResp = collectionChannelFeignClient.queryVirtualNumber(queryReq);

            if (virtualNumberResp == null || !virtualNumberResp.isSuccess() || StringUtils.isBlank(virtualNumberResp.getVirtualNo())) {
                logger.warn("失联修复绑定号码失败: {}", virtualNumberResp);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,
                    virtualNumberResp != null ? virtualNumberResp.getMsg() :"绑定号码失败");
            }

            // Set response data
            String phoneCircuitPrefix = callAssistBos.get(0).getPhoneCircuitPrefix();
            String virtualNo = virtualNumberResp.getVirtualNo();
            String virtualCode = phoneCircuitPrefix + "-" + virtualNo;
            String transformedCallingNumber = "99" + callingNumber;
            callRecordResp.setVirtualCode(virtualCode);
            callRecordResp.setCallingNumber(transformedCallingNumber);
            callRecordResp.setBusinessCode(callAssistBos.get(0).getBusinessCode());
            cacheLostContactVirtualMappings(phone, virtualCode, virtualNo);

            logger.info("失联修复虚拟号查询成功: virtualNo={}, rawCallingNumber={}, transformedCallingNumber={}",
                virtualNo, callingNumber, transformedCallingNumber);
        } catch (Exception e) {
            logger.error("处理失联修复虚拟号失败", e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取失联修复虚拟号失败: " + e.getMessage());
        }
    }

    private void cacheLostContactVirtualMappings(String virtualId, String virtualCode, String virtualNo) {
        if (StringUtils.isBlank(virtualId) || StringUtils.isBlank(virtualCode)) {
            return;
        }
        stringRedisTemplate.opsForValue().set(
                RedisKeyConstant.LOST_CONTACT_VIRTUAL_CODE_MAPPING + virtualCode,
                virtualId,
                LOST_CONTACT_VIRTUAL_MAPPING_TTL_HOURS,
                TimeUnit.HOURS
        );
        Set<String> virtualNoKeys = new LinkedHashSet<>();
        if (StringUtils.isNotBlank(virtualNo)) {
            virtualNoKeys.add(virtualNo);
        }
        String virtualCodeSuffix = StringUtils.substringAfter(virtualCode, "-");
        if (StringUtils.isNotBlank(virtualCodeSuffix)) {
            virtualNoKeys.add(virtualCodeSuffix);
        }
        for (String virtualNoKey : virtualNoKeys) {
            stringRedisTemplate.opsForValue().set(
                    RedisKeyConstant.LOST_CONTACT_VIRTUAL_NO_MAPPING + virtualNoKey,
                    virtualId,
                    LOST_CONTACT_VIRTUAL_MAPPING_TTL_HOURS,
                    TimeUnit.HOURS
            );
        }
    }

    private String resolveLostContactVirtualId(AddCallRecordRequest request) {
        String mappedVirtualId = getLostContactVirtualIdFromCache(request.getDnis());
        if (StringUtils.isNotBlank(mappedVirtualId)) {
            return mappedVirtualId;
        }
        mappedVirtualId = getLostContactVirtualIdFromCache(request.getContPhone());
        if (StringUtils.isNotBlank(mappedVirtualId)) {
            return mappedVirtualId;
        }
        if (StringUtils.equals(request.getBizScenes(), BizScenesEnum.SLFZ.name())
                || StringUtils.equals(request.getPhoneType(), "失联辅助")
                || Objects.equals(request.getContId(), -1L)) {
            return request.getContPhone();
        }
        return null;
    }

    private String getLostContactVirtualIdFromCache(String phone) {
        if (StringUtils.isBlank(phone)) {
            return null;
        }
        String mapping = stringRedisTemplate.opsForValue().get(RedisKeyConstant.LOST_CONTACT_VIRTUAL_CODE_MAPPING + phone);
        if (StringUtils.isNotBlank(mapping)) {
            return mapping;
        }
        if (StringUtils.contains(phone, "-")) {
            String suffix = StringUtils.substringAfter(phone, "-");
            if (StringUtils.isNotBlank(suffix)) {
                mapping = stringRedisTemplate.opsForValue().get(RedisKeyConstant.LOST_CONTACT_VIRTUAL_NO_MAPPING + suffix);
                if (StringUtils.isNotBlank(mapping)) {
                    return mapping;
                }
            }
        }
        return stringRedisTemplate.opsForValue().get(RedisKeyConstant.LOST_CONTACT_VIRTUAL_NO_MAPPING + phone);
    }

    private boolean isLostContactRepairScene(AddCallRecordRequest request, String lostContactVirtualId) {
        return StringUtils.equals(request.getBizScenes(), BizScenesEnum.SLFZ.name())
                || StringUtils.equals(request.getPhoneType(), "失联辅助")
                || Objects.equals(request.getContId(), -1L)
                || StringUtils.isNotBlank(lostContactVirtualId);
    }

    /**
     * 构建呼叫辅助对象
     *
     * @param addCallRecordReq
     * @param phone
     * @param operator
     * @return
     */
    private List<CallAssistBo> buildCallAssistBos(AddCallRecordRequest addCallRecordReq, String phone, String operator) {
        List<CallAssistBo> callAssistBos = Lists.newArrayList();
        CallAssistBo callAssistBo = CallAssistBo.builder()
                .bizSerial(addCallRecordReq.getCallId())
                .phone(phone)
                .operator(operator)
                .outBoundScenes(getCircuitName(addCallRecordReq.getCircuit()))
                .caseNumber(addCallRecordReq.getCaseNumber())
                .bizScenes(StringUtils.isNotBlank(addCallRecordReq.getBizScenes()) ? addCallRecordReq.getBizScenes() : BizScenesEnum.TEL.name())
                .contId(addCallRecordReq.getContId())
                .inboundCallId(addCallRecordReq.getInboundCallId())
                .circuitType(addCallRecordReq.getCircuitType())
                .build();
        callAssistBos.add(callAssistBo);
        return callAssistBos;
    }


    /**
     * 根据电路的标识符获取电路的名称
     *
     * @param circuit 电路的标识符，用于区分不同的电路
     * @return 返回对应标识符的电路名称如果标识符无效或找不到对应的电路名称 ，则返回空字符串
     */
    public String getCircuitName(int circuit){
        if(circuit==2){
            return DIAL_TWO.name();
        }else if(circuit==3){
            return DIAL_SIM.name();
        }else{
            return DIAL_ONE.name();
        }
    }

    /**
     * 外呼次数控制老逻辑
     *
     * @param callAssistBo the call assist bo
     * @author zhiwang
     */
    public void callOutFrequencyControlV1(CallAssistBo callAssistBo) {
        //判断红警名单
        boolean exists = plcRedAlertService.redAlertExists(callAssistBo.getPhone());
        if(exists){
            callAssistBo.setIsAllowCall(false);
            callAssistBo.setRefuseMsg("在红警名单中，不能拨打");
            return;
        }
        //判断停催
        //案件停催
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(callAssistBo.getCaseNumber());
        Date stopCaseByUid = caseInfoRepository.findStopCaseByUid(caseInfo.getUid());
        if (stopCaseByUid != null) {
            callAssistBo.setIsAllowCall(false);
            callAssistBo.setRefuseMsg("案件停催，不能拨打");
            return;
        }
        //号码停催
        PersonalContact phoneStopCaseByInfo = personalContactRepository.findPhoneStopCaseByInfo(caseInfo.getUid(), callAssistBo.getPhone());
        if (phoneStopCaseByInfo != null && phoneStopCaseByInfo.getPausePhoneDueDate() != null) {
            callAssistBo.setIsAllowCall(false);
            callAssistBo.setRefuseMsg("号码停催，不能拨打");
            return;
        }
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(QPlcCaseDaycall.plcCaseDaycall.caseNumber.eq(callAssistBo.getCaseNumber()))
                .and(QPlcCaseDaycall.plcCaseDaycall.todayDate.eq(DateUtils.convert2Str(new Date())))
                .and(QPlcCaseDaycall.plcCaseDaycall.phone.eq(callAssistBo.getPhone()));
        // 今日已拨次数
        List<PlcCaseDaycall> daycallOptional = IterableUtils.toList(plcCaseDaycallRepository.findAll(builder));
        long todayDial = CollectionUtils.isNotEmpty(daycallOptional) ? daycallOptional.get(0).getTodayDial() : 0;
        // 查询常量配置
        String outboundNum = constantConfigRepository.findByParamCode("outboundFrequencyContact");
        logger.info("callOutFrequencyControlV1-{}",callAssistBo.getContId());
        boolean isSelf = false;
        if(callAssistBo.getContId()!=null){
            Optional<PersonalContact> personalOpt = personalContactRepository.findById(callAssistBo.getContId());
            if(personalOpt.isPresent()){
                if(CALL_ASSIST_SELF_PHONE_FLAG.equals(personalOpt.get().getContactRelation())){
                    isSelf=true;
                }
                //非本人
                if(PhoneUserRelationMapEnum.USER_SELF.getAresValue().equals(personalOpt.get().getSocialRelation())){
                    String outboundFrequency = constantConfigRepository.findByParamCode("outboundFrequencySelf");
                    if(StringUtils.isNotBlank(outboundFrequency)){
                        outboundNum=outboundFrequency;
                    }
                }
            }
        }
        if(!isSelf){
            callAssistBo.setIsAllowCall(false);
            callAssistBo.setRefuseMsg("话务策略执行失败，不能拨打");
            return;
        }
        // 最大拨打次数
        long maxCount=Long.parseLong(outboundNum);
        if (todayDial >= maxCount) {
            callAssistBo.setIsAllowCall(false);
            callAssistBo.setRefuseMsg("此号码今日剩余可拨打次数为0");
            return;
        }
        String prefix=constantConfigRepository.findByParamCode("rule01");//"7453";常量中获取
        String businessCode=constantConfigRepository.findParamNameByParamCodeAndParentParamValue("doudi");//"29";常量获取
        callAssistBo.setIsAllowCall(true);
        callAssistBo.setPhoneCircuitPrefix(prefix);
        callAssistBo.setBusinessCode(businessCode);
        //设置默认呼叫号码
        callAssistBo.setCallingNumber(configs.getDefaultCallingNumber());
        callAssistBo.setFallBackMsg("兜底策略");
    }


    /**
     * 新增电话流水CallRecordResponse
     *
     * @param request   the request
     * @param userModel the user model
     */
    public void saveCallRecord(AddCallRecordRequest request, UserModel userModel) {
        try {
            if(StringUtils.isBlank(request.getTelService())){
                request.setTelService(CallServiceType.GENESYS.getCode());
            }
            if (null != request.getConnId()) {
                boolean exists1 = plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.connId.eq(request.getConnId()));
                if (exists1) {
                    logger.info("重复调用新增电话流水:{}", request);
                    return;
                }
            }
            String lostContactVirtualId = resolveLostContactVirtualId(request);
            if (StringUtils.isNotBlank(lostContactVirtualId)) {
                request.setBizScenes(BizScenesEnum.SLFZ.name());
                request.setContPhone(lostContactVirtualId);
            }
            // SLFZ must be handled before callTypeSwitch, otherwise the dedicated lost-contact path is skipped.
            if (isLostContactRepairScene(request, lostContactVirtualId)) {
                if (Objects.isNull(request.getCallId()) || "".equals(request.getCallId())) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼出流水号为空，请重新拨打");
                }
                boolean exists = plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.callId.eq(request.getCallId()));
                if (exists) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼出流水号为重复，请重新拨打");
                }

                Date now = new Date();
                // For SLFZ scene, use the resolved virtualId directly
                lostContactVirtualId = StringUtils.defaultIfBlank(lostContactVirtualId, request.getContPhone());
                if (StringUtils.isBlank(lostContactVirtualId)) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "失联辅助虚拟Id为空，请重新拨打");
                }
                request.setContPhone(lostContactVirtualId);

                PlcCallRecord plcCallRecord = new PlcCallRecord();
                //uuid
                plcCallRecord.setCallId(request.getCallId());
                //客户号
                plcCallRecord.setCaseNumber(request.getCaseNumber());
                //联系人id: -1 for lost contact
                plcCallRecord.setContId(-1L);
                // SLFZ uses request fields because there is no real personal-contact row for contId=-1.
                plcCallRecord.setContName(request.getContName());
                plcCallRecord.setSocialRelations(request.getSocialRelation());
                //联系人类型: 失联辅助
                plcCallRecord.setPhoneType("失联辅助");
                //被叫号码: dnis = virtual number (虚拟号)
                plcCallRecord.setDnis(lostContactVirtualId);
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
                //通话类型
                plcCallRecord.setCallType("3");
                //话务供应商
                plcCallRecord.setTelService(request.getTelService());
                //电话号码: virtual number
                plcCallRecord.setPhone(lostContactVirtualId);
                //线路信息
                plcCallRecord.setConnId(request.getConnId());
                plcCallRecord.setCreatedAt(now);
                plcCallRecord.setUpdatedAt(now);

                //新增电话流水
                plcCallRecordReposittory.save(plcCallRecord);

                //当日拨打次数记录表
                DateFormat format = new SimpleDateFormat("yyyyMMdd");
                String todayData = format.format(now);
                BooleanBuilder builder = new BooleanBuilder();
                QPlcCaseDaycall qPlcCaseDaycall = QPlcCaseDaycall.plcCaseDaycall;
                builder.and(qPlcCaseDaycall.phone.eq(lostContactVirtualId));
                builder.and(qPlcCaseDaycall.caseNumber.eq(request.getCaseNumber()));
                builder.and(qPlcCaseDaycall.todayDate.eq(todayData));
                List<PlcCaseDaycall> daycalls = IterableUtils.toList(plcCaseDaycallRepository.findAll(builder));
                if (CollectionUtils.isNotEmpty(daycalls)) {
                    PlcCaseDaycall plcCaseDaycall = daycalls.get(0);
                    plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial() + 1);
                    plcCaseDaycall.setUpdatedAt(now);
                    plcCaseDaycallRepository.save(plcCaseDaycall);
                } else {
                    PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
                    plcCaseDaycall.setCaseNumber(request.getCaseNumber());
                    plcCaseDaycall.setPhone(lostContactVirtualId);
                    plcCaseDaycall.setTodayDial(1);
                    plcCaseDaycall.setTodayAccepted(0);
                    plcCaseDaycall.setTodayDate(todayData);
                    plcCaseDaycall.setCreatedAt(now);
                    plcCaseDaycall.setUpdatedAt(now);
                    plcCaseDaycallRepository.save(plcCaseDaycall);
                }

                //记录为总结催记
                caseFollowupRecordService.wzjFollowup(plcCallRecord);

                //更新最近联系日期 - plc_lost_contact_virtual_id.lately_contact_time
                // For SLFZ, use dnis (virtual number) directly to find and update PlcLostContactVirtualId
                Optional<PlcLostContactVirtualId> virtualIdOpt = plcLostContactVirtualIdRepository.findByVirtualId(lostContactVirtualId);
                if (virtualIdOpt.isPresent()) {
                    PlcLostContactVirtualId virtualId = virtualIdOpt.get();
                    virtualId.setLatelyContactTime(now);
                    plcLostContactVirtualIdRepository.save(virtualId);
                }

                return;
            }
            if (StringUtils.equalsAny(request.getCallType(), configs.getCallTypeSwitch().toArray(new String[configs.getCallTypeSwitch().size()]))) {
                logger.info("新增电话流水v2,callType:{}", request.getCallType());
                callRecordService.saveCallRecord(request, userModel);
                return;
            }
            //2呼入 9预测外呼,11 AI转人工
            if (StringUtils.equalsAny(request.getCallType(), "2","11", "9")) {

                PlcCallRecord plcCallRecord = new PlcCallRecord();
                //uuid
                if(CallServiceType.HECC.getCode().equals(request.getTelService())){
                    plcCallRecord.setCallId(request.getCallId());
                }else{
                    plcCallRecord.setCallId(ShortUUID.generateCallId());
                }

                boolean exists = plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.callId.eq(plcCallRecord.getCallId()));
                if (exists) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼入流水号为重复，请重新拨打");
                }
                //客户号
                plcCallRecord.setCaseNumber(request.getCaseNumber());
                //联系人id
                plcCallRecord.setContId(request.getContId());
                String vphone=request.getContPhone();

                String s = virtualCodeNumber(vphone);

                if(StringUtils.isNotBlank(s)&&s.length()>11){
                    s=s.substring(4);
                }

                //被叫号码
                plcCallRecord.setDnis(s);
                // 呼入场景存主叫号码
                if (Objects.equals(request.getCallType(), "2")|| Objects.equals(request.getCallType(), "11")) {
                    plcCallRecord.setAni(s);
                    if(StringUtils.isNotBlank(request.getDnis())){
                        plcCallRecord.setDnis(request.getDnis());
                    }
                }
                Optional<PersonalContact> byId = personalContactRepository.findById(request.getContId());
                if (byId.isPresent()) {
                    //联系人数据
                    PersonalContact personalContact = byId.get();
                    if ("9".equals(request.getCallType())) {
                        plcCallRecord.setDnis(personalContact.getContValue());
                    }
                    // 更新联系人表最近联系时间
                    personalContactRepository.updateLatelyContactTime(personalContact.getId(), new Date());
                    plcCallRecord.setContName(byId.get().getContName());
                    plcCallRecord.setSocialRelations(byId.get().getSocialRelation());
                    //联系人类型
                    plcCallRecord.setPhoneType(byId.get().getContactRelation());

                }
                //人工ai
                plcCallRecord.setCallMode("0");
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
                plcCallRecord.setCreatedAt(new Date());
                plcCallRecord.setUpdatedAt(new Date());
                plcCallRecord.setCallType(request.getCallType());
                //.亿讯connid
                plcCallRecord.setConnId(request.getConnId());
                //操作人id
                plcCallRecord.setOperatorId(userModel.getUserId());
                if ("9".equals(request.getCallType())) {
                    plcCallRecord.setCallType(request.getCallType());
                    //调用轩方法
                    forecastDistributeScheduled.initForecastCampaign(request.getCampaignName());
                }
                plcCallRecord.setTelService(request.getTelService());
                plcCallRecord.setPhone(plcCallRecord.getAni());
                //新增电话流水
                plcCallRecordReposittory.save(plcCallRecord);
                //初始化未接听
                caseFollowupRecordService.wzjFollowup(plcCallRecord);
                //如果ai表中有connid则进行分案
                if(StringUtils.isNotBlank(request.getJtTaskUid())){
                    //分案
                    if(StringUtils.isNotBlank(request.getCaseNumber())){
                        aiDistribute(request.getCaseNumber(),userModel);
                    }
                    Optional<PlcAICallRecord> optional = plcAICallRecordRepository.selectByConnId(plcCallRecord.getConnId());
                    if(!optional.isPresent()){
                        logger.info("ai并发未查到值,connId:{}",plcCallRecord.getConnId());
                        Thread.sleep(1000);
                        optional = plcAICallRecordRepository.selectByConnId(plcCallRecord.getConnId());
                    }
                    if(optional.isPresent()){
                        PlcAICallRecord plcAICallRecord = optional.get();
                        plcAICallRecord.setAnswerStatus("feed");
                        plcAICallRecordRepository.save(plcAICallRecord);
                    }
                }
                return;
            }

            if ("3".equals(request.getCallType())) {
                if (Objects.isNull(request.getCallId()) || "".equals(request.getCallId())) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼出流水号为空，请重新拨打");
                }
                boolean exists = plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.callId.eq(request.getCallId()));
                if (exists) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼出流水号为重复，请重新拨打");
                }
                // 是否为呼入未接听的电话
                if (StringUtils.isNotBlank(request.getInboundCallId())) {
                    Optional<PlcCallNoAnswerRecord> noAnswerRecordOptional = plcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals(request.getInboundCallId());
                    boolean bool = false;
                    if (noAnswerRecordOptional.isPresent()) {
                        PlcCallNoAnswerRecord plcCallNoAnswerRecord = noAnswerRecordOptional.get();
                        if(plcCallNoAnswerRecord.getRecallStatus()==0){
                            bool=true;
                        }
                        if(bool){
                            plcCallNoAnswerRecord.setRecallStatus((byte) 1);
                            Date now = new Date();
                            plcCallNoAnswerRecord.setRecallTime(now);
                            /** plcCallNoAnswerRecord.setCreatedAt(now); */
                            plcCallNoAnswerRecord.setUpdatedAt(now);
                            plcCallNoAnswerRecordRepository.save(plcCallNoAnswerRecord);
                        }

                    }
                    // 未处理进来 更新进线时候电话流水表的处理人
                    PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(request.getInboundCallId());
                    if (Objects.nonNull(plcCallRecord)&&bool) {
                        //操作人id
                        plcCallRecord.setOperatorId(userModel.getUserId());
                        //机构id
                        plcCallRecord.setDeptId(userModel.getDeptId());
                        //机构姓名
                        plcCallRecord.setDeptName(userModel.getDeptName());
                        plcCallRecord.setCreatedAt(new Date());
                        plcCallRecord.setUpdatedAt(new Date());
                        plcCallRecordReposittory.save(plcCallRecord);
                    }
//                    // 修改呼入电话为查出来的号码 **** 重要
                    if (Objects.equals(plcCallRecord.getCallType(), "2") || Objects.equals(plcCallRecord.getCallType(), "6")) {
                        request.setContPhone(plcCallRecord.getAni());
                    } else {
                        request.setContPhone(plcCallRecord.getDnis());
                    }
                    logger.info("callId={}已回拨", request.getInboundCallId());
                }
                if (request.getContId() == 0) {
                    if (StringUtils.isNotBlank(request.getCaseNumber())) {
                        BooleanBuilder builder = new BooleanBuilder();
                        QPlcCaseDaycall qPlcall = QPlcCaseDaycall.plcCaseDaycall;
                        builder.and(qPlcall.caseNumber.eq(request.getCaseNumber()));
                        builder.and(qPlcall.phone.eq(request.getContPhone()));
                        String todayData = formatToday();
                        builder.and(QPlcCaseDaycall.plcCaseDaycall.todayDate.eq(todayData));
                        List<PlcCaseDaycall> one = IterableUtils.toList(plcCaseDaycallRepository.findAll(builder));

                        if (CollectionUtils.isNotEmpty(one)) {
                            //当日拨打次数记录表
                            PlcCaseDaycall plcCaseDaycall = one.get(0);
                            //今日已拨打
                            plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial() + 1);
                            plcCaseDaycall.setUpdatedAt(new Date());
                            plcCaseDaycallRepository.save(plcCaseDaycall);
                        } else {
                            //当日拨打次数记录表
                            PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
                            //客户号
                            plcCaseDaycall.setCaseNumber(request.getCaseNumber());
                            //联系人号码
                            plcCaseDaycall.setPhone(request.getContPhone());
                            //今日已拨打
                            plcCaseDaycall.setTodayDial(1);
                            //今日已接通
                            plcCaseDaycall.setTodayAccepted(0);
                            //当日时间
                            plcCaseDaycall.setTodayDate(todayData);
                            //创建时间
                            plcCaseDaycall.setCreatedAt(new Date());
                            //修改时间
                            plcCaseDaycall.setUpdatedAt(new Date());
                            plcCaseDaycallRepository.save(plcCaseDaycall);
                        }
                    }

                    PlcCallRecord plcCallRecord = new PlcCallRecord();
                    //uuid
                    plcCallRecord.setCallId(request.getCallId());
                    //客户号
                    plcCallRecord.setCaseNumber(request.getCaseNumber());
                    //被叫号码
                    plcCallRecord.setDnis(request.getContPhone());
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
                    plcCallRecord.setCreatedAt(new Date());
                    plcCallRecord.setUpdatedAt(new Date());
                    //.亿讯connid
                    plcCallRecord.setConnId(request.getConnId());
                    //操作人id
                    plcCallRecord.setOperatorId(userModel.getUserId());
                    //呼叫类型7，在没有联系人的情况下存在
                    plcCallRecord.setCallType("7");
                    boolean outbound = StringUtils.equalsAny(request.getCallType(), "3", "7", "8") && StringUtils.isNotBlank(request.getDnis());
                    if (outbound){
                        if(CallServiceType.DUYAN.getCode().equals(request.getTelService())){
                            String phone = virtualCodeNumber(request.getDnis());
                            plcCallRecord.setPhone(phone);
                            plcCallRecord.setDnis(phone);
                        }else{
                            String[] split = request.getDnis().split("-");
                            String phone = virtualCodeNumber(split[1]);
                            request.setDnis(split[0]+phone);
                            plcCallRecord.setPhoneCircuitPrefix(split[0]);
                            plcCallRecord.setPhone(phone);
                            plcCallRecord.setDnis(phone);
                            // 异步往redis写线路使用次数等
                            CallRecordBo callRecordBo = new CallRecordBo();
                            callRecordBo.setCallId(request.getCallId());
                            callRecordBo.setCallType(request.getCallType());
                            callRecordBo.setDnis(request.getDnis());
                            threadPoolTaskExecutor.execute(() -> phoneCircuitService.count(callRecordBo));
                        }

                    }
                    //新增电话流水
                    plcCallRecord.setTelService(request.getTelService());
                    plcCallRecordReposittory.save(plcCallRecord);
                    //添加未总结
                    caseFollowupRecordService.wzjFollowup(plcCallRecord);
                    return;

                }
                //通过contid查询联系人号码
                Optional<PersonalContact> byId = personalContactRepository.findById(request.getContId());
                //联系人数据
                PersonalContact personalContact = byId.get();

                PlcCallRecord plcCallRecord = new PlcCallRecord();
                //uuid
                plcCallRecord.setCallId(request.getCallId());
                //客户号
                plcCallRecord.setCaseNumber(request.getCaseNumber());
                //联系人id
                plcCallRecord.setContId(request.getContId());
                //联系人姓名
                plcCallRecord.setContName(byId.get().getContName());
                //联系人类型
                plcCallRecord.setPhoneType(byId.get().getContactRelation());
                //社会关系
                plcCallRecord.setSocialRelations(byId.get().getSocialRelation());
                //人工ai
                plcCallRecord.setCallMode("0");
                //坐席工号
                plcCallRecord.setAgentId(userModel.getAgentId());
                //坐席分机
                plcCallRecord.setAgentExt(userModel.getAgentExt());
                //操作人id
                plcCallRecord.setOperatorId(userModel.getUserId());
                //机构id
                plcCallRecord.setDeptId(userModel.getDeptId());
                //电话号码
                plcCallRecord.setDnis(personalContact.getContValue());
                //亿讯connid
                plcCallRecord.setConnId(request.getConnId());
                plcCallRecord.setCreatedAt(new Date());
                plcCallRecord.setUpdatedAt(new Date());
                //机构姓名
                plcCallRecord.setDeptName(userModel.getDeptName());
                //呼叫类型
                plcCallRecord.setCallType(request.getCallType());

                Date date = new Date();
                DateFormat format = new SimpleDateFormat("yyyyMMdd");
                String todayData = format.format(date);
                BooleanBuilder builder = new BooleanBuilder();
                QPlcCaseDaycall qPlcCaseDaycall = QPlcCaseDaycall.plcCaseDaycall;
                builder.and(qPlcCaseDaycall.phone.eq(personalContact.getContValue()));
                builder.and(qPlcCaseDaycall.caseNumber.eq(personalContact.getCaseNumber()));
                builder.and(qPlcCaseDaycall.todayDate.eq(todayData));
                List<PlcCaseDaycall> daycall = IterableUtils.toList(plcCaseDaycallRepository.findAll(builder));
                if (CollectionUtils.isNotEmpty(daycall)) {
                    //当日拨打次数记录表
                    PlcCaseDaycall plcCaseDaycall = daycall.get(0);
                    //今日已拨打
                    plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial() + 1);
                    plcCaseDaycall.setUpdatedAt(new Date());
                    plcCaseDaycallRepository.save(plcCaseDaycall);
                } else {
                    //当日拨打次数记录表
                    PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
                    //客户号
                    plcCaseDaycall.setCaseNumber(request.getCaseNumber());
                    //联系人号码
                    plcCaseDaycall.setPhone(personalContact.getContValue());
                    //当天日期
                    plcCaseDaycall.setTodayDate(todayData);
                    //今日已拨打
                    plcCaseDaycall.setTodayDial(1);
                    //今日已接通
                    plcCaseDaycall.setTodayAccepted(0);
                    //创建时间
                    plcCaseDaycall.setCreatedAt(new Date());
                    //修改时间
                    plcCaseDaycall.setUpdatedAt(new Date());
                    plcCaseDaycallRepository.save(plcCaseDaycall);
                }
                //新增电话流水
                boolean outbound = StringUtils.equalsAny(request.getCallType(), "3", "7", "8") && StringUtils.isNotBlank(request.getDnis());
                if (outbound){
                    if(CallServiceType.DUYAN.getCode().equals(request.getTelService())){
                        String phone = virtualCodeNumber(request.getDnis());
                        plcCallRecord.setPhone(phone);
                    }else{
                        String[] split = request.getDnis().split("-");
                        String phone = virtualCodeNumber(split[1]);
                        request.setDnis(split[0]+phone);
                        plcCallRecord.setPhoneCircuitPrefix(split[0]);
                        plcCallRecord.setPhone(phone);
                        // 异步往redis写线路使用次数等
                        CallRecordBo callRecordBo = new CallRecordBo();
                        callRecordBo.setCallId(request.getCallId());
                        callRecordBo.setCallType(request.getCallType());
                        callRecordBo.setDnis(request.getDnis());
                        threadPoolTaskExecutor.execute(() -> phoneCircuitService.count(callRecordBo));
                    }
                }
                plcCallRecord.setTelService(request.getTelService());
                plcCallRecordReposittory.save(plcCallRecord);
                //初始化未总结
                caseFollowupRecordService.wzjFollowup(plcCallRecord);
                //资信号码标签采集   拨号1采集
                if (request.getCircuit() == 1) {
                    dataCollect(plcCallRecord.getDnis(), request.getCallId());
                }
                //更新联系人表最近联系时间
                personalContactRepository.updateLatelyContactTime(personalContact.getId(), new Date());
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("新增电话流水失败,请求参数：{},e={}", request,e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增电话流水失败" + request.toString());
        }
    }

    /**
     * Ai distribute.
     *
     * @param caseNumber the case number
     * @param userModel  the user model
     */
    public void aiDistribute(String caseNumber,UserModel userModel){
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        if (Objects.nonNull(caseInfo)){
            List<CaseInfoRecord> caseInfoRecords = caseInfo.getCaseInfoRecords();
            if (CollectionUtils.isEmpty(caseInfoRecords)) {
                RuleCode ruleCode = ruleCodeRepository.findFirstByRuleCode(caseInfo.getRuleCode());
                if (Objects.equals(ruleCode.getLockEndDate(), LockEndDate.OVERDUE_DAYS)) {
                    if (ruleCode.getExpireDay() < caseInfo.getOverdueDays()) {
                        logger.info("案件：{}，设置逾期天数小于规则码下案件的最大逾期天数，不能进行AI转人工分配", caseInfo.getCaseNumber());
                        return;
                    }
                }
                UserModel operationUser = new UserModel();
                operationUser.setUserId(Constants.SYSTEM_ID);
                operationUser.setUserName(Constants.SYSTEM_STR);
                operationUser.setRealName(Constants.SYSTEM_STR);
                MonthAllocatedRecord monthAllocatedRecord = getMonthAllocatedRecord(caseInfo,
                        userModel, AlgorithmAmountTypeEnum.OVERDUE_AMOUNT);
                manualAllotForMajorService.distributeByCaseInfo(caseInfo, ruleCode,
                        monthAllocatedRecord, userModel,  operationUser, TurnType.AI_TO_MANUAL);
            }else {
                logger.info("案件：{} 已存在经办", caseNumber);
            }
        }else {
            logger.info("案件：{} 未查到", caseNumber);
        }
    }

    /**
     * Get month allocated record month allocated record.
     *
     * @param caseInfo   the case info
     * @param userModel  the user model
     * @param amountType the amount type
     * @return the month allocated record
     */
    MonthAllocatedRecord getMonthAllocatedRecord(CaseInfo caseInfo, UserModel userModel, AlgorithmAmountTypeEnum amountType){
        Integer allocatedYear = Integer.valueOf(DateUtils.convert2Str(new Date(), DateUtils.Y));
        Integer allocatedMonth = Integer.valueOf(DateUtils.convert2Str(new Date(), DateUtils.M));
        MonthAllocatedRecord monthAllocatedRecord =
                monthAllocatedRecRepository.findFirstByUserIdAndAllocatedYearAndAllocatedMonthAndRuleCode(userModel.getUserId(),
                        allocatedYear, allocatedMonth, caseInfo.getRuleCode());
        if (Objects.isNull(monthAllocatedRecord)) {
            monthAllocatedRecord = new MonthAllocatedRecord();
            monthAllocatedRecord.setUserId(userModel.getUserId());
            monthAllocatedRecord.setHandleCode(userModel.getHandCode());
            monthAllocatedRecord.setAllocatedNumber(1);
            monthAllocatedRecord.setAllocatedAmount(monthAllotRecordService.getAmountByRuleCode(amountType.getType(),caseInfo));
        } else {
            monthAllocatedRecord.setAllocatedNumber(Math.addExact(1, monthAllocatedRecord.getAllocatedNumber()));
            monthAllocatedRecord.setAllocatedAmount(monthAllocatedRecord.getAllocatedAmount()
                    .add(monthAllotRecordService.getAmountByRuleCode(amountType.getType(),caseInfo)));
        }
        return monthAllocatedRecord;
    }


    /**
     * 资信号码标签采集
     *
     * @param phone  the phone
     * @param callId the call id
     */
    public void dataCollect(String phone, String callId){
        String numberLabelSwitch = constantConfigRepository.findByParamCode(ConstantParamCode.numberLabelSwitch);
        if (StringUtils.equals(numberLabelSwitch, Constant.ONE)) {
            try {
                String creditToken = configs.getCreditToken();
                Integer cacheDay = configs.getCreditCacheDay();
                CreditDataCollectReq dataCollectReq = new CreditDataCollectReq();
                dataCollectReq.setCreditName(Constant.CL_QUERY_MOBILE_STATUS_BASIC);
                Map<String, Object> param = new HashMap<>();
                param.put("mobile", phone);
                dataCollectReq.setParam(param);
                dataCollectReq.setExternal(true);
                dataCollectReq.setTokenId(creditToken);
                dataCollectReq.setRequestId(callId);
                dataCollectReq.setCacheDay(cacheDay);
                CreditDataCollectResp creditDataCollectResp = creditcoreFeignClient.dataCollect(dataCollectReq);
                if (!(Objects.nonNull(creditDataCollectResp) && Objects.equals(creditDataCollectResp.getCollectStatus(), CreditCollectStatusEnum.SUCCESS))) {
                    logger.warn("资信号码标签采集失败，callid:{}", callId);
                }
            }catch (Exception e){
                logger.error("资信号码标签采集失败:", e);
            }
        }
    }


    /**
     * 亿讯回调返回时间信息
     *
     * @param request the request
     */
    public void callinfo(ModifyCallRecordRequest request) {
        logger.info("亿讯回调信息,{}", request);
        // 呼叫类型为8，表示是一键多呼
        if (StringUtils.isNotBlank(request.getUserData())) {
            logger.info("亿讯一键外呼回调返回：{}", request);
            JSONObject obj = JSONObject.parseObject(request.getUserData());
            String callId = obj.getString("callId");
            request.setCallType(obj.getString("callType"));
            request.setCaseNumber(obj.getString("caseNumber"));
            request.setCallId(callId);
            request.setContId(obj.getLong("contId"));
            request.setBatchRequestId(obj.getString("batchRequestId"));

            String businessCode = null;

            if(StringUtils.isNotBlank(obj.getString(obj.getString("inboundBusinessCode")))){
                businessCode=obj.getString(obj.getString("inboundBusinessCode"));
            }else{
                businessCode=request.getBusinessCode();
            }
            request.setBusinessCode(businessCode);
            logger.info("businessCode:{}",businessCode);
            String lostCall = request.getLostCall();
            callRecordService.completionCallRecord2(request);
            PlcMultiCallStatus plcMultiCallStatus = plcMultiCallStatusRepository.findByCallId(callId);
            if (plcMultiCallStatus != null) {
                if(StringUtils.isNotBlank(businessCode)||StringUtils.isNotBlank(request.getLostCall())){
                    try{
                        PlcCallRecordExt plcCallRecordExt = new PlcCallRecordExt();
                        plcCallRecordExt.setCallId(callId);
                        plcCallRecordExt.setLostCall(lostCall);
                        plcCallRecordExt.setBusinessCode(businessCode);
                        plcCallRecordExtendService.savePlcCallRecordExtend(plcCallRecordExt);

                    }catch (Exception e){
                        logger.warn("plcCallRecordExtendRepository:{}",request,e);
                    }
                }

                if(StringUtils.isNotBlank(lostCall)&&Objects.equals(lostCall,"1")){
                    plcMultiCallStatus.setCallStatus("4");


                }else if(StringUtils.isNotBlank(request.getCallResult())&&Objects.equals("0",request.getCallResult())){
                    plcMultiCallStatus.setCallStatus("5");
                    if(StringUtils.isNotBlank(request.getCallDuration())){
                        plcMultiCallStatus.setTalkTime(Long.parseLong(request.getCallDuration()));
                    }
                }else if(StringUtils.isNotBlank(request.getCallResult())&&!Objects.equals("0",request.getCallResult())){
                    plcMultiCallStatus.setCallStatus("3");
                }
                plcMultiCallStatus.setUpdatedAt(new Date());
                plcMultiCallStatusRepository.save(plcMultiCallStatus);
                //return;
            }
        }


        PlcCallRecord plcCallRecord = null;
        if (Objects.nonNull(request.getConnId())) {
            plcCallRecord = plcCallRecordReposittory.findByConnId(request.getConnId());
            if (null == plcCallRecord) {
                plcCallRecord = plcCallRecordReposittory.findByCallId(request.getCallId());
            }
        } else {
            plcCallRecord = plcCallRecordReposittory.findByCallId(request.getCallId());
        }
        //过滤SSG_GTRUNK
        if("SSG_GTRUNK".equals(request.getAni())&&plcCallRecord!=null){
            return;
        }
        //如果connid补偿，重新设值
        if (null != plcCallRecord && null != plcCallRecord.getCallId()) {
            request.setCallId(plcCallRecord.getCallId());
        }
        //呼叫类型7是联系人不存在情况,9预测外呼
        if (null != plcCallRecord && StringUtils.equalsAny(plcCallRecord.getCallType(), "7", "9")) {
            request.setCallType(plcCallRecord.getCallType());
        }
        //会有4的情况-双步转接的calltype
        if (null != plcCallRecord && StringUtils.equalsAny(plcCallRecord.getCallType(), "2","11","6","20")) {
            request.setCallType(plcCallRecord.getCallType());
        }
        //calltype=6
//        if (StringUtils.equalsAny(request.getCallType(), configs.getCallTypeSwitch().toArray(new String[configs.getCallTypeSwitch().size()]))) {
//            logger.info("补全电话流水号v2,callType:{}", request.getCallType());
//            callRecordService.completionCallRecord(request);
//            return;
//        }

        saveCallRecord(request, plcCallRecord);
    }

    private void saveCallRecord(ModifyCallRecordRequest request, PlcCallRecord plcCallRecord) {
        Date date = new Date();
        if (null != plcCallRecord) {
            if (null != plcCallRecord.getCallUuid() && !"".equals(plcCallRecord.getCallUuid())) {
                logger.info("重复回调callid,{}", request.getCallId());
                return;
            }

            // 呼叫类型
            plcCallRecord.setCallType(request.getCallType());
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
            if (null == request.getContId() && null != plcCallRecord.getContId()) {
                request.setContId(plcCallRecord.getContId());
            }
            // CallDuration 通话时长
            if (Objects.nonNull(request.getCallDuration())
                    && Integer.parseInt(request.getCallDuration()) > 0
                    && Objects.nonNull(request.getContId())
                    && null != plcCallRecord.getContId()
                    && plcCallRecord.getContId() != 0
                    && request.getContId() != 0) {
                Optional<PersonalContact> byId = personalContactRepository.findById(request.getContId());
                if (byId.isPresent()) {
                    PersonalContact personalContact = byId.get();
                    if(!Arrays.asList("2","11","6","20").contains(request.getCallType())){
                        PlcCaseDaycall plcCaseDaycall = queryTodayCall(personalContact);
                        if (null != plcCaseDaycall) {
                            if (Integer.parseInt(request.getCallDuration()) > 0) {
                                //今日已接通
                                plcCaseDaycall.setTodayAccepted(plcCaseDaycall.getTodayAccepted() + 1);
                            }
                            //今日已拨打
                            /** plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial() + 1); */
                        } else {
                            plcCaseDaycall = new PlcCaseDaycall();
                            //客户号
                            plcCaseDaycall.setCaseNumber(personalContact.getCaseNumber());
                            //联系人号码
                            plcCaseDaycall.setPhone(personalContact.getContValue());
                            //当天日期
                            plcCaseDaycall.setTodayDate(formatToday());
                            //今日已拨打
                            plcCaseDaycall.setTodayDial(1);
                            //今日已接通
                            plcCaseDaycall.setTodayAccepted(0);
                            //创建时间
                            plcCaseDaycall.setCreatedAt(new Date());
                        }
                        plcCaseDaycall.setUpdatedAt(new Date());
                        plcCaseDaycallRepository.save(plcCaseDaycall);
                    }

                    //更新联系表的接通时间
                    personalContactRepository.updateLatelyAnswerTime(personalContact.getId(), request.getCallAnswerTime());
                }
            }
            //通过联系人id查询
            Optional<PersonalContact> byId = personalContactRepository.findById(request.getContId() == null ? 0 : request.getContId());
            PersonalContact personalContact = new PersonalContact();
            boolean isPersonal = false;
            if (byId.isPresent()) {
                personalContact = byId.get();
                isPersonal = true;
            }
            if (!"0".equals(request.getCallResult())&&!"20".equals(request.getCallType())) {
                CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
                String phoneCode=null;
                if (!StringUtils.equalsAny(request.getCallType(), "2","11", "6")||StringUtils.isBlank(request.getCallResult())) {
                    phoneCode= callRecordService.getPhoneCodeByCallResult(request.getCallResult());
                }

                caseFollowupRecord.setPhoneCode(phoneCode);
                // 当有联系人的时候，更新
                if (personalContact.getId() != null) {
                    personalContactRepository.updatePhoneCode(personalContact.getId(), phoneCode);
                }

                caseFollowupRecord.setOperatorId(0L);
                BooleanBuilder cabulid = new BooleanBuilder();
                cabulid.and(QPlcCallRecord.plcCallRecord.callId.eq(request.getCallId()));
                BooleanBuilder callBuilder = new BooleanBuilder();
                callBuilder.and(QPlcCallRecord.plcCallRecord.callId.eq(request.getCallId()));
                Optional<PlcCallRecord> one = plcCallRecordReposittory.findOne(callBuilder);
                if (one.isPresent()) {
                    if (request.getContId() == null) {
                        //联系电话
                        caseFollowupRecord.setTargetPhone(one.get().getDnis());
                        //操作人id
                        /** caseFollowupRecord.setOperatorId(one.get().getOperatorId()); */
                    } else {
                        if (isPersonal) {
                            //社会关系
                            caseFollowupRecord.setRelationShip(personalContact.getSocialRelation());
                            //联系人姓名
                            caseFollowupRecord.setContName(personalContact.getContName());
                            //联系电话
                            caseFollowupRecord.setTargetPhone(personalContact.getContValue());
                            //更新联系人信息
                            personalContactRepository.updateLatelyContactTime(personalContact.getId(), new Date());
                            //更新客户信息表催记字段
                            caseInfoRepository.updateFollowupInfo(one.get().getCaseNumber(), date, phoneCode, FollowupStatus.YES.name());
                        }
                        //操作人id
                        /** caseFollowupRecord.setOperatorId(one.get().getOperatorId());*/
                        caseFollowupRecord.setCallType(1);
                    }
                    //客户号
                    caseFollowupRecord.setCaseNumber(one.get().getCaseNumber());
                    //操作人id
                    /** caseFollowupRecord.setOperatorId(one.get().getOperatorId());*/

                    // Step 7 & 8: SLFZ - Update PlcLostContactVirtualId with phone code
                    if ("失联辅助".equals(one.get().getPhoneType())) {
                        String virtualNumber = one.get().getDnis();
                        Optional<PlcLostContactVirtualId> virtualIdOpt = plcLostContactVirtualIdRepository.findByVirtualId(virtualNumber);
                        if (virtualIdOpt.isPresent()) {
                            PlcLostContactVirtualId virtualId = virtualIdOpt.get();
                            virtualId.setLatelyPhoneCode(phoneCode);
                            plcLostContactVirtualIdRepository.save(virtualId);
                        }
                    }
                }
                //电话流水id
                caseFollowupRecord.setCallId(request.getCallId());
                caseFollowupRecord.setCallType(0);
                //创建时间
                caseFollowupRecord.setCreatedAt(plcCallRecord.getCallTime());
                //修改时间
                caseFollowupRecord.setUpdatedAt(date);
                caseFollowupRecord.setOperatorRealName(Constants.SYSTEM_STR);
                caseFollowupRecord.setOperatorTime(date);
                CaseFollowupRecord updateCaseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
                if(updateCaseFollowupRecord!=null){
                    updateCaseFollowupRecord.setPhoneCode(callRecordService.getPhoneCodeByCallResult(request.getCallResult()));
                    updateCaseFollowupRecord.setOperatorId(0l);
                    updateCaseFollowupRecord.setOperatorRealName("system");
                    caseFollowupRecordRepository.save(updateCaseFollowupRecord);
                }
                logger.info("自动总结成功{}", caseFollowupRecord);
            }
            //亿讯uuid
            plcCallRecord.setCallUuid(request.getCallUUID());
            //亿讯通话id
            plcCallRecord.setConnId(request.getConnId());
            if (null == request.getCallResult()) {
                plcCallRecord.setRingingResult("-2");
            } else if ("".equals(request.getCallResult())) {
                plcCallRecord.setRingingResult("-1");
            } else {
                plcCallRecord.setRingingResult(request.getCallResult());
            }
            //外呼结果(0:接通 1：振铃未接 2、关机等)
            /** plcCallRecord.setRingingResult("".equals(request.getCallResult())?"-1":request.getCallResult()); */
            plcCallRecord.setUpdatedAt(new Date());
            boolean outbound = StringUtils.equalsAny(request.getCallType(), "3", "7", "8") && StringUtils.isNotBlank(request.getDnis());
            plcCallRecord.setPhoneCircuitPrefix(outbound ? request.getDnis().substring(0, 4) : null);
            plcCallRecord.setPhone(outbound ? StringUtils.substringAfter(request.getDnis(), plcCallRecord.getPhoneCircuitPrefix()) : null);
            plcCallRecordReposittory.save(plcCallRecord);

            // Step 6: SLFZ Callback - Update PlcLostContactVirtualId with answer time
            if ("失联辅助".equals(plcCallRecord.getPhoneType())) {
                // For SLFZ, use dnis (virtual number) directly to find and update PlcLostContactVirtualId
                String virtualNumber = plcCallRecord.getDnis();
                Optional<PlcLostContactVirtualId> virtualIdOpt = plcLostContactVirtualIdRepository.findByVirtualId(virtualNumber);
                if (virtualIdOpt.isPresent()) {
                    PlcLostContactVirtualId virtualId = virtualIdOpt.get();
                    // Update latest answer time if call was answered
                    if (request.getCallAnswerTime() != null) {
                        virtualId.setLatelyAnswerTime(request.getCallAnswerTime());
                    }
                    plcLostContactVirtualIdRepository.save(virtualId);
                }
            }

            // 异步往redis写线路使用次数等
            CallRecordBo callRecordBo = new CallRecordBo();
            BeanUtils.copyProperties(request, callRecordBo);
            threadPoolTaskExecutor.execute(() -> phoneCircuitService.count(callRecordBo));
            logger.info("流水更新成功{}", plcCallRecord);
        }else{
            try{
                if(!configs.getAresPredictCallInfoConfig().equals("open")){
                    return;
                }
                //过滤预测外呼
                if(Arrays.asList(configs.getAresPredictCallInfoAgent().split(",")).contains(request.getAni())){
                    logger.info("callinfo过滤:{}",request);
                    return;
                }
                if(StringUtils.isBlank(request.getCallId())){
                    logger.info("callinfo中callid为空:{}",request);
                    return;
                }
                if(request.getCallId().startsWith("test")){
                    logger.info("callinfo中callid为test:{}",request);
                    return;
                }
                plcCallRecord = new PlcCallRecord();
                plcCallRecord.setCallId(request.getCallId());
                plcCallRecord.setConnId(request.getConnId());
                plcCallRecord.setCallType(request.getCallType());
                plcCallRecord.setCreatedAt(request.getCallDialTime());
                plcCallRecord.setCallTime(request.getCallDialTime());
                plcCallRecord.setAgentExt(request.getAni());

                plcCallRecord.setCaseNumber(request.getCaseNumber());
                plcCallRecord.setContId(request.getContId());
                plcCallRecord.setDnis(StringUtils.substringAfter(request.getDnis(), request.getDnis().substring(0,4)));
                plcCallRecord.setPhone(plcCallRecord.getDnis());
                plcCallRecord.setAni(request.getAni());
                if(request.getContId()!=null){
                    PersonalContact personalContact = personalContactRepository.getOne(request.getContId());
                    if(personalContact!=null){
                        plcCallRecord.setContName(personalContact.getContName());
                        plcCallRecord.setSocialRelations(personalContact.getSocialRelation());
                        plcCallRecord.setPhoneType(personalContact.getContactRelation());
                    }
                }
                //根据坐席来获取操作人
                if("SSG_GTRUNK".equals(request.getAni())){
                    if(StringUtils.isNotEmpty(request.getBatchRequestId())){
                        PlcMultiCallStatus plcMultiCallStatus = plcMultiCallStatusRepository.findByCampaignId(request.getBatchRequestId());
                        if(plcMultiCallStatus!=null){
                            PlcUserAgentRecord plcUserAgentRecord = plcUserAgentRecordRepository.findByUserId(plcMultiCallStatus.getCreatedId());
                            plcCallRecord.setOperatorId(plcMultiCallStatus.getCreatedId());
                            if(plcUserAgentRecord!=null){
                                plcCallRecord.setAgentExt(plcUserAgentRecord.getAgentExt());
                                plcCallRecord.setAgentId(plcUserAgentRecord.getAgentId());
                                plcCallRecord.setOperatorId(plcUserAgentRecord.getUserId());
                            }

                        }
                    }
                }else{
                    PlcUserAgentRecord plcUserAgentRecord = plcUserAgentRecordRepository.findByAgentExt(request.getAni());
                    if(plcUserAgentRecord!=null){
                        plcCallRecord.setAgentExt(plcUserAgentRecord.getAgentExt());
                        plcCallRecord.setAgentId(plcUserAgentRecord.getAgentId());
                        plcCallRecord.setOperatorId(plcUserAgentRecord.getUserId());
                    }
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
                if(StringUtils.isBlank(request.getConnId())||StringUtils.isBlank(plcCallRecord.getAgentId())||
                        StringUtils.isBlank(plcCallRecord.getCallType())||plcCallRecord.getOperatorId()==null){
                    logger.info("callinfo校验为空:{}",plcCallRecord);

                }
                plcCallRecord.setTelService(CallServiceType.GENESYS.getCode());
                plcCallRecordReposittory.save(plcCallRecord);
                //下未总结小结
                CaseFollowupRecord caseFollowupRecord = caseFollowupRecordRepository.queryFollowUpByCallId(plcCallRecord.getCallId());
                if(caseFollowupRecord==null){
                    caseFollowupRecordService.wzjFollowup(plcCallRecord);
                }
                logger.info("callinfo补偿成功:{}", request);
            }catch (Exception e){
                logger.warn("callinfo:error",e);
            }
        }

        //记录呼损和业务场景码
        if(StringUtils.isNotBlank(request.getLostCall())||StringUtils.isNotBlank(request.getBusinessCode())){

            PlcCallRecordExt plcCallRecordExt = new PlcCallRecordExt();
            plcCallRecordExt.setCallId(request.getCallId());
            plcCallRecordExt.setLostCall(request.getLostCall());
            plcCallRecordExt.setBusinessCode(request.getBusinessCode());
            plcCallRecordExtendService.savePlcCallRecordExtend(plcCallRecordExt);
        }


    }

    /**
     * 号码转虚拟码
     *
     * @param phone the phone
     * @return the string
     */
    public String numberVirtualCode(String phone) {
        FakeMobileGenerateReq fakeMobileGenerateReq = new FakeMobileGenerateReq();
        fakeMobileGenerateReq.setRealMobile(phone);
        fakeMobileGenerateReq.setBizType("makeCall");
        return infoconverterFeignClient.generateFakeMobile(fakeMobileGenerateReq);
    }

    /**
     * 虚拟码转号码
     *
     * @param phone the phone
     * @return the string
     */
    public String virtualCodeNumber(String phone) {
        return HttpUtil.doGet(xuzhuanhao + phone);
    }

    /**
     * 线路一
     *
     * @param request the request
     * @return the constant config
     */
    public ConstantConfig seeone(AddCallRecordRequest request) {
        //线路一前缀
        //查询规则码
        BooleanBuilder recodeBuilder = new BooleanBuilder();
        QCaseInfoRecord qCaseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        recodeBuilder.and(qCaseInfoRecord.caseInfo.caseNumber.eq(request.getCaseNumber()));
        Optional<CaseInfoRecord> one = caseInfoRecordRepository.findOne(recodeBuilder);
        if (!one.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "查无规则码");
        }
        CaseInfoRecord caseInfoRecord = one.get();

        //查询常量前缀值
        BooleanBuilder configbuilder = new BooleanBuilder();
        QConstantConfig config = QConstantConfig.constantConfig;
        //父级code
        configbuilder.and(config.parentParamCode.eq(request.getParamCode()));
        configbuilder.and(config.paramValue.eq(caseInfoRecord.getRuleCode()));
        configbuilder.and(config.paramStatus.eq(1));
        //二级code
        Optional<ConstantConfig> config1 = constantConfigRepository.findOne(configbuilder);
        if (!config1.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有配置拨号一下的规则码！");
        }
        ConstantConfig config11 = config1.get();
        BooleanBuilder configbuilder1 = new BooleanBuilder();
        configbuilder1.and(config.parentParamCode.eq(config11.getParamCode()));
        configbuilder1.and(config.paramName.eq("本人".equals(String.valueOf(request.getSocialRelation())) ? "本人" : "非本人"));
        configbuilder1.and(config.paramStatus.eq(1));
        Optional<ConstantConfig> one11 = constantConfigRepository.findOne(configbuilder1);
        ConstantConfig config111 = new ConstantConfig();
        if (one.isPresent()) {
            if (one11.isPresent()) {
                //获取到前缀值paramValue
                config111 = one11.get();
            } else {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有配置拨号一下规则码为" + config11.getParamCode() + "的前缀！");
            }
        }
        return config111;


    }

    /**
     * Seetwo constant config.
     *
     * @param request the request
     * @return the constant config
     */
//线路二
    public ConstantConfig seetwo(AddCallRecordRequest request) {
        //线路二前缀
        BooleanBuilder configbuilder2 = new BooleanBuilder();
        QConstantConfig config2 = QConstantConfig.constantConfig;
        configbuilder2.and(config2.paramCode.eq(request.getParamCode()));
        configbuilder2.and(config2.paramStatus.eq(1));
        Optional<ConstantConfig> one = constantConfigRepository.findOne(configbuilder2);
        ConstantConfig config111 = new ConstantConfig();
        if (one.isPresent()) {
            //获取到前缀值paramValue
            config111 = one.get();
        } else {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有配置拨号二的前缀！");
        }
        return config111;
    }

    /**
     * 获取录音文件
     *
     * @param req      req
     * @param response response
     */
    public void getCallRecordFileToId(IdRequest req, HttpServletResponse response) {
        // 获取录音文件信息
        CallRecordFileDTO callRecordFileDTO = this.getCallRecordFileDTO(req);
        if (callRecordFileDTO == null) {
            logger.info("get callRecordFileDTO null,req:{}", req);
            return;
        }
        String recordFileUrl = callRecordFileDTO.getRecordFileUrl();
        String callType = callRecordFileDTO.getCallType();
        String telService = callRecordFileDTO.getTelService();
        // 下载录音
        if (StringUtils.isNotBlank(recordFileUrl)) {
            logger.debug("流方式下载录音文件地址 :{}", recordFileUrl);
            String ossBucketName=bucketName;
            if("4".equals(callType)||"5".equals(callType)){
                ossBucketName=workPhoneBucketName;
            }else if(CallServiceType.DUYAN.getCode().equals(telService)){
                ossBucketName=configs.getDuyanBucketName();
            }else if(CallServiceType.HECC.getCode().equals(telService)){
                ossBucketName=configs.getHeccBucketName();
            }
            InputStream inputStream = ossService.downloadFile(ossBucketName, recordFileUrl);
            try {
                OutputStream out = response.getOutputStream();
                byte[] bytes = IOUtils.toByteArray(inputStream);
                response.reset();
                response.setContentType("audio/wav; charset=utf-8");
                if("4".equals(callType)||"5".equals(callType)){
                    String suffix = recordFileUrl.substring(recordFileUrl.lastIndexOf(".")+1);
                    response.setContentType("audio/"+suffix+"; charset=utf-8");
                }

                out.write(bytes);
                out.flush();
            } catch (IOException e) {
                logger.error("getCallRecordFileToId error,req:{}", req, e);
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        logger.error("getCallRecordFileToId error,req:{}", req, e);
                    }
                }
            }
        }
    }

    /**
     * 获取CallRecordFileDTO
     *
     * @param req req
     * @return CallRecordFileDTO
     */
    private CallRecordFileDTO getCallRecordFileDTO(IdRequest req) {
        Long id = req.getId();
        // 优先根据Id获取
        if (id != null) {
            CallRecordFileDTO callRecordFileDTO = new CallRecordFileDTO();
            // 优先根据Id查询非归档数据
            Optional<PlcCallRecord> plcCallRecordOptional = plcCallRecordReposittory.findById(id);
            if (plcCallRecordOptional.isPresent()) {
                PlcCallRecord plcCallRecord = plcCallRecordOptional.get();
                // 组装数据
                callRecordFileDTO.setRecordFileUrl(plcCallRecord.getRecordFileUrl());
                callRecordFileDTO.setCallType(plcCallRecord.getCallType());
                callRecordFileDTO.setTelService(plcCallRecord.getTelService());
                return callRecordFileDTO;
            }
            // 其次根据Id查询归档数据
            Optional<PlcCallRecordHistory> plcCallRecordHistoryOptional = plcCallRecordHistoryReposittory.findById(id);
            if (plcCallRecordHistoryOptional.isPresent()) {
                PlcCallRecordHistory plcCallRecordHistory = plcCallRecordHistoryOptional.get();
                // 组装数据
                callRecordFileDTO.setRecordFileUrl(plcCallRecordHistory.getRecordFileUrl());
                callRecordFileDTO.setCallType(plcCallRecordHistory.getCallType());
                callRecordFileDTO.setTelService(plcCallRecordHistory.getTelService());
                return callRecordFileDTO;
            }
        }
        // 其次根据CallId获取
        String callId = req.getCallId();
        if (StringUtils.isBlank(callId)) {
            logger.info("id、callId all null,req:{}", req);
            return null;
        }
        // 优先根据callId查询非归档数据
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(callId);
        CallRecordFileDTO callRecordFileDTO = new CallRecordFileDTO();
        if (plcCallRecord != null) {
            callRecordFileDTO.setRecordFileUrl(plcCallRecord.getRecordFileUrl());
            callRecordFileDTO.setCallType(plcCallRecord.getCallType());
            callRecordFileDTO.setTelService(plcCallRecord.getTelService());
            return callRecordFileDTO;
        }
        // 其次根据callId查询归档数据
        PlcCallRecordHistory plcCallRecordHistory = plcCallRecordHistoryReposittory.findFirstByCallIdOrderByCreatedAtDesc(callId);
        if (plcCallRecordHistory == null) {
            return null;
        }
        // 组装
        callRecordFileDTO.setRecordFileUrl(plcCallRecordHistory.getRecordFileUrl());
        callRecordFileDTO.setCallType(plcCallRecordHistory.getCallType());
        callRecordFileDTO.setTelService(plcCallRecordHistory.getTelService());
        return callRecordFileDTO;
    }

    /**
     * Query deal records page.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the page
     */
    public Page<CallRecordListResponse> queryDealRecords(CallRecordListRequest request, UserModel userModel) {
        Pageable pageable = PageRequest.of(request.getPageNumber().intValue(), request.getPageSize().intValue());
        String queryCaseNumber = null;
        if (StringUtils.isNotBlank(request.getOrderNo())) {
            List<LoanInfo> loanInfoList = loanInfoRepository.findByLoanNo(request.getOrderNo());
            List<String> caseNumberList = loanInfoList.stream().map(LoanInfo::getCaseNumber).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(caseNumberList)) {
                queryCaseNumber =caseNumberList.get(0);
            } else {
                return new PageImpl<>(new ArrayList<>(), pageable, 0L);
            }
        }

        if(ObjectUtil.isEmpty(request.getCallTimeStart())){
            request.setCallTimeStart(DateUtil.format(DateUtil.beginOfDay(new Date()),"yyyy-MM-dd HH:mm:ss"));
        }
        if(ObjectUtil.isEmpty(request.getCallTimeEnd())){
            request.setCallTimeEnd(DateUtil.format(DateUtil.endOfDay(new Date()),"yyyy-MM-dd HH:mm:ss"));
        }
        request.setOperatorId(userModel.getUserId());
        //判断是否精确查caseNumber
        if(StringUtils.isNotBlank(request.getCaseNumber())) {
            //如果根据订单号没查到caseNumber
            if(StringUtils.isBlank(queryCaseNumber)){
                queryCaseNumber=request.getCaseNumber();
            }else{
                //如果传入的caseNumber和订单对应的caseNumber不一致，则返回空
                if(!queryCaseNumber.equals(request.getCaseNumber())){
                    return new PageImpl<>(new ArrayList<>(), pageable, 0L);
                }
            }
        }
        List<String> caseNumberList = new ArrayList<>();
        if(StringUtils.isNotBlank(request.getUid())
                ||StringUtils.isNotBlank(request.getIdNo())
                ||StringUtils.isNotBlank(request.getCustomerName())){
            //先从plc_case_number中查询caseNumber
            logger.info("request:{}",request);
            logger.info("queryCaseNumber:{}",queryCaseNumber);

            List<String> caseNumbers = findCaseNumberByRequest(request.getUid(),request.getCustomerName(),request.getIdNo(),queryCaseNumber);
            if(CollectionUtils.isNotEmpty(caseNumbers)){
                if(StringUtils.isNotBlank(queryCaseNumber)&&!caseNumbers.contains(queryCaseNumber)){
                    return new PageImpl<>(new ArrayList<>(), pageable, 0L);
                }else if(StringUtils.isNotBlank(queryCaseNumber)&&caseNumbers.contains(queryCaseNumber)){
                    caseNumberList.add(queryCaseNumber);
                }else{
                    caseNumberList.addAll(caseNumbers);
                    queryCaseNumber = caseNumberList.get(0);
                }

            }else{
                caseNumberList.add("-1");
                queryCaseNumber = "-1";
            }
        }else{
            if(StringUtils.isNotBlank(queryCaseNumber)){
                caseNumberList.add(queryCaseNumber);
            }
        }
        logger.info("queryCaseNumber:{}",queryCaseNumber);
        logger.info("caseNumberList:{}",caseNumberList);
        if(CollectionUtils.isEmpty(caseNumberList)){
            caseNumberList.add("-1");
        }
        Page<PlcCallNoAnswerRecordExt> pageResult = plcCallRecordExtRepository.selectCallRecordListByPageNew(request,queryCaseNumber,caseNumberList, pageable);
        Page<CallRecordListResponse> result = plcCallNoAnswerService.genCallRecordResponse(pageResult, pageable);
        // 处理dnis手机号脱敏,并给出加密手机串
        this.dealPhoneSecret(result);
        return result;
    }

    /**
     * 根据请求参数查找案件编号。
     *
     * @param uid             用户ID，用于识别发起请求的用户。
     * @param customerName    客户姓名，用于筛选与特定客户相关的案件。
     * @param idNo            身份证号码，可用于进一步筛选特定客户的案件。
     * @param queryCaseNumber 查询的案件编号，可以根据此参数精确查找案件。
     * @return 返回一个字符串列表 ，包含匹配查询条件的案件编号。
     */
    List<String> findCaseNumberByRequest(String uid, String customerName,  String idNo,  String queryCaseNumber){
        BooleanBuilder builder = new BooleanBuilder();
        if(StringUtils.isNotBlank(uid)){
            builder.and(QCaseInfo.caseInfo.uid.eq(uid));
        }
        if(StringUtils.isNotBlank(customerName)){
            builder.and(QCaseInfo.caseInfo.customerName.like(customerName+"%"));
        }
        if(StringUtils.isNotBlank(idNo)){
            builder.and(QCaseInfo.caseInfo.idCard.eq(idNo));
        }
        if(StringUtils.isNotBlank(queryCaseNumber)){
            builder.and(QCaseInfo.caseInfo.caseNumber.eq(queryCaseNumber));
        }
        Pageable pageable = PageRequest.of(0, 100);
        List<String> caseNumbers = new ArrayList<>();
        Page<CaseInfo> caseInfoPage = caseInfoRepository.findAll(builder, pageable);
        if(caseInfoPage.isEmpty()||caseInfoPage.getTotalElements()==0||CollectionUtils.isEmpty(caseInfoPage.getContent())){
            return caseNumbers;
        }
        caseInfoPage.getContent().stream().forEach(caseInfo -> {
            caseNumbers.add(caseInfo.getCaseNumber());
        });
        return caseNumbers;

    }

    private PlcCaseDaycall queryTodayCall(PersonalContact personalContact) {
        String todayData = formatToday();

        BooleanBuilder builder = new BooleanBuilder();
        QPlcCaseDaycall qPlcCaseDaycall = QPlcCaseDaycall.plcCaseDaycall;
        builder.and(qPlcCaseDaycall.phone.eq(personalContact.getContValue()));
        builder.and(qPlcCaseDaycall.caseNumber.eq(personalContact.getCaseNumber()));
        builder.and(qPlcCaseDaycall.todayDate.eq(todayData));
        List<PlcCaseDaycall> all = (List<PlcCaseDaycall>)plcCaseDaycallRepository.findAll(builder,new Sort(Sort.Direction.ASC, "id"));
        if(all.size()==0){
            return null;
        }else{
            return all.get(0);
        }
    }

    private String formatToday() {
        Date date = new Date();
        DateFormat format = new SimpleDateFormat("yyyyMMdd");
        return format.format(date);
    }

    /**
     * Deal phone secret.
     *
     * @param result the result
     */
    public void dealPhoneSecret(Page<CallRecordListResponse> result){
        result.stream().forEach(r -> {
            if(StringUtils.isNotBlank(r.getDnis())){
                String phone = PrivacyUtil.encryptMobile(r.getDnis());
//                String secretPhone = new String(Base64Utils.encode(r.getDnis().getBytes(StandardCharsets.UTF_8)));
//                r.setSecretPhone(secretPhone);
                r.setDnis(phone);
            }
            if(StringUtils.isNotBlank(r.getAni())){
                String phone = PrivacyUtil.encryptMobile(r.getAni());
                r.setAni(phone);
            }
        });
    }

    /**
     * 呼入未接听场景下,客服回呼时候获取虚拟号
     *
     * @param request the request
     * @return virtual code for no answer
     */
    public VirtualCodeResponse getVirtualCodeForNoAnswer(AddCallRecordRequest request) {
        VirtualCodeResponse response = new VirtualCodeResponse();
        String callId = ShortUUID.generateCallId();
        // 根据noAnswerCallId查询通话记录
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(request.getInboundCallId());
        if (Objects.isNull(plcCallRecord)) {
            logger.error("数据异常，无法通过callId={}找到数据", request.getInboundCallId());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "数据不存在");
        }
        response.setContId(request.getContId());
        String phone = null;
        if (Objects.equals(plcCallRecord.getCallType(), "2") || Objects.equals(plcCallRecord.getCallType(), "6")) {
            phone = plcCallRecord.getAni();
        } else {
            phone = plcCallRecord.getDnis();
        }

        response.setCallId(callId);
        response.setContId(request.getContId());
        // 获取虚拟号
        ConstantConfig config;
        if (StringUtils.isBlank(request.getCaseNumber())) {
            config = this.seetwo(request);
        } else {
            config = request.getCircuit() == 1 ? this.seeone(request) : this.seetwo(request);
        }
        try{
            if(CallServiceType.DUYAN.getCode().equals(request.getTelService())){
                response.setVirtualCode(this.numberVirtualCode(phone));
            }else{
                response.setVirtualCode(config.getParamValue() + "-" + this.numberVirtualCode(phone));
            }
        }catch (Exception e){
            logger.error("getVirtualCodeForNoAnswer:{}",e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "虚拟号转换服务出错，请挂机后重新尝试！");
        }
        return response;
    }

    /**
     * Save ai call record.
     *
     * @param aiCallRecordReq the ai call record req
     * @param userModel       the user model
     */
    public void saveAiCallRecord(AiCallRecordReq aiCallRecordReq, UserModel userModel){
        PlcAICallRecord plcAICallRecord = new PlcAICallRecord();
        BeanUtils.copyProperties(aiCallRecordReq,plcAICallRecord);
        plcAICallRecord.setOperatorId(userModel.getUserId());
        plcAICallRecord.setAnswerStatus("busy");

        String phone = virtualCodeNumber(aiCallRecordReq.getAni());
        if(StringUtils.isNotBlank(phone)&&phone.length()>11){
            phone=phone.substring(4);
        }
        plcAICallRecord.setAni(phone);
        if(StringUtils.isBlank(aiCallRecordReq.getTelService())){
            plcAICallRecord.setTelService(CallServiceType.GENESYS.getCode());
        }
        plcAICallRecordRepository.save(plcAICallRecord);
    }


    /**
     * Get hecc last agent by phone last agent info response.
     *
     * @param phone        the phone
     * @param businessCode the business code
     * @return the last agent info response
     */
    public LastAgentInfoResponse getHeccLastAgentByPhone(String phone, String businessCode){
        Map<String,String> resultMap = plcCallRecordReposittory.findCallIdByPhoneBusinessCode(phone,businessCode, configs.getQueryLastAgentDay());
        if(resultMap.isEmpty()){
            return null;
        }
        logger.info("resultMap={}", JSON.toJSONString(resultMap));
        String caseNumber = resultMap.get(Constant.CASE_NUMBER);
        String cont_id = resultMap.get(Constant.CONT_ID);
        LastAgentInfoResponse response = new LastAgentInfoResponse();
        response.setContId(StringUtils.isBlank(cont_id)?0:Long.parseLong(cont_id));
        response.setCaseNumber(caseNumber);
        response.setBusinessCode(businessCode);
        response.setAgentId(caseInfoSaveService.getHeccAgentInfoByCaseNumber(caseNumber));
        return response;
    }
}

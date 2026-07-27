package cn.fintecher.fplms.service.service;


import cn.caijiajia.callassist.common.req.CallAssistReq;
import cn.caijiajia.callassist.common.resp.CallAssistResp;
import cn.caijiajia.callassist.common.vo.CallAssistResultVo;
import cn.caijiajia.callassist.common.vo.CallAssistVo;
import cn.caijiajia.callassist.feignclient.CallAssistFeignClient;
import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.collectionbase.enums.SupplierConnectRateRedisSuffix;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.bo.CallAssistBo;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.BizScenesEnum;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.OutboundSceneEnum;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.PlcAlarmLog;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.ConnectRateSlotUtil;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.WorkPhoneUtils;
import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.common.constant.AresContstant.CALL_ASSIST_SELF_PHONE_FLAG;


/**
 * The type Call assist service.
 */
@Service
@Slf4j
public class CallAssistService {


    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CallAssistFeignClient callAssistFeignClient;

    @Resource(name = "callAssisInputTaskExecutor")
    private ThreadPoolTaskExecutor callAssisInputTaskExecutor;

    @Resource(name = "callAssisTaskExecutor")
    private ThreadPoolTaskExecutor callAssisTaskExecutor;

    @Autowired
    private Configs configs;

    @Autowired
    private PlcAlarmLogRepository plcAlarmLogRepository;

    @Autowired
    private PlcRedAlertService plcRedAlertService;

    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    @Autowired
    private RedisService redisService;
    @Resource
    private MobileAccountRepository mobileAccountRepository;

    /**
     * Call out frequency control list.
     *
     * @param callAssistBos the call assist bos
     * @param telService    the tel service
     * @return the list
     */
    public List<CallAssistBo> callOutFrequencyControl(List<CallAssistBo> callAssistBos,String telService) {
        // 呼叫辅助对象设置扩展属性
        setExtendInfo(callAssistBos,telService);
        // 构建请求对象
        List<CallAssistVo> callAssistVos = callAssistBos.stream().map(e -> {
            CallAssistVo callAssistVo = new CallAssistVo();
            BeanUtils.copyProperties(e, callAssistVo);
            callAssistVo.setExtendInfo(e.getExtendInfo());
            // toB业务特殊处理，对不同租户号传入不同bizCode
            this.setBizCodeByTenantCode(callAssistVo);
            return callAssistVo;
        }).collect(Collectors.toList());
        CallAssistReq req = CallAssistReq.builder().data(callAssistVos).build();
        // 调用呼叫辅助服务
        CallAssistResp callAssistResp = null;
        try {
            callAssistResp = callAssistFeignClient.outBoundAssist(req);
            int count = callAssistResp.getData().size();
            //如果是否允许外呼不返回值，则不报错
            long nullCount = callAssistResp.getData().stream().filter(e -> e.getIsAllowCall()==null).count();
            if(count==nullCount){
                throw new CjjServerException(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_CODE, ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG);
            }
        } catch (HttpClientException he) {
            if(he.getErrorResponse()!=null&&he.getErrorResponse().getCode()==2001){ //熔断
                log.error("invoke callassist error refuse:{}", he.getErrorResponse());
                saveAlarmLog("BoundAssist","FUSE");
                throw new CjjServerException(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_FUSE_CODE, ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_FUSE_MSG);
            }else{
                log.error("invoke callassist error", he);
                saveAlarmLog("BoundAssist","ERROR");
                throw new CjjServerException(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_CODE, ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG);
            }
        } catch (Exception e) {
            log.error("invoke callassist error", e.getCause());
            saveAlarmLog("BoundAssist","ERROR");
            throw new CjjServerException(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_CODE, ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG);
        }
        return callAssistResp.getData().stream().filter(e -> e.getIsAllowCall()!=null).map(e -> {
            CallAssistBo target = new CallAssistBo();
            BeanUtils.copyProperties(e, target);
            target.setCallingNumber(e.getCallingNumber());
            return target;
        }).collect(Collectors.toList());
    }

    /**
     * Save alarm log.
     *
     * @param businessName the business name
     * @param alarmType    the alarm type
     */
    public void saveAlarmLog(String businessName,String alarmType){
        try{
            PlcAlarmLog plcAlarmLog = new PlcAlarmLog();
            plcAlarmLog.setAlarmType(alarmType);
            plcAlarmLog.setBusinessName(businessName);
            plcAlarmLog.setCreatedAt(new Date());
            plcAlarmLog.setUpdatedAt(new Date());
            plcAlarmLogRepository.save(plcAlarmLog);
        }catch (Exception e){
            log.warn("saveAlarmLog error",e.getCause());
        }
    }
    private void setBizCodeByTenantCode(CallAssistVo callAssistVo){
        CaseInfo caseInfo = caseInfoRepository.findByUid(callAssistVo.getUid());
        // 不为数禾则bizCode设置为postLoan_toB,目前仅需写死。您可能会有疑问，shuhe不需要传对应bizCode吗？是的，目前呼叫辅助callAssist系统设计如此。
        if (Objects.nonNull(caseInfo) && !Objects.equals(caseInfo.getTenantCode(), Tenant.SHUHE.getCode())&&
                !Tenant.isMediationTenant(caseInfo.getTenantCode())) {
            callAssistVo.setBizCode("postLoan_toB");
        }
    }

    /**
     * 设置呼叫辅助对象的扩展信息
     * @param callAssistBos callAssistBos
     * @param telService telService
     */
    private void setExtendInfo(List<CallAssistBo> callAssistBos,String telService) {
        CountDownLatch latch = new CountDownLatch(callAssistBos.size());
        callAssistBos.forEach(e ->
        {
            try{
                callAssisTaskExecutor.execute(() -> setExtendInfo(e, latch,telService));
            } catch (Exception e2) {
                log.warn("setExtendInfo的对象参数{}：设置呼叫辅助对象字段error", e);
                latch.countDown();
            }
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("设置呼叫辅助对象字段error", e.getCause());
        }
    }

    /**
     * 设置呼叫辅助对象的扩展信息
     *
     * @param callAssistBo 辅助bo对象参数
     */
    private void setExtendInfo(CallAssistBo callAssistBo, CountDownLatch latch,String telService) {
        Map<String, Object> extendInfo = Maps.newHashMap();
        FutureTask<CaseInfo> caseInfoTask = new FutureTask<>(() -> getCaseInfo(callAssistBo.getCaseNumber()));
        callAssisInputTaskExecutor.submit(caseInfoTask);
        FutureTask<List<PersonalContact>> contactTask = new FutureTask<>(() -> getPersonalContacts(callAssistBo.getCaseNumber(), callAssistBo.getPhone()));
        callAssisInputTaskExecutor.submit(contactTask);
        FutureTask<Boolean> redAlertCount = new FutureTask<>(() -> plcRedAlertService.redAlertExists(callAssistBo.getPhone()));
        callAssisInputTaskExecutor.submit(redAlertCount);
        FutureTask<User> user = new FutureTask<>(() -> userRepository.findByUserNameAndIsDel(callAssistBo.getOperator(), 1));
        callAssisInputTaskExecutor.submit(user);
        try {
            byte[] sha256 = DigestUtil.sha256(callAssistBo.getPhone());
            String encodeMobile = HexUtil.encodeHexStr(sha256);

            CaseInfo caseInfo = caseInfoTask.get();
            callAssistBo.setUid(caseInfo != null ? caseInfo.getUid() : null);
            callAssistBo.setOutBoundTime(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
            List<PersonalContact> contacts = contactTask.get();
            PersonalContact personalContact = new PersonalContact();
            if(CollectionUtils.isNotEmpty(contacts)){
                if(callAssistBo.getContId()!=null&&callAssistBo.getContId()>0){
                    Optional<PersonalContact> opt1 = contacts.stream().filter(e -> e.getId().equals(callAssistBo.getContId())).findFirst();
                    if(opt1.isPresent()){
                        personalContact=opt1.get();
                    }
                }else{
                    personalContact=contacts.get(0);
                }
            }
            boolean isSelf=false;
            List<String> contactRelationIsSelf = configs.getContactRelationIsSelf();
            if(contactRelationIsSelf.contains(personalContact.getContactRelation())){
                isSelf=true;
            }

            String outBoundScenes = callAssistBo.getOutBoundScenes();
            extendInfo.put(cn.caijiajia.collectionbase.common.Constants.CONTACT_ID, personalContact.getId());
            extendInfo.put("out_bound_scenes", outBoundScenes);
            extendInfo.put("uid", callAssistBo.getUid());
            extendInfo.put("phone", callAssistBo.getPhone());
            extendInfo.put("mobile_sha256",encodeMobile);
            extendInfo.put("current_time", callAssistBo.getOutBoundTime());
            String ruleCodeGroup = getRuleCodeGroup(caseInfo);
            extendInfo.put("is_self", isSelf);
            extendInfo.put("rule_code", caseInfo != null ? caseInfo.getRuleCode() : null);
            if (caseInfo != null) {
                // 案件所属租户Code
                extendInfo.put("tenant_code", caseInfo.getTenantCode());
            }
            extendInfo.put("rule_code_group", ruleCodeGroup);
            extendInfo.put("is_red_alert", redAlertCount.get());
            extendInfo.put("is_case_stop", CommonFlag.YES.equals(personalContact.getPausePhone()));
            extendInfo.put("work_place", user.get() != null ? user.get().getJobMarket() : null);
            extendInfo.put("cuiShouOperator", callAssistBo.getOperator());
            // 默认HEcc
            extendInfo.put("callCenter", StringUtils.defaultString(telService, CallServiceType.HECC.getCode()));
            Long contactId;
            if ("SLFZ".equals(callAssistBo.getBizScenes())) {
                contactId = -1L;
            } else {
                contactId = personalContact.getId();
            }
            extendInfo.put("contact_id", contactId);
            extendInfo.put("bizScenes", StringUtils.isNotBlank(callAssistBo.getBizScenes()) ? callAssistBo.getBizScenes() : BizScenesEnum.TEL.name());
            extendInfo.put("line_prefix_connectInfo_am",redisService.getObjectByKey(CollectionRedisKey.SupplierConnectRate.REDIS_KEY_PREFIX+ SupplierConnectRateRedisSuffix.FIRST.getType()));
            extendInfo.put("line_prefix_connectInfo_pm",redisService.getObjectByKey(CollectionRedisKey.SupplierConnectRate.REDIS_KEY_PREFIX+ SupplierConnectRateRedisSuffix.SECOND.getType()));

            // REQ-34649：新增贷后线路接通率透传（业务方拍板算法 A，4 个 key 中的贷后 2 个）。
            // _off：昨日全天；_rt：当天最近窗口（slot 由 dh_rate_window_minutes 决定，默认 60 分钟）。
            // 旧 line_prefix_connectInfo_am/pm 在策略侧切换稳定后下线。
            // 临时本地常量，避免依赖 collection-base 新接口推 nexus 时序问题。
            Integer windowMinutes = configs.getDhRateWindowMinutes() != null ? configs.getDhRateWindowMinutes() : 60;
            String dhSlotKey = ConnectRateSlotUtil.calcPreviousSlotKey(new java.util.Date(), windowMinutes);
            // REQ-34649：业务方 Wiki 要求 facts/extendInfo 的 value 为 List<Map>（参考 pageId=422968977），
            // 这里 parseArray 后再 put；Redis 原值为 JSON 字符串（collection SupplierConnectRateService 写入）。
            extendInfo.put("dh_line_callanswer_rate_off",
                parseOrEmptyList(redisService.getObjectByKey("COLLECTION:DH_CALLANSWER_RATE:OFF"), "dh_off"));
            extendInfo.put("dh_line_callanswer_rate_rt",
                parseOrEmptyList(redisService.getObjectByKey("COLLECTION:DH_CALLANSWER_RATE:RT:" + dhSlotKey), "dh_rt"));

            if(StringUtils.isNotBlank(callAssistBo.getCircuitType())) {
                extendInfo.put("multiCall_line", callAssistBo.getCircuitType());
            }
            extendInfo.put("inboundCallId", callAssistBo.getInboundCallId());
            // 工作手机场景
            if (OutboundSceneEnum.WORK_PHONE.name().equals(outBoundScenes)) {
                // 当前操作人
                String operator = callAssistBo.getOperator();
                // 工作手机sim卡
                MobileAccount mobileAccount = mobileAccountRepository.findmobileAccountByStaffUserName(operator);
                String currentSimPhone = WorkPhoneUtils.getCurrentSimPhone(mobileAccount);
                extendInfo.put("workPhone_sim", currentSimPhone);
            }
        } catch (Exception e) {
            log.error("呼叫辅助获取输入项异常", e);
        } finally {
            callAssistBo.setExtendInfo(extendInfo);
            latch.countDown();
        }
    }

    /**
     * 设置策略的扩展信息
     *
     * @param paramMap paramMap
     * @throws Exception Exception
     */
    public void setStrategyExtendInfo(Map<String, Object> paramMap) throws Exception {
        String phone = (String) paramMap.get(cn.caijiajia.collectionbase.common.Constants.PHONE);
        Long contactId = (Long) paramMap.get(cn.caijiajia.collectionbase.common.Constants.CONTACT_ID);
        String caseNumber = (String)paramMap.get(cn.caijiajia.collectionbase.common.Constants.CUS_NO);
        List<PersonalContact> contacts = getPersonalContacts(caseNumber, phone);
        boolean alertExists = plcRedAlertService.redAlertExists(phone);
        PersonalContact personalContact = new PersonalContact();
        if(CollectionUtils.isNotEmpty(contacts)){
            if(contactId !=null&&contactId>0){
                Optional<PersonalContact> opt1 = contacts.stream().filter(e -> e.getId().equals(contactId)).findFirst();
                if(opt1.isPresent()){
                    personalContact=opt1.get();
                }
            }else{
                personalContact=contacts.get(0);
            }
        }
        byte[] sha256 = DigestUtil.sha256(phone);
        String encodeMobile = HexUtil.encodeHexStr(sha256);
        paramMap.put(cn.caijiajia.collectionbase.common.Constants.PHONE_SHA256, encodeMobile);
        paramMap.put(cn.caijiajia.collectionbase.common.Constants.IS_RED_ALERT, alertExists ? Constants.ONE : Constants.ZERO);

        if(Objects.nonNull(personalContact)){
            paramMap.put(cn.caijiajia.collectionbase.common.Constants.IS_PHONE_STOP, personalContact.getPausePhoneDueDate() != null ? Constants.ONE : Constants.ZERO);
            paramMap.put(cn.caijiajia.collectionbase.common.Constants.IS_SMS_STOP,  personalContact.getPauseSmsDueDate() != null ? Constants.ONE : Constants.ZERO);
            if(Objects.nonNull(personalContact.getCreatedAt())){
                paramMap.put(cn.caijiajia.collectionbase.common.Constants.CREATED_AT, DateUtils.convert2Str(personalContact.getCreatedAt(), DateUtils.YMDHMS2));
            }
        }
    }

    /**
     * 获取案件信息
     *
     * @param caseNumber the case number
     * @return case info
     */
    public CaseInfo getCaseInfo(String caseNumber){
        if(StringUtils.isEmpty(caseNumber)){
            return null;
        }
        return caseInfoRepository.findByCaseNumber(caseNumber);
    }

    /**
     * 获取联系人信息
     *
     * @param caseNumber the case number
     * @param phone      the phone
     * @return list
     */
    public List<PersonalContact> getPersonalContacts(String caseNumber,String phone){
        if(StringUtils.isEmpty(caseNumber)||StringUtils.isEmpty(phone)){
            return null;
        }
        return personalContactRepository.findByCaseNumberAndContValue(caseNumber, phone);
    }

    /**
     * Get rule code group string.
     *
     * @param caseInfo the case info
     * @return the string
     */
    public String getRuleCodeGroup(CaseInfo caseInfo){
        if(caseInfo==null||StringUtils.isBlank(caseInfo.getRuleCode())){
            return null;
        }
        String redisKey = Constants.RULE_CODE_GROUP + caseInfo.getRuleCode();
        String oldRuleCodeGroup = (String) jacksonObjectRedisTemplate.opsForValue().get(redisKey);
        if(StringUtils.isNotBlank(oldRuleCodeGroup)){
            return oldRuleCodeGroup;
        }else{
            String ruleCodeGroup =constantConfigRepository.findRuleCodeGroupByRuleCode(caseInfo.getRuleCode());
            jacksonObjectRedisTemplate.opsForValue().set(redisKey,ruleCodeGroup,30L, TimeUnit.MINUTES);
            return ruleCodeGroup;
        }

    }


    /**
     * 灰度开关
     *
     * @param operator the operator
     * @return boolean
     */
    public boolean graySwitch(String operator) {
        boolean isGray = configs.getOperatorPrefix().contains("all");
        for (String e : configs.getOperatorPrefix()) {
            if (StringUtils.startsWith(operator, e)) {
                isGray = true;
                break;
            }
        }
        return isGray;
    }


    /**
     * Call assist control call assist result vo.
     *
     * @param uid         the uid
     * @param phone       the phone
     * @param userName    the user name
     * @param boundScenes the bound scenes
     * @param paramMap    the param map
     * @return the call assist result vo
     */
    public CallAssistResultVo callAssistControl(String uid,String phone,String userName,String boundScenes,Map<String,Object> paramMap) {
        CallAssistVo req = CallAssistVo.builder()
                .bizSerial(ShortUUID.generateCallId())
                .phone(phone)
                .uid(uid)
                .operator(userName)
                .outBoundTime(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2))
                .outBoundScenes(boundScenes)
                .bizCode("postLoan_"+boundScenes)
                .extendInfo(paramMap)
                .build();
        // 调用呼叫辅助服务
        return callAssistFeignClient.outBoundAssistV2(req);

    }

    /**
     * REQ-34649：把 Redis 原值解析为 List<JSONObject>，blank / parse 失败均回退空 list（不阻塞主外呼链路）。
     * 业务方期望透传 value 是数组对象（List<Map>），参考 wiki pageId=422968977。
     *
     * @param raw Redis 取出的原值，可能为 null / String / List
     * @param tag 日志 tag，便于定位
     */
    private static List<?> parseOrEmptyList(Object raw, String tag) {
        if (raw == null) {
            return java.util.Collections.emptyList();
        }
        if (raw instanceof List) {
            return (List<?>) raw;
        }
        String str = raw.toString();
        if (StringUtils.isBlank(str)) {
            return java.util.Collections.emptyList();
        }
        try {
            return JSON.parseArray(str);
        } catch (Exception e) {
            log.warn("[REQ-34649] parseArray failed, tag={}, raw={}", tag, str, e);
            return java.util.Collections.emptyList();
        }
    }

}

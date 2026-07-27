package cn.fintecher.fplms.service.service;


import cn.caijiajia.callassist.common.req.CallAssistReq;
import cn.caijiajia.callassist.common.resp.CallAssistResp;
import cn.caijiajia.callassist.common.vo.CallAssistVo;
import cn.caijiajia.callassist.feignclient.CallAssistFeignClient;
import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.collectionbase.enums.SupplierConnectRateRedisSuffix;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.bo.CallAssistBo;
import cn.fintecher.fplms.common.bo.CallRecordBo;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.BizScenesEnum;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.QueryPhoneNumberResp;
import cn.fintecher.fplms.common.model.response.QuerySocialRelationResp;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.request.AddAmqCallRecordRequest;
import cn.fintecher.fplms.service.model.request.AmqueHistoryAddCallRecordRequest;
import cn.fintecher.fplms.service.model.request.AmqueHistoryAddfollowuprecord;
import cn.fintecher.fplms.service.model.response.CallRecordResponse;
import cn.fintecher.fplms.service.repository.CaseFollowupRecordRepository;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.repository.PlcCaseDaycallRepository;
import cn.fintecher.fplms.service.utils.ConnectRateSlotUtil;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.common.constant.ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG;
import static cn.fintecher.fplms.common.constant.ErrorResponseConstant.CALL_ASSIST_NOT_EXIST_CIRCUIT_PREFIX_MSG;

@Service
public class AmqueHistoryService {

    private static final Logger logger = LoggerFactory.getLogger(AmqueHistoryService.class);

    @Autowired
    private PlcCallRecordServer plcCallRecordServer;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private Configs configs;

    @Autowired
    private CallAssistFeignClient callAssistFeignClient;

    @Autowired
    private CollectionFeignClient collectionFeignClient;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private PlcCaseDaycallRepository plcCaseDaycallRepository;

    @Resource(name = "phoneCircuitCountTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private PhoneCircuitService phoneCircuitService;

    @Autowired
    private CaseFollowupRecordService caseFollowupRecordService;

    @Autowired
    private PlcRedAlertService plcRedAlertService;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private RedisService redisService;

    /**
     * 控制拨号次数
     */
    public CallRecordResponse saveCallRecordNumber(AddAmqCallRecordRequest addCallRecordReq, UserModel userModel) {
        CallRecordResponse callRecordResp = new CallRecordResponse();
        String callId = ShortUUID.generateCallId();
        addCallRecordReq.setCallId(callId);
        callRecordResp.setCallId(callId);
        String phoneNumber ;
        if (StringUtils.isNotEmpty(addCallRecordReq.getContPhone())) {
            phoneNumber = addCallRecordReq.getContPhone();
        }else {
            QueryPhoneNumberResp queryPhoneNumberResp = collectionFeignClient.queryPhoneNumber(addCallRecordReq.getContId(), addCallRecordReq.getIsSelf());
            phoneNumber = queryPhoneNumberResp.getPhoneNumber();
            addCallRecordReq.setContPhone(phoneNumber);
        }
        callRecordResp.setContId(addCallRecordReq.getContId());
        if(addCallRecordReq.getContId()==0&&StringUtils.isBlank(addCallRecordReq.getBizScenes())){
            addCallRecordReq.setBizScenes("FREE_TEL");
        }

        String contPhone = addCallRecordReq.getContPhone();
        if (StringUtils.isNotBlank(contPhone) &&
                ((contPhone.startsWith("0") && contPhone.endsWith("114")) || contPhone.equals("12580"))) {
            return callRecordResp;
        }
        // 外呼频次控制
        callOutFrequencyControl(addCallRecordReq, callRecordResp, phoneNumber, userModel.getUserName(),userModel.getSelectTenantCode());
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
    private void callOutFrequencyControl(AddAmqCallRecordRequest addCallRecordReq, CallRecordResponse callRecordResp, String phone, String operator,String tenantCode) {
        List<CallAssistBo> callAssistBos = buildCallAssistBos(addCallRecordReq, phone, operator, "");
        // 开关控制新逻辑,1是新逻辑
        try{
            callAssistBos = callOutFrequencyControl(callAssistBos,addCallRecordReq.getTelService());
        } catch (Exception e) {
            if (addCallRecordReq.getCircuit() == 3 || addCallRecordReq.getCircuit() == 2 || "adjust".equals(addCallRecordReq.getCircuitType())
                    || Tenant.isMediationTenant(tenantCode)) {
                throw e;
            }
            //兜底+开关
            if(switchConfigs.getAresCcallassistBound().intValue()==0){
                logger.info("callOutFrequencyControl 兜底逻辑");
                callAssistBos.stream().forEach(bos -> plcCallRecordServer.callOutFrequencyControlV1(bos));
            }else{
                throw e;
            }
        }
        if (callAssistBos.get(0).getIsAllowCall() == null || !callAssistBos.get(0).getIsAllowCall()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, callAssistBos.get(0).getIsAllowCall() == null ? CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG : callAssistBos.get(0).getRefuseMsg());
        }
        if(CallServiceType.DUYAN.getCode().equals(addCallRecordReq.getTelService())){
            String fakeMobile = plcCallRecordServer.numberVirtualCode(phone);
            callRecordResp.setVirtualCode(fakeMobile);
        }else{
            if (switchConfigs.getCircuitSwitch() == 1 && StringUtils.isBlank(callAssistBos.get(0).getPhoneCircuitPrefix())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, CALL_ASSIST_NOT_EXIST_CIRCUIT_PREFIX_MSG);
            }
            String phoneCircuitPrefix = null;
            String fakeMobile = plcCallRecordServer.numberVirtualCode(phone);
            if (switchConfigs.getCircuitSwitch() == 1) {
                phoneCircuitPrefix = callAssistBos.get(0).getPhoneCircuitPrefix();
            } else {
                ConstantConfig config = addCallRecordReq.getCircuit() == 1 ? plcCallRecordServer.seeone(addCallRecordReq) : plcCallRecordServer.seetwo(addCallRecordReq);
                phoneCircuitPrefix = config.getParamValue();
            }
            callRecordResp.setVirtualCode(phoneCircuitPrefix + "-" + fakeMobile);
            callRecordResp.setCallingNumber(callAssistBos.get(0).getCallingNumber());
            callRecordResp.setBusinessCode((callAssistBos.get(0).getBusinessCode()));
        }
        if(StringUtils.isNotBlank(callAssistBos.get(0).getFallBackMsg())){
            String msg="话务策略调用失败，将采用兜底的默认进行外呼！";
            if(StringUtils.isNotBlank(callAssistBos.get(0).getBusinessCode())){
                String constantName = constantConfigRepository.findParamNameByParamCodeAndParentParamCode(callAssistBos.get(0).getBusinessCode());
                msg = "话务策略调用失败，将采用兜底的"+constantName+"进行外呼！";
            }
            callRecordResp.setMsg(msg);
        }


    }

    private List<CallAssistBo> buildCallAssistBos(AddAmqCallRecordRequest addCallRecordReq, String phone, String operator, String uid) {
        List<CallAssistBo> callAssistBos = Lists.newArrayList();
        CallAssistBo callAssistBo = CallAssistBo.builder()
                .bizSerial(addCallRecordReq.getCallId())
                .phone(phone)
                .operator(operator)
                .outBoundScenes(plcCallRecordServer.getCircuitName(addCallRecordReq.getCircuit()))
                .caseNumber(addCallRecordReq.getCaseNumber())
                .uid(addCallRecordReq.getUid())
                .bizScenes(StringUtils.isNotBlank(addCallRecordReq.getBizScenes()) ? addCallRecordReq.getBizScenes() : BizScenesEnum.TEL.name())
                .contId(addCallRecordReq.getContId())
                .circuitType(addCallRecordReq.getCircuitType())
                .build();
        callAssistBos.add(callAssistBo);
        return callAssistBos;
    }

    public List<CallAssistBo> callOutFrequencyControl(List<CallAssistBo> callAssistBos,String telService) {
        // 呼叫辅助对象设置扩展属性
        setExtendInfo(callAssistBos,telService);
        // 构建请求对象
        List<CallAssistVo> callAssistVos = callAssistBos.stream().map(e -> {
            CallAssistVo callAssistVo = new CallAssistVo();
            BeanUtils.copyProperties(e, callAssistVo);
            callAssistVo.setExtendInfo(e.getExtendInfo());
            return callAssistVo;
        }).collect(Collectors.toList());
        CallAssistReq req = CallAssistReq.builder().data(callAssistVos).build();
        // 调用呼叫辅助服务
        CallAssistResp callAssistResp = null;
        try {
            callAssistResp = callAssistFeignClient.outBoundAssist(req);
            //如果是否允许外呼不返回值，则不报错
            callAssistResp.getData().forEach(e -> {
                if(e.getIsAllowCall()==null){
                    throw new CjjServerException(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_CODE, ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG);
                }
            });
        } catch (Exception e) {
            logger.error("invoke callassist error", e);
            throw new CjjServerException(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_CODE, ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG);
        }
        return callAssistResp.getData().stream().map(e -> {
            CallAssistBo target = new CallAssistBo();
            BeanUtils.copyProperties(e, target);
            return target;
        }).collect(Collectors.toList());
    }

    private void setExtendInfo(List<CallAssistBo> callAssistBos,String telService) {
        for (CallAssistBo callAssistBo : callAssistBos) {
            Map<String, Object> extendInfo = Maps.newHashMap();
            boolean redAlertExists = plcRedAlertService.redAlertExists(callAssistBo.getPhone());
            try {
                byte[] sha256 = DigestUtil.sha256(callAssistBo.getPhone());
                String encodeMobile = HexUtil.encodeHexStr(sha256);
                callAssistBo.setOutBoundTime(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
                extendInfo.put("out_bound_scenes", callAssistBo.getOutBoundScenes());
                extendInfo.put("uid", callAssistBo.getUid());
                extendInfo.put("phone", callAssistBo.getPhone());
                extendInfo.put("mobile_sha256",encodeMobile);
                extendInfo.put("current_time", callAssistBo.getOutBoundTime());
                QuerySocialRelationResp querySocialRelationResp = collectionFeignClient.querySocialRelation(callAssistBo.getCaseNumber(), callAssistBo.getPhone());
                extendInfo.put("is_self", querySocialRelationResp.isSelf());
                extendInfo.put("is_red_alert", redAlertExists);
                extendInfo.put("cuiShouOperator", callAssistBo.getOperator());
                if(StringUtils.isBlank(telService)){
                    telService= CallServiceType.GENESYS.getCode();
                }
                extendInfo.put("callCenter", telService);
                extendInfo.put("bizScenes", StringUtils.isNotBlank(callAssistBo.getBizScenes()) ? callAssistBo.getBizScenes() : BizScenesEnum.TEL.name());
                extendInfo.put("line_prefix_connectInfo_am",redisService.getObjectByKey(CollectionRedisKey.SupplierConnectRate.REDIS_KEY_PREFIX+ SupplierConnectRateRedisSuffix.FIRST.getType()));
                extendInfo.put("line_prefix_connectInfo_pm",redisService.getObjectByKey(CollectionRedisKey.SupplierConnectRate.REDIS_KEY_PREFIX+ SupplierConnectRateRedisSuffix.SECOND.getType()));
                // REQ-34649：第二条贷后入口，透传贷后接通率 dh_line_callanswer_rate_off / _rt（业务方 Wiki pageId=422968977 期望 List<Map>）。
                // 旧 line_prefix_connectInfo_am/pm 在策略侧切换稳定后下线。
                Integer windowMinutes = configs.getDhRateWindowMinutes() != null ? configs.getDhRateWindowMinutes() : 60;
                String dhSlotKey = ConnectRateSlotUtil.calcPreviousSlotKey(new Date(), windowMinutes);
                extendInfo.put("dh_line_callanswer_rate_off",
                    parseOrEmptyList(redisService.getObjectByKey("COLLECTION:DH_CALLANSWER_RATE:OFF"), "dh_off"));
                extendInfo.put("dh_line_callanswer_rate_rt",
                    parseOrEmptyList(redisService.getObjectByKey("COLLECTION:DH_CALLANSWER_RATE:RT:" + dhSlotKey), "dh_rt"));
            } catch (Exception e) {
                logger.error("呼叫辅助获取输入项异常", e);
            } finally {
                callAssistBo.setExtendInfo(extendInfo);
            }
        }
    }

    public void addfollowup(AmqueHistoryAddfollowuprecord request, UserModel userModel) {

        if(switchConfigs.getAddFollowupSwitch()==1){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未开放");
        }
        //备注正则表达
        boolean matches = request.getFollowContent().matches("^.*\\d{7}.*$");
        if (matches){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不能包含连续7位及以上的阿拉伯数字");
        }
        Date date = new Date();
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        if (Objects.nonNull(request.getCaseNumber())){
            String phoneNumber;
            if (request.getContId()==null||request.getContId()==0){
                phoneNumber = request.getContPhone();
                QuerySocialRelationResp querySocialRelationResp = collectionFeignClient.querySocialRelation(request.getCaseNumber(), phoneNumber);
                request.setSocialRelation(querySocialRelationResp.getRelationship());
                request.setContName(querySocialRelationResp.getName());
                request.setCallType(7);
            }else {
                QueryPhoneNumberResp queryPhoneNumberResp = collectionFeignClient.queryPhoneNumber(request.getContId(), request.getIsSelf());
                phoneNumber = queryPhoneNumberResp.getPhoneNumber();
                request.setContPhone(phoneNumber);
                request.setSocialRelation(queryPhoneNumberResp.getRelationship());
                request.setContName(queryPhoneNumberResp.getName());
            }
            String findcallid;
            if (StringUtils.isNotBlank(request.getCallId())) {
                findcallid = request.getCallId();
            }else {
                PlcCallRecord plcCallRecord = plcCallRecordReposittory.findFirstByDnisAndCaseNumberOrderByCreatedAtDesc(phoneNumber, request.getCaseNumber());
                findcallid = Objects.nonNull(plcCallRecord) ? plcCallRecord.getCallId() : "";
            }
            if (Objects.nonNull(findcallid)) {
                boolean exists = caseFollowupRecordRepository.exists(QCaseFollowupRecord.caseFollowupRecord.callId.eq(findcallid));
                if (exists) {
                    logger.info("callId is exists ,caseNumber:{}", request.getCaseNumber() );
                    caseFollowupRecord.setCallId(null);
                } else {
                    caseFollowupRecord.setCallId(findcallid);
                }
            }else {
                logger.info("caseNumber:{}, contPhone:{}", request.getCaseNumber() , request.getContPhone());
            }
            //客户号
            caseFollowupRecord.setCaseNumber(request.getCaseNumber());
        }else {
            throw new CjjClientException();
        }
        caseFollowupRecord.setContName(request.getContName());
        //联系电话
        caseFollowupRecord.setTargetPhone(request.getContPhone());
        //电话吗
        caseFollowupRecord.setPhoneCode(request.getPhoneCode());
        //承诺金额
        caseFollowupRecord.setFollowAmount(request.getFollowAmount());
        //下次更进时间
        caseFollowupRecord.setCheckTime(request.getCheckTime());
        //操作人id
        caseFollowupRecord.setOperatorId(userModel.getUserId());
        //操作人姓名
        caseFollowupRecord.setOperatorRealName(userModel.getRealName());
        //创建时间
        caseFollowupRecord.setCreatedAt(date);
        //备注
        caseFollowupRecord.setFollowContent(request.getFollowContent());
        // 社会关系
        caseFollowupRecord.setRelationShip(request.getSocialRelation());
        caseFollowupRecord.setOperatorTime(date);
        //修改时间
        caseFollowupRecord.setUpdatedAt(date);
        //复核时间
        caseFollowupRecord.setCheckTime(request.getCheckTime());
        caseFollowupRecord.setCheckAt(request.getCheckAt());
        //0呼入1呼出 7手工输入
        caseFollowupRecord.setCallType(request.getCallType());
        caseFollowupRecord.setReminderContent(request.getReminderContent());
        caseFollowupRecord.setInboundReasonId(request.getInboundReasonId());
        caseFollowupRecord.setInboundReason(request.getInboundReason());
        CaseFollowupRecord save = caseFollowupRecordRepository.save(caseFollowupRecord);
        if (CollectionUtils.isNotEmpty(request.getAttributeList())) {
            caseFollowupRecordService.saveFollowupAttribute(request.getAttributeList(), save.getId(), request.getCaseNumber(), userModel.getUserId().intValue());
        }
    }

    public void saveCallRecord(AmqueHistoryAddCallRecordRequest request, UserModel userModel) {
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
        if (Objects.isNull(request.getCallId()) || "".equals(request.getCallId())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼出流水号为空，请重新拨打");
        }
        boolean exists = plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.callId.eq(request.getCallId()));
        if (exists) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "新增呼出流水号为重复，请重新拨打");
        }
        if(request.getContId() == 0){
            QuerySocialRelationResp querySocialRelationResp = collectionFeignClient.querySocialRelation(request.getCaseNumber(), request.getContPhone());
            request.setContName(querySocialRelationResp.getName());
            request.setSocialRelation(querySocialRelationResp.getRelationship());
            request.setPhoneType(querySocialRelationResp.getPhoneType());
            if(querySocialRelationResp.getId()!=null){
                request.setContId(querySocialRelationResp.getId());
            }
            request.setCallType("7");
        }else {
            QueryPhoneNumberResp queryPhoneNumberResp = collectionFeignClient.queryPhoneNumber(request.getContId(), request.getIsSelf());
            request.setContPhone(queryPhoneNumberResp.getPhoneNumber());
            request.setContName(queryPhoneNumberResp.getName());
            request.setSocialRelation(queryPhoneNumberResp.getRelationship());
            request.setPhoneType(queryPhoneNumberResp.getPhoneType());
        }
        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            BooleanBuilder builder = new BooleanBuilder();
            QPlcCaseDaycall qPlcall = QPlcCaseDaycall.plcCaseDaycall;
            builder.and(qPlcall.caseNumber.eq(request.getCaseNumber()));
            builder.and(qPlcall.phone.eq(request.getContPhone()));
            String todayData = DateUtils.convert2Str(new Date(), DateUtils.YMD);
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
        plcCallRecord.setContName(request.getContName());
        plcCallRecord.setSocialRelations(request.getSocialRelation());
        plcCallRecord.setPhoneType(request.getPhoneType());
        plcCallRecord.setCallMode("0");
        //客户号
        plcCallRecord.setCaseNumber(request.getCaseNumber());
        //联系人id
        plcCallRecord.setContId(request.getContId());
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
        //呼叫类型
        plcCallRecord.setCallType(request.getCallType());
        //新增电话流水
        //新增电话流水
        boolean outbound = StringUtils.equalsAny(request.getCallType(), "3", "7", "8") && StringUtils.isNotBlank(request.getDnis());
        if (outbound){
            if(CallServiceType.DUYAN.getCode().equals(request.getTelService())){
                String phone = plcCallRecordServer.virtualCodeNumber(request.getDnis());
                plcCallRecord.setPhone(phone);
            }else{
                String[] split = request.getDnis().split("-");
                String phone = plcCallRecordServer.virtualCodeNumber(split[1]);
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
            logger.warn("[REQ-34649] parseArray failed, tag={}, raw={}", tag, str, e);
            return java.util.Collections.emptyList();
        }
    }
}

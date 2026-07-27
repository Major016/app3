package cn.caijiajia.collectioncore.service.cycle;

import cn.caijiajia.collection.feignclient.FeatureKeyFeignClient;
import cn.caijiajia.collectioncore.common.req.cycle.MessageDetail;
import cn.caijiajia.collectioncore.common.req.cycle.PushTextCheckRequest;
import cn.caijiajia.collectioncore.common.req.cycle.RecordingCheckMainRequest;
import cn.caijiajia.collectioncore.common.req.cycle.RecordingCheckRequest;
import cn.caijiajia.collectioncore.common.req.cycle.TextCheckRequest;
import cn.caijiajia.collectioncore.common.req.cycle.UploadRecordingRequest;
import cn.caijiajia.collectioncore.common.resp.cycle.ContactInfoVo;
import cn.caijiajia.collectioncore.common.resp.cycle.CustomerInfoVo;
import cn.caijiajia.collectioncore.common.resp.cycle.CycleUploadRecordingResp;
import cn.caijiajia.collectioncore.common.resp.cycle.CycleUploadTextResp;
import cn.caijiajia.collectioncore.common.resp.cycle.DeptStaffResp;
import cn.caijiajia.collectioncore.common.resp.cycle.MobileAccountMainResponse;
import cn.caijiajia.collectioncore.common.resp.cycle.QICallRecordResponse;
import cn.caijiajia.collectioncore.common.resp.cycle.UploadRecordingResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.constants.CompensationBeanNameConstant;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CallInOutEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.ResponseEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.WechatMsgTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordDetail;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordMain;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.WechatChatRecordDetail;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.WechatChatRecordMain;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.repository.cycle.PushQualityOrderBORepository;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordMainBORepository;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordMainBORepository;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.service.feign.CollectionFeignClient;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.util.CycleUtil;
import cn.caijiajia.collectioncore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Service
@Slf4j
public class PushQualityOrderService {

    private static final String UNKNOW = "unknow";

    public static final String UNKNOWN_999 = "unknown999";

    private static final String FILE_DESC = "【发送了一个文件】，无法系统质检，请人工查阅";

    private static final String VEDIO_DESC = "【发起了一个语音/视频电话】，无法系统质检，请人工查阅";

    private static final String OSS_ERROR_DESC = "【文件下载失败】，无法系统质检，请人工查阅";

    public static final String DEFAULT_CHANNEL = "xunhuan";

    public static final String CONTACT_TYPE_DEFAULT = "D#999";

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;

    @Autowired
    private SmsChatRecordMainBORepository smsChatRecordMainBORepository;

    @Autowired
    private SmsChatRecordDetailBORepository smsChatRecordDetailBORepository;

    @Autowired
    private WechatChatRecordMainBORepository wechatChatRecordMainBORepository;

    @Autowired
    private WechatChatRecordDetailBORepository wechatChatRecordDetailBORepository;

    @Autowired
    private PushQualityOrderBORepository pushQualityOrderBORepository;

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private Configs configs;

    @Autowired
    private CycleUtil cycleUtil;

    @Autowired
    private FeatureKeyFeignClient featureKeyFeignClient;

    @Autowired
    private CollectionFeignClient collectionFeignClient;


    public Integer addPushQualityOrder(PushQualityOrder pushQualityOrder) {
        return pushQualityOrderBORepository.add(pushQualityOrder);
    }

    public boolean buildGenesysType(PushQualityOrder pushQualityOrder, UploadRecordingRequest uploadRecordingRequest, Map<String, String> userDefinedValues, String source) {
        pushQualityOrder.setQualityDataSource(source);
        String callId = pushQualityOrder.getQualityDataId();
        log.info("pushQualityOrderService invoke queryCallRecordByCallId begin,callId[{}]", callId);
        QICallRecordResponse qiCallRecordResponse = aresFeignClient.queryCallRecordByCallId(callId);
        log.info("pushQualityOrderService invoke queryCallRecordByCallId end,response[{}]", qiCallRecordResponse == null ? "" : JSON.toJSONString(qiCallRecordResponse));
        if (qiCallRecordResponse == null) {
            return Boolean.FALSE;
        }
        String contactPhone = "";
        Boolean isCallOut = CallInOutEnum.isCallOut(qiCallRecordResponse.getCallType());
        if (isCallOut != null) {
            if (isCallOut) {
                contactPhone = qiCallRecordResponse.getDnis();
            }
            if (!isCallOut) {
                contactPhone = qiCallRecordResponse.getAni();
            }
        }
        userDefinedValues.put("contactName", qiCallRecordResponse.getContName());
        String agentNo = qiCallRecordResponse.getAgentNo();
        String uid = qiCallRecordResponse.getUid();
        pushQualityOrder.setUid(uid);
        pushQualityOrder.setStaffId(qiCallRecordResponse.getUserName());
        uploadRecordingRequest.setUid(uid);
        uploadRecordingRequest.setClientName(qiCallRecordResponse.getContName());
        uploadRecordingRequest.setStaffId(qiCallRecordResponse.getUserName());
        uploadRecordingRequest.setStaffName(qiCallRecordResponse.getAgentName());
        uploadRecordingRequest.setOssUrl(qiCallRecordResponse.getRecordFileUrl());
        uploadRecordingRequest.setCallTime(qiCallRecordResponse.getCallTime() == null ? qiCallRecordResponse.getCreatedAt().getTime() / 1000 : qiCallRecordResponse.getCallTime().getTime() / 1000);
        buildRecordingFinish(pushQualityOrder, agentNo, contactPhone, userDefinedValues, uploadRecordingRequest);
        return Boolean.TRUE;
    }

    public boolean buildWorkPhoneType(PushQualityOrder pushQualityOrder, UploadRecordingRequest uploadRecordingRequest, Map<String, String> userDefinedValues) {
        pushQualityOrder.setQualityDataSource(QualityDataTypeEnum.WORK_PHONE.getCode());
        String callId = pushQualityOrder.getQualityDataId();
        WorkPhoneCallRecord workPhoneCallRecordByCallId = workPhoneCallRecordBoRepository.getWorkPhoneCallRecordByExternalCallId(callId);
        if (workPhoneCallRecordByCallId == null || workPhoneCallRecordByCallId.getCallType() == null) {
            return Boolean.FALSE;
        }
        Boolean isCallOut = CallInOutEnum.isCallOut(workPhoneCallRecordByCallId.getCallType());
        String contactPhone = "";
        String contactPhoneParam = "";
        if (isCallOut != null) {
            if (isCallOut) {
                contactPhone = CycleUtil.toMobile(workPhoneCallRecordByCallId.getDnis());
                contactPhoneParam = workPhoneCallRecordByCallId.getDnis();
            }
            if (!isCallOut) {
                contactPhone = CycleUtil.toMobile(workPhoneCallRecordByCallId.getAni());
                contactPhoneParam = workPhoneCallRecordByCallId.getDnis();
            }
        }
        String uid = "";
        Map<String, String> workPhoneCallInfoByUuid = new HashMap<>();
        if (workPhoneCallRecordByCallId.getCallType().equals(4)) {
            workPhoneCallInfoByUuid = collectionFeignClient.getWorkPhoneCallInfoByUuid(workPhoneCallRecordByCallId.getExternalCallId());
            uid = workPhoneCallInfoByUuid.get("uid");
        } else {
            uid = workPhoneCallRecordByCallId.getUid();
        }
        pushQualityOrder.setUid(uid);
        uploadRecordingRequest.setUid(uid);
        String agentNo = "";
        String callTime = workPhoneCallRecordByCallId.getCallTime() == null ? DateUtils.convert2Str(workPhoneCallRecordByCallId.getCreatedAt(), DateUtils.YMDHMS2) : DateUtils.convert2Str(workPhoneCallRecordByCallId.getCallTime(), DateUtils.YMDHMS2);
        log.info("pushQualityOrderService invoke queryAccountInfoByDeviceOwnerId begin,deviceOwnerId[{}],callTime[{}]", workPhoneCallRecordByCallId.getDeviceOwnerId(), callTime);
        MobileAccountMainResponse mobileAccountMainResponse = aresFeignClient.queryAccountInfoByDeviceOwnerId(workPhoneCallRecordByCallId.getDeviceOwnerId(), callTime);
        log.info("pushQualityOrderService invoke queryAccountInfoByDeviceOwnerId end,response[{}]", mobileAccountMainResponse == null ? "" : JSON.toJSONString(mobileAccountMainResponse));
        if (mobileAccountMainResponse != null && mobileAccountMainResponse.getData() != null && mobileAccountMainResponse.getCode() == ResponseEnum.SUCCESS.getCode()) {
            pushQualityOrder.setStaffId(mobileAccountMainResponse.getData().getStaffUserName());
            uploadRecordingRequest.setStaffId(mobileAccountMainResponse.getData().getStaffUserName());
            uploadRecordingRequest.setStaffName(mobileAccountMainResponse.getData().getStaffRealName());
            agentNo = mobileAccountMainResponse.getData().getAgentNo();
        } else {
            log.error("deviceOwnerid is not valid[{}]", workPhoneCallRecordByCallId.getDeviceOwnerId());
            return Boolean.FALSE;
        }

        if (StringUtils.isNotEmpty(uid)) {
            if (workPhoneCallRecordByCallId.getCallType().equals(4)) {
                userDefinedValues.put("contactName", workPhoneCallInfoByUuid.get("contName"));
            } else {
                log.info("buildWorkPhoneType invoke queryContactByUidAndPhone begin, phone[{}],uid[{}]", contactPhone, uid);
                List<ContactInfoVo> contactInfoVos = aresFeignClient.queryContactByUidAndPhone(contactPhoneParam, uid);
                log.info("buildWorkPhoneType invoke queryContactByUidAndPhone end,response[{}]", CollectionUtils.isEmpty(contactInfoVos) ? "" : JSON.toJSONString(contactInfoVos));
                if (CollectionUtils.isNotEmpty(contactInfoVos)) {
                    userDefinedValues.put("contactName", contactInfoVos.get(0).getContName());
                }
            }
        }
        uploadRecordingRequest.setOssUrl(workPhoneCallRecordByCallId.getOssRecordFileUrl());
        uploadRecordingRequest.setCallTime(workPhoneCallRecordByCallId.getCallTime() == null ? workPhoneCallRecordByCallId.getCreatedAt().getTime() / 1000 : workPhoneCallRecordByCallId.getCallTime().getTime() / 1000);
        buildRecordingFinish(pushQualityOrder, agentNo, contactPhone, userDefinedValues, uploadRecordingRequest);
        return Boolean.TRUE;
    }

    private void buildRecordingFinish(PushQualityOrder pushQualityOrder, String agentNo, String contactPhone, Map<String, String> userDefinedValues,
                                      UploadRecordingRequest uploadRecordingRequest) {
        String uid = pushQualityOrder.getUid();
        String caseNumber = "";
        if (StringUtils.isNotEmpty(uid)) {
            log.info("buildRecordingFinish invoke queryInfoByUid begin,uid[{}]", uid);
            CustomerInfoVo customerInfoVo = aresFeignClient.queryInfoByUid(uid);
            log.info("buildRecordingFinish invoke queryInfoByUid end,response[{}]", customerInfoVo == null ? "" : JSON.toJSONString(customerInfoVo));
            if (customerInfoVo != null) {
                uploadRecordingRequest.setClientName(customerInfoVo.getCustomerName());
                caseNumber = customerInfoVo.getCaseNumber();
            }
        }
        userDefinedValues.put("agentNo", agentNo);
        userDefinedValues.put("caseNumber", caseNumber);
        userDefinedValues.put("contactPhone", CycleUtil.toMobile(contactPhone));
        userDefinedValues.entrySet().removeIf(entry -> StringUtils.isEmpty(entry.getValue()));
        pushQualityOrder.setCustomParam(JSON.toJSONString(userDefinedValues));
    }

    public boolean buildTextRequest(PushTextCheckRequest pushTextCheckRequest, PushQualityOrder pushQualityOrder, TextCheckRequest textCheckRequest, Map<String, String> userDefinedValues) {
        String textId = pushTextCheckRequest.getTextId().toString();
        String textType = pushTextCheckRequest.getTextType();
        pushQualityOrder.setDataType(QualityDataTypeEnum.TEXT.getCode());
        pushQualityOrder.setIsManual(Boolean.FALSE);
        pushQualityOrder.setQualityDataId(textId);
        if (QualityDataTypeEnum.MSG_TYPE.getCode().equals(textType)) {
            return buildMsgType(pushQualityOrder, textCheckRequest, textId, userDefinedValues);
        }
        if (QualityDataTypeEnum.WECHAT_TYPE.getCode().equals(textType)) {
            return buildWeChatType(pushQualityOrder, textCheckRequest, textId, userDefinedValues);
        }
        return Boolean.FALSE;
    }

    private boolean buildMsgType(PushQualityOrder pushQualityOrder, TextCheckRequest textCheckRequest,
                                 String textId, Map<String, String> userDefinedValues) {
        pushQualityOrder.setQualityDataSource(QualityDataTypeEnum.SMS.getCode());
        SmsChatRecordMain smsChatRecordMain = smsChatRecordMainBORepository.loadBySessionId(textId);
        if (smsChatRecordMain == null || StringUtils.isBlank(smsChatRecordMain.getStaffId())) {
            log.warn("smsChatRecordMain记录或者staffId为空，数据不合法，结束推送流程 ,textId:{};smsChatRecordMain:{}", textId, JSON.toJSONString(smsChatRecordMain));
            return Boolean.FALSE;
        }
        List<MessageDetail> messages = new ArrayList<>();
        Map<String, String> staff = new HashMap<>();
        userDefinedValues.put("contactPhone", CycleUtil.toMobile(smsChatRecordMain.getMobile()));
        String uid = UNKNOWN_999.equals(smsChatRecordMain.getUid()) ? "" : smsChatRecordMain.getUid();
        pushQualityOrder.setUid(uid);
        pushQualityOrder.setStaffId(smsChatRecordMain.getStaffId());
        staff.put("id", smsChatRecordMain.getStaffId());
        String staffUserName = smsChatRecordMain.getStaffId();
        textCheckRequest.setStart_time(smsChatRecordMain.getBeginTime().getTime() / 1000);
        textCheckRequest.setEnd_time(smsChatRecordMain.getEndTime().getTime() / 1000);
        List<SmsChatRecordDetail> smsChatRecordDetailList = smsChatRecordDetailBORepository.loadBySessionId(textId);
        smsChatRecordDetailList.forEach(item -> {
            StringBuilder idBuild = new StringBuilder();
            idBuild.append("sms");
            idBuild.append(item.getId());
            MessageDetail messageDetail = MessageDetail.builder()
                    .id(idBuild.toString())
                    .message(item.getContent())
                    .message_type(QualityDataTypeEnum.TEXT.getCode())
                    .timestamp(item.getSendTime().getTime() / 1000)
                    .speaker_type(item.getRole())
                    .build();
            messages.add(messageDetail);
        });
        buildTextFinish(textCheckRequest, messages, uid, staffUserName, staff, userDefinedValues, smsChatRecordMain.getMobile());
        return Boolean.TRUE;
    }

    private boolean buildWeChatType(PushQualityOrder pushQualityOrder, TextCheckRequest textCheckRequest,
                                    String textId, Map<String, String> userDefinedValues) {
        pushQualityOrder.setQualityDataSource(QualityDataTypeEnum.WECHAT.getCode());
        WechatChatRecordMain wechatChatRecordMain = wechatChatRecordMainBORepository.loadBySessionId(textId);
        if (wechatChatRecordMain == null || StringUtils.isBlank(wechatChatRecordMain.getStaffId())) {
            log.warn("wechatChatRecordMain或者staffId为空，数据不合法结束推送流程,textId:{}; wechatChatRecordMain:{}", textId, JSON.toJSONString(wechatChatRecordMain));
            return Boolean.FALSE;
        }
        List<MessageDetail> messages = new ArrayList<>();
        Map<String, String> staff = new HashMap<>();
        userDefinedValues.put("contactPhone", CycleUtil.toMobile(wechatChatRecordMain.getMobile()));
        String uid = UNKNOWN_999.equals(wechatChatRecordMain.getUid()) ? "" : wechatChatRecordMain.getUid();
        pushQualityOrder.setUid(uid);
        pushQualityOrder.setStaffId(wechatChatRecordMain.getStaffId());
        staff.put("id", wechatChatRecordMain.getStaffId());
        String staffUserName = wechatChatRecordMain.getStaffId();
        textCheckRequest.setStart_time(wechatChatRecordMain.getBeginTime().getTime() / 1000);
        textCheckRequest.setEnd_time(wechatChatRecordMain.getEndTime().getTime() / 1000);
        List<WechatChatRecordDetail> wechatChatRecordDetails = wechatChatRecordDetailBORepository.loadBySessionId(textId);
        wechatChatRecordDetails.forEach(item -> {
            StringBuilder idBuild = new StringBuilder();
            idBuild.append("wx");
            idBuild.append(item.getId());
            MessageDetail messageDetail = MessageDetail.builder()
                    .id(idBuild.toString())
                    .timestamp(item.getSendTime().getTime() / 1000)
                    .speaker_type(item.getRole())
                    .build();
            if (WechatMsgTypeEnum.VIDEO.getClassify().equals(item.getContentType())) {
                messageDetail.setMessage(FILE_DESC);
                messageDetail.setMessage_type(QualityDataTypeEnum.TEXT.getCode());
            } else if (WechatMsgTypeEnum.VOICE_OR_VIDEO_CALLS.getClassify().equals(item.getContentType())) {
                messageDetail.setMessage(VEDIO_DESC);
                messageDetail.setMessage_type(QualityDataTypeEnum.TEXT.getCode());
            } else if ((WechatMsgTypeEnum.PIC.getClassify().equals(item.getContentType()) || WechatMsgTypeEnum.VOICE.getClassify().equals(item.getContentType())) && StringUtils.isEmpty(item.getContent())) {
                messageDetail.setMessage(OSS_ERROR_DESC);
                messageDetail.setMessage_type(QualityDataTypeEnum.TEXT.getCode());
            } else {
                messageDetail.setMessage(item.getContent());
                messageDetail.setMessage_type(item.getContentType());
            }
            //产品需求，考虑到 微信打招呼的可能可以空的 ，但是送检循环时循环遇到空串报错 ，我们在送检动作里做下兼容 ，遇到文本类型且空串的 ，请求循环接口特殊处理，文案给“空串ERROE”
            if("text".equals(item.getContentType()) && StringUtils.isBlank(item.getContent())){
                messageDetail.setMessage("空串ERROR");
            }
            messages.add(messageDetail);
        });
        buildTextFinish(textCheckRequest, messages, uid, staffUserName, staff, userDefinedValues, wechatChatRecordMain.getMobile());
        return Boolean.TRUE;
    }

    private void buildTextFinish(TextCheckRequest textCheckRequest, List<MessageDetail> messages, String uid, String staffUserName,
                                 Map<String, String> staff, Map<String, String> userDefinedValues, String phone) {
        if (StringUtils.isNotEmpty(uid)) {
            log.info("buildTextFinish invoke queryInfoByUid begin,uid[{}]", uid);
            CustomerInfoVo customerInfoVo = aresFeignClient.queryInfoByUid(uid);
            log.info("buildTextFinish invoke queryInfoByUid end,response[{}]", customerInfoVo == null ? "" : JSON.toJSONString(customerInfoVo));
            if (customerInfoVo != null) {
                String caseNumber = customerInfoVo.getCaseNumber();
                userDefinedValues.put("caseNumber", caseNumber);
            }
            if (StringUtils.isNotEmpty(phone)) {
                log.info("buildTextFinish invoke queryContactByUidAndPhone begin, phone[{}],uid[{}]", userDefinedValues.get("contactPhone"), uid);
                List<ContactInfoVo> contactInfoVos = aresFeignClient.queryContactByUidAndPhone(phone, uid);
                log.info("buildTextFinish invoke queryContactByUidAndPhone end,response[{}]", CollectionUtils.isEmpty(contactInfoVos) ? "" : JSON.toJSONString(contactInfoVos));
                if (CollectionUtils.isNotEmpty(contactInfoVos)) {
                    userDefinedValues.put("contactName", contactInfoVos.get(0).getContName());
                }
            }
        } else {
            log.info("text push uid is not vaild,caseNumber and contactName can not load,uid[{}]", uid);
        }
        log.info("pushQualityOrderService invoke getUserByUserName begin,staffUserName[{}]", staffUserName);
        DeptStaffResp deptStaffResp = aresFeignClient.getUserByUserName(staffUserName);
        log.info("pushQualityOrderService invoke getUserByUserName end,response[{}]", deptStaffResp == null ? "" : JSON.toJSONString(deptStaffResp));
        if (deptStaffResp != null) {
            String agentNo = deptStaffResp.getEmployeeNumber();
            userDefinedValues.put("agentNo", agentNo);
            staff.put("name", deptStaffResp.getRealName());
        }
        textCheckRequest.setStaff(staff);
        textCheckRequest.setMessages(messages);
    }

    public void recordingCheck(PushQualityOrder pushQualityOrder, String channel, UploadRecordingRequest uploadRecordingRequest) {
        channel = StringUtils.isEmpty(channel) ? DEFAULT_CHANNEL : channel;
        List<RecordingCheckRequest> requestList = new ArrayList<>();
        RecordingCheckMainRequest request = new RecordingCheckMainRequest();
        request.setData(requestList);
        RecordingCheckRequest recordingCheckRequest = new RecordingCheckRequest();
        Map<String, Object> customer = new HashMap<>();
        Map<String, Object> staff = new HashMap<>();
        staff.put("id", uploadRecordingRequest.getStaffId());
        if (StringUtils.isNotEmpty(uploadRecordingRequest.getStaffName())) {
            staff.put("name", uploadRecordingRequest.getStaffName());
        }
        customer.put("id", StringUtils.isNotEmpty(uploadRecordingRequest.getUid()) ? uploadRecordingRequest.getUid() : UNKNOW + pushQualityOrder.getId());
        customer.put("name", StringUtils.isNotEmpty(uploadRecordingRequest.getClientName()) ? uploadRecordingRequest.getClientName() : customer.get("id"));
        recordingCheckRequest.setStaff(staff);
        recordingCheckRequest.setCustomer(customer);
        recordingCheckRequest.setPriority(pushQualityOrder.getPriority());
        recordingCheckRequest.setCategory(pushQualityOrder.getSession());

        String ossPrefix = getOssPrefix(pushQualityOrder.getQualityDataSource());
        recordingCheckRequest.setUrl(ossPrefix + uploadRecordingRequest.getOssUrl());
        recordingCheckRequest.setSource_id(pushQualityOrder.getId().toString());
        recordingCheckRequest.setTimestamp(uploadRecordingRequest.getCallTime());
        recordingCheckRequest.setUser_defined_values(JSON.parseObject(pushQualityOrder.getCustomParam(), Map.class));
        requestList.add(recordingCheckRequest);
        log.info("recordingCheck cycle upload recording request:[{}]", JSON.toJSONString(request));
        AiChannelApiEnum apiChannelEnum = AiChannelApiEnum.PUSH_AUDIO;
        //当前重试次数
        Integer repeatNum = 0;
        //可重试次数
        Integer definedNum = configs.getUploadRecordRepeatNum() == null ? 3 : configs.getUploadRecordRepeatNum();
        CycleUploadRecordingResp cycleUploadRecordingResp = null;
        invokeXunHuanUpload(cycleUploadRecordingResp, channel, apiChannelEnum, JSON.toJSONString(request), pushQualityOrder, repeatNum, definedNum);
        //回调后还会更新，需要精确更新
        PushQualityOrder updateOrder = CycleUtil.getUpdateOrder(pushQualityOrder);
        Integer updateResult = pushQualityOrderBORepository.update(updateOrder);
        if (updateResult <= 0) {
            log.error("recordingCheck update pushQualityOrder error [{}]", JSON.toJSONString(pushQualityOrder));
        }
    }

    /**
     * 获取oss前缀
     * @param dataSource 数据来源
     * @return oss前缀 格式类似于  oss://lattebank-yixun-record-sit/
     */
    private String getOssPrefix(String dataSource) {
        if (QualityDataTypeEnum.GENESYS.getCode().equals(dataSource)) {
            return configs.getGenesysOssPrefix();
         }
        if (QualityDataTypeEnum.DU_YAN.getCode().equals(dataSource)){
            return configs.getDuyanOssPrefix();
        }
        if (QualityDataTypeEnum.WORK_PHONE.getCode().equals(dataSource)){
            return configs.getWorkphoneOssPrefix();
        }
        if (QualityDataTypeEnum.HECC.getCode().equals(dataSource)){
            return configs.getHeccOssPrefix();
        }
        throw new RuntimeException("dataSource is not support");

    }

    private void invokeXunHuanUpload(CycleUploadRecordingResp cycleUploadRecordingResp, String channel, AiChannelApiEnum apiChannelEnum, String param,
                                     PushQualityOrder pushQualityOrder, Integer repeatNum, Integer definedNum) {
        try {
            if (repeatNum <= definedNum) {
                repeatNum++;
                pushQualityOrder.setPushNum(pushQualityOrder.getPushNum() == null ? 1 : pushQualityOrder.getPushNum() + 1);
                cycleUploadRecordingResp = collectionGatewayAdaptor.sendMsg(channel, apiChannelEnum, param, CycleUploadRecordingResp.class);
                log.info("repeatNum:[{}], recordingCheck cycle upload recording response:[{}]", repeatNum, cycleUploadRecordingResp == null ? null : JSON.toJSONString(cycleUploadRecordingResp));
                while (repeatNum <= definedNum && (cycleUploadRecordingResp == null || !cycleUploadRecordingResp.isSuccess())) {
                    repeatNum++;
                    pushQualityOrder.setPushNum(pushQualityOrder.getPushNum() == null ? 1 : pushQualityOrder.getPushNum() + 1);
                    cycleUploadRecordingResp = collectionGatewayAdaptor.sendMsg(channel, apiChannelEnum, param, CycleUploadRecordingResp.class);
                    log.info("repeatNum:[{}], recordingCheck cycle upload recording response:[{}]", repeatNum, cycleUploadRecordingResp == null ? null : JSON.toJSONString(cycleUploadRecordingResp));
                }
                dealPushResponse(cycleUploadRecordingResp, pushQualityOrder, channel, apiChannelEnum.getField(), param);
            } else {
                pushQualityOrder.setPushStatus(Boolean.FALSE);
                cycleUtil.addExternalCallCompensationLog(channel, apiChannelEnum.getField(), param, CompensationBeanNameConstant.PUSH_QUALITY_ORDER_SERVICE, pushQualityOrder.getActionSerial());
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], recordingCheck cycle upload recording error,pushQualityOrder[{}]", repeatNum, JSON.toJSONString(pushQualityOrder), e);
            invokeXunHuanUpload(cycleUploadRecordingResp, channel, apiChannelEnum, param, pushQualityOrder, repeatNum, definedNum);
        }
    }

    private void dealPushResponse(CycleUploadRecordingResp cycleUploadRecordingResp, PushQualityOrder pushQualityOrder, String channel,
                                  String key, String param) {
        if (cycleUploadRecordingResp.isSuccess()) {
            pushQualityOrder.setPushStatus(Boolean.TRUE);
            List<UploadRecordingResp> responseList = cycleUploadRecordingResp.getData();
            if (CollectionUtils.isNotEmpty(responseList)) {
                UploadRecordingResp uploadRecordingResp = responseList.get(0);
                log.info("recordingCheck cycle upload success, resp[{}]", JSON.toJSONString(uploadRecordingResp));
            }
        } else {
            pushQualityOrder.setPushStatus(Boolean.FALSE);
            cycleUtil.addExternalCallCompensationLog(channel, key, param, CompensationBeanNameConstant.PUSH_QUALITY_ORDER_SERVICE, pushQualityOrder.getActionSerial());
        }
    }

    public void textCheck(TextCheckRequest textCheckRequest, String channel, PushQualityOrder pushQualityOrder) {
        textCheckRequest.setSource_id(pushQualityOrder.getId().toString());
        Map<String, String> customer = new HashMap<>();
        String uid = pushQualityOrder.getUid();
        customer.put("id", StringUtils.isEmpty(uid) ? UNKNOW + pushQualityOrder.getId() : uid);
        if (StringUtils.isNotEmpty(uid)) {
            log.info("buildTextFinish invoke queryInfoByUid begin,uid[{}]", uid);
            CustomerInfoVo customerInfoVo = aresFeignClient.queryInfoByUid(uid);
            log.info("buildTextFinish invoke queryInfoByUid end,response[{}]", customerInfoVo == null ? "" : JSON.toJSONString(customerInfoVo));
            if (customerInfoVo != null) {
                customer.put("name", customerInfoVo.getCustomerName());
            } else {
                customer.put("name", customer.get("id"));
            }
        } else {
            customer.put("name", customer.get("id"));
        }
        textCheckRequest.setCustomer(customer);
        channel = StringUtils.isEmpty(channel) ? DEFAULT_CHANNEL : channel;
        log.info("textCheck cycle upload text request:[{}]", JSON.toJSONString(textCheckRequest));
        AiChannelApiEnum apiChannelEnum = AiChannelApiEnum.PUSH_TEXT;
        //当前重试次数
        Integer repeatNum = 0;
        //可重试次数
        Integer definedNum = configs.getUploadRecordRepeatNum() == null ? 3 : configs.getUploadRecordRepeatNum();
        CycleUploadTextResp cycleUploadTextResp = null;
        invokeXunHuanUploadText(cycleUploadTextResp, channel, apiChannelEnum, JSON.toJSONString(textCheckRequest), pushQualityOrder, repeatNum, definedNum);
        //回调后还会更新，需要精确更新
        PushQualityOrder updateOrder = CycleUtil.getUpdateOrder(pushQualityOrder);
        Integer updateResult = pushQualityOrderBORepository.update(updateOrder);
        if (updateResult <= 0) {
            log.error("recordingCheck update pushQualityOrder error [{}]", JSON.toJSONString(pushQualityOrder));
        }
    }

    private void invokeXunHuanUploadText(CycleUploadTextResp cycleUploadTextResp, String channel, AiChannelApiEnum apiChannelEnum, String param,
                                         PushQualityOrder pushQualityOrder, Integer repeatNum, Integer definedNum) {
        try {
            if (repeatNum <= definedNum) {
                repeatNum++;
                pushQualityOrder.setPushNum(pushQualityOrder.getPushNum() == null ? 1 : pushQualityOrder.getPushNum() + 1);
                cycleUploadTextResp = collectionGatewayAdaptor.sendMsg(channel, apiChannelEnum, param, CycleUploadTextResp.class);
                log.info("repeatNum:[{}], textCheck cycle upload recording response:[{}]", repeatNum, cycleUploadTextResp == null ? null : JSON.toJSONString(cycleUploadTextResp));
                while (repeatNum <= definedNum && (cycleUploadTextResp == null || !cycleUploadTextResp.isSuccess())) {
                    repeatNum++;
                    pushQualityOrder.setPushNum(pushQualityOrder.getPushNum() == null ? 1 : pushQualityOrder.getPushNum() + 1);
                    cycleUploadTextResp = collectionGatewayAdaptor.sendMsg(channel, apiChannelEnum, param, CycleUploadTextResp.class);
                    log.info("repeatNum:[{}], textCheck cycle upload recording response:[{}]", repeatNum, cycleUploadTextResp == null ? null : JSON.toJSONString(cycleUploadTextResp));
                }
                dealPushTextResponse(cycleUploadTextResp, pushQualityOrder, channel, apiChannelEnum.getField(), param);
            } else {
                pushQualityOrder.setPushStatus(Boolean.FALSE);
                cycleUtil.addExternalCallCompensationLog(channel, apiChannelEnum.getField(), param, CompensationBeanNameConstant.PUSH_TEXT_SERVICE, pushQualityOrder.getActionSerial());
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], textCheck cycle upload recording error,pushQualityOrder[{}]", repeatNum, JSON.toJSONString(pushQualityOrder), e);
            invokeXunHuanUploadText(cycleUploadTextResp, channel, apiChannelEnum, param, pushQualityOrder, repeatNum, definedNum);
        }
    }

    private void dealPushTextResponse(CycleUploadTextResp cycleUploadTextResp, PushQualityOrder pushQualityOrder, String channel,
                                      String key, String param) {
        if (cycleUploadTextResp.isSuccess()) {
            pushQualityOrder.setPushStatus(Boolean.TRUE);
        } else {
            pushQualityOrder.setPushStatus(Boolean.FALSE);
            cycleUtil.addExternalCallCompensationLog(channel, key, param, CompensationBeanNameConstant.PUSH_TEXT_SERVICE, pushQualityOrder.getActionSerial());
        }
    }


    public boolean staffIdIsNull(String textId, String textType) {
        if (QualityDataTypeEnum.MSG_TYPE.getCode().equals(textType)) {
            SmsChatRecordMain smsChatRecordMain = smsChatRecordMainBORepository.loadBySessionId(textId);
            if (smsChatRecordMain == null || StringUtils.isBlank(smsChatRecordMain.getStaffId())) {
                log.warn("smsChatRecordMain记录或者staffId为空，数据不合法，结束推送流程 ,textId:{};smsChatRecordMain:{}", textId, JSON.toJSONString(smsChatRecordMain));
                return true;
            }
        } else if (QualityDataTypeEnum.WECHAT_TYPE.getCode().equals(textType)) {
            WechatChatRecordMain wechatChatRecordMain = wechatChatRecordMainBORepository.loadBySessionId(textId);
            if (wechatChatRecordMain == null || StringUtils.isBlank(wechatChatRecordMain.getStaffId())) {
                log.warn("wechatChatRecordMain或者staffId为空，数据不合法结束推送流程,textId:{}; wechatChatRecordMain:{}", textId, JSON.toJSONString(wechatChatRecordMain));
                return true;
            }
        }
        return false;
    }


    /**
     * 查询短信或微信文本中联系人类型（本人、联系人 。。。）
     *
     * @param textId   文本id wechat_chat_record_main主键
     * @param textType 文本类型  QualityDataTypeEnum#MSG_TYPE and  QualityDataTypeEnum#WECHAT_TYPE
     * @return 联系人类型
     */
    public String getContactType(String textId, String textType) {
        String contactType = CONTACT_TYPE_DEFAULT;
        String uid = null;
        String mobile = null;
        if (QualityDataTypeEnum.MSG_TYPE.getCode().equals(textType)) {
            SmsChatRecordMain smsChatRecordMain = smsChatRecordMainBORepository.loadBySessionId(textId);
            log.info("textId:{};smsChatRecordMain:{}", textId, JSON.toJSONString(smsChatRecordMain));
            uid = Objects.nonNull(smsChatRecordMain) ? smsChatRecordMain.getUid() : "";
            mobile = Objects.nonNull(smsChatRecordMain) ? smsChatRecordMain.getMobile() : "";
        } else if (QualityDataTypeEnum.WECHAT_TYPE.getCode().equals(textType)) {
            WechatChatRecordMain wechatChatRecordMain = wechatChatRecordMainBORepository.loadBySessionId(textId);
            log.info("textId:{};wechatChatRecordMain:{}", textId, JSON.toJSONString(wechatChatRecordMain));
            uid = Objects.nonNull(wechatChatRecordMain) ? wechatChatRecordMain.getUid() : "";
            mobile = Objects.nonNull(wechatChatRecordMain) ? wechatChatRecordMain.getMobile() : "";
        }
        if (StringUtils.isAnyBlank(uid, mobile)) {
            return contactType;
        }
        try {
            log.info("invoke collection getContactRelationByUidAndMobile req, uid:{};mobile:{}", uid, mobile);
            contactType = featureKeyFeignClient.getContactRelationByUidAndMobile(uid, mobile);
            log.info("invoke collection getContactRelationByUidAndMobile result, uid:{};mobile:{};contactType:{}", uid, mobile, contactType);
        } catch (Exception e) {
            log.error("uid:{};mobile:{};invoke collection getContactRelationByUidAndMobile exception", uid, mobile, e);
        }
        return contactType;
    }
}

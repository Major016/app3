package cn.caijiajia.collectioncore.service.workphone;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.common.resp.cycle.MobileAccountMainResponse;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.domain.bo.*;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CallInOutEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.ResponseEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.producer.WorkPhoneRecordFinishProducer;
import cn.caijiajia.collectioncore.service.cycle.PushQualityOrderService;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.util.CycleUtil;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.util.Date;

import static cn.caijiajia.collectioncore.domain.constants.KnowledgeRecordInfoConstants.APPLICATION_NAME_AOCHUANG;
import static cn.caijiajia.collectioncore.domain.constants.KnowledgeRecordInfoConstants.JOB_TYPE_AOCHUANG;
import static cn.caijiajia.collectioncore.domain.constants.KnowledgeRecordInfoConstants.SOURCE_AOCHUANG;
import static cn.caijiajia.collectioncore.domain.constants.KnowledgeRecordInfoConstants.TENANT_DH;

@Service
@Slf4j
public class WorkPhoneVoiceFileService {

    @Autowired
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Value("${collection.oss.aochuang.bucketName}")
    private String aochuangBucketName;


    @Autowired
    private OssService ossService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Value("${collection.oss.bucketName}")
    private String bucketName;

    @Value("${aochuang.oss.domain}")
    private String aochuangOssDomain;

    @Value("${aochuang.oss.account}")
    private String aochuangOssAccount;

    @Autowired
    private WorkPhoneRecordFinishProducer workPhoneRecordFinishProducer;

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private WorkPhoneProducer workPhoneProducer;


    public void upLoadSoundRecord(WorkPhoneCallRecord callRecord) {
        // 获取源录音文件
        if (StringUtils.isNotBlank(callRecord.getRecordFileUrl())) {
            File recordFile = getRecordFile(callRecord.getRecordFileUrl());
            String folderName = "aochuang/voice/records/" + DateUtils.convert2Str(new Date(), DateUtils.YMD);
            // 上传录音文件
            boolean result = uploadRecordFile(folderName, recordFile);
            if (result) {
                callRecord.setRecordFileDownloadStatus("DONE");
                callRecord.setOssRecordFileUrl(folderName + "/" + recordFile.getName());
            } else {
                callRecord.setRecordFileDownloadStatus("FAIL");
            }

            callRecord.setUpdatedAt(new Date());
            workPhoneCallRecordMapper.updateByPrimaryKey(callRecord);

            /**
             * 录音上传成功后两步骤：
             * 1：推送质检，调用经营活动引擎 collectionegine 发起质检任务
             * 2：同步录音信息到录音库中
             */
            if (result) {
                if (TenantEnum.TENANT_DX.getCode().equals(ParameterThreadLocal.getTenantCode())) {
                    workPhoneProducer.sendDxWorkPhoneAudioUploadMsg(WorkPhoneAudioResultMsg.builder()
                            .callId(callRecord.getCallId())
                            .taskId(callRecord.getWorkPhoneTaskId())
                            .uid(callRecord.getUid())
                            .bucketName(bucketName)
                            .ossUrl(callRecord.getOssRecordFileUrl())
                            .callType(callRecord.getCallType())
                            .build());
                } else {
                    // 推送录音质检
                    try {
                        pushRecordCheck(callRecord);
                    } catch (Exception e) {
                        log.error("upload record success and push record check error", e);
                    }
                    // 奥创录音同步到录音库Knownledgebase中回滚开关
                    if (Boolean.TRUE.equals(switchConfigs.getAoChuangRecordSwitch())) {
                        //发送录音到录音库
                        try {
                            sendRecordMsg(callRecord);
                        } catch (Exception e) {
                            log.warn("发送【奥创】【录音MQ消息】至【录音库】失败!", e);
                        }
                    }
                }
            }
        }

    }

    public void pushRecordCheck(WorkPhoneCallRecord callRecord) {
        if (Boolean.TRUE.equals(switchConfigs.getWorkPhoneSwitch())) {
            String talkLength = callRecord.getTalkLength();
            // 是否呼出
            Integer callType = callRecord.getCallType();
            Boolean isCallOut = CallInOutEnum.isCallOut(callType);
            // 组装
            Long contactId = this.getContactIdByCallId(callRecord.getCallId());
            MoreInformation moreInformation = MoreInformation.builder()
                    .callTime(callRecord.getCallTime() == null ? callRecord.getCreatedAt() : callRecord.getCallTime())
                    .talkLength(CycleUtil.isNumeric(talkLength) ? CycleUtil.secondsToTime(Integer.parseInt(talkLength)) : talkLength)
                    .uid(StringUtils.isEmpty(callRecord.getUid()) ? PushQualityOrderService.UNKNOWN_999 : callRecord.getUid())
                    .phone(isCallOut != null && isCallOut ? callRecord.getDnis() : callRecord.getAni())
                    .contactId(contactId)
                    .build();
            PushQualityMsg pushQualityMsg = PushQualityMsg.builder()
                    .callId(callRecord.getExternalCallId())
                    .source(QualityDataTypeEnum.WORK_PHONE.getCode())
                    .ossUrl(callRecord.getOssRecordFileUrl())
                    .build();
            String callTime = callRecord.getCallTime() == null ? DateUtils.convert2Str(callRecord.getCreatedAt(), DateUtils.YMDHMS2) : DateUtils.convert2Str(callRecord.getCallTime(), DateUtils.YMDHMS2);
            log.info("workPhoneVoiceFileService invoke queryAccountInfoByDeviceOwnerId begin,deviceOwnerId[{}],callTime[{}]", callRecord.getDeviceOwnerId(), callTime);
            MobileAccountMainResponse mobileAccountMainResponse = aresFeignClient.queryAccountInfoByDeviceOwnerId(callRecord.getDeviceOwnerId(), callTime);
            log.info("workPhoneVoiceFileService invoke queryAccountInfoByDeviceOwnerId end,response[{}]", mobileAccountMainResponse == null ? "" : JSON.toJSONString(mobileAccountMainResponse));
            if (mobileAccountMainResponse != null && mobileAccountMainResponse.getData() != null && mobileAccountMainResponse.getCode() == ResponseEnum.SUCCESS.getCode()) {
                String staffUserName = mobileAccountMainResponse.getData().getStaffUserName();
                if (StringUtils.isNotEmpty(staffUserName)) {
                    moreInformation.setStaffId(staffUserName);
                    pushQualityMsg.setMoreInformation(moreInformation);
                    log.info("workPhone recording is uploaded, send MQ,param[{}]", JSON.toJSONString(pushQualityMsg));
                    workPhoneRecordFinishProducer.sendRecordingFinishResultMsgEvent(pushQualityMsg);
                } else {
                    log.error("workPhone recording upload error,staffUserName is null,deviceOwnerId[{}],callTime[{}]", callRecord.getDeviceOwnerId(), callTime);
                }
            } else {
                log.error("workPhone recording upload error,staffUserName is null,deviceOwnerId[{}],callTime[{}]", callRecord.getDeviceOwnerId(), callTime);
            }
        }
    }

    /**
     * 获取联系人Id
     *
     * @param callId 通话Id
     * @return Long
     */
    private Long getContactIdByCallId(String callId) {
        if (StringUtils.isBlank(callId)) {
            return null;
        }
        PushQualityMsg pushQualityMsg = aresFeignClient.queryCallRecordForQIByCall(callId);
        if (pushQualityMsg == null) {
            return null;
        }
        MoreInformation moreInformation = pushQualityMsg.getMoreInformation();
        if (moreInformation == null) {
            return null;
        }
        return moreInformation.getContactId();
    }

    /**
     * 获取录音文件
     *
     * @param recordFileUrl
     * @return
     */
    public File getRecordFile(String recordFileUrl) {
        String ossUrl = StringUtils.substringAfterLast(recordFileUrl, aochuangOssDomain);
        String fileName = StringUtils.substringAfterLast(ossUrl, "/");
        AliyunVaultContext.setAccount(aochuangOssAccount);
        File file = new File(fileName);
        try (InputStream inputStream = ossService.downloadFile(aochuangBucketName, ossUrl)) {
            FileUtils.copyToFile(inputStream, file);
        } catch (Exception e) {
            log.error("从奥创oss桶下载录音文件异常,bucketName:{},url:{},", aochuangBucketName, ossUrl, e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
        return file;
    }


    /**
     * 上传录音文件
     *
     * @param folderName
     * @param file
     * @return
     */
    public boolean uploadRecordFile(String folderName, File file) {
        boolean result = false;
        try {
            result = ossService.uploadFile(bucketName, folderName, file);
        } catch (Exception e) {
            log.error("上传工作手机录音文件异常,path:{},fileName:{}", folderName, file.getName(), e);
        }
        return result;
    }


    /**
     * 发送MQ消息给录音库
     * http://wiki.caijj.net/pages/viewpage.action?pageId=230315757
     *
     * @param workPhoneCallRecord
     */
    public void sendRecordMsg(WorkPhoneCallRecord workPhoneCallRecord) {
        // 包装发送的消息体
        RecordMainInfoBo workPhoneAudioRecordBo = packageEntity(workPhoneCallRecord);
        workPhoneRecordFinishProducer.sendAudioRecordMsg(workPhoneAudioRecordBo);
    }

    /**
     * 包装MQ数据
     *
     * @param workPhoneCallRecord
     * @return
     */
    private RecordMainInfoBo packageEntity(WorkPhoneCallRecord workPhoneCallRecord) {
        // 通过ARES 获取 坐席用户名、坐席真实姓名、坐席类型

        String userUid = "";
        String staffRealName = "";
        String staffType = "";

        String callTime = workPhoneCallRecord.getCallTime() == null ? DateUtils.convert2Str(workPhoneCallRecord.getCreatedAt(), DateUtils.YMDHMS2) : DateUtils.convert2Str(workPhoneCallRecord.getCallTime(), DateUtils.YMDHMS2);
        log.info("workPhoneVoiceFileService 调用 ares API : queryAccountInfoByDeviceOwnerId 开始, deviceOwnerId[{}],callTime[{}]",
                workPhoneCallRecord.getDeviceOwnerId(), callTime);
        MobileAccountMainResponse mobileAccountMainResponse = aresFeignClient.queryAccountInfoByDeviceOwnerId(workPhoneCallRecord.getDeviceOwnerId(), callTime);
        log.info("workPhoneVoiceFileService 调用 ares API : queryAccountInfoByDeviceOwnerId 结束, 返回[{}]", JSON.toJSONString(mobileAccountMainResponse));

        if (mobileAccountMainResponse != null && mobileAccountMainResponse.getData() != null && mobileAccountMainResponse.getCode() == ResponseEnum.SUCCESS.getCode()) {
            userUid = mobileAccountMainResponse.getData().getUserUid();
            staffRealName = mobileAccountMainResponse.getData().getStaffRealName();
            staffType = mobileAccountMainResponse.getData().getStaffType();
            if (!(StringUtils.isNotEmpty(userUid) && StringUtils.isNotEmpty(staffRealName) && StringUtils.isNotEmpty(staffType))) {
                log.warn("workPhone MobileAccountMainResponse 错误, 其中 userUid/staffRealName/staffType 之一为空,deviceOwnerId[{}],callTime[{}]", workPhoneCallRecord.getDeviceOwnerId(), callTime);
            }
        } else {
            log.warn("workPhone MobileAccountMainResponse 错误, MobileAccountMainResponse 消息体异常！deviceOwnerId[{}],callTime[{}]", workPhoneCallRecord.getDeviceOwnerId(), callTime);
        }

        String ani = StringUtils.isNotEmpty(workPhoneCallRecord.getAni()) ? workPhoneCallRecord.getAni() : "NULL";
        String dnis = StringUtils.isNotEmpty(workPhoneCallRecord.getDnis()) ? workPhoneCallRecord.getDnis() : "NULL";

        RecordMainInfoBo workPhoneAudioRecordBo = new RecordMainInfoBo();
        workPhoneAudioRecordBo.setCallId(workPhoneCallRecord.getCallId());
        workPhoneAudioRecordBo.setApplicationName(APPLICATION_NAME_AOCHUANG);
        workPhoneAudioRecordBo.setSource(SOURCE_AOCHUANG);
        workPhoneAudioRecordBo.setOssUrl(workPhoneCallRecord.getOssRecordFileUrl());
        workPhoneAudioRecordBo.setBucketName(bucketName);
        workPhoneAudioRecordBo.setJobType(JOB_TYPE_AOCHUANG);
        workPhoneAudioRecordBo.setCallType(convertCallTypeToKnowledge(workPhoneCallRecord.getCallType()));
        workPhoneAudioRecordBo.setTenant(TENANT_DH);


        MoreInformationBo moreInformationBo = MoreInformationBo.builder()
                .uid(workPhoneCallRecord.getUid())
                .callTime(workPhoneCallRecord.getCallTime())
                .beginTime(workPhoneCallRecord.getAnswerTime())
                .endTime(workPhoneCallRecord.getEndTime())
                .userId(userUid)
                .staffRealName(staffRealName)
                .staffType(staffType).dnis(dnis).ani(ani)
                .talkLengthSecond(workPhoneCallRecord.getTalkLength())
                .build();

        workPhoneAudioRecordBo.setMoreInformation(moreInformationBo);

        return workPhoneAudioRecordBo;
    }

    /**
     * 奥创工作手机【呼叫字段】映射到【录音库】
     *
     * @param code
     * @return
     */
    public static String convertCallTypeToKnowledge(Integer code) {
        if (null == code) {
            log.warn("奥创手机外呼callType 不应为空!");
            return null;
        }

        switch (code) {
            case 4:
                return "MOBILECALLIN";
            case 5:
                return "MOBILECALLOUT";
            default:
                log.warn("奥创手机外呼callType，类型转换失败！存在异常类型:{}", code);
                return null;
        }
    }
}

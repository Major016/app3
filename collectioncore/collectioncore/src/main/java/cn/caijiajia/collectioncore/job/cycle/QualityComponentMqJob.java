package cn.caijiajia.collectioncore.job.cycle;

import cn.caijiajia.collectioncore.domain.bo.PushQualityMsg;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordMain;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.WechatChatRecordMain;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneRecordFinishProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordMainBORepository;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordMainBORepository;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneVoiceFileService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/08/29
 */
@Slf4j
@JobInfo(jobName = "qualityComponentMqJob")
public class QualityComponentMqJob extends JobExecutor {

    @Autowired
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;

    @Autowired
    private WorkPhoneVoiceFileService workPhoneVoiceFileService;

    @Autowired
    private SmsChatRecordMainBORepository smsChatRecordMainBORepository;

    @Autowired
    private SmsChatRecordDetailBORepository smsChatRecordDetailBORepository;

    @Autowired
    private WechatChatRecordMainBORepository wechatChatRecordMainBORepository;

    @Autowired
    private WechatChatRecordDetailBORepository wechatChatRecordDetailBORepository;

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private WorkPhoneRecordFinishProducer workPhoneRecordFinishProducer;

    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isEmpty(externalData)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        Map<String, List<String>> componentMap = JSON.parseObject(externalData, new TypeReference<Map<String, List<String>>>() {
        });
        for (Map.Entry<String, List<String>> entry : componentMap.entrySet()) {
            sendMqByType(entry.getKey(), entry.getValue());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void sendMqByType(String type, List<String> sourceId) {
        sourceId.forEach(item -> {
            if (QualityDataTypeEnum.WECHAT.getCode().equals(type)) {
                buildWeChatMqInfo(item);
            } else if (QualityDataTypeEnum.SMS.getCode().equals(type)) {
                buildSmsMqInfo(item);
            } else if (QualityDataTypeEnum.GENESYS.getCode().equals(type)) {
                buildGenesysMqInfo(item);
            } else if (QualityDataTypeEnum.WORK_PHONE.getCode().equals(type)) {
                buildWorkPhoneMqInfo(item);
            } else {
                return;
            }
        });
    }

    private void buildGenesysMqInfo(String callId) {
        log.info("component genesys mq,param[{}]", callId);
        PushQualityMsg pushQualityMsg = aresFeignClient.queryCallRecordForQIByCall(callId);
        log.info("component genesys mq,response[{}]", Objects.isNull(pushQualityMsg) ? null : JSON.toJSONString(pushQualityMsg));
        if (Objects.nonNull(pushQualityMsg)) {
            workPhoneRecordFinishProducer.sendRecordingFinishResultMsgEvent(pushQualityMsg);
        }
    }

    private void buildWorkPhoneMqInfo(String externalCallId) {
        WorkPhoneCallRecord callRecord = workPhoneCallRecordBoRepository.getWorkPhoneCallRecordByExternalCallId(externalCallId);
        if (Objects.nonNull(callRecord)) {
            workPhoneVoiceFileService.pushRecordCheck(callRecord);
        }
    }

    private void buildSmsMqInfo(String smsId) {
        SmsChatRecordMain smsChatRecordMain = smsChatRecordMainBORepository.loadBySessionId(smsId);
        if (Objects.nonNull(smsChatRecordMain)) {
            smsChatRecordDetailBORepository.sendTextMq(smsChatRecordMain);
        }
    }

    private void buildWeChatMqInfo(String weChatId) {
        WechatChatRecordMain wechatChatRecordMain = wechatChatRecordMainBORepository.loadBySessionId(weChatId);
        if (Objects.nonNull(wechatChatRecordMain)) {
            wechatChatRecordDetailBORepository.sendTextMq(wechatChatRecordMain);
        }
    }

}

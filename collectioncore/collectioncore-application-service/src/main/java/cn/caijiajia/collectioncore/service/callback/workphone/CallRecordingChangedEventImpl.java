package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.common.req.WorkPhoneChangedCallBackReq;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author wdy
 * @date 2022-07-05
 */
@Service
@Slf4j
public class CallRecordingChangedEventImpl implements WorkPhoneCallBackEvent {

    @Resource
    private WorkPhoneCallRecordStructMapper workPhoneCallRecordStructMapper;
    @Resource
    private WorkPhoneProducer workPhoneProducer;
    @Resource
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;
    @Resource
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Autowired
    private WorkPhoneService workPhoneService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Override
    public void deal(String messageBody) {
        WorkPhoneChangedCallBackReq workPhoneChangedCallBackReq = JSON.parseObject(messageBody, WorkPhoneChangedCallBackReq.class);
        log.info("奥创CallRecordingChangedEvent事件返回resp:{}", workPhoneChangedCallBackReq);
        if (StringUtils.isEmpty(workPhoneChangedCallBackReq.getCallId())) {
            return;
        }
        //判断租户
        String tenant = workPhoneService.loadTenantByTenantId(workPhoneChangedCallBackReq.getTenantId());
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            ParameterThreadLocal.setTenantCode(TenantEnum.TENANT_DX.getCode());
        }
        WorkPhoneCallRecord callRecord = workPhoneCallRecordBoRepository.getWorkPhoneCallRecordByExternalCallId(workPhoneChangedCallBackReq.getExternalCallId());
        String callId = callRecord.getCallId();

        callRecord.setCallId(workPhoneChangedCallBackReq.getCallId());
        callRecord.setUid(workPhoneChangedCallBackReq.getUid());

        Date answerTime = workPhoneChangedCallBackReq.getAnswerTime();
        Date endTime = workPhoneChangedCallBackReq.getEndTime();
        String recordFileUrl = workPhoneChangedCallBackReq.getRecordFileUrl();

        if (answerTime != null) {
            callRecord.setAnswerTime(answerTime);
        }
        if (endTime != null) {
            callRecord.setEndTime(endTime);
        }
        if (!StringUtils.isEmpty(recordFileUrl)) {
            callRecord.setRecordFileUrl(recordFileUrl);
        }
        // 计算振铃时长
        Date callTime = callRecord.getCallTime();
        long ringLengthMillis = 0;
        if(callTime !=null && answerTime != null){
            ringLengthMillis = (answerTime.getTime() - callTime.getTime()) / 1000;
            callRecord.setRingLength(String.valueOf(ringLengthMillis));
        }

        workPhoneCallRecordMapper.updateByPrimaryKey(callRecord);
        // 发送电话流水结果消息
        if (StringUtils.isBlank(callRecord.getCallId())) {
            return;
        }
        WorkPhoneCallRecordResultMsg workPhoneCallRecordResultMsg = workPhoneCallRecordStructMapper.mapCallRecordResultMsg(callRecord);
        workPhoneCallRecordResultMsg.setRecordFileUrl(null);

        //如果是电销发送电销话务回调消息
        if (switchConfigs.getDxWorkPhoneChangeEventSwitch()
                && TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            WorkPhoneCallRecord workPhoneCallRecord = workPhoneCallRecordBoRepository.getWorkPhoneCallRecordByCallId(workPhoneCallRecordResultMsg.getCallId());
            if (workPhoneCallRecord.getCallType() == null || workPhoneCallRecord.getCallTime() == null || workPhoneCallRecord.getAnswerTime() == null ||
                    workPhoneCallRecord.getEndTime() == null || StringUtils.isAnyBlank(workPhoneCallRecord.getCallId(), workPhoneCallRecord.getRingingResult(), workPhoneCallRecord.getTalkLength())) {
                log.warn("工作手机回调数据缺失不发送消息[{}]", JSON.toJSONString(workPhoneCallRecord));
                return;
            }
            workPhoneProducer.sendDxWorkPhoneCallbackMsg(workPhoneCallRecord);
        } else {
            if(StringUtils.isBlank(callId)){
                workPhoneProducer.sendCallRecordResultMsg(workPhoneCallRecordResultMsg);
            }else {
                workPhoneProducer.sendCallRecordChangeResultMsg(workPhoneCallRecordResultMsg);
            }
        }
    }
}

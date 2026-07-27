package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.common.req.WorkPhoneCallBackReq;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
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

/**
 * 通话流水创建事件，用于补全电话流水CallRecordingCreatedEvent
 *
 * @author xiongzixuan.
 * @date 2022/3/18.
 */
@Service
@Slf4j
public class CallRecordingCreatedEventImpl implements WorkPhoneCallBackEvent {

    @Autowired
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;

    @Resource
    private WorkPhoneCallRecordStructMapper workPhoneCallRecordStructMapper;

    @Autowired
    private WorkPhoneProducer workPhoneProducer;

    @Autowired
    private WorkPhoneService workPhoneService;

    @Override
    public void deal(String messageBody) {
        WorkPhoneCallBackReq workPhoneCallBackReq = JSON.parseObject(messageBody, WorkPhoneCallBackReq.class);
        log.info("CallRecordingCreatedEvent msg[{}]", JSON.toJSONString(workPhoneCallBackReq));
        //判断租户
        String tenant = workPhoneService.loadTenantByTenantId(workPhoneCallBackReq.getTenantId());
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            ParameterThreadLocal.setTenantCode(TenantEnum.TENANT_DX.getCode());
        }
        // 请求参数转换成Do,更新或保存数据库
        WorkPhoneCallRecord workPhoneCallRecord = workPhoneCallRecordStructMapper.mapCallRecord(workPhoneCallBackReq);
        workPhoneCallRecord.setCallMode(2);
        log.info("通话流水创建事件，更新或保存数据库，workPhoneCallRecord:{}", JSON.toJSONString(workPhoneCallRecord));
        workPhoneCallRecordBoRepository.saveOrUpdateCallRecord(workPhoneCallRecord);
        // 发送电话流水结果消息
        if (StringUtils.isBlank(workPhoneCallRecord.getCallId())) {
            return;
        }
        WorkPhoneCallRecordResultMsg workPhoneCallRecordResultMsg = workPhoneCallRecordStructMapper.mapCallRecordResultMsg(workPhoneCallRecord);
        workPhoneCallRecordResultMsg.setRecordFileUrl(null);

        //如果是电销发送电销话务回调消息
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            WorkPhoneCallRecord existWorkPhoneCallRecord = workPhoneCallRecordBoRepository.getWorkPhoneCallRecordByCallId(workPhoneCallRecordResultMsg.getCallId());
            if ("已接通".equals(existWorkPhoneCallRecord.getRingingResult()) && (existWorkPhoneCallRecord.getCallType() == null || existWorkPhoneCallRecord.getCallTime() == null || existWorkPhoneCallRecord.getAnswerTime() == null ||
                    existWorkPhoneCallRecord.getEndTime() == null || StringUtils.isAnyBlank(existWorkPhoneCallRecord.getCallId(), existWorkPhoneCallRecord.getRingingResult(), existWorkPhoneCallRecord.getTalkLength()))) {
                log.warn("已接通工作手机回调数据缺失不发送消息[{}]", JSON.toJSONString(existWorkPhoneCallRecord));
                return;
            }
            workPhoneProducer.sendDxWorkPhoneCallbackMsg(existWorkPhoneCallRecord);
        } else {
            workPhoneProducer.sendCallRecordResultMsg(workPhoneCallRecordResultMsg);
        }
    }
}

package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.common.req.WorkPhoneTaskInfoReq;
import cn.caijiajia.collectioncore.config.structmap.PcPhoneMsgStructMapper;
import cn.caijiajia.collectioncore.domain.bo.ShutdownOrRestartResultMsg;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.domain.enums.WorkPhoneOperateTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneShutdownOrRestartRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneShutdownOrRestartRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneService;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.telmarketcore.common.req.WorkPhoneErrorReq;
import cn.caijiajia.telmarketcore.feignclient.CallFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;


/**
 * 设备操作任务返回事件
 *
 * @author xiongzixuan.
 * @date 2022/3/18.
 */
@Service
@Slf4j
public class DeviceCustomOperateResultEventImpl implements WorkPhoneCallBackEvent {

    @Autowired
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;

    @Autowired
    private WorkPhoneProducer workPhoneProducer;

    @Resource
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Resource
    private WorkPhoneShutdownOrRestartRecordMapper shutdownOrRestartRecordMapper;
    @Resource
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;
    @Resource
    private PcPhoneMsgStructMapper pcPhoneMsgStructMapper;

    @Autowired
    private WorkPhoneService workPhoneService;

    @Autowired
    private CallFeignClient callFeignClient;

    @Override
    public void deal(String messageBody) {
        WorkPhoneTaskInfoReq workPhoneTaskInfoReq = JSON.parseObject(messageBody, WorkPhoneTaskInfoReq.class);
        log.info("DeviceCustomOperateResultEvent msg[{}]", JSON.toJSONString(workPhoneTaskInfoReq));
        // 只处理失败的任务
        if (workPhoneTaskInfoReq.getSuccess()) {
            return;
        }
        if (StringUtils.isNotBlank(workPhoneTaskInfoReq.getOperateType()) && WorkPhoneOperateTypeEnum.DAIL.getName().equals(workPhoneTaskInfoReq.getOperateType())) {
            //判断租户
            String tenant = workPhoneService.loadTenantByTenantId(workPhoneTaskInfoReq.getTenantId());
            if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
                ParameterThreadLocal.setTenantCode(TenantEnum.TENANT_DX.getCode());
            }
            WorkPhoneCallRecord workPhoneCallRecord = workPhoneCallRecordBoRepository.getWorkPhoneCallRecordByTaskId(workPhoneTaskInfoReq.getTaskId());
            if (workPhoneCallRecord == null) {
                return;
            }
            workPhoneCallRecord.setRingingResult("网络忙");
            workPhoneCallRecordMapper.updateByPrimaryKey(workPhoneCallRecord);
            WorkPhoneCallRecordResultMsg msg = WorkPhoneCallRecordResultMsg.builder()
                    .ringingResult("网络忙")
                    .callId(workPhoneCallRecord.getCallId())
                    .externalCallId(workPhoneCallRecord.getCallId())
                    .build();
            //如果是电销调用电销接口处理
            if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
                callFeignClient.dealDeviceCustomOperateResultEvent(WorkPhoneErrorReq.builder().callId(workPhoneCallRecord.getCallId()).errMsg(workPhoneTaskInfoReq.getErrMsg()).build());
            } else {
                workPhoneProducer.sendCallRecordResultMsg(msg);
            }
        } else if (StringUtils.isNotBlank(workPhoneTaskInfoReq.getOperateType()) && WorkPhoneOperateTypeEnum.SMS.getName().equals(workPhoneTaskInfoReq.getOperateType())) {
            cloudWorkPhoneFeignClient.deviceCustomOperateResultEvent(pcPhoneMsgStructMapper.mapDeviceCustomOperateResultEventReq(workPhoneTaskInfoReq));
        } else {
            Condition<WorkPhoneShutdownOrRestartRecord> condition = new Condition<>(WorkPhoneShutdownOrRestartRecord.class);
            condition.and().andEqual(WorkPhoneShutdownOrRestartRecord::getTaskId, workPhoneTaskInfoReq.getTaskId());
            WorkPhoneShutdownOrRestartRecord shutdownOrRestartRecord = shutdownOrRestartRecordMapper.findOne(condition);
            if (Objects.isNull(shutdownOrRestartRecord)) {
                return;
            }
            shutdownOrRestartRecord.setStatus("FAILED");
            shutdownOrRestartRecord.setUpdatedAt(new Date());
            shutdownOrRestartRecordMapper.updateByPrimaryKey(shutdownOrRestartRecord);
            ShutdownOrRestartResultMsg shutdownOrRestartResultMsg = new ShutdownOrRestartResultMsg();
            shutdownOrRestartResultMsg.setBizId(shutdownOrRestartRecord.getBizId());
            shutdownOrRestartResultMsg.setStatus("FAILED");
            workPhoneProducer.sendShutdownOrRestartResult(shutdownOrRestartResultMsg);
        }
    }

}

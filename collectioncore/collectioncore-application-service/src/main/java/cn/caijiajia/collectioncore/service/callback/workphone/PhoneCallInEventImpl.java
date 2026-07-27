package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.common.req.WorkPhoneCallInBackReq;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 通话流水创建事件，用于补全电话流水
 *
 * @author xiongzixuan.
 * @date 2022/3/18.
 */
@Service
@Slf4j
public class PhoneCallInEventImpl implements WorkPhoneCallBackEvent {

    @Autowired
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Autowired
    private WorkPhoneProducer workPhoneProducer;

    @Autowired
    private WorkPhoneService workPhoneService;

    @Override
    public void deal(String messageBody) {
        WorkPhoneCallInBackReq workPhoneCallBackReq = JSON.parseObject(messageBody, WorkPhoneCallInBackReq.class);
        log.info("PhoneCallInEvent msg[{}]", JSON.toJSONString(workPhoneCallBackReq));
        //判断租户
        String tenant = workPhoneService.loadTenantByTenantId(workPhoneCallBackReq.getTenantId());
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            ParameterThreadLocal.setTenantCode(TenantEnum.TENANT_DX.getCode());
        }
        WorkPhoneCallRecord workPhoneCallRecord = WorkPhoneCallRecord.builder()
                .callId(workPhoneCallBackReq.getCallId())
                .callMode(2).
                        build();
        workPhoneCallRecordMapper.save(workPhoneCallRecord);

        //区分租户
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            workPhoneProducer.sendDxWorkPhoneCallInMsg(workPhoneCallBackReq);
        } else {
            workPhoneProducer.sendCallInRecordResult(workPhoneCallBackReq);
        }
    }
}

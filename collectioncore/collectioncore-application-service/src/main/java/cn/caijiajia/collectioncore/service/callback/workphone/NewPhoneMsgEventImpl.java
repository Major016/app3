package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneService;
import cn.caijiajia.contactinfrastructure.common.req.NewPhoneMsgEventReq;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


@Service
@Slf4j
public class NewPhoneMsgEventImpl implements WorkPhoneCallBackEvent {

    @Resource
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;

    @Autowired
    private WorkPhoneService workPhoneService;

    @Autowired
    private WorkPhoneProducer workPhoneProducer;

    @Override
    public void deal(String messageBody) {
        NewPhoneMsgEventReq newPhoneMsgEventReq = JSON.parseObject(messageBody, NewPhoneMsgEventReq.class);
        log.info("NewPhoneMsgEvent msg[{}]", JSON.toJSONString(newPhoneMsgEventReq));
        //判断租户
        String tenant = workPhoneService.loadTenantByTenantId(newPhoneMsgEventReq.getTenantId());
        cloudWorkPhoneFeignClient.newPhoneMsgEvent(newPhoneMsgEventReq);
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            workPhoneProducer.sendDxWorkPhoneSmsMsg(newPhoneMsgEventReq);
        }
    }
}

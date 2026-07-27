package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.bo.PhoneEventBo;
import cn.caijiajia.collectionengine.domain.ares.PlcCallRecord;
import cn.caijiajia.collectionengine.domain.ares.PlcCaseInfo;
import cn.caijiajia.collectionengine.mapper.ares.PlcCaseInfoMapper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.riskfeaturecube.common.req.EventReq;
import cn.caijiajia.riskfeaturecube.feignclient.RiskFeaturecubeFeignClient;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;
import java.util.*;

/**
 * The type Phone event service.
 */
@Service
@Slf4j
public class PhoneEventService {
    @Autowired
    private RiskFeaturecubeFeignClient riskFeaturecubeFeignClient;

    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;

    /**
     * Save phone event.
     *
     * @param plcCallRecord the plc call record
     */
    public void savePhoneEvent(PlcCallRecord plcCallRecord) {
        if(StringUtils.isBlank(plcCallRecord.getCaseNumber())){
            return;
        }
        String uid =plcCaseInfoMapper.selectUidByCaseNumber(plcCallRecord.getCaseNumber());
        if(StringUtils.isBlank(uid)){
            return;
        }
        PhoneEventBo phoneEventReq= new PhoneEventBo();
        String phone = plcCallRecord.getPhone();
        if(StringUtils.isBlank(phone)){
            phone=plcCallRecord.getAni();
        }
        String eventType = "EVENT_CANCEL_ESTABLISHED";
        if("4".equals(plcCallRecord.getCallType()+"")||"5".equals(plcCallRecord.getCallType()+"")){
            eventType="EVENT_WORK_PHONE_CANCEL_ESTABLISHED";
        }
        phoneEventReq.setUid(uid);
        phoneEventReq.setCaseNumber(plcCallRecord.getCaseNumber());
        phoneEventReq.setEventType(eventType);
        phoneEventReq.setPhone(phone);
        log.info("savePhoneEvent start： phoneEventReq：{}", JSON.toJSONString(phoneEventReq));
        save(phoneEventReq);
    }

    /**
     * Save.
     *
     * @param phoneEventReq the phone event req
     */
    public void save(PhoneEventBo phoneEventReq) {

        List<EventReq> eventReqs = Lists.newArrayList();
        Map<String, Object> eventInfoMap = buildEventInfoMap(phoneEventReq);
        Map<String, Object> eventInfoMap2 = JSON.parseObject(JSON.toJSONString(eventInfoMap), Map.class);
        EventReq eventReq = EventReq.builder()
                .bizSerial(UUID.randomUUID().toString())
                .eventName(phoneEventReq.getEventType())
                .eventTime(new Date())
                .uid((String) eventInfoMap.get("phone"))
                .eventInfo(eventInfoMap)
                .build();
        EventReq eventReq2 = EventReq.builder()
                .bizSerial(UUID.randomUUID().toString())
                .eventName(phoneEventReq.getEventType())
                .eventTime(new Date())
                .uid((String) eventInfoMap.get("uid"))
                .eventInfo(eventInfoMap2)
                .build();
        eventReqs.add(eventReq);
        eventReqs.add(eventReq2);
        riskFeaturecubeFeignClient.batchSaveDcpTradeInfo(eventReqs);
    }

    /**
     * 构建事件信息
     *
     * @param phoneEventReq
     * @return
     */
    private Map<String, Object> buildEventInfoMap(PhoneEventBo phoneEventReq) {
        Map<String, Object> eventInfo = new HashMap<>();
        eventInfo.put("phone", phoneEventReq.getPhone());
        eventInfo.put("uid", phoneEventReq.getUid());
        eventInfo.put("isSelf", "false");
        return eventInfo;
    }
}

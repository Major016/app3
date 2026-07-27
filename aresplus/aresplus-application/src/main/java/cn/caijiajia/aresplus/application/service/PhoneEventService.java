package cn.caijiajia.aresplus.application.service;


import cn.caijiajia.aresplus.application.feignclient.CollectionCallFeignClient;
import cn.caijiajia.aresplus.application.feignclient.InfoconverterFeignClient;
import cn.caijiajia.aresplus.application.feignclient.req.PhoneEventReq;
import cn.caijiajia.aresplus.application.repository.contact.PersonalContactRepository;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonalContact;
import cn.caijiajia.collection.common.resp.amque.QuerySocialRelationResp;
import cn.caijiajia.riskfeaturecube.common.req.EventReq;
import cn.caijiajia.riskfeaturecube.feignclient.RiskFeaturecubeFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 电话事件服务
 */
@Service
@Slf4j
public class PhoneEventService {

    @Autowired
    private RiskFeaturecubeFeignClient riskFeaturecubeFeignClient;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Autowired
    private InfoconverterFeignClient infoconverterFeignClient;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private CollectionCallFeignClient collectionCallFeignClient;

    /**
     * 保存电话事件
     *
     * @param phoneEventReq 电话事件请求
     */
    public void save(PhoneEventReq phoneEventReq) {
        Boolean absent = stringRedisTemplate.opsForValue().setIfAbsent(RedisLockKey.PHONE_OUTBOUND_COUNT+phoneEventReq.getBizSerial() + ":" + phoneEventReq.getEventType(), "1", 1, TimeUnit.DAYS);
        if(!Boolean.TRUE.equals(absent)){
            return;
        }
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
     * @param phoneEventReq 电话事件请求
     * @return Map<String, Object>
     */
    private Map<String, Object> buildEventInfoMap(PhoneEventReq phoneEventReq) {
        Map<String, Object> eventInfo = Maps.newHashMap();
        String phone = null;
        if (StringUtils.contains(phoneEventReq.getPhone(), "-")) {
            String fakePhone = StringUtils.substringAfter(phoneEventReq.getPhone(), "-");
            phone = infoconverterFeignClient.getRealMobile(fakePhone);
        } else {
            phone = phoneEventReq.getPhone();
            if(StringUtils.isNotBlank(phone)&&phone.startsWith("99")){
                phone = infoconverterFeignClient.getRealMobile(phone);
            }
        }
        eventInfo.put("phone", phone);
        if (StringUtils.isNotEmpty(phoneEventReq.getUid())) {
            eventInfo.put("uid", phoneEventReq.getUid());
            QuerySocialRelationResp querySocialRelationResp = collectionCallFeignClient.querySocialRelation(phoneEventReq.getCaseNumber(), phone);
            eventInfo.put("isSelf", querySocialRelationResp.isSelf());
        }else {
            List<PersonalContact> contacts = personalContactRepository.findByCaseNumberAndContValue(phoneEventReq.getCaseNumber(), phone);
            Optional<PersonalContact> contactOptional = contacts.stream().filter(e -> "本人(注册号码)".equals(e.getContactRelation())).findAny();
            eventInfo.put("uid", plcCaseInfoMapper.selectUidByCaseNumber(phoneEventReq.getCaseNumber()));
            eventInfo.put("isSelf", contactOptional.isPresent());
        }
        return eventInfo;
    }

}

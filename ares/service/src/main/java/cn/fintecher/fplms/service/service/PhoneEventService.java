package cn.fintecher.fplms.service.service;

import cn.caijiajia.riskfeaturecube.common.req.EventReq;
import cn.caijiajia.riskfeaturecube.feignclient.RiskFeaturecubeFeignClient;
import cn.fintecher.fplms.common.model.response.QuerySocialRelationResp;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.service.constant.RedisKeyConstant;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.model.request.PhoneEventReq;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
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

import static cn.fintecher.fplms.common.constant.AresContstant.CALL_ASSIST_SELF_PHONE_FLAG;

@Service
@Slf4j
public class PhoneEventService {

    @Autowired
    private RiskFeaturecubeFeignClient riskFeaturecubeFeignClient;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Resource
    private InfoconverterFeignClient infoconverterFeignClient;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private CollectionFeignClient collectionFeignClient;

    /**
     * 保存电话事件
     *
     * @param phoneEventReq
     */
    public void save(PhoneEventReq phoneEventReq) {
        Boolean absent = stringRedisTemplate.opsForValue().setIfAbsent(RedisKeyConstant.PHONE_OUTBOUND_COUNT+phoneEventReq.getBizSerial() + ":" + phoneEventReq.getEventType(), "1", 1, TimeUnit.DAYS);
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
     * @param phoneEventReq
     * @return
     */
    private Map<String, Object> buildEventInfoMap(PhoneEventReq phoneEventReq) {
        Map<String, Object> eventInfo = Maps.newHashMap();
        String phone = resolveEventPhone(phoneEventReq.getPhone());
        eventInfo.put("phone", phone);
        if (StringUtils.isNotEmpty(phoneEventReq.getUid())) {
            eventInfo.put("uid", phoneEventReq.getUid());
            QuerySocialRelationResp querySocialRelationResp = collectionFeignClient.querySocialRelation(phoneEventReq.getCaseNumber(), phone);
            eventInfo.put("isSelf", querySocialRelationResp.isSelf());
        }else {
            List<PersonalContact> contacts = personalContactRepository.findByCaseNumberAndContValue(phoneEventReq.getCaseNumber(), phone);
            Optional<PersonalContact> contactOptional = contacts.stream().filter(e -> CALL_ASSIST_SELF_PHONE_FLAG.equals(e.getContactRelation())).findAny();
            eventInfo.put("uid", caseInfoRepository.findUidByCaseNumber(phoneEventReq.getCaseNumber()));
            eventInfo.put("isSelf", contactOptional.isPresent());
        }
        return eventInfo;
    }

    private String resolveEventPhone(String requestPhone) {
        if (StringUtils.isBlank(requestPhone)) {
            return requestPhone;
        }
        String mappedVirtualId = getLostContactVirtualId(requestPhone);
        if (StringUtils.isNotBlank(mappedVirtualId)) {
            return mappedVirtualId;
        }
        if (StringUtils.contains(requestPhone, "-")) {
            String fakePhone = StringUtils.substringAfter(requestPhone, "-");
            mappedVirtualId = getLostContactVirtualId(fakePhone);
            if (StringUtils.isNotBlank(mappedVirtualId)) {
                return mappedVirtualId;
            }
            return infoconverterFeignClient.getRealMobile(fakePhone);
        }
        if (requestPhone.startsWith("99")) {
            mappedVirtualId = getLostContactVirtualId(requestPhone);
            if (StringUtils.isNotBlank(mappedVirtualId)) {
                return mappedVirtualId;
            }
            return infoconverterFeignClient.getRealMobile(requestPhone);
        }
        return requestPhone;
    }

    private String getLostContactVirtualId(String phone) {
        if (StringUtils.isBlank(phone)) {
            return null;
        }
        String mapping = stringRedisTemplate.opsForValue().get(RedisKeyConstant.LOST_CONTACT_VIRTUAL_CODE_MAPPING + phone);
        if (StringUtils.isNotBlank(mapping)) {
            return mapping;
        }
        return stringRedisTemplate.opsForValue().get(RedisKeyConstant.LOST_CONTACT_VIRTUAL_NO_MAPPING + phone);
    }

}

package cn.caijiajia.collectioncore.listener.aiaction;

import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.collectioncore.common.req.CaseStopInfoRequest;
import cn.caijiajia.collectioncore.common.resp.CaseStopInfoResponse;
import cn.caijiajia.collectioncore.domain.bo.aiaction.CaseStopMsg;
import cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType;
import cn.caijiajia.collectioncore.service.aiaction.AiDecisionEventService;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.UUID;

/**
 * CaseStopListener
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class CaseStopListener {


    @Resource
    private AresFeignClient aresFeignClient;

    @Resource
    private AiDecisionEventService aiDecisionEventService;


    /**
     * 停催消息
     *
     * @param caseStopMsg caseStopMsg
     */
    public void caseStopHandle(@Payload CaseStopMsg caseStopMsg) {
        if (Objects.isNull(caseStopMsg) || StringUtils.isBlank(caseStopMsg.getCaseNumber())) {
            log.warn("[CaseStopListener][caseStopHandle] caseStopMsg is null");
            return;
        }

        this.completeCaseStopMsgIfNecessary(caseStopMsg);

        JSONObject eventMsgJsonObj = JSON.parseObject(JSON.toJSONString(caseStopMsg));
        //模拟一个时间消息
        EventMessage eventMessage = EventMessage.builder()
                .eventSourceSys("ares")
                .eventCode(AiDecisionEventType.CASE_STOP.getCode())
                .eventTrackId(UUID.randomUUID().toString().toLowerCase())
                .eventSubject("uid")
                .eventSubjectId(caseStopMsg.getUid())
                .eventTime(System.currentTimeMillis())
                .message(eventMsgJsonObj)
                .convertedMessage(eventMsgJsonObj)
                .eventPublishTime(System.currentTimeMillis())
                .eventReceivedTime(System.currentTimeMillis())
                .eventSentTime(System.currentTimeMillis())
                .build();
        aiDecisionEventService.eventExecute(eventMessage);
    }

    /**
     * 消息体停催类型为空时，查询 ares 停催信息并补齐消息体。
     *
     * @param caseStopMsg 停催消息
     */
    private void completeCaseStopMsgIfNecessary(CaseStopMsg caseStopMsg) {
        if (StringUtils.isNotBlank(caseStopMsg.getStopType())) {
            return;
        }

        CaseStopInfoResponse caseStopInfoResponse = queryCaseStopInfo(caseStopMsg.getCaseNumber());
        if (Objects.isNull(caseStopInfoResponse)) {
            log.warn("[CaseStopListener][completeCaseStopMsgIfNecessary] case stop info is null. caseNumber={}",
                    caseStopMsg.getCaseNumber());
            return;
        }
        caseStopMsg.setStopType(caseStopInfoResponse.getStopType());
        if (StringUtils.isBlank(caseStopMsg.getUid())) {
            caseStopMsg.setUid(caseStopInfoResponse.getUid());
        }
        if (StringUtils.isBlank(caseStopMsg.getStopReason())) {
            caseStopMsg.setStopReason(caseStopInfoResponse.getStopReason());
        }
        if (StringUtils.isBlank(caseStopMsg.getStopStart())) {
            caseStopMsg.setStopStart(caseStopInfoResponse.getStopStart());
        }
        if (StringUtils.isBlank(caseStopMsg.getStopEnd())) {
            caseStopMsg.setStopEnd(caseStopInfoResponse.getStopEnd());
        }
    }

    /**
     * 查询 ares 停催信息并补充到消息体。
     *
     * @param caseNumber caseNumber
     */
    private CaseStopInfoResponse queryCaseStopInfo(String caseNumber) {
        CaseStopInfoResponse response = null;
        try {
            response = aresFeignClient.queryCaseStopInfo(CaseStopInfoRequest.builder()
                    .caseNumber(caseNumber)
                    .build());

        } catch (Exception e) {
            log.error("[CaseStopListener][queryCaseStopInfo] caseNumber:{}", caseNumber, e);
        }
        return response;
    }


}

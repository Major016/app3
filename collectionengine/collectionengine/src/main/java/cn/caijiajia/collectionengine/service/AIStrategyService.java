package cn.caijiajia.collectionengine.service;

import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.converter.AiStrategyConverter;
import cn.caijiajia.collectionengine.domain.collectionengine.AiListStrategyLog;
import cn.caijiajia.collectionengine.form.CommonResult;
import cn.caijiajia.collectionengine.mapper.collectionengine.AiListStrategyLogMapper;
import cn.caijiajia.collectionengine.req.AiNoticeStrategyReq;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * AIStrategyService
 */
@Slf4j
@Service
public class AIStrategyService {

    @Resource
    private AiStrategyConverter aiStrategyConverter;

    @Resource
    private AiListStrategyLogMapper aiListStrategyLogMapper;

    @Resource
    private EventProducer eventProducer;

    @Resource
    private Configs configs;

    /**
     * ai通知动作
     * @param req AiNoticeStrategyReq
     * @return CommonResult
     */
    public CommonResult aiNoticeStrategy(AiNoticeStrategyReq req) {
        log.info("aiNoticeStrategy req:{}", req);
        try {
            //必填项校验
            String uid = req.getUid();
            String caseNumber = req.getCaseNumber();
            String ruleCode = req.getRuleCode();
            String ruleName = req.getRuleName();
            String strategyCode = req.getStrategyCode();
            String strategyName = req.getStrategyName();
            String queueName = req.getQueueName();
            String sceneCode = req.getSceneCode();
            String sanfangCall = req.getSanfangCall();
            String actionSerial = req.getActionSerial();
            String bizSerial = req.getBizSerial();
            boolean anyEmpty = StringUtils.isAnyEmpty(uid, caseNumber, ruleCode, ruleName, strategyCode, strategyName, sceneCode, sanfangCall, actionSerial, bizSerial);
            //把数据转换存储对象
            AiListStrategyLog aiListStrategyLog = aiStrategyConverter.toAiListStrategyLog(req);
            aiListStrategyLogMapper.insertSelective(aiListStrategyLog);

            if (anyEmpty) {
                return new CommonResult(false, 400, "必填项不能为空");
            }

            //发送消息
            EventMessage eventMessage = new EventMessage();
            eventMessage.setEventCode(configs.getAiStrategyKey());
            eventMessage.setEventTime(System.currentTimeMillis());
            eventMessage.setEventSubjectId(aiListStrategyLog.getBizSerial());

            // 构建map
            Map<String, Object> map = new HashMap<>();
            map.put("uid", uid);
            map.put("case_number", caseNumber);
            map.put("rule_code", ruleCode);
            map.put("rule_name", ruleName);
            map.put("strategy_code", strategyCode);
            map.put("strategy_name", strategyName);
            map.put("queue_name", queueName);
            map.put("scene_code", sceneCode);
            map.put("sanfang_call", sanfangCall);
            map.put("action_serial", aiListStrategyLog.getActionSerial());
            map.put("assist_type", aiListStrategyLog.getAssistType());
            map.put("benren_call_frequency", aiListStrategyLog.getBenrenCallFrequency());
            map.put("sanfang_call_frequency", aiListStrategyLog.getSanfangCallFrequency());
            map.put("extend_field", aiListStrategyLog.getExtendField());
            map.put("biz_serial", aiListStrategyLog.getBizSerial());

            eventMessage.setMessage(new JSONObject(map));
            eventProducer.send(eventMessage);
        } catch (Exception e) {
            log.warn("aiNoticeStrategy error", e);
            return new CommonResult(false, 500, "ai动作执行失败");
        }
        return new CommonResult(true, 200, "ai动作执行成功");
    }
}

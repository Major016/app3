package cn.caijiajia.aresjob.service;


import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseRemark;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseRemarkMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectScriptBaseDf;
import cn.caijiajia.aresjob.datahub.mapper.AdsAppCollectScriptBaseDfMapper;
import cn.caijiajia.aresjob.enums.CaseDecisionStatusEnum;
import cn.caijiajia.copilot.common.req.AIScriptGenerateReq;
import cn.caijiajia.copilot.common.req.AIScriptGenerateResp;
import cn.caijiajia.copilot.common.req.FeatureComputeRequest;
import cn.caijiajia.copilot.feignclient.SummaryFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.redis.client.RedisClient;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * The type Ai script service.
 */
@Slf4j
@Service
public class AiScriptService {

    @Resource
    private SummaryFeignClient summaryFeignClient;
    @Autowired
    private Configs configs;
    @Autowired
    private AdsAppCollectScriptBaseDfMapper adsAppCollectScriptBaseDfMapper;
    /**
     * The Plc case remark mapper.
     */
    @Autowired
    PlcCaseRemarkMapper plcCaseRemarkMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource(name = "aresJobObject")
    private IRedisClient<String, Object> stringObjectRedisClient;
    @Autowired
    private DistributedLock distributedLock;

    /**
     * Execute ai script.
     *
     * @param uid          the uid
     * @param triggerScene the trigger scene
     * @param caseNumber   the case number
     */
    public void executeAiScript(String uid,String triggerScene,String caseNumber) {
        //判断时间窗口
        int nowHour = DateUtil.thisHour( true);
        String[] times = configs.getAiScriptConsumerTime().split("-");
        if(Integer.parseInt(times[0])>nowHour||Integer.parseInt(times[1])<nowHour){
            return;
        }
        //还款消息判断几分钟内只能进1个
        if("REPAY_SUCCESS".equals(triggerScene)){
            String redisKey = RedisConstant.AI_SCRIPT_REPAY_REDIS+uid;
            distributedLock.lock(redisKey);
            try{
                Object redObj = stringObjectRedisClient.getRedisOps().opsForValue().get(redisKey);
                if(redObj!=null){
                    return;
                }
                stringObjectRedisClient.getRedisOps().opsForValue().set(redisKey,1,configs.getAiScriptRedisTime(), TimeUnit.MINUTES);
            }finally {
                distributedLock.unlock(redisKey);
            }

        }
        //判断asd表中是否有
        AdsAppCollectScriptBaseDf scriptBaseDf=adsAppCollectScriptBaseDfMapper.selectByUid(uid,"postLoan");
        if(scriptBaseDf==null){
            return;
        }
        //调用接口
        log.info("开始执行Ai脚本：{}", uid);
        AIScriptGenerateReq req = new AIScriptGenerateReq();
        req.setSerialId(IdUtil.simpleUUID());
        req.setUid(uid);
        req.setQueue(scriptBaseDf.getQueueName());
        req.setAiExecuteCode(scriptBaseDf.getAiExecuteCode());
        req.setTrigerScene(triggerScene);
        req.setSource("postLoan");
        //获取注记
        if(StringUtils.isBlank(caseNumber)){
            PlcCaseInfo plcCaseInfo =plcCaseInfoMapper.findByUid(uid);
            if(plcCaseInfo==null){
                return;
            }
            caseNumber=plcCaseInfo.getCaseNumber();
        }

        PlcCaseRemark plcCaseRemark =plcCaseRemarkMapper.selectByCaseNumber(caseNumber);
        if(plcCaseRemark!=null){
            Map<String,String> inptutData = new HashMap<>();
            inptutData.put("contents",plcCaseRemark.getContents());
            req.setInputData(JSON.toJSONString(inptutData));
        }
        List<FeatureComputeRequest.FeatureConfig> featureKeys = configs.getAiScriptFeatureKeys();
        if(CollectionUtils.isNotEmpty(featureKeys)){
            FeatureComputeRequest featureComputeRequest = new FeatureComputeRequest();
            featureComputeRequest.setUid(uid);
            featureComputeRequest.setFeatureConfigs(featureKeys);
            Map<String,Object> commonParams = new HashMap<>();
            commonParams.put("caseNumber",caseNumber);
            commonParams.put("uid",uid);
            featureComputeRequest.setCommonParams(commonParams);
            featureComputeRequest.setBizSerial(req.getSerialId());
            req.setFeatureComputeRequest(featureComputeRequest);
        }

        // 建立重试机制
        Retryer<String> retryEr = RetryerBuilder.<String>newBuilder()
                .retryIfException()
                .retryIfResult(decisionStatus -> CaseDecisionStatusEnum.CASE_DECISION_FAIL.name().equals(decisionStatus))
                .withWaitStrategy(WaitStrategies.exponentialWait(1000, 10000, TimeUnit.MILLISECONDS))
                .withStopStrategy(StopStrategies.stopAfterAttempt(3))
                .build();
        try {
            retryEr.call(() -> {
                try {
                    AIScriptGenerateResp resp =summaryFeignClient.generateAiScript(req);
                    return CaseDecisionStatusEnum.CASE_DECISION_SUCC.name();
                } catch (Exception e) {
                    return CaseDecisionStatusEnum.CASE_DECISION_FAIL.name();
                }
            });
        } catch (Exception e) {
            log.warn("generateAiScript error,caseNumber={}", caseNumber, e);
        }




    }
}

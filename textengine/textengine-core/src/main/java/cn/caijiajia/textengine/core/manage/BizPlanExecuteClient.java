package cn.caijiajia.textengine.core.manage;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.enums.FactsOptTypeEnum;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 业务计划执行客户
 *
 * @author liuxiang2640
 * @date 2025/5/7
 * description: 经营计划执行客户端
 */
@Slf4j
@Component
public class BizPlanExecuteClient {


    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Resource
    private BizFlowClient bizFlowClient;

    /**
     * 从开开始运行
     *
     * @param bizKey     经营计划编号
     * @param inputFacts 输入facts
     * @return {@link Map }<{@link String }, {@link Object }>
     */
    public Map<String, Object> runBizFlow(String bizKey, Map<String, Object> inputFacts) {
        Map<String, Object> bizFlowOutPutFacts = new HashMap<>();
        String bizSerial = UUID.randomUUID().toString();
        try {
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(bizKey)
                    .facts(inputFacts)
                    .bizSerial(bizSerial)
                    .build();
            long startTime = System.currentTimeMillis();
            log.info("runBizFlow,startTime,{}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(startTime)));
            BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo);
            long endTime = System.currentTimeMillis();
            log.info("runBizFlow,执行bizflow请求参数,{},执行结果,{}耗时:{}", JSON.toJSONString(systemPlanExecBo), JSON.toJSONString(bizSystemBo), endTime - startTime);
            BizflowResp<?> bizflowResp = bizSystemBo.getBizflowResp();
            if (bizflowResp == null || bizflowResp.getFacts() == null) {
                log.warn("经营计划编号bizKey,{},流水号bizSerial,{},执行bizflow返回为空", bizKey, bizSerial);
                return bizFlowOutPutFacts;
            }
            bizFlowOutPutFacts = bizflowResp.getFacts();
        } catch (Exception e) {
            log.warn("经营计划编号bizKey,{},流水号bizSerial,{},执行bizflow返回为空", bizKey, bizSerial, e);
        }
        return bizFlowOutPutFacts;
    }

    /**
     * 重入执行经营计划
     *
     * @param bizKey     经营计划编号
     * @param bizSerial  重入经营计划运行实例流水号
     * @param inputFacts 输入facts
     * @return {@link Map }<{@link String }, {@link Object }>
     */
    public Map<String, Object> runAgainBizFlow(String bizKey, String bizSerial, Map<String, Object> inputFacts) {
        Map<String, Object> bizFlowOutPutFacts = new HashMap<>();
        BizFlowReq<Object> bizFlowReq = BizFlowReq.builder()
                .bizKey(bizKey)
                .bizSerial(bizSerial)
                .facts(inputFacts)
                .build();
        long startTime = System.currentTimeMillis();
        try {
            BizflowResp<?> bizflowResp = bizFlowClient.callbackBizFlow(bizFlowReq, null, FactsOptTypeEnum.MERGE.name());
            long endTime = System.currentTimeMillis();
            log.info("runAgainBizFlow,执行bizflow请求参数,{},执行结果,{}耗时:{}", JSON.toJSONString(bizFlowReq), JSON.toJSONString(bizflowResp), endTime - startTime);
            if (bizflowResp != null && bizflowResp.getFacts() != null) {
                log.warn("runAgainBizFlow，经营计划编号bizKey,{},流水号bizSerial,{},执行bizflow返回为空", bizKey, bizSerial);
                return bizflowResp.getFacts();
            }
        } catch (Exception e) {
            log.warn("runAgainBizFlow,经营计划编号bizKey,{},流水号bizSerial,{},重入执行bizflow异常", bizKey, bizSerial, e);
        }
        return bizFlowOutPutFacts;
    }
}

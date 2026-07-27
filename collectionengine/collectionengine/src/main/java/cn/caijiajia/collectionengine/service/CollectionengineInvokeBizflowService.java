package cn.caijiajia.collectionengine.service;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/9/6
 */
@Service
@Slf4j
public class CollectionengineInvokeBizflowService {
    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowService bizFlowService;

    @Autowired
    private RateLimitService rateLimitService;


    /**
     * 执行bizflow
     *
     * @param runBizFlowReq
     */
    public RunBizFlowResp runBizFlow(RunBizFlowReq runBizFlowReq) {
        log.info("请求策略接口，req:{}", JSON.toJSONString(runBizFlowReq));
        rateLimitService.runBizFlowRateLimit();
        buildFacts(runBizFlowReq);
        String bizKey = StringUtils.isBlank(runBizFlowReq.getBizKey()) ? configs.getRunBizFlowConfigBo().getBizKey() : runBizFlowReq.getBizKey();
        RunBizFlowResp runBizFlowResp = RunBizFlowResp.builder()
                .bizSerial(runBizFlowReq.getBizSerial())
                .code(1001)
                .message("执行bizflow异常")
                .build();
        try {
            BizflowResp bizflowResp = bizFlowService.runBizFlow(bizKey, runBizFlowReq.getBizSerial(), runBizFlowReq.getFacts());
            if (bizflowResp != null && BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                runBizFlowResp.setCode(200);
                runBizFlowResp.setMessage("成功");
                runBizFlowResp.setFacts(bizflowResp.getFacts());
            }
        } catch (Exception e) {
            log.error("【CollectionengineInvokeBizflowService】执行bizflow异常", e);
        }
        return runBizFlowResp;
    }

    private void buildFacts(RunBizFlowReq runBizFlowReq) {
        if (Objects.isNull(runBizFlowReq.getFacts())) {
            runBizFlowReq.setFacts(Maps.newHashMap());
        }
        Map<String, Object> facts = runBizFlowReq.getFacts();
        // uid
        String uid = runBizFlowReq.getUid();
        if (StringUtils.isNotBlank(uid)) {
            facts.put("uid", uid);
        }
    }
}

package cn.caijiajia.collectionengine.service;


import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.bo.CaseInfoBo;
import cn.caijiajia.collectionengine.common.constant.CaseDecisionStatusEnum;
import cn.caijiajia.collectionengine.common.constant.DistributeLockConstant;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfo;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionCaseInfoMapper;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * 催收案件分案service
 *
 * @author xiongzixuan.
 * @date 2021/4/23.
 */
@Service
@Slf4j
public class CaseDecisionService {
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Resource
    private RateLimitService rateLimitService;
    @Resource
    private CollectionCaseInfoService collectionCaseInfoService;
    @Resource
    private BizFlowService bizFlowService;
    @Resource
    private CaseDecisionFactsService caseDecisionFactsService;
    @Resource
    private Configs configs;

    /**
     * 分案
     *
     * @param caseInfoBo          案件信息
     * @param caseDecisionContext 上下文
     */
    public void decision(CaseInfoBo caseInfoBo, CaseDecisionContext caseDecisionContext) {
        distributedLock.lock(DistributeLockConstant.CASE_DECISION_LOCK + caseInfoBo.getCaseId());
        try {
            // 判断是否可以分案
            if (!this.canDecision(caseDecisionContext, caseInfoBo)) {
                return;
            }
            // 限流
            Integer rateLimitRetryInterval = caseDecisionContext.getRateLimitRetryInterval();
            rateLimitService.rateLimit(rateLimitRetryInterval);
            // 构建分案输入项
            caseDecisionFactsService.buildFacts(caseInfoBo);
            // 执行分案决策流
            this.runBizFlow(caseInfoBo, caseDecisionContext);
        } finally {
            distributedLock.unlock(DistributeLockConstant.CASE_DECISION_LOCK + caseInfoBo.getCaseId());
        }
    }

    /**
     * 非空跑情况下,初始化分案
     *
     * @param caseDecisionContext 上下文
     * @param caseInfoBo          caseInfoBo
     * @return boolean true 是 false 否
     */
    public boolean canDecision(CaseDecisionContext caseDecisionContext, CaseInfoBo caseInfoBo) {
        // 查询案件
        CollectionCaseInfo caseInfo = collectionCaseInfoMapper.selectOne(caseInfoBo.getCaseId());
        // 案件不存在，初始化案件
        if (caseInfo == null) {
            collectionCaseInfoService.initCollectionCaseInfo(caseInfoBo);
            return true;
        }
        // 当前上下文要求案件需要重跑
        if (caseDecisionContext.isCaseDecisionRerun()) {
            // 更新为初始化，重跑
            CollectionCaseInfo updateCaseInfo = new CollectionCaseInfo();
            updateCaseInfo.setId(caseInfo.getId());
            updateCaseInfo.setStatus(CaseDecisionStatusEnum.CASE_INIT.name());
            collectionCaseInfoMapper.updateByPrimaryKeySelective(updateCaseInfo);
            return true;
        }
        // 已经成功
        if (CaseDecisionStatusEnum.CASE_FINISH.name().equals(caseInfo.getStatus())) {
            // 成功总数+1
            caseDecisionContext.getSuccessTotal().incrementAndGet();
            return false;
        }
        // 更新为初始化，重跑
        CollectionCaseInfo updateCaseInfo = new CollectionCaseInfo();
        updateCaseInfo.setId(caseInfo.getId());
        updateCaseInfo.setStatus(CaseDecisionStatusEnum.CASE_INIT.name());
        collectionCaseInfoMapper.updateByPrimaryKeySelective(updateCaseInfo);
        return true;
    }

    /**
     * 执行bizFlow
     * 根据空跑修改规则
     *
     * @param caseInfoBo          caseInfoBo
     * @param caseDecisionContext 上下文
     */
    public void runBizFlow(CaseInfoBo caseInfoBo, CaseDecisionContext caseDecisionContext) {
        String bizKey = caseInfoBo.getBizKey();
        // 建立重试机制
        Retryer<String> retryer = RetryerBuilder.<String>newBuilder()
                .retryIfExceptionOfType(ExecutionException.class)
                .retryIfResult(decisionStatus -> CaseDecisionStatusEnum.CASE_DECISION_FAIL.name().equals(decisionStatus))
                .withStopStrategy(StopStrategies.stopAfterAttempt(caseDecisionContext.getTryNum()))
                .build();
        // 执行决策流
        try {
            retryer.call(() -> {
                BizflowResp<?> bizflowResp = null;
                try {
                    bizflowResp = bizFlowService.runBizFlow(bizKey, UUID.randomUUID().toString(), caseInfoBo.getFacts());
                } catch (Exception e) {
                    log.error("run bizFlow error", e);
                }
                // 更新案件状态,并返回bizflow状态
                return this.tryUpdateCaseInfo(caseDecisionContext, caseInfoBo, bizflowResp);
            });
        } catch (ExecutionException e) {
            // 遇到该异常也进行重试
            log.error("run bizflow error,caseId:{},uid:{}", caseInfoBo.getCaseId(), caseInfoBo.getUid(), e);
        } catch (RetryException e) {
            // 重试次数达到上限会抛出该异常
            log.error("run bizflow retry error,caseId:{},uid:{}", caseInfoBo.getCaseId(), caseInfoBo.getUid(), e);
        }
    }

    /**
     * 尝试更新案件分案结果
     *
     * @param caseDecisionContext 上下文
     * @param caseInfoBo          案件
     * @param bizflowResp         经营计划执行结果
     * @return String
     */
    private String tryUpdateCaseInfo(CaseDecisionContext caseDecisionContext, CaseInfoBo caseInfoBo, BizflowResp<?> bizflowResp) {
        try {
            return collectionCaseInfoService.updateCaseInfo(caseDecisionContext, caseInfoBo, bizflowResp);
        } catch (Exception e) {
            log.error("案件执行bizflow后结果落表异常,uid:{},caseId:{}", caseInfoBo.getUid(), caseInfoBo.getCaseId(), e);
            return CaseDecisionStatusEnum.CASE_DECISION_FAIL.name();
        }
    }

}

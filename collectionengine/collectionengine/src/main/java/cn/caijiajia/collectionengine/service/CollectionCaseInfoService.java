package cn.caijiajia.collectionengine.service;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.bo.CaseInfoBo;
import cn.caijiajia.collectionengine.bo.CaseRuleCodeUpperLimitBo;
import cn.caijiajia.collectionengine.common.constant.CaseDecisionStatusEnum;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionRuleCodeInterceptRecord;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfo;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionRuleCodeInterceptRecordMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionCaseInfoMapper;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author xiongzixuan.
 * @date 2021/4/26.
 */
@Service
@Slf4j
public class CollectionCaseInfoService {
    @Resource
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Resource
    private CollectionRuleCodeInterceptRecordMapper collectionRuleCodeInterceptRecordMapper;
    @Resource
    private RuleCodeUpperLimitService ruleCodeUpperLimitService;

    /**
     * 初始化案件
     * @param caseInfoBo
     */
    public void initCollectionCaseInfo(CaseInfoBo caseInfoBo){
        CollectionCaseInfo collectionCaseInfo = buildCollectionCaseInfo(caseInfoBo, CaseDecisionStatusEnum.CASE_INIT.name());
        collectionCaseInfoMapper.insertSelective(collectionCaseInfo);
    }

    /**
     * 构建案件DO
     * @param caseInfoBo
     * @param status
     * @return
     */
    public CollectionCaseInfo buildCollectionCaseInfo(CaseInfoBo caseInfoBo,String status){
        CollectionCaseInfo collectionCaseInfo = new CollectionCaseInfo();
        collectionCaseInfo.setUid(caseInfoBo.getUid());
        collectionCaseInfo.setBatchNo(caseInfoBo.getBatchNo());
        collectionCaseInfo.setCaseId(caseInfoBo.getCaseId());
        collectionCaseInfo.setCustomerNo(caseInfoBo.getCustomerNo());
        collectionCaseInfo.setDecisionTryNum(0);
        collectionCaseInfo.setCreatedAt(new Date());
        collectionCaseInfo.setUpdatedAt(new Date());
        collectionCaseInfo.setStatus(status);
        collectionCaseInfo.setDatahubCustomerId(caseInfoBo.getCustomerId());
        return collectionCaseInfo;
    }

    /**
     * 根据bizflow执行结果更新案件状态,并返回处理状态
     *
     * @param caseDecisionContext caseDecisionContext
     * @param caseInfoBo          caseInfoBo
     * @param bizflowResp         bizflowResp
     * @return String
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public String updateCaseInfo(CaseDecisionContext caseDecisionContext, CaseInfoBo caseInfoBo, BizflowResp<?> bizflowResp) {
        // 根据caseId查询最新案件
        CollectionCaseInfo collectionCaseInfo = collectionCaseInfoMapper.selectOne(caseInfoBo.getCaseId());
        // 失败重试次数累加
        int tryNum = CaseDecisionStatusEnum.CASE_DECISION_FAIL.name().equals(collectionCaseInfo.getStatus()) ? collectionCaseInfo.getDecisionTryNum() + 1 : collectionCaseInfo.getDecisionTryNum();
        // 是否经营计划执行失败
        boolean isBizflowFail = bizflowResp == null || !BizFlowStatus.SUCCESS.equals(bizflowResp.getResult()) || bizflowResp.getFacts() == null;
        if (isBizflowFail) {
            // 经营计划执行失败
            CollectionCaseInfo updateCaseInfo = new CollectionCaseInfo();
            updateCaseInfo.setId(collectionCaseInfo.getId());
            updateCaseInfo.setStatus(CaseDecisionStatusEnum.CASE_DECISION_FAIL.name());
            updateCaseInfo.setDecisionTryNum(tryNum);
            collectionCaseInfoMapper.updateByPrimaryKeySelective(updateCaseInfo);
            return CaseDecisionStatusEnum.CASE_DECISION_FAIL.name();
        }
        // 经营计划执行成功
        Map<String, Object> facts = bizflowResp.getFacts();
        // 组装更新对象
        CollectionCaseInfo updateCaseInfo = this.assembleCollectionCaseInfo(collectionCaseInfo.getId(), facts, tryNum);
        // 规则码拦截
        this.tryInterceptRuleCode(caseDecisionContext, collectionCaseInfo.getCustomerNo(), updateCaseInfo);
        // 成功总数+1
        caseDecisionContext.getSuccessTotal().incrementAndGet();
        return CaseDecisionStatusEnum.CASE_FINISH.name();
    }

    /**
     * 尝试执行规则码拦截
     *
     * @param caseDecisionContext 上下文
     * @param customerNo          客户号
     * @param updateCaseInfo      更新对象
     */
    private void tryInterceptRuleCode(CaseDecisionContext caseDecisionContext, String customerNo, CollectionCaseInfo updateCaseInfo) {
        String ruleCode = updateCaseInfo.getRuleCode();
        if (StringUtils.isBlank(ruleCode)) {
            // 规则码为空不拦截
            collectionCaseInfoMapper.updateByPrimaryKeySelective(updateCaseInfo);
            log.debug("ruleCode is blank,customerNo:{}", customerNo);
            return;
        }
        // 规则码拦截是否开启
        boolean ruleCodeInterceptOpen = caseDecisionContext.isRuleCodeInterceptOpen();
        if (!ruleCodeInterceptOpen) {
            // 规则码拦截未开启
            collectionCaseInfoMapper.updateByPrimaryKeySelective(updateCaseInfo);
            log.debug("ruleCodeIntercept is closed,customerNo:{}", customerNo);
            return;
        }
        // 规则码计次
        Long todayRuleCodeStrategyCount = ruleCodeUpperLimitService.incrementTodayRuleCodeStrategyCount(ruleCode);
        try {
            // 当日批次号
            String batchNo = caseDecisionContext.getBatchNo();
            // 加载：当日规则码上限缓存
            Map<String, CaseRuleCodeUpperLimitBo> caseRuleCodeUpperLimitBoMap = ruleCodeUpperLimitService.getRuleCodeUpperLimitCache(batchNo);
            CaseRuleCodeUpperLimitBo caseRuleCodeUpperLimitBo = caseRuleCodeUpperLimitBoMap.get(ruleCode);
            if (caseRuleCodeUpperLimitBo == null) {
                // 无规则码分配上限
                collectionCaseInfoMapper.updateByPrimaryKeySelective(updateCaseInfo);
                log.debug("ruleCodeUpperLimit is null,customerNo:{}", customerNo);
                return;
            }
            // 规则码上限
            Integer upperLimit = caseRuleCodeUpperLimitBo.getUpperLimit();
            // 替换规则码
            String replaceRuleCode = caseRuleCodeUpperLimitBo.getReplaceRuleCode();
            // 是否超出规则码上限
            boolean isOverRuleCodeUpperLimit = todayRuleCodeStrategyCount > upperLimit.longValue();
            if (!isOverRuleCodeUpperLimit) {
                // 更新
                collectionCaseInfoMapper.updateByPrimaryKeySelective(updateCaseInfo);
                log.debug("ruleCodeUpperLimit is not over,customerNo:{}", customerNo);
                return;
            }
            // 超规则码上限
            // 生成规则码拦截记录
            CollectionRuleCodeInterceptRecord record = new CollectionRuleCodeInterceptRecord();
            record.setBatchNo(batchNo);
            record.setCustomerNo(customerNo);
            record.setOldRuleCode(ruleCode);
            record.setNewRuleCode(replaceRuleCode);
            record.setInterceptTime(new Date());
            collectionRuleCodeInterceptRecordMapper.insertSelective(record);
            // 规则码拦截是否空跑
            boolean ruleCodeInterceptEmptyRun = caseDecisionContext.isRuleCodeInterceptEmptyRun();
            if (ruleCodeInterceptEmptyRun) {
                // 更新
                collectionCaseInfoMapper.updateByPrimaryKeySelective(updateCaseInfo);
                log.debug("ruleCodeUpperLimit is over,but ruleCodeInterceptEmptyRun is true,customerNo:{}", customerNo);
                return;
            }
            // 替换兜底规则码
            updateCaseInfo.setRuleCode(replaceRuleCode);
            // 更新
            collectionCaseInfoMapper.updateByPrimaryKeySelective(updateCaseInfo);
            log.info("ruleCodeUpperLimit is over,customerNo:{},ruleCode:{},replaceRuleCode:{}", customerNo, ruleCode, replaceRuleCode);
        } catch (Exception e) {
            // 恢复规则码计次
            Long count = ruleCodeUpperLimitService.decrementTodayRuleCodeStrategyCount(ruleCode);
            log.error("ruleCodeUpperLimit error,ruleCode:{},++1:{},--1:{}", ruleCode, todayRuleCodeStrategyCount, count);
            // 抛出
            throw e;
        }
    }

    /**
     * 成功执行经营计划后，更新结果
     *
     * @param id     id
     * @param facts  经营计划参数
     * @param tryNum 失败重试次数
     * @return CollectionCaseInfo
     */
    private CollectionCaseInfo assembleCollectionCaseInfo(Long id, Map<String, Object> facts, int tryNum) {
        // 更新
        CollectionCaseInfo updateCaseInfo = new CollectionCaseInfo();
        updateCaseInfo.setId(id);
        updateCaseInfo.setExtendInfo(JSON.toJSONString(facts));
        // 执行动作Code
        updateCaseInfo.setExecActionCode((String) Optional.ofNullable(facts.get("sag_cod")).orElse(""));
        // 电子律师函Code
        Object lawyerLetterCode = facts.get("lawyerLetterCode");
        if (Objects.nonNull(lawyerLetterCode) && StringUtils.isNotBlank(lawyerLetterCode.toString())) {
            updateCaseInfo.setLawyerLetterCode(lawyerLetterCode.toString());
        }
        // 新老案件标识
        Object newFlag = facts.get("new_flag");
        if (Objects.nonNull(newFlag) && StringUtils.isNotBlank(newFlag.toString())) {
            updateCaseInfo.setNewFlag(newFlag.toString());
        }
        // 更新状态
        updateCaseInfo.setStatus(CaseDecisionStatusEnum.CASE_FINISH.name());
        updateCaseInfo.setDecisionTryNum(tryNum);
        // 解析输出规则码
        String ruleCode = (String) Optional.ofNullable(facts.get("rul_cod")).orElse("");
        updateCaseInfo.setRuleCode(ruleCode);
        return updateCaseInfo;
    }

}

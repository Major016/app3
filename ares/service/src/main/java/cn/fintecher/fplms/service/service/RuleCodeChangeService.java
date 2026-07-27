package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.enums.Tenant;
import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.CaseResultInfo;
import cn.fintecher.fplms.entity.domain.QCaseResultInfo;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.job.ClearCaseHandle;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.CaseResultInfoRepository;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.collection.CollectionUtil;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * @Author: chenyuhu
 * @Date: 2021/12/10 17:53
 * @Description:
 */
@Service
public class RuleCodeChangeService {

    private static final Logger logger = LoggerFactory.getLogger(RuleCodeChangeService.class);

    @Autowired
    private ClearCaseHandle clearCaseHandle;

    @Autowired
    private OutSourceCustomerService outSourceCustomerService;

    @Autowired
    private Configs configs;

    @Autowired
    private CaseResultInfoRepository caseResultInfoRepository;

    @Autowired
    private SwitchConfigs switchConfigs;

    /**
     * 规则码变化记录流水
     */
    public void ruleCodeChangeTurnRecord(String batchNo, int shardingTotal, int shardingItem){
        //List<CaseResultInfo> caseResultInfos = this.ruleCodeIsNotNull(batchNo);
        List<CaseResultInfo> caseResultInfos = this.ruleCodeIsNotNullBySharding(batchNo,shardingTotal,shardingItem);
        if (caseResultInfos.isEmpty()){
            return;
        }
        //进行规则码变化转出操作
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        logger.info("规则码变化相关操作,开始时间:{},案件数量:{}", LocalDateUtils.getDateStr(),caseResultInfos.size());
        List<String> caseNumbers = caseResultInfos.stream().map(CaseResultInfo::getCustomerNo).collect(Collectors.toList());
        if (switchConfigs.getAresCaseImportSplitJobSwitch() == 1) {
            // 分批操作
            List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseNumbers, configs.getAresCaseResultImportJobSplitNum());
            CountDownLatch countDownLatch = new CountDownLatch(lists.size());
            lists.forEach(list ->
                    AsyncProcessQueue.execute(() -> {
                        try {
                            clearCaseHandle.updateCaseHandleByCaseId(list, TurnGoal.SHIFT_OUT, TurnType.RULE_CODE_CHANGES);
                        } catch (Exception e) {
                            logger.error("案件导入，规则码变化操作异常", e);
                        } finally {
                            countDownLatch.countDown();
                        }
                    }));
            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                logger.error("案件导入，多线程结果计数异常", e);
            }
        }else {
            clearCaseHandle.updateCaseHandleByCaseId(caseNumbers, TurnGoal.SHIFT_OUT, TurnType.RULE_CODE_CHANGES);
        }

        //委外到电催时，需要更新委外客户列表的委外状态置为已收回，并记录流水
        //List<CaseResultInfo> caseResultInfoList = this.excludeRuleCodes(batchNo);
        List<CaseResultInfo> caseResultInfoList = this.excludeRuleCodesBySharding(batchNo,shardingTotal,shardingItem);
        List<String> customerNoList = caseResultInfoList.stream().map(CaseResultInfo::getCustomerNo).collect(Collectors.toList());
        outSourceCustomerService.customerRecycleForRuleCodeChange(customerNoList);
        stopWatch.stop();
        logger.info("已完成规则码变化相关操作,耗时:{}", stopWatch.getTotalTimeSeconds());
    }

    /**
     *
     * @param batchNo
     * @return
     */
    public List<CaseResultInfo> ruleCodeIsNotNullBySharding(String batchNo, int shardingTotal, int shardingItem) {
        return caseResultInfoRepository.findListByBatchShardingWithTenantCode(batchNo,shardingTotal,shardingItem, Tenant.SHUHE.getCode());
    }

    public List<CaseResultInfo> excludeRuleCodesBySharding(String batchNo, int shardingTotal, int shardingItem) {
        List<String> notInRuleCodeList = new ArrayList<>();
        List<String> needExcludeRuleCodes = configs.getNeedExcludeRuleCodes();
        if (CollectionUtil.isNotEmpty(needExcludeRuleCodes)) {
            logger.info("需要过滤的规则码:{}", needExcludeRuleCodes);
            notInRuleCodeList.addAll(needExcludeRuleCodes);
        }
        return caseResultInfoRepository.findListByBatchShardingWithTenentCodeAndNotIn(batchNo, shardingTotal, shardingItem, notInRuleCodeList,Tenant.SHUHE.getCode());
    }

}

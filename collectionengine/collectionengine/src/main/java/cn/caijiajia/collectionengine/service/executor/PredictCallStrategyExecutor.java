package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.PredictCallStrategyContext;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfoExample;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionCaseInfoMapper;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.service.PredictCallService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class PredictCallStrategyExecutor extends BatchExecutor<CollectionCaseInfo, PredictCallStrategyContext> {


    @Resource
    private CollectionCaseInfoMapper collectionCaseInfoMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private PredictCallService predictCallService;


    @Override
    public BatchData<CollectionCaseInfo, PredictCallStrategyContext> getBatchData(BatchData<CollectionCaseInfo, PredictCallStrategyContext> data) {
        PredictCallStrategyContext context = data.getParam();
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = DataHubService.generateBatchNo(currentDate);
        List<String> ruleCodes = Lists.newArrayList(PredictCallService.ruleCodeStrategyCache.keySet());
        if (CollectionUtils.isEmpty(ruleCodes)) {
            data.setData(Lists.newArrayList());
        } else {
            Long id = getLastItem(data) != null ? getLastItem(data).getId() : Optional.ofNullable(collectionCaseInfoMapper.selectMinId(batchNo)).orElse(0L);
            CollectionCaseInfoExample example = new CollectionCaseInfoExample();
            example.createCriteria()
                    .andBatchNoEqualTo(batchNo)
                    .andRuleCodeIn(ruleCodes)
                    .andIdGreaterThan(id);
            example.setOrderByClause("id asc limit " + context.getPageSize());
            List<CollectionCaseInfo> caseInfos = collectionCaseInfoMapper.selectByExample(example);
            data.setData(caseInfos);
        }
        return data;
    }


    @Override
    public void handle(CollectionCaseInfo caseInfo, BatchData<CollectionCaseInfo, PredictCallStrategyContext> batchData) throws Exception {
        PredictCallStrategyContext context = batchData.getParam();
        context.getBatchTotal().incrementAndGet();
        try {
            // 执行策略
            predictCallService.executeRoundStrategy(caseInfo,context);
        } catch (Exception e) {
            log.error("预测外呼案件执行策略失败,caseId:{},uid:{},ruleCode:{}",caseInfo.getCaseId(),caseInfo.getUid(),caseInfo.getRuleCode(),e);
        }
    }


    @Override
    protected int getThreadNum() {
        return configs.getPredictCallStrategyExecuteConfigBo().getThreadNum();
    }
}

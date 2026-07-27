package cn.caijiajia.collectionengine.job;

import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionengine.bo.CaseDecisionConfigBo;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.bo.CaseDecisionOfflineTagConfigBo;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.enums.ModelScoreTypeEnum;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.service.jobtask.impl.CaseDecisionJobTaskImpl;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * CaseDecisionJob
 *
 * @author shijianpeng
 */
@JobInfo
@Slf4j
public class CaseDecisionJob extends JobExecutor {
    @Resource
    private CaseDecisionJobTaskImpl caseDecisionJobTaskImpl;
    @Resource
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        // 执行
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        // externalData: {"caseDecisionRerun":true}
        // 当前日期
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        // 批次号
        String batchNo = DataHubService.generateBatchNo(currentDate);
        // 配置
        CaseDecisionConfigBo caseDecisionConfigBo = configs.getCaseDecisionConfigBo();
        List<CaseDecisionOfflineTagConfigBo> caseDecisionOfflineTagConfigBoList = configs.getCaseDecisionOfflineTagConfigBoList();
        // 构建分案上下文
        CaseDecisionContext caseDecisionContext = CaseDecisionContext.builder()
                .shardingTotal(shardingContext.getShardingTotal())
                .shardingItem(shardingContext.getShardingItem())
                .pageSize(caseDecisionConfigBo.getCaseNum())
                .batchNo(batchNo)
                .modelScoreType(ModelScoreTypeEnum.PRIMARY)
                .offlineFeatureTagSkipFlg(CommonFlag.NO)
                // 配置参数
                .tryNum(caseDecisionConfigBo.getTryNum())
                .bizKey(caseDecisionConfigBo.getBizKey())
                .rateLimitRetryInterval(caseDecisionConfigBo.getRateLimitRetryInterval())
                .caseDecisionFailThreshold(caseDecisionConfigBo.getCaseDecisionFailThreshold())
                .modelScoreToggleTimeThreshold(caseDecisionConfigBo.getModelScoreToggleTimeThreshold())
                .offlineFeatureTagToggleTimeThreshold(caseDecisionConfigBo.getOfflineFeatureTagToggleTimeThreshold())
                .ruleCodeInterceptEmptyRun(caseDecisionConfigBo.getRuleCodeInterceptEmptyRun())
                .ruleCodeInterceptOpen(caseDecisionConfigBo.getRuleCodeInterceptOpen())
                .caseDecisionOfflineTagConfigBoList(caseDecisionOfflineTagConfigBoList)
                .build();
        // 扩展
        Optional.ofNullable(StringUtils.isBlank(externalData) ? null : JSONObject.parseObject(externalData))
                // 调度参数
                // 是否重新跑案件
                .ifPresent(jsonObject -> caseDecisionContext.setCaseDecisionRerun(jsonObject.getBoolean("caseDecisionRerun")));
        try {
            caseDecisionJobTaskImpl.run(caseDecisionContext);
        } catch (Exception e) {
            log.error("caseDecisionJob execute error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

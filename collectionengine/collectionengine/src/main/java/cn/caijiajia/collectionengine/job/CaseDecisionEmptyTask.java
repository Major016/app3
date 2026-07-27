package cn.caijiajia.collectionengine.job;

import cn.caijiajia.collectionengine.bo.CaseDecisionConfigBo;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.service.jobtask.impl.CaseDecisionHtmlEmptyJobTaskImpl;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * @author feiyang.duan
 * @version 1.0
 * 描述: 分案空跑任务,逻辑依赖于{@link CaseDecisionJob}
 */
@Slf4j
@JobInfo(jobName = "caseDecisionEmptyTask")
public class CaseDecisionEmptyTask extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private CaseDecisionHtmlEmptyJobTaskImpl caseDecisionHtmlEmptyJobTask;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = DataHubService.generateBatchNo(currentDate);
        // 配置
        CaseDecisionConfigBo caseDecisionConfigBo = configs.getCaseDecisionConfigBo();
        //构建分案上下文
        CaseDecisionContext caseDecisionContext = CaseDecisionContext.builder()
                .batchNo(batchNo)
                .shardingItem(shardingContext.getShardingItem())
                .shardingTotal(shardingContext.getShardingTotal())
                // 配置参数
                .pageSize(caseDecisionConfigBo.getCaseNum())
                .tryNum(caseDecisionConfigBo.getTryNum())
                .build();

        try {
            caseDecisionHtmlEmptyJobTask.run(caseDecisionContext);
        } catch (Exception e) {
            log.error("caseDecisionHtmlEmptyJobTask execute error,e={}", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

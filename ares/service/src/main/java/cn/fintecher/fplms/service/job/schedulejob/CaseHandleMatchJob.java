package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.*;
import cn.fintecher.fplms.common.enums.CodeDistributeTypeEnum;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.domain.BatchJobStatus;
import cn.fintecher.fplms.entity.domain.QRuleCode;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.job.batchday.CaseHandleJob;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import cn.fintecher.fplms.service.utils.BatchUtil;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


@Slf4j
@JobInfo(jobName = "caseHandleMatchJob")
public class CaseHandleMatchJob extends JobExecutor {
    private final Logger logger = LoggerFactory.getLogger(CaseHandleMatchJob.class);

    @Autowired
    private CaseHandleJob caseHandleJob;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;
    @Autowired
    private RuleCodeRepository ruleCodeRepository;


    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("caseHandleMatchJob start");
        return execute(shardingContext, externalData);
    }


    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        if(caseHandleJob.judgejobSwitch(shardingContext.getShardingItem())){
            logger.info("人案匹配job开始");
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            caseHandleJob.runImportResource(shardingContext.getShardingTotal(),shardingContext.getShardingItem());
            stopWatch.stop();
            logger.info("人案匹配job执行完成,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        }else {
            try {
                distributedLock.lock(CaseHandleJob.LOCK_KEY);
                if (caseHandleJob.jobIsDone()) {
                    logger.info("人案匹配job执行完成,无需重复执行");
                } else {
                    logger.info("前置任务未完成或当日已发生人案导入");
                    // 判断超过时间阈值后是否前置mt任务仍未推数过来 && 人案匹配job当日未运行过,这个时候要进行job强制分配
                    if (caseHandleJob.isExecuteBase()) {
                        // 先让主job为PAUSED，防止被重复调用
                        BatchJobStatus batchJobStatus = new BatchJobStatus();
                        batchJobStatus.setStatus(DayBatchImportConstant.RUN_ING);
                        batchJobStatus.setBatchNo(BatchUtil.getBatchNo());
                        batchJobStatus.setJobType(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB);
                        batchJobStatus.setCompleteCount(0L);
                        Date now = new Date();
                        batchJobStatus.setDay(now);
                        batchJobStatus.setCreatedAt(now);
                        batchJobStatus.setUpdatedAt(now);
                        batchJobStatusRepository.saveAndFlush(batchJobStatus);
                        // 执行兜底分配
                        // 查出离线模型算法的规则码
                        BooleanBuilder query = new BooleanBuilder();
                        query.and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED)).and(QRuleCode.ruleCode1.codeDistributeType.eq(CodeDistributeTypeEnum.OFF_LINE_MODEL.name()));
                        Iterable<RuleCode> ruleCodeIterable = ruleCodeRepository.findAll(query);
                        List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeIterable);
                        int count = caseHandleJob.executeBaseDistribute(ruleCodeList);
                        batchJobStatusRepository.updateDoneAndCount(Long.valueOf(count), BatchUtil.getBatchNo(), DayBatchImportConstant.CASE_HANDLE_MATCH_JOB);
                    }
                }
            }finally {
                distributedLock.unlock(CaseHandleJob.LOCK_KEY);
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}

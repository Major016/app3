package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.CustInfoImportService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.Collections;

/**
 * 数据源案件导入job
 */
@Slf4j
@JobInfo(jobName = "caseInfoImportJob")
@Component
public class CustInfoScheduleImportJob extends JobExecutor {
    private final Logger logger = LoggerFactory.getLogger(CustInfoScheduleImportJob.class);
    @Autowired
    private CustInfoImportService custInfoImportService;

    /**
     * 】联系人数据源导入job
     * @param externalData externalData
     * @return JobResult
     */
    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("caseInfoImportJob success");
        return execute(shardingContext, externalData);
    }

    /**
     * 联系人数据源导入job
     * @param shardingContext shardingContext
     * @param externalData externalData
     * @return JobResult
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        CollectionContext jobContext = new CollectionContext();
        jobContext.setTenantCode(Tenant.SHUHE.getCode());
        jobContext.setCollectionJobEnum(CollectionJobEnum.CASE_INFO_JOB);
        jobContext.setBatchNo(BatchNoUtil.getSimpleBatchNo());
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        jobContext.setDependenceCollectionJobs(Collections.singletonList(CollectionJobEnum.PERSONAL_CONTACT_INFO_JOB.name()));
        try {
            logger.info("案件数据源导入开始");
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            custInfoImportService.runJob(jobContext);
            stopWatch.stop();
            logger.info("案件数据源导入成功,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        }catch (Exception e){
            log.error("caseInfoImportJob错误",e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

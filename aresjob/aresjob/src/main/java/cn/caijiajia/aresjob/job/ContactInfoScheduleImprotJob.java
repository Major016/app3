package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.ContactPersonInfoImportService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;


/**
 * 联系人数据源导入job
 */
@Slf4j
@JobInfo(jobName = "contactInfoImportJob")
@Component
public class ContactInfoScheduleImprotJob extends JobExecutor {
    private final Logger logger = LoggerFactory.getLogger(ContactInfoScheduleImprotJob.class);
    @Autowired
    private ContactPersonInfoImportService contactPersonInfoImportService;

    /**
     * 】联系人数据源导入job
     * @param externalData externalData
     * @return JobResult
     */
    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("contactInfoImportJob success");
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
        jobContext.setCollectionJobEnum(CollectionJobEnum.PERSONAL_CONTACT_INFO_JOB);
        jobContext.setBatchNo(BatchNoUtil.getSimpleBatchNo());
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        try {
            logger.info("联系人数据源导入开始");
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            contactPersonInfoImportService.runJob(jobContext);
            stopWatch.stop();
            logger.info("联系人数据源导入成功,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        }catch (Exception e){
            log.error("contactInfoImportJob错误",e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

package cn.caijiajia.collection.job.repair;

import cn.caijiajia.collection.domain.RepairBatch;
import cn.caijiajia.collection.service.repair.RepairBatchService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.function.Consumer;

/**
 * @author xun.wang
 * @description RepairBatchStatusSyncJob
 * @date 2021/3/11 下午2:32
 */
@Slf4j
@Service
@JobInfo(jobName = "repairBatchStatusSyncJob")
public class RepairBatchStatusSyncJob  extends JobExecutor {

    @Resource
    private RepairBatchService repairBatchService;

    @Autowired
    @Qualifier("repairBatchExecutor")
    private TaskExecutor repairBatchExecutor;
    @Override
    public JobResult execute(String externalData) {
        List<RepairBatch> list=repairBatchService.findPendingBatch();
        list.forEach(consumer);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
    private Consumer<RepairBatch> consumer=rb->{
        repairBatchExecutor.execute(()->{
            try{
                repairBatchService.repairStatusSync(rb);
            }catch (Exception e){
                log.error("修复批次状态同步处理异常",e);
            }
        });
    };

}

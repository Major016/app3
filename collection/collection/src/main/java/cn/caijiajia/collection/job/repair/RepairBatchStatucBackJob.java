package cn.caijiajia.collection.job.repair;

import cn.caijiajia.collection.service.repair.RepairBatchService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author xun.wang
 * @description RepairBatchStatucBackJob
 * @date 2021/3/11 下午2:33
 */
@Slf4j
@Service
@JobInfo(jobName = "repairBatchStatucBackJob")
public class RepairBatchStatucBackJob  extends JobExecutor {

    @Resource
    private RepairBatchService repairBatchService;
    @Override
    public JobResult execute(String externalData) {
        int rs=repairBatchService.repairBatchBack();
        log.info("批次修复收回:{}条.",rs);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

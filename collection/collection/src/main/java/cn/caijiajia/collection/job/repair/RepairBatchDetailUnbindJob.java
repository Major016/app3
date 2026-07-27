package cn.caijiajia.collection.job.repair;

import cn.caijiajia.collection.service.repair.RepairBatchDetailService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author xun.wang
 * @description RepairBatchListUnbindJob
 * @date 2021/3/11 下午2:33
 */
@Slf4j
@Service
@JobInfo(jobName = "repairBatchDetailUnbindJob")
public class RepairBatchDetailUnbindJob extends JobExecutor {

    @Resource
    private RepairBatchDetailService repairBatchDetailService;
    @Override
    public JobResult execute(String externalData) {
        int num=repairBatchDetailService.batchDetailUnbind();
        log.info("批次名单解绑数量:{}",num);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

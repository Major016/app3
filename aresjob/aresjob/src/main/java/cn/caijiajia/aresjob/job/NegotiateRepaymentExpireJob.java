package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.job.impl.NegotiateRepaymentExpireService;
import cn.caijiajia.schedulerplus.client.*;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 协商还款过期Job
 *
 * @author shijianpeng
 */
@JobInfo(jobName = "negotiateRepaymentExpireJob")
@RestController
public class NegotiateRepaymentExpireJob extends JobExecutor {

    @Resource
    private NegotiateRepaymentExpireService negotiateRepaymentExpireService;

    @Override
    public JobResult execute(String externalData) {
        JobContext jobContext = new JobContext();
        negotiateRepaymentExpireService.runSingleJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}

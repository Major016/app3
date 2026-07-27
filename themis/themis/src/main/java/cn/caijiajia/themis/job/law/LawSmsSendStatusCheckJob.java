package cn.caijiajia.themis.job.law;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.law.impl.LawSmsSendStatusCheckService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * The type Law sms send status check job.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/11
 */
@Slf4j
@JobInfo(jobName = "lawSmsSendStatusCheckJob")
public class LawSmsSendStatusCheckJob extends JobExecutor {
    @Resource
    private LawSmsSendStatusCheckService lawSmsSendStatusCheckService;
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            lawSmsSendStatusCheckService.run(shardingContext);
        } catch (Exception e) {
            log.error("【LawSmsSendStatusCheckJob】LawSmsSendStatusCheckJob 执行异常,e:{}", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.service.user.UserInnerssoInfoService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;

import javax.annotation.Resource;

/**
 * 北森同步Job
 *
 * @author shijianpeng
 */
@JobInfo(jobName = "userInnerssoInfoJob")
public class UserInnerssoInfoJob extends JobExecutor {
    @Resource
    private UserInnerssoInfoService userInnerssoInfoService;

    @Override
    public JobResult execute(String externalData) {
        return userInnerssoInfoService.syncInnerssoUser();
    }
}

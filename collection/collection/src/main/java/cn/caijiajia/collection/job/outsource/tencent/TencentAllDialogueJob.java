package cn.caijiajia.collection.job.outsource.tencent;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;

/**
 *
 * @author changyong
 * @date 2019/5/10 | 7:22 PM
 *
 * @Description: 
 */
@JobInfo(jobName = "tencentAllDialogueJob")
public class TencentAllDialogueJob extends JobExecutor {
//
//    @Autowired
//    private TencentService tencentService;

    @Override
    public JobResult execute(String externalStr) {

//        tencentService.downloadAllDialogueText(externalStr);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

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
@JobInfo(jobName = "tencentAllReportJob")
public class TencentAllReportJob extends JobExecutor {
//
//    @Autowired
//    private TencentService tencentService;

    @Override
    public JobResult execute(String externalStr) {

//        tencentService.downloadAllReport(externalStr);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

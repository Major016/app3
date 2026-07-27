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
 * 1、同步腾讯云ai催收报告
 * 注意：最先执行，将催记列表插入表outsourced_collection_records，之后通过TencentDialogueJob任务将催记内容更新到该表中
 *
 */
@JobInfo(jobName = "tencentReportJob")
public class TencentReportJob extends JobExecutor {
//
//    @Autowired
//    private TencentService tencentService;

    @Override
    public JobResult execute(String externalStr) {

//        tencentService.downloadReport(externalStr);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

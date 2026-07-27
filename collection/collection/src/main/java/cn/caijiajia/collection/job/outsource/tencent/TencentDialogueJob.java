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
 * 2、同步腾讯云催收对话信息
 * 注意：在TencentReportJob任务执行完成之后才可以执行该任务，将更新催记内容更新到outsourced_collection_records
 *      之后通过TencentRecordJob将录音文件从腾讯云同步回来到oss上，将文件地址更新到催记表中
 */
@JobInfo(jobName = "tencentDialogueJob")
public class TencentDialogueJob extends JobExecutor {
//
//    @Autowired
//    private TencentService tencentService;

    @Override
    public JobResult execute(String externalStr) {

//        tencentService.downDialogueText(externalStr);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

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
 * 3、同步腾讯云ai催收录音文件，在TencentDialogueJob任务完成之后开始该任务，将录音地址更新到outsourced_collection_records表中
 */
@JobInfo(jobName = "tencentRecordJob")
public class TencentRecordJob extends JobExecutor {
//
//    @Autowired
//    private TencentService tencentService;

    @Override
    public JobResult execute(String externalStr) {

//        tencentService.downRecordsByDescribe(externalStr);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

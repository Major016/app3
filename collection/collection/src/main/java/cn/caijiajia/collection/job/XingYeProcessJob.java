package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.xingye.XingYeProcessService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author changyong
 * @date 2018/9/11 | 下午1:52
 *
 * @Description:
 *
 *  兴业代催录音文件打包job
 *
 */
@JobInfo
public class XingYeProcessJob extends JobExecutor {

    @Autowired
    private XingYeProcessService xingYeFileProcessService;


    @Override
    public JobResult execute(String externalStr) {

        xingYeFileProcessService.pacFilesToS3(externalStr);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

package cn.caijiajia.collection.job.avaya;

import cn.caijiajia.collection.service.avaya.AvayaFileProcessService;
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
 *  从sftp获取avaya的csv文件，上传到s3，并记录
 *
 */
@JobInfo(jobName = "avayaFileProcessJobV2")
public class AvayaFileProcessJobV2 extends JobExecutor {
    @Autowired
    private AvayaFileProcessService avayaFileProcessService;


    @Override
    public JobResult execute(String externalStr) {

        avayaFileProcessService.transFileSftpToS3V2(externalStr);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

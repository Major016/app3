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
 *  清理sftp上边的avaya文件，迁移到s3上
 *
 */
@JobInfo
public class AvayaSftp2S3Job extends JobExecutor {
    @Autowired
    private AvayaFileProcessService avayaFileProcessService;


    @Override
    public JobResult execute(String externalStr) {

        avayaFileProcessService.transAvayaSftp2S3(externalStr);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

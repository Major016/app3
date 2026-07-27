package cn.caijiajia.collection.job;


import cn.caijiajia.collection.service.OutsourcingCollectionService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午2:58
 * @Description: 同步催收外包催记录音文件数据
 */
@JobInfo
public class RsyncSftpCuijiWavJob extends JobExecutor {

    @Autowired
    private OutsourcingCollectionService outsourcingCollectionService;

    @Override
    public JobResult execute(String externalData) {

        // 2、处理sftp催记文件（解析sftp文档）
        outsourcingCollectionService.rsyncSftpCuijiWav(externalData);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

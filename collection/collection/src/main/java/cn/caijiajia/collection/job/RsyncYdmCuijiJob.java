package cn.caijiajia.collection.job;


import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.service.executor.collectioncj.YdmStatusCuijiSyncExecutor;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午2:58
 * @Description: 同步催收外包云电猫催记状态数据
 */
@JobInfo
public class RsyncYdmCuijiJob extends JobExecutor {

    @Autowired
    private YdmStatusCuijiSyncExecutor ydmStatusCuijiSyncExecutor;

    @Autowired
    private BatchExecutorService batchService;

    private Logger logger = LoggerFactory.getLogger(RsyncYdmCuijiJob.class);

    @Override
    public JobResult execute(String externalData) {

        // 1、同步云电猫的（api接口同步）
        try {
            batchService.execute(ydmStatusCuijiSyncExecutor, externalData);
        } catch (Exception e) {
            logger.warn("同步云电猫催记状态异常：", e);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

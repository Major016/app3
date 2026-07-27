package cn.caijiajia.collection.job;


import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.service.executor.collectioncj.CuijiSyncExecutor;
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
 * @Description: 同步催收外包云电猫催记数据
 */
@JobInfo
public class RsyncCuijiJob extends JobExecutor {

    @Autowired
    private CuijiSyncExecutor cuijiSyncExecutor;

    @Autowired
    private BatchExecutorService batchService;

    private Logger logger = LoggerFactory.getLogger(RsyncCuijiJob.class);

    @Override
    public JobResult execute(String externalData) {

        // 1、同步云电猫的（api接口同步）
        try {
            batchService.execute(cuijiSyncExecutor, externalData);
        } catch (Exception e) {
            logger.warn("同步云电猫催记异常：", e);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

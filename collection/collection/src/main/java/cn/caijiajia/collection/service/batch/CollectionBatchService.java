package cn.caijiajia.collection.service.batch;

import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobStatus;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.BatchJobStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//与batchService的区别是可以同一批数据跑几种job
@Service
public class CollectionBatchService<T> {

    private Logger logger = LoggerFactory.getLogger(CollectionBatchService.class);

    @Autowired
    private Configs configs;
    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private BatchJobStatusService batchJobStatusService;


    public void process(JobTask task, CollectionDailyBO collectionDailyBO, BatchExecutor executor) {
        //正常跑批
        commonProcess(task, collectionDailyBO, executor);
    }

    private void commonProcess(JobTask task, CollectionDailyBO collectionDailyBO, BatchExecutor executor) {
        //判job是否执行成功过，不需要再次执行
        //如果没当天跑批记录，初始记录
        BatchJobStatus batchJobStatus = batchJobStatusService.getBatchJobStatus(collectionDailyBO.getRunDate(), task.getType());

        if (batchJobStatusService.canStart(batchJobStatus)) {
            batchJobStatusService.updateStatus(JobStatus.RUNNING, collectionDailyBO.getRunDate(), task.getType(), 0);

            taskProcess(task, collectionDailyBO, executor);


        }
    }


    private void taskProcess(JobTask task, CollectionDailyBO collectionDailyBO, BatchExecutor executor) {
        task.deleteRecords(collectionDailyBO.getRunDate());
        try {

            int count = task.getBatchSum(collectionDailyBO.getRunDate());

            if (count > 0) {
                batchService.execute(executor, collectionDailyBO);
            }

            //总数做循环结束条件

            batchJobStatusService.updateStatus(JobStatus.DONE, collectionDailyBO.getRunDate(), task.getType(), count);
        } catch (Exception e) {
            logger.error("处理异常", e);
            throw new CjjServerException(e);
        }

    }

    @Transactional(transactionManager = "transactionManager0", propagation = Propagation.REQUIRES_NEW)
    public void processData(JobTask task, List<T> dataList) {
        //每批次多线程处理
        try {
            task.processCommonData(dataList);
        } catch (Exception e) {
            logger.error("处理异常", e);
            throw e;
        }
    }


}

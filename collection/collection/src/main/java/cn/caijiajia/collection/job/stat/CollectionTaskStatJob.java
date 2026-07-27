package cn.caijiajia.collection.job.stat;

import cn.caijiajia.collection.amque.domain.TCollectionQueue;
import cn.caijiajia.collection.service.stat.CollectionTaskStatService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentMap;

@Slf4j
@JobInfo(jobName = "collectionTaskStatJob")
@Service
public class CollectionTaskStatJob extends JobExecutor {

    @Autowired
    private CollectionTaskStatService taskStatService;

    @Override
    public JobResult execute(String externalData) {
        try {
            taskStatService.doCollectionTaskStat();
        } catch (Exception e) {
            log.warn("collectionTaskStatJob 统计作业发生异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);

        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}

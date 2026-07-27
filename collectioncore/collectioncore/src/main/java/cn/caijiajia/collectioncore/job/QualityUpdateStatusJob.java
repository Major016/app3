package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.service.quality.QualityOrderInfoService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @author wdy
 * @date 2022-03-09
 */
@Slf4j
@JobInfo(jobName = "qualityUpdateStatusJob")
public class QualityUpdateStatusJob extends JobExecutor {

    @Autowired
    private QualityOrderInfoService orderInfoService;

    @Override
    public JobResult execute(String externalData) {
        try {
            orderInfoService.qualityUpdateStatus();
        } catch (Exception e) {
            log.error("qualityUpdateStatusJob错误", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}

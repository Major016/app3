package cn.caijiajia.collectioncore.job;


import cn.caijiajia.collectioncore.service.quality.QualityOrderInfoService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 重试发起初始状态的质检单的BPM流程
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-03-08 14:57
 **/

@Slf4j
@JobInfo(jobName = "qualityStartProcessRetryJob")
@RestController
public class QualityStartProcessRetryJob extends JobExecutor {

    @Autowired
    private QualityOrderInfoService qualityOrderInfoService;

    @Override
    @GetMapping("/qualityStartProcessRetryJob")
    public JobResult execute(String externalData) {
        log.info("重试发起初始状态的质检单的BPM流程任务start");
        int days = 3, nums = 50;
        if (StringUtils.isNotBlank(externalData)) {
            String[] split = externalData.split(",");
            if (split.length > 0) {
                days = Integer.valueOf(split[0]);
            }
            if (split.length > 1) {
                nums = Integer.valueOf(split[1]);
            }
        }
        // 获取所有未发起的质检订单记录
        qualityOrderInfoService.retryInitQualityOrderStartBpm(days, nums);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

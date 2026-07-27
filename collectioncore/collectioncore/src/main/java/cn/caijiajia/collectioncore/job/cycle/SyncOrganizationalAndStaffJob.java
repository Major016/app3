package cn.caijiajia.collectioncore.job.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.JobExtra;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.service.cycle.SyncOrgAndStaffService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/01
 */
@Slf4j
@JobInfo(jobName = "syncOrganizationalAndStaffJob")
public class SyncOrganizationalAndStaffJob extends JobExecutor {

    private static final String DEFAULT_CHANNEL = "xunhuan";

    @Autowired
    private SyncOrgAndStaffService syncOrgAndStaffService;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        JobExtra jobExtra = null;
        if (StringUtils.isNotEmpty(externalData)) {
            jobExtra = JSON.parseObject(externalData, JobExtra.class);
        }
        String channel = jobExtra == null ? DEFAULT_CHANNEL : jobExtra.getChannel();
        Map<String, String> syncStaffMap = configs.getSyncStaffMap();
        syncOrgAndStaffService.syncOrgAndStaff(channel, syncStaffMap);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

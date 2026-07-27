package cn.caijiajia.collection.job.outsource.auto;

import cn.caijiajia.collection.service.sftp.SftpV2Service;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.primitives.Ints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 委外自动化sftp文件自动清理job
 * @author fanisty
 */
@Slf4j
@JobInfo(jobName = "sftpCleanerJob")
public class SftpCleanerJob extends JobExecutor {

    @Autowired
    private SftpV2Service sftpV2Service;

    @Override
    public JobResult execute(String externalData) {
        log.info("[sftpCleanerJob]sftp自动清理job开始");

        int days = 10;
        try {
            days = StringUtils.isNotBlank(externalData) ? Ints.tryParse(externalData) : 10;
        } catch (Exception e) {
            log.warn("【sftpCleanerJob】解析参数失败", e);
        }

        // 委外自动化-sftp清理
        sftpV2Service.outsourceCleaner(days);

        // 通用化清理
        sftpV2Service.commonCleaner();

        log.info("[sftpCleanerJob]sftp自动清理job结束");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

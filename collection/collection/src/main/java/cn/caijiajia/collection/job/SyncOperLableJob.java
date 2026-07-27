package cn.caijiajia.collection.job;

import cn.caijiajia.collection.datahub.domain.CollectionFAmqueOperationLableAll;
import cn.caijiajia.collection.service.AmqueOpLabelService;
import cn.caijiajia.collection.service.DatahubOpLabelService;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 同步贷后标签数据
 *
 * @author luoxun
 */
@JobInfo(jobName = "syncOperLableJob")
@Slf4j
public class SyncOperLableJob extends JobExecutor {

    @Autowired
    private DatahubOpLabelService datahubOpLabelService;

    @Autowired
    private AmqueOpLabelService amqueOpLabelService;

    @Override
    public JobResult execute(String externalData) {
        log.info("【SyncOperLableJob】同步贷后标签数-开始");
        try {
            long count = datahubOpLabelService.count();
            log.info("【SyncOperLableJob】待同步数量：{}", count);
            if (count <= 0) {
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            // 删除原有数据
            amqueOpLabelService.deleteAll();
            int limit = 5000;
            int etlId = 0;
            do {
                List<CollectionFAmqueOperationLableAll> lists = datahubOpLabelService.queryPage(limit, etlId);
                if (CollectionUtil.isNotEmpty(lists)) {
                    amqueOpLabelService.batchInsert(lists);
                    etlId = lists.get(lists.size() - 1).getEtlId();
                } else {
                    break;
                }
            } while (true);

        } catch (Exception e) {
            log.info("【SyncOperLableJob】同步客户投诉内容数据-异常结束={}", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        log.info("【SyncOperLableJob】同步客户投诉内容数据-结束");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}

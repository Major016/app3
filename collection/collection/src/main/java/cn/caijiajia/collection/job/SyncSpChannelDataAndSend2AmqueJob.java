package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.SpChannelService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * 同步特殊资方数据，并以消息形式发送给 amque
 */
@JobInfo(jobName = "syncSpChannelDataAndSend2AmqueJob")
@Slf4j
public class SyncSpChannelDataAndSend2AmqueJob extends JobExecutor {

    @Autowired
    SpChannelService spChannelService;

    // 批次号后缀
    private static final String BATCH_NO_SUFFIX = "002";

    // 日期格式
    private static final String DATE_PATTERN = "yyyyMMdd";

    // 每回合同步数量
    private static final int PER_SYNC_COUNT = 1000;

    // 每回合发送数量
    private static final int PER_SEND_COUNT = 1000;

    @Override
    public JobResult execute(String queryString) {
        Map<String, String> configMap = this.parseConfigData(queryString);
        String batchNo = configMap.get("date") + BATCH_NO_SUFFIX;
        try {
            // (0) 预处理 (当需要重新同步数据或重新发送数据时，需执行此操作)
            if ("1".equals(configMap.get("reSync"))) {
                CompletableFuture
                        .allOf(spChannelService.deleteCustomerDataBeforeReSyncAsync(batchNo, PER_SYNC_COUNT), spChannelService.deleteOrderDataBeforeReSyncAsync(batchNo, PER_SYNC_COUNT))
                        .join();
            } else if ("1".equals(configMap.get("reSend"))) {
                spChannelService.updateDataBeforeReSend(batchNo, PER_SYNC_COUNT);
            }
            // (1) 同步数据 (客户层数据与订单层数据并行同步，主线程等待至两者均同步完成)
            CompletableFuture
                    .allOf(spChannelService.syncCustomerDataAsync(batchNo, PER_SYNC_COUNT), spChannelService.syncOrderDataAsync(batchNo, PER_SYNC_COUNT))
                    .join();
            // (2) 发送数据
            spChannelService.sendData(batchNo, PER_SEND_COUNT);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch(Exception e) {
            log.error("[SpChannel]: 执行任务失败({})", e.getMessage(), e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, e.getMessage());
        }
    }

    /**
     * 解析 job 传参
     * date=yyyyMMdd 日期
     * reSync=1 需要重新同步数据 (同步完成后继续发送)
     * reSend=1 需要重新发送数据
     *
     * @param queryString date=yyyyMMdd&reSync=1&reSend=1 (date 默认为当天日期)
     */
    private Map<String, String> parseConfigData(String queryString) {
        Map<String, String> configMap = new HashMap<>();

        if (StringUtils.isNotBlank(queryString)) {
            Stream.of(StringUtils.split(queryString, "&"))
                    .map(subString -> StringUtils.split(subString, "="))
                    .filter(item -> item != null && item.length == 2) // 过滤无效设置项
                    .forEach(item -> configMap.put(item[0], item[1]));
        }

        // 未传入日期，则默认取当天日期
        if (StringUtils.isBlank(configMap.get("date"))) {
            configMap.put("date", LocalDate.now().toString(DATE_PATTERN));
        }

        return configMap;
    }
}

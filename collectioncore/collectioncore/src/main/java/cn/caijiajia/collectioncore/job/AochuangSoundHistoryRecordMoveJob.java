package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneVoiceFileService;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * @author liuxiang2640
 * @date 2023/7/15
 * description: 背景：奥创历史录音同步录音库,迁移完该JOB停止。利用聚族索引，提高SQL查询效率.
 */

@Slf4j
@JobInfo(jobName = "aochuangSoundHistoryRecordMoveJob")
public class AochuangSoundHistoryRecordMoveJob extends JobExecutor {

    private static final String CC_WORK_PHONE_CALL_RECORD_ID = "cc_work_phone_call_record_id";

    @Resource(name = "collectioncore")
    private RedisClient redisClient;

    @Autowired
    private WorkPhoneCallRecordBoRepository repository;

    @Autowired
    private Configs configs;

    @Resource(name = "moveExecutor")
    private ThreadPoolTaskExecutor moveExecutor;

    @Resource
    private WorkPhoneVoiceFileService workPhoneVoiceFileService;


    @Override
    public JobResult execute(String externalData) {
        Long workPhoneCallRecordId;
        //获取id游标
        String id = redisClient.getRedisOps().opsForValue().get(CC_WORK_PHONE_CALL_RECORD_ID);
        if (StringUtils.isNotBlank(id)) {
            workPhoneCallRecordId = Long.valueOf(id);
        } else {
            JobParam jobParam = JSON.parseObject(externalData, JobParam.class);
            workPhoneCallRecordId = jobParam.getId();
        }
        //job执行时间不确定 所以异步执行
        new OssMoveThread().setId(workPhoneCallRecordId).start();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    public class OssMoveThread extends Thread {
        private Long id;

        public OssMoveThread setId(Long id) {
            this.id = id;
            return this;
        }

        @Override
        public void run() {
            List<WorkPhoneCallRecord> data;
            while (true) {
                if (!canRun()) {
                    log.info("job执行时间不在指定时间范围，退出！");
                    break;
                }
                data = repository.selectData(id);
                log.info("workPhoneRecord max id:{};data:{}", id, JSON.toJSONString(data));
                if (CollectionUtils.isEmpty(data)) {
                    log.info("workPhoneRecord history record job done，please close this job;id:{}", id);
                    break;
                }
                batchHandle(data);
                id = data.stream().min(Comparator.comparing(WorkPhoneCallRecord::getId)).get().getId();
                //将最小id放入redis中，待第二日跑批使用
                redisClient.getRedisOps().opsForValue().set(CC_WORK_PHONE_CALL_RECORD_ID, String.valueOf(id), 2, TimeUnit.DAYS);
            }
        }
    }

    public boolean canRun() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        //夜里19点到第二天早上7跑,不占用经办作业时间机器资源
        Map<String, Integer> recordMoveJobRunTimeLimit = configs.getRecordMoveJobRunTimeLimit();
        //主要想在夜里23点到第二天早上8跑该任务
        return hour > recordMoveJobRunTimeLimit.get("minHour") || hour < recordMoveJobRunTimeLimit.get("maxHour");
    }

    public void batchHandle(List<WorkPhoneCallRecord> data) {
        CountDownLatch countDownLatch = new CountDownLatch(data.size());
        for (WorkPhoneCallRecord record : data) {
            moveExecutor.execute(() -> {
                try {
                    workPhoneVoiceFileService.sendRecordMsg(record);
                } catch (Exception e) {
                    log.warn("record:{} move exception", JSON.toJSONString(record), e);
                } finally {
                    countDownLatch.countDown();
                }
            });
        }
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("record move job main thread error", e);
            Thread.currentThread().interrupt();
        }

    }


    @Data
    static class JobParam {
        Long id;
    }



}

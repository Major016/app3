package cn.caijiajia.collectioncore.job;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * @author liuxiang2640
 * @date 2023/6/14
 * description: 背景：AI录音之前下载到oss桶路径为/aiCall/voice/records/。。。
 * 而oss对象名称规范中不建议使用/作为开头并且部分oss同步工具明确要求不能使用/开头作为对象名称前缀，
 * 现AI实验室要挂载AI录音，/开头导致挂载不了，所以开发该job迁移历史不规范路径录音。
 */

/**
 * 已迁移完成，该job下线
 */
@Slf4j
@JobInfo(jobName = "AiSoundRecordOssMove")
public class AiSoundRecordOssMoveJob extends JobExecutor {

    private static final String CC_AI_CALL_RECORD_ID = "cc_ossMoveJob_ai_call_record_id";

    @Resource(name = "collectioncore")
    private RedisClient redisClient;

    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;
    @Autowired
    private OssService ossService;
    @Autowired
    private Configs configs;

    @Resource(name = "moveExecutor")
    private ThreadPoolTaskExecutor aiRecordOssMoveExecutor;

    @Value("${collection.oss.bucketName}")
    private String bucketName;


    @Override
    public JobResult execute(String externalData) {
        Long aiCallRecordId;
        String aiCallRecordIdOfString = redisClient.getRedisOps().opsForValue().get(CC_AI_CALL_RECORD_ID);
        if (StringUtils.isNotBlank(aiCallRecordIdOfString)) {
            aiCallRecordId = Long.valueOf(aiCallRecordIdOfString);
        } else {
            JobParam jobParam = JSON.parseObject(externalData, JobParam.class);
            aiCallRecordId = jobParam.getId();
        }
        //job执行时间不确定 所以异步执行
        new OssMoveThread().setId(aiCallRecordId).start();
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
            List<AiCallRecord> data;
            while (true) {
                if (!canRun()) {
                    log.info("job执行时间不在指定时间范围，退出！");
                    break;
                }
                data = aiCallRecordMapper.selectData(id);
                log.info("oss move max id:{};data:{}", id, JSON.toJSONString(data));
                if (CollectionUtils.isEmpty(data)) {
                    log.info("oss move job done，please close this job;id:{}", id);
                    break;
                }
                move(data);
                id = data.stream().min(Comparator.comparing(AiCallRecord::getId)).get().getId();
                //将最小id放入redis中，待第二日跑批使用
                redisClient.getRedisOps().opsForValue().set(CC_AI_CALL_RECORD_ID, String.valueOf(id), 2, TimeUnit.DAYS);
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

    public void move(List<AiCallRecord> data) {
        CountDownLatch countDownLatch = new CountDownLatch(data.size());
        for (AiCallRecord record : data) {
            aiRecordOssMoveExecutor.execute(() -> {
                try {
                    handle(record);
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

    private void handle(AiCallRecord recordInfo) {
        String newOssUrl = recordInfo.getRecordLocalUrl().substring(1);
        boolean moveStatus = this.moveOssObject(bucketName, recordInfo.getRecordLocalUrl(), bucketName, newOssUrl);
        log.info("newOssUrl:{} moveStatus :{}", newOssUrl, moveStatus);
        //更新新路径
        recordInfo.setRecordLocalUrl(newOssUrl);
        aiCallRecordMapper.updateByPrimaryKey(recordInfo);
    }

    @Data
    static class JobParam {
        Long id;
    }

    public boolean moveOssObject(String oldBucketName, String oldUrl, String newBucketName, String newUrl) {
        boolean moveStatus;
        InputStream inputStream = null;
        try {
            inputStream = ossService.downloadFile(oldBucketName, oldUrl);
            moveStatus = ossService.uploadFile(newBucketName, newUrl, inputStream, null);
        } catch (Exception e) {
            log.warn("downLoadFromOtherBucket fail, oldBucketName:{},oldUrl:{},newBucketName:{},newUrl:{}", oldBucketName, oldUrl, newBucketName, newUrl, e);
            moveStatus = false;
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.warn("downLoadFromOtherBucket oldBucketName:{} oldUrl:{},inputStream close IOException", oldBucketName, oldUrl, e);
                }
            }
        }
        return moveStatus;

    }


}

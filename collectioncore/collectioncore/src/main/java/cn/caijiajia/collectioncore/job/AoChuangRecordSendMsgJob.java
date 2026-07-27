package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.constants.RedisConstants;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneVoiceFileService;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * 奥创历史录音同步到录音库中
 * @author wudi
 * @date 2023-03-09
 */
@Slf4j
@JobInfo(jobName = "AoChuangRecordSendMsgJob")
public class AoChuangRecordSendMsgJob extends JobExecutor {

    @Resource(name = "collectioncore")
    private RedisClient redisClient;

    @Resource
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Resource
    private WorkPhoneVoiceFileService workPhoneVoiceFileService;

    @Resource
    private Configs configs;

    @Override
    public JobResult execute(String externalData){
        try{
            AoChuangRecordSendMsgJobContext aoChuangRecordSendMsgJobContext = new AoChuangRecordSendMsgJobContext();
            if (StringUtils.isNotEmpty(externalData)) {
                aoChuangRecordSendMsgJobContext = JSON.parseObject(externalData, AoChuangRecordSendMsgJobContext.class);
            }else{
                String pushDate = redisClient.getRedisOps().opsForValue().get(RedisConstants.AOCHUANG_RECORDS_TO_KNOWLEDGEBASE_DATE);
                pushDate = StringUtils.isBlank(pushDate) ? configs.getAoChuangMsgDate() : pushDate;
                aoChuangRecordSendMsgJobContext.setBeginTime(DateUtils.getAssignDate(pushDate));
                aoChuangRecordSendMsgJobContext.setEndTime(DateUtil.dateAdd(DateUtils.getAssignDate(pushDate),1));
            }

            Condition<WorkPhoneCallRecord> recordCondition = new Condition<>(WorkPhoneCallRecord.class);
            recordCondition.and()
                    .andIsNotNull(WorkPhoneCallRecord::getOssRecordFileUrl)
                    .andIsNotNull(WorkPhoneCallRecord::getAnswerTime)
                    .andIsNotNull(WorkPhoneCallRecord::getEndTime)
                    .andIsNotNull(WorkPhoneCallRecord::getTalkLength)
                    .andGreaterThanEqual(WorkPhoneCallRecord::getCreatedAt, aoChuangRecordSendMsgJobContext.getBeginTime())
                    .andLessThan(WorkPhoneCallRecord::getCreatedAt, aoChuangRecordSendMsgJobContext.getEndTime());

            List<WorkPhoneCallRecord> callRecords = workPhoneCallRecordMapper.findAllByConditionHints(recordCondition,
                    new Hints().addSort("created_at", Direction.ASC));
            log.info("奥创录音同步录音库，beginTime:{}， endTime:{}", DateUtils.convert2Str(aoChuangRecordSendMsgJobContext.getBeginTime(),DateUtils.YMD2),
                    DateUtils.convert2Str(aoChuangRecordSendMsgJobContext.getEndTime(),DateUtils.YMD2));
            if(!CollectionUtils.isEmpty(callRecords)){
                callRecords.forEach(workPhoneCallRecord -> {
                    workPhoneVoiceFileService.sendRecordMsg(workPhoneCallRecord);
                });
                log.info("奥创录音同步录音库成功");
            }else{
                log.info("奥创录音未查到数据，无法推送");
            }
            if (StringUtils.isBlank(externalData)) {
                redisClient.getRedisOps().opsForValue().set(RedisConstants.AOCHUANG_RECORDS_TO_KNOWLEDGEBASE_DATE, DateUtils.convert2Str(aoChuangRecordSendMsgJobContext.getEndTime(),DateUtils.YMD2));
                log.info("奥创录音当前日期:{}", DateUtils.convert2Str(aoChuangRecordSendMsgJobContext.getBeginTime()));
            }
        }catch (Exception e){
            log.error("AoChuangRecordSendMsgJob错误", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}

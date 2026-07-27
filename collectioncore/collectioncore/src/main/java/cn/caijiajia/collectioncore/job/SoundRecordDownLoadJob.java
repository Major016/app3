package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/26 15:49
 */

@Slf4j
@JobInfo(jobName = "soundRecordDownLoadJob")
public class SoundRecordDownLoadJob extends JobExecutor {

    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;

    @Autowired
    private CollectionCoreService collectionCoreService;

    @Override
    public JobResult execute(String externalData) {
        try {
            JobCommonContext soundRecordDownLoadJobContext = new JobCommonContext();
            if (StringUtils.isNotEmpty(externalData)) {
                soundRecordDownLoadJobContext = JSON.parseObject(externalData, JobCommonContext.class);
            }
            Date beginTime=null;
            Date endTime=null;
            if(Objects.isNull(soundRecordDownLoadJobContext.getBeginTime())){
                //扫描当天的，减少扫描的数据量，提升sql性能
                beginTime= DateUtil.getStartOfDay(new Date());
                soundRecordDownLoadJobContext.setBeginTime(beginTime);
            }
            if(Objects.isNull(soundRecordDownLoadJobContext.getEndTime())){
                endTime= new Date();
                soundRecordDownLoadJobContext.setEndTime(endTime);
            }

            Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
            graphCondition.and()
                    .andEqual(AiCallRecord::getDelFlag, 1)
                    .andEqual(AiCallRecord::getExecStatus, ExecStatus.SUCCESS.name())
                    .andEqual(AiCallRecord::getCallStatus, CallStatus.DONE.name())
                    .andIsNotNull(AiCallRecord::getRecordUrl)
                    .andIsNull(AiCallRecord::getRecordLocalUrl)
                    .andGreaterThanEqual(AiCallRecord::getCreatedAt,soundRecordDownLoadJobContext.getBeginTime())
                    .andLessThanEqual(AiCallRecord::getCreatedAt,soundRecordDownLoadJobContext.getEndTime());
            List<AiCallRecord> aiCallRecordList=aiCallRecordMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort("created_at", Direction.DESC));
            if(CollectionUtil.isNotEmpty(aiCallRecordList)){
                aiCallRecordList.forEach(item->{
                    collectionCoreService.dhUpLoadSoundRecord(item);
                });
            }

            Condition<AiCallRecord> callTimeGraphCondition = new Condition<>(AiCallRecord.class);
            callTimeGraphCondition.and()
                    .andEqual(AiCallRecord::getDelFlag, 1)
                    .andEqual(AiCallRecord::getExecStatus, ExecStatus.SUCCESS.name())
                    .andEqual(AiCallRecord::getCallStatus, CallStatus.DONE.name())
                    .andIsNotNull(AiCallRecord::getRecordUrl)
                    .andIsNull(AiCallRecord::getRecordLocalUrl)
                    .andGreaterThanEqual(AiCallRecord::getCallTime,soundRecordDownLoadJobContext.getBeginTime())
                    .andLessThanEqual(AiCallRecord::getCallTime,soundRecordDownLoadJobContext.getEndTime());
            List<AiCallRecord> callTimeList=aiCallRecordMapper.findAllByConditionHints(callTimeGraphCondition, new Hints<>().addSort("created_at", Direction.DESC));
            if(CollectionUtil.isNotEmpty(callTimeList)){
                callTimeList.forEach(item->{
                    collectionCoreService.dhUpLoadSoundRecord(item);
                });
            }
        } catch (Exception e) {
            log.error("soundRecordDownLoadJob错误", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}

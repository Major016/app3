package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.domain.constants.DistributedConstants;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xiongzixuan
 */
@Repository
@Slf4j
public class WorkPhoneCallRecordBoRepository {

    @Resource
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Resource
    private DistributedLock distributedLock;


    public int updateByCallId(WorkPhoneCallRecord workPhoneCallRecord) {
        Condition<WorkPhoneCallRecord> condition = new Condition<>(WorkPhoneCallRecord.class);
        condition.and().andEqual(WorkPhoneCallRecord::getCallId, workPhoneCallRecord.getCallId())
                .andEqual(WorkPhoneCallRecord::getExternalCallId, workPhoneCallRecord.getExternalCallId());
        condition.or().andEqual(WorkPhoneCallRecord::getCallId, workPhoneCallRecord.getCallId())
                .andIsNull(WorkPhoneCallRecord::getExternalCallId);
        return workPhoneCallRecordMapper.update(workPhoneCallRecord, condition);
    }

    public int updateByExternalCallId(WorkPhoneCallRecord workPhoneCallRecord) {
        Condition<WorkPhoneCallRecord> condition = new Condition<>(WorkPhoneCallRecord.class);
        condition.and().andEqual(WorkPhoneCallRecord::getExternalCallId, workPhoneCallRecord.getExternalCallId());
        return workPhoneCallRecordMapper.update(workPhoneCallRecord, condition);
    }


    public long count(String externalCallId) {
        Condition<WorkPhoneCallRecord> condition = new Condition<>(WorkPhoneCallRecord.class);
        condition.and().andEqual(WorkPhoneCallRecord::getExternalCallId, externalCallId);
        return workPhoneCallRecordMapper.countByCondition(condition);
    }


    public void saveOrUpdateByExternalCallId(WorkPhoneCallRecord callRecord) {
        distributedLock.lock(DistributedConstants.WORK_PHONE_LOCK + callRecord.getExternalCallId());
        try {
            if (count(callRecord.getExternalCallId()) == 1) {
                log.info("count,callRecord:{}", JSON.toJSONString(callRecord));
                updateByExternalCallId(callRecord);
            } else {
                log.info("saveOrUpdateByExternalCallId,callRecord:{}", JSON.toJSONString(callRecord));
                workPhoneCallRecordMapper.save(callRecord);
            }
        } finally {
            distributedLock.unlock(DistributedConstants.WORK_PHONE_LOCK + callRecord.getExternalCallId());
        }
    }

    /**
     * 更新或保存电话流水,先判断callId是否存在，不存在根据ExternalCallId更新或新增流水
     *
     * @param callRecord
     */
    public void saveOrUpdateCallRecord(WorkPhoneCallRecord callRecord) {
        //判断是否有callId
        if (StringUtils.isNotBlank(callRecord.getCallId())) {
            // 根据externalCallId查询，无更新，有删除后更新
            WorkPhoneCallRecord sourceCallRecord = getWorkPhoneCallRecord(callRecord.getExternalCallId());
            log.info("getWorkPhoneCallRecord,sourceCallRecord:{}", JSON.toJSONString(sourceCallRecord));
            if (sourceCallRecord != null && StringUtils.isBlank(sourceCallRecord.getCallId())) {
                workPhoneCallRecordMapper.deleteByPrimaryKey(sourceCallRecord.getId());
            }
            updateByCallId(callRecord);
            return;
        }
        // 根据externalCallId先查询，有更新，无插入
        saveOrUpdateByExternalCallId(callRecord);
    }

    public long countByCallId(String callId) {
        Condition<WorkPhoneCallRecord> condition = new Condition<>(WorkPhoneCallRecord.class);
        condition.and().andEqual(WorkPhoneCallRecord::getCallId, callId);
        return workPhoneCallRecordMapper.countByCondition(condition);
    }

    public WorkPhoneCallRecord getWorkPhoneCallRecord(String externalCallId) {
        Condition<WorkPhoneCallRecord> condition = new Condition<>(WorkPhoneCallRecord.class);
        condition.and().andEqual(WorkPhoneCallRecord::getExternalCallId, externalCallId);
        return workPhoneCallRecordMapper.findOne(condition);
    }

    public WorkPhoneCallRecord getWorkPhoneCallRecordByCallId(String callId) {
        Condition<WorkPhoneCallRecord> condition = new Condition<>(WorkPhoneCallRecord.class);
        condition.and().andEqual(WorkPhoneCallRecord::getCallId, callId);
        List<WorkPhoneCallRecord> workPhoneCallRecordList = workPhoneCallRecordMapper.findAllByConditionHints(condition, new Hints<>().addSort("created_at", Direction.DESC));
        return CollectionUtils.isNotEmpty(workPhoneCallRecordList) ? workPhoneCallRecordList.get(0) : null;
    }

    public WorkPhoneCallRecord getWorkPhoneCallRecordByExternalCallId(String callId) {
        Condition<WorkPhoneCallRecord> condition = new Condition<>(WorkPhoneCallRecord.class);
        condition.and().andEqual(WorkPhoneCallRecord::getExternalCallId, callId);
        return workPhoneCallRecordMapper.findOne(condition);
    }


    /**
     * 根据taskId查询通话流水记录
     *
     * @param taskId
     * @return
     */
    public WorkPhoneCallRecord getWorkPhoneCallRecordByTaskId(String taskId) {
        Condition<WorkPhoneCallRecord> condition = new Condition<>(WorkPhoneCallRecord.class);
        condition.and().andEqual(WorkPhoneCallRecord::getWorkPhoneTaskId, taskId);
        return workPhoneCallRecordMapper.findOne(condition);
    }


    public List<WorkPhoneCallRecord> selectData(Long id) {
        Condition<WorkPhoneCallRecord> recordCondition = new Condition<>(WorkPhoneCallRecord.class);
        recordCondition.and()
                .andLessThan(WorkPhoneCallRecord::getId, id)
                .andIsNotNull(WorkPhoneCallRecord::getOssRecordFileUrl)
                .andIsNotNull(WorkPhoneCallRecord::getCallType)
                .andIsNotNull(WorkPhoneCallRecord::getUid)
                .andIsNotNull(WorkPhoneCallRecord::getCallTime)
                .andIsNotNull(WorkPhoneCallRecord::getAnswerTime)
                .andIsNotNull(WorkPhoneCallRecord::getEndTime)
                .andIsNotNull(WorkPhoneCallRecord::getTalkLength);
        return workPhoneCallRecordMapper.findAllByConditionHints(recordCondition, new Hints<>()
                .addSort("id", Direction.DESC)
                .limit(100));
    }
}

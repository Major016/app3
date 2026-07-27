package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneMsgRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneMsgRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Repository
@Slf4j
public class WorkPhoneMsgRecordBoRepository {

    @Resource
    private WorkPhoneMsgRecordMapper workPhoneMsgRecordMapper;


    public void updateMsgRecord(WorkPhoneMsgRecord workPhoneMsgRecord){
        Condition<WorkPhoneMsgRecord> condition =new Condition<>(WorkPhoneMsgRecord.class);
        condition.and().andEqual(WorkPhoneMsgRecord::getTaskId,workPhoneMsgRecord.getTaskId());
        List<WorkPhoneMsgRecord> workPhoneMsgRecords = workPhoneMsgRecordMapper.findAllByConditionHints(condition, new Hints().addSort("created_at", Direction.DESC));
        if(CollectionUtils.isNotEmpty(workPhoneMsgRecords)){
            log.info("更新短信流水workPhoneCallRecord:{}",workPhoneMsgRecord);
            workPhoneMsgRecordMapper.update(workPhoneMsgRecord,condition);
        }else{
            log.info("新增短信流水workPhoneCallRecord:{}",workPhoneMsgRecord);
            workPhoneMsgRecordMapper.save(workPhoneMsgRecord);
        }
    }

    public String findMsgRecord(String externalMsgId){
        Condition<WorkPhoneMsgRecord> condition =new Condition<>(WorkPhoneMsgRecord.class);
        condition.and().andEqual(WorkPhoneMsgRecord::getExternalMsgId,externalMsgId);
        WorkPhoneMsgRecord msgRecord = workPhoneMsgRecordMapper.findOne(condition);
        if(Objects.nonNull(msgRecord)&& StringUtils.isNotEmpty(msgRecord.getMsgId())){
            return msgRecord.getMsgId();
        }
        return null;
    }
}

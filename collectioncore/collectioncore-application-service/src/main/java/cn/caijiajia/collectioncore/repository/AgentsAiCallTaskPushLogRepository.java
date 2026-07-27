package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusStringEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AgentsAiCallTaskPushLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AgentsAiCallTaskPushLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;


/**
 * @author andone1024
 */
@Repository
public class AgentsAiCallTaskPushLogRepository {


    @Autowired
    private AgentsAiCallTaskPushLogMapper agentsAiCallTaskPushLogMapper;


    public Integer existingPushRecords(String batchNo) {
        return agentsAiCallTaskPushLogMapper.existingPushRecords(batchNo);
    }

    public void batchSave(List<AgentsAiCallTaskPushLog> pushLogContainers) {
        agentsAiCallTaskPushLogMapper.batchSave(pushLogContainers);
    }

    public void updatePushStatus(CycleStatusStringEnum statusEnum, List<AgentsAiCallTaskPushLog> pushList) {
        List<AgentsAiCallTaskPushLog> updateList = pushList.stream().map(aiCallRecordPush ->
                        AgentsAiCallTaskPushLog.builder()
                                .id(aiCallRecordPush.getId())
                                .pushStatus(statusEnum.getCode())
                                .build())
                .collect(Collectors.toList());
        this.updateListByPrimaryKey(updateList);
    }

    public void updateListByPrimaryKey(List<AgentsAiCallTaskPushLog> updateList) {
        if (CollectionUtils.isEmpty(updateList)) {
            return ;
        }
        updateList.forEach(updateRecord -> agentsAiCallTaskPushLogMapper.updateByPrimaryKey(updateRecord));
    }

    public AgentsAiCallTaskPushLog queryRecordByBizSerial(String bizSerial) {
        Condition<AgentsAiCallTaskPushLog> graphCondition = new Condition<>(AgentsAiCallTaskPushLog.class);
        graphCondition.and()
                .andEqual(AgentsAiCallTaskPushLog::getBizSerial, bizSerial);
        return agentsAiCallTaskPushLogMapper.findOne(graphCondition);

    }
}

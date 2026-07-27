package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusStringEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordPushMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecordPush;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @author andone1024
 */
@Repository
public class AiCallRecordPushRepository {


    @Autowired
    private AiCallRecordPushMapper aiCallRecordPushMapper;


    public AiCallRecordPush queryRecordByBizSerial(String bizSerial) {
        Condition<AiCallRecordPush> graphCondition = new Condition<>(AiCallRecordPush.class);
        graphCondition.and()
                .andEqual(AiCallRecordPush::getBizSerial, bizSerial);
        return aiCallRecordPushMapper.findOne(graphCondition);

    }


    public void save(AiCallRecordPush aiCallRecordPush) {
        if (aiCallRecordPush == null) {
            return;
        }
        aiCallRecordPushMapper.save(aiCallRecordPush);
    }

    public List<AiCallRecordPush> queryByTimeAndChannel(long id,Date startTime, Date endTime, String channelCode, Integer pushLimitCount) {
        return aiCallRecordPushMapper.queryByTime(id,startTime, endTime, channelCode, pushLimitCount);

    }

    public void updatePushStatus(CycleStatusStringEnum statusEnum, List<AiCallRecordPush> pushList) {
        List<AiCallRecordPush> updateList = pushList.stream().map(aiCallRecordPush ->
                AiCallRecordPush.builder()
                        .id(aiCallRecordPush.getId())
                        .pushStatus(statusEnum.getCode())
                        .pushCount(aiCallRecordPush.getPushCount() + 1)
                        .updatedAt(new Date())
                        .build())
                .collect(Collectors.toList());
        this.updateListByPrimaryKey(updateList);

    }

    public void updateListByPrimaryKey(List<AiCallRecordPush> pushResult) {
        if (CollectionUtils.isEmpty(pushResult)) {
            return ;
        }
        pushResult.forEach(aiCallRecordPush -> aiCallRecordPushMapper.updateByPrimaryKey(aiCallRecordPush));

    }

    public Long selectMaxId(Date finalStartTime, Date finalEndTime, String channelCode) {
        return aiCallRecordPushMapper.selectMaxId(finalStartTime, finalEndTime, channelCode);

    }
}

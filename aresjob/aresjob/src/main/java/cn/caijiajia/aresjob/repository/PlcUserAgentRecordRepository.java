package cn.caijiajia.aresjob.repository;


import cn.caijiajia.aresjob.ares.domain.PlcUserAgentRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcUserAgentRecordMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Repository
public class PlcUserAgentRecordRepository {

    @Autowired
    PlcUserAgentRecordMapper plcUserAgentRecordMapper;

    public PlcUserAgentRecord findByUserIdAndDeleteStatus(Long userId, String deleteStatus) {
        Condition<PlcUserAgentRecord> condition = new Condition<>(PlcUserAgentRecord.class);
        condition.and().andEqual(PlcUserAgentRecord::getUserId, userId).
                andEqual(PlcUserAgentRecord::getDeleteStatus, deleteStatus);
        List<PlcUserAgentRecord> userAgentRecord = plcUserAgentRecordMapper.findAllByCondition(condition);
        if (!CollectionUtils.isEmpty(userAgentRecord)) {
            return userAgentRecord.get(0);
        }
        return null;
    }
}


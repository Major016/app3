package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.AiSmsCallbackLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiSmsCallbackLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/12/20
 */
@Repository
@Slf4j
public class AiSmsCallbackLogBoRepository {

    @Autowired
    private AiSmsCallbackLogMapper aiSmsCallbackLogMapper;


    public List<AiSmsCallbackLog> loadByCallSerial(String callSerial) {
        Condition<AiSmsCallbackLog> condition = new Condition<>(AiSmsCallbackLog.class);
        condition.and().andEqual(AiSmsCallbackLog::getCallSerial, callSerial);
        return aiSmsCallbackLogMapper.findAllByCondition(condition);
    }
}

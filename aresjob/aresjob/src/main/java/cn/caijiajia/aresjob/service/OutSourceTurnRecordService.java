package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *  @author: qijigui
 * @Date: 2018-11-01 14:39
 * @Description:
 */
@Service
@Slf4j
public class OutSourceTurnRecordService {

    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    public void saveOutCaseTurnRecord(PlcCaseTurnRecord caseTurnRecord){
        plcCaseTurnRecordMapper.insertSelective(caseTurnRecord);
    }
}

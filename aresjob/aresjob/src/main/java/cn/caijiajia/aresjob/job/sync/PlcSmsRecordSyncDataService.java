package cn.caijiajia.aresjob.job.sync;

import cn.caijiajia.aresjob.ares.domain.PlcSyncData;
import cn.caijiajia.aresjob.ares.mapper.PlcCallRecordHistoryMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcSmsRecordHistoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 短信记录同步服务
 */
@Slf4j
@Component
public class PlcSmsRecordSyncDataService extends SyncDataAbstractService{
    @Autowired
    private PlcSmsRecordHistoryMapper plcSmsRecordHistoryMapper;
    @Override
    public int execute(PlcSyncData plcSyncData) {

        return  plcSmsRecordHistoryMapper.insertIntoReplace(plcSyncData.getBeginTime(),plcSyncData.getEndTime());

    }
}

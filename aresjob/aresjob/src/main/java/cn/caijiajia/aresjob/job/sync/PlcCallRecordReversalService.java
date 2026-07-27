package cn.caijiajia.aresjob.job.sync;

import cn.caijiajia.aresjob.ares.domain.PlcSyncData;
import cn.caijiajia.aresjob.ares.mapper.PlcCallRecordHistoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PlcCallRecordReversalService extends SyncDataAbstractService{
    @Autowired
    private PlcCallRecordHistoryMapper plcCallRecordHistoryMapper;
    @Override
    public int execute(PlcSyncData plcSyncData) {

        return  plcCallRecordHistoryMapper.insertIntoReversal(plcSyncData.getBeginTime(),plcSyncData.getEndTime());

    }
}

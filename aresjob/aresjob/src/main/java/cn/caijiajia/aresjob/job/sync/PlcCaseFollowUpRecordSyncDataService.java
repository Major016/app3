package cn.caijiajia.aresjob.job.sync;

import cn.caijiajia.aresjob.ares.domain.PlcCaseFollowupRecordHistoryExample;
import cn.caijiajia.aresjob.ares.domain.PlcSyncData;
import cn.caijiajia.aresjob.ares.mapper.PlcCallRecordHistoryMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseFollowupRecordHistoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PlcCaseFollowUpRecordSyncDataService extends SyncDataAbstractService{
    @Autowired
    private PlcCaseFollowupRecordHistoryMapper plcCaseFollowupRecordHistoryMapper;
    @Override
    public int execute(PlcSyncData plcSyncData) {

        return  plcCaseFollowupRecordHistoryMapper.insertIntoReplace(plcSyncData.getBeginTime(),plcSyncData.getEndTime());

    }
}

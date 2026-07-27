package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.mapper.PlcAiToManualRecordMapper;
import cn.caijiajia.aresjob.enums.AiCaseFailMsgEnum;
import cn.caijiajia.aresjob.enums.AllocatedStatus;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresjob.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class AiCaseDayClearService extends CollectionAbstractService<CollectionContext,Long> {

    @Autowired
    private PlcAiToManualRecordMapper plcAiToManualRecordMapper;

    @Autowired
    private PlcCommonJobStatusService plcCommonJobStatusService;


    @Override
    public boolean isExecute(CollectionContext collectionContext) {
        //新增执行记录
        plcCommonJobStatusService.initCommonJobStatus(collectionContext.getCollectionJobEnum().name(),
                collectionContext.getBatchNo());
        return true;
    }

    @Override
    public String getBatchNo(CollectionContext context) {
        return null;
    }

    @Override
    public List<Long> getData(String batchNo, CollectionContext context) {
        return plcAiToManualRecordMapper.selectIdListByStatus(AllocatedStatus.TO_BE_DISTRIBUTED.name(),
                DateUtil.addDays(DateUtils.currentDay(),-1));
    }

    @Override
    public void dealData(CollectionContext context, List<Long> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        plcAiToManualRecordMapper.updateStatusByIdList(AllocatedStatus.FAILED.name(), AiCaseFailMsgEnum.DAY_CLEAR.getDesc(),list);
        //累加完成量
        context.getCompleteCount().getAndAdd(list.size());
    }

    @Override
    public void postExecute(CollectionContext collectionContext) {
        plcCommonJobStatusService.updateDoneCommonJobStatus(collectionContext.getCollectionJobEnum().name(),
                collectionContext.getBatchNo(),collectionContext.getCompleteCount().longValue());
    }

    @Override
    public int dataSplitQuantity() {
        return 500;
    }
}

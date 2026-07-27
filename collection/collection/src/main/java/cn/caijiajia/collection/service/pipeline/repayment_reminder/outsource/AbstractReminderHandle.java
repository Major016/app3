package cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource;

import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.domain.ReminderTaskBatch;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;

import java.util.List;

public abstract class AbstractReminderHandle {

    // 获取批次推送数量
    public abstract int countReminderTask(ReminderTaskBatchBo taskBo, ReminderTaskConf.OutSourceConf outSourceConf);

    // 生成批次号
    public abstract String getBatchNo(ReminderTaskBatchBo taskBatchBo);

    // amque抽数据到collection中
    public abstract void saveTaskForCollection(TCollectionTask data, ReminderTaskBatchBo param);

    // 分案抽数据到collection中
    public abstract void saveAresTaskForCollection(CollectionCaseInfo data, ReminderTaskBatchBo param);

    // 上传数据
    public abstract void uploadData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo);

    // 上传数据
    public abstract void uploadAresData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo);

    // 更新数据
    public abstract void updateOutsourceData(List<ReminderTaskBatch> colOutsourceTaskList, ReminderTaskBatchBo taskBatchBo);

}

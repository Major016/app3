package cn.caijiajia.collection.service.pipeline.c2o.outsource;

import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;

import java.util.List;

public abstract class AbstractOutSourceHandle {

    // 获取批次推送数量
    public abstract int countC2OTask(C2OTaskBatchBo taskBo, C2OParamConf.OutSourceConf outSourceConf);

    // 生成批次号
    public abstract String getBatchNo(C2OTaskBatchBo taskBatchBo);

    // amque抽数据到collection中
    public abstract void saveTaskForCollection(TCollectionTask data, C2OTaskBatchBo param);

    public abstract void saveDataToCollection(CollectionCaseInfo collectionCaseInfo, C2OTaskBatchBo param);//分案数据同步

    // 上传数据
    public abstract void uploadData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo);

    // 上传数据
    public abstract void uploadAresData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo);//分案数据上传

    // 更新数据
    public abstract void updateOutsourceData(List<ColOutsourceTask> colOutsourceTaskList, C2OTaskBatchBo taskBatchBo);

}

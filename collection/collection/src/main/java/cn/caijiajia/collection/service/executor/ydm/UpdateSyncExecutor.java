package cn.caijiajia.collection.service.executor.ydm;

import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.CollectionTaskBatch;
import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:19
 * @Description: 并发处理云电猫状态同步到本地，只处理未停催的案件
 */
@Component
public class UpdateSyncExecutor extends BatchExecutor<CollectionTaskBatch, YdmTaskBatchBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private CollectionTaskBatchService collectionTaskBatchService;

    @Override
    protected int getThreadNum() {
        return configs.getOutSourceJobConf().getThreadNum();
    }

    //获取collection.collection_task_batch已上传云电猫的数据
    @Override
    public BatchData<CollectionTaskBatch, YdmTaskBatchBo> getBatchData(BatchData<CollectionTaskBatch, YdmTaskBatchBo> batchData) {
        List<CollectionTaskBatch> datas = collectionTaskBatchService.getUploadedBatchData(batchData);
        batchData.setData(datas);
        return batchData;
    }

    @Override
    public void execute(BatchData<CollectionTaskBatch, YdmTaskBatchBo> data) {
        List<CollectionTaskBatch> collectionTaskBatchList = data.getData();
        YdmTaskBatchBo ydmTaskBatchBo = data.getParam();
        collectionTaskBatchService.updateCaseV2(collectionTaskBatchList, ydmTaskBatchBo);
    }
}

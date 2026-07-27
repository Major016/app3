package cn.caijiajia.collection.service.executor.collectioncj;

import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.CollectionTaskBatch;
import cn.caijiajia.collection.service.OutsourcingCollectionService;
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
public class CuijiSyncExecutor extends BatchExecutor<CollectionTaskBatch, Object> {

    @Autowired
    private Configs configs;

    @Autowired
    private CollectionTaskBatchService collectionTaskBatchService;

    @Autowired
    private OutsourcingCollectionService outsourcingCollectionService;

    @Override
    protected int getThreadNum() {
        return configs.getOutsourcingRecordConf().getThreadNum();
    }

    //获取collection.collection_task_batch已停催云电猫的数据
    @Override
    public BatchData<CollectionTaskBatch, Object> getBatchData(BatchData<CollectionTaskBatch, Object> batchData) {

        List<CollectionTaskBatch> datas = collectionTaskBatchService.getFinishedBatchData(batchData, configs.getOutsourcingRecordConf().getPageSize());
        batchData.setData(datas);
        return batchData;
    }

    @Override
    public void handle(CollectionTaskBatch data, BatchData<CollectionTaskBatch, Object> batchData) {
        outsourcingCollectionService.rsyncYdmCuiji(data);
    }
}

package cn.caijiajia.collection.service.executor.ydm;

import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.CollectionTaskBatch;
import cn.caijiajia.collection.domain.CollectionTaskBatchExample;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:19
 * @Description: amque的任务数据迁移到collection中
 */
@Component
@Slf4j
public class TransferData2YdmExecutor extends BatchExecutor<CollectionTaskBatch, YdmTaskBatchBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private CollectionTaskBatchMapper collectionTaskBatchMapper;

    @Autowired
    private CollectionTaskBatchService collectionTaskBatchService;

    @Override
    protected int getThreadNum() {
        return configs.getYdmParam().getUploadThreadNum();
    }

    //获取amque.t_collection_task催收任务数据
    @Override
    public BatchData<CollectionTaskBatch, YdmTaskBatchBo> getBatchData(BatchData<CollectionTaskBatch, YdmTaskBatchBo> batchData) {
        CollectionTaskBatchExample example = buildQueryExample(batchData);
        List collectionTasks = collectionTaskBatchMapper.selectByExample(example);
        batchData.setData(collectionTasks);
        return batchData;
    }

    private CollectionTaskBatchExample buildQueryExample(BatchData<CollectionTaskBatch, YdmTaskBatchBo> data) {

        String batchToken = data.getParam().getBatchToken();
        Integer batchLimit = configs.getYdmParam().getUploadBatchLimit();

        CollectionTaskBatchExample example = new CollectionTaskBatchExample();
        example.setOrderByClause("id ASC LIMIT " + batchLimit);
        example.createCriteria()
                .andBatchNoEqualTo(batchToken)
                .andStatusEqualTo(CollectionTaskBatchStatusEnum.INIT.name());

        return example;
    }

    //开启本地保存amque.t_collection_task催收任务数据，使用saveCollectionTaskBatchProcess来存储
    @Override
    public void execute(BatchData<CollectionTaskBatch, YdmTaskBatchBo> batchData) {
        YdmTaskBatchBo param = batchData.getParam();
        List<CollectionTaskBatch> data = batchData.getData();

        if (CollectionUtils.isNotEmpty(data)) {
            collectionTaskBatchService.uploadTaskToYdmV2(data, param);
        }

        try {
            Thread.sleep(1000);
        } catch (Exception e){
        }

    }

}

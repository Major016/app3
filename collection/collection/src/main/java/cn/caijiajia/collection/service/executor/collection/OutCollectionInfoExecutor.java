package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.collection.amque.mapper.MtOutCollectionInfoMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.ColFCollectionResult;
import cn.caijiajia.collection.datahub.domain.ColFCollectionResultExample;
import cn.caijiajia.collection.datahub.mapper.ColFCollectionResultMapper;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import com.google.common.collect.FluentIterable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Component
@Slf4j
public class OutCollectionInfoExecutor extends BatchExecutor<ColFCollectionResult, CollectionDailyBO> {
    @Autowired
    private ColFCollectionResultMapper colFCollectionResultMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtOutCollectionInfoMapper mtOutCollectionInfoMapper;

    @Override
    public BatchData<ColFCollectionResult, CollectionDailyBO> getBatchData(BatchData<ColFCollectionResult, CollectionDailyBO> batchData) {


        CollectionDailyBO collectionDailyBO = batchData.getParam();
        ColFCollectionResultExample example = new ColFCollectionResultExample();
        example.createCriteria().andBatNoEqualTo(collectionDailyBO.getBatchNo()).andEtlIdGreaterThan(getLastId(batchData));
        example.setOrderByClause("etl_id ASC limit " + collectionDailyBO.getPageSize());
        List<ColFCollectionResult> dataList = colFCollectionResultMapper.selectByExample(example);
        batchData.setData(dataList);
        return batchData;
    }

    private Integer getLastId(BatchData<ColFCollectionResult, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<ColFCollectionResult, CollectionDailyBO> data) {
        mtOutCollectionInfoMapper.batchInsert(data.getData());
    }


}

package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.collection.amque.mapper.MtOrderInfoMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.datahub.domain.ColFOverdueOrderInfo;
import cn.caijiajia.collection.datahub.domain.ColFOverdueOrderInfoExample;
import cn.caijiajia.collection.datahub.mapper.ColFOverdueOrderInfoMapper;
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
public class OrderInfoExecutor extends BatchExecutor<ColFOverdueOrderInfo, CollectionDailyBO> {
    @Autowired
    private ColFOverdueOrderInfoMapper colFOverdueOrderInfoMapper;
    @Autowired
    private MtOrderInfoMapper mtOrderInfoMapper;

    @Override
    public BatchData<ColFOverdueOrderInfo, CollectionDailyBO> getBatchData(BatchData<ColFOverdueOrderInfo, CollectionDailyBO> batchData) {


        CollectionDailyBO collectionDailyBO = batchData.getParam();
        ColFOverdueOrderInfoExample example = new ColFOverdueOrderInfoExample();
        example.createCriteria().andBatNoEqualTo(collectionDailyBO.getBatchNo()).andEtlIdGreaterThan(getLastId(batchData));
        example.setOrderByClause("etl_id ASC limit " + collectionDailyBO.getPageSize());
        List<ColFOverdueOrderInfo> dataList = colFOverdueOrderInfoMapper.selectByExample(example);
        batchData.setData(dataList);
        return batchData;
    }

    private Integer getLastId(BatchData<ColFOverdueOrderInfo, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<ColFOverdueOrderInfo, CollectionDailyBO> data) {
        mtOrderInfoMapper.batchInsert(data.getData());
    }


}

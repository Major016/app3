package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.collection.amque.mapper.MtDialerResultMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.datahub.domain.ColFDialerResult;
import cn.caijiajia.collection.datahub.domain.ColFDialerResultExample;
import cn.caijiajia.collection.datahub.mapper.ColFDialerResultMapper;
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
public class DailerResultExecutor extends BatchExecutor<ColFDialerResult, CollectionDailyBO> {
    @Autowired
    private ColFDialerResultMapper colFDialerResultMapper;
    @Autowired
    private MtDialerResultMapper mtDialerResultMapper;

    @Override
    public BatchData<ColFDialerResult, CollectionDailyBO> getBatchData(BatchData<ColFDialerResult, CollectionDailyBO> batchData) {


        CollectionDailyBO collectionDailyBO = batchData.getParam();
        ColFDialerResultExample example = new ColFDialerResultExample();
        example.createCriteria().andBatNoEqualTo(collectionDailyBO.getBatchNo()).andEtlIdGreaterThan(getLastId(batchData));
        example.setOrderByClause("etl_id ASC limit " + collectionDailyBO.getPageSize());
        List<ColFDialerResult> dataList = colFDialerResultMapper.selectByExample(example);
        batchData.setData(dataList);
        return batchData;
    }

    private Integer getLastId(BatchData<ColFDialerResult, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<ColFDialerResult, CollectionDailyBO> data) {
        mtDialerResultMapper.batchInsert(data.getData());
    }


}

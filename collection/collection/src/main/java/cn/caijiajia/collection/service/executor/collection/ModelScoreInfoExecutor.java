package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.mapper.MtUserCmModelScoreAllMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.datahub.domain.CollectionFUserCmModelScoreAll;
import cn.caijiajia.collection.datahub.domain.CollectionFUserCmModelScoreAllExample;
import cn.caijiajia.collection.datahub.mapper.CollectionFUserCmModelScoreAllMapper;
import com.google.common.collect.FluentIterable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Component
@Slf4j
public class ModelScoreInfoExecutor extends BatchExecutor<CollectionFUserCmModelScoreAll, CollectionDailyBO> {
    @Autowired
    private CollectionFUserCmModelScoreAllMapper collectionFUserCmModelScoreAllMapper;

    @Autowired
    private MtUserCmModelScoreAllMapper mtUserCmModelScoreAllMapper;

    @Override
    public BatchData<CollectionFUserCmModelScoreAll, CollectionDailyBO> getBatchData(BatchData<CollectionFUserCmModelScoreAll, CollectionDailyBO> batchData) {


        CollectionDailyBO collectionDailyBO = batchData.getParam();
        CollectionFUserCmModelScoreAllExample example = new CollectionFUserCmModelScoreAllExample();
        example.createCriteria().andBatNoEqualTo(collectionDailyBO.getBatchNo()).andEtlIdGreaterThan(getLastId(batchData));
        example.setOrderByClause("etl_id ASC limit " + collectionDailyBO.getPageSize());
        List<CollectionFUserCmModelScoreAll> dataList = collectionFUserCmModelScoreAllMapper.selectByExample(example);
        batchData.setData(dataList);
        return batchData;
    }

    private Integer getLastId(BatchData<CollectionFUserCmModelScoreAll, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<CollectionFUserCmModelScoreAll, CollectionDailyBO> data) {
        mtUserCmModelScoreAllMapper.batchInsert(data.getData());
    }


}

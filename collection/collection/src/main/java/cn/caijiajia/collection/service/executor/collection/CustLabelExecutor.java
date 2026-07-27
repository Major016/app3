package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.collection.amque.mapper.MtCustLabelMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.datahub.domain.ColDOverdueUserProfiles;
import cn.caijiajia.collection.datahub.domain.ColDOverdueUserProfilesExample;
import cn.caijiajia.collection.datahub.mapper.ColDOverdueUserProfilesMapper;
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
public class CustLabelExecutor extends BatchExecutor<ColDOverdueUserProfiles, CollectionDailyBO> {
    @Autowired
    private ColDOverdueUserProfilesMapper colDOverdueUserProfilesMapper;

    @Autowired
    private MtCustLabelMapper mtCustLabelMapper;

    @Override
    public BatchData<ColDOverdueUserProfiles, CollectionDailyBO> getBatchData(BatchData<ColDOverdueUserProfiles, CollectionDailyBO> batchData) {


        CollectionDailyBO collectionDailyBO = batchData.getParam();
        ColDOverdueUserProfilesExample example = new ColDOverdueUserProfilesExample();
        example.createCriteria().andBatNoEqualTo(collectionDailyBO.getBatchNo()).andEtlIdGreaterThan(getLastId(batchData));
        example.setOrderByClause("etl_id ASC limit " + collectionDailyBO.getPageSize());
        List<ColDOverdueUserProfiles> dataList = colDOverdueUserProfilesMapper.selectByExample(example);
        batchData.setData(dataList);
        return batchData;
    }

    private Integer getLastId(BatchData<ColDOverdueUserProfiles, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<ColDOverdueUserProfiles, CollectionDailyBO> data) {
        mtCustLabelMapper.batchInsert(data.getData());
    }


}

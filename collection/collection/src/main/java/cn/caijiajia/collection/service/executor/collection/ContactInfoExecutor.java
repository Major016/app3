package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.collection.amque.mapper.MtContactMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.datahub.domain.ColFContactInfo;
import cn.caijiajia.collection.datahub.domain.ColFContactInfoExample;
import cn.caijiajia.collection.datahub.mapper.ColFContactInfoMapper;
import cn.caijiajia.collection.util.CommonUtils;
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
public class ContactInfoExecutor extends BatchExecutor<ColFContactInfo, CollectionDailyBO> {
    @Autowired
    private ColFContactInfoMapper colFContactInfoMapper;
    @Autowired
    private MtContactMapper mtContactMapper;

    @Override
    public BatchData<ColFContactInfo, CollectionDailyBO> getBatchData(BatchData<ColFContactInfo, CollectionDailyBO> batchData) {


        CollectionDailyBO collectionDailyBO = batchData.getParam();
        String batchNo = CommonUtils.getBatchNo(collectionDailyBO.getRunDate());
        ColFContactInfoExample example = new ColFContactInfoExample();
        example.createCriteria().andBatNoEqualTo(batchNo).andEtlIdGreaterThan(getLastId(batchData));
        example.setOrderByClause("etl_id ASC limit " + collectionDailyBO.getPageSize());
        List<ColFContactInfo> dataList = colFContactInfoMapper.selectByExample(example);
        batchData.setData(dataList);
        return batchData;
    }

    private Integer getLastId(BatchData<ColFContactInfo, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<ColFContactInfo, CollectionDailyBO> data) {
        mtContactMapper.batchInsert(data.getData());
    }


}

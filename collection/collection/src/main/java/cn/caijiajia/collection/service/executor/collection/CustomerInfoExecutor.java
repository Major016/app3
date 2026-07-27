package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.collection.amque.mapper.MtCustInfoMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.datahub.domain.ColFOverdueCustomerInfo;
import cn.caijiajia.collection.datahub.domain.ColFOverdueCustomerInfoExample;
import cn.caijiajia.collection.datahub.mapper.ColFOverdueCustomerInfoMapper;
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
public class CustomerInfoExecutor extends BatchExecutor<ColFOverdueCustomerInfo, CollectionDailyBO> {
    @Autowired
    private ColFOverdueCustomerInfoMapper colFOverdueCustomerInfoMapper;
    @Autowired
    private MtCustInfoMapper mtCustInfoMapper;

    @Override
    public BatchData<ColFOverdueCustomerInfo, CollectionDailyBO> getBatchData(BatchData<ColFOverdueCustomerInfo, CollectionDailyBO> batchData) {

        CollectionDailyBO collectionDailyBO = batchData.getParam();
        String batchNo = CommonUtils.getBatchNo(collectionDailyBO.getRunDate());
        ColFOverdueCustomerInfoExample example = new ColFOverdueCustomerInfoExample();
        example.createCriteria().andBatNoEqualTo(batchNo).andEtlIdGreaterThan(getLastId(batchData));
        example.setOrderByClause("etl_id ASC limit " + collectionDailyBO.getPageSize());
        List<ColFOverdueCustomerInfo> customerInfoList = colFOverdueCustomerInfoMapper.selectByExample(example);

        batchData.setData(customerInfoList);
        return batchData;
    }

    private Integer getLastId(BatchData<ColFOverdueCustomerInfo, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<ColFOverdueCustomerInfo, CollectionDailyBO> data) {
        mtCustInfoMapper.batchInsert(data.getData());
    }


}

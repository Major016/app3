package cn.caijiajia.collection.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCollectionTaskExample;
import cn.caijiajia.collection.amque.domain.TCustomer;
import cn.caijiajia.collection.amque.domain.TCustomerExample;
import cn.caijiajia.collection.amque.mapper.TCollectionTaskMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import cn.caijiajia.collection.mapper.OutsourcingCollectionRecordsMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author xiongzixuan
 * @date 2021/8/6 2:44 下午
 */
@Service
@Slf4j
public class KunliCuijiDataFixExecutor extends BatchExecutor<OutsourcingCollectionRecords,String> {

    @Resource
    private OutsourcingCollectionRecordsMapper outsourcingCollectionRecordsMapper;

    @Resource
    private TCustomerMapper tCustomerMapper;

    @Resource
    private TCollectionTaskMapper tCollectionTaskMapper;

    @Autowired
    private Configs configs;


    @Override
    public BatchData<OutsourcingCollectionRecords, String> getBatchData(BatchData<OutsourcingCollectionRecords, String> batchData) {
        Integer id = getLastItem(batchData) != null ? getLastItem(batchData).getId() : 0;
        Integer pageSize = Optional.ofNullable(configs.getKunliFixDataMap().get("pageSize")).orElse(1000);
        List<OutsourcingCollectionRecords> outsourcingCollectionRecords = outsourcingCollectionRecordsMapper.selectCustNoIsNull(id, pageSize);
        batchData.setData(outsourcingCollectionRecords);
        return batchData;
    }


    @Override
    public void handle(OutsourcingCollectionRecords data, BatchData<OutsourcingCollectionRecords, String> batchData) throws Exception {
        data.setCustNo(null);
        getCustNoMapByCustId(data);
        getCustNoMapByCaseId(data);
        OutsourcingCollectionRecords update = new OutsourcingCollectionRecords();
        update.setId(data.getId());
        update.setUpdatedAt(new Date());
        update.setCustNo(data.getCustNo());
        outsourcingCollectionRecordsMapper.updateByPrimaryKeySelective(update);
    }


    @Override
    protected int getThreadNum() {
        Integer threadNum = Optional.ofNullable(configs.getKunliFixDataMap().get("threadNum")).orElse(20);
        return threadNum;
    }


    private void getCustNoMapByCustId(OutsourcingCollectionRecords record) {
        TCustomerExample example = new TCustomerExample();
        if (StringUtils.isBlank(record.getSelfName())) {
            return;
        }
        example.clear();
        example.createCriteria().andIdEqualTo(Long.valueOf(record.getCaseId())).andNameEqualTo(record.getSelfName());
        List<TCustomer> tCustomers = tCustomerMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCustomers)) {
            return;
        }
        record.setCustNo(tCustomers.get(0).getCustomerCode());
    }

    /**
     * 根据caseId查询客户号
     *
     * @param record
     * @return
     */
    private void getCustNoMapByCaseId(OutsourcingCollectionRecords record) {
        TCollectionTaskExample example = new TCollectionTaskExample();
        if (StringUtils.isBlank(record.getSelfName()) || StringUtils.isNotBlank(record.getCustNo())) {
            return;
        }
        example.clear();
        example.createCriteria().andCaseIdEqualTo(Long.valueOf(record.getCaseId()));
        List<TCollectionTask> tCollectionTasks = tCollectionTaskMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCollectionTasks)) {
            return;
        }
        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(tCollectionTasks.get(0).getCustId());
        if (tCustomer == null || StringUtils.isBlank(tCustomer.getCustomerCode())) {
            return;
        }
        record.setCustNo(tCustomer.getCustomerCode());
    }
}

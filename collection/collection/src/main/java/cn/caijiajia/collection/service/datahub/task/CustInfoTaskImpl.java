package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtCustInfoExample;
import cn.caijiajia.collection.amque.mapper.MtCustInfoMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.ColFOverdueCustomerInfo;
import cn.caijiajia.collection.datahub.domain.ColFOverdueCustomerInfoExample;
import cn.caijiajia.collection.datahub.mapper.ColFOverdueCustomerInfoMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.CustomerInfoExecutor;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by xuhualong on 2017/2/24.
 */
@Service
public class CustInfoTaskImpl implements JobTask {
    @Autowired
    private ColFOverdueCustomerInfoMapper colFOverdueCustomerInfoMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtCustInfoMapper mtCustInfoMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private CustomerInfoExecutor customerInfoExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        collectionBatchService.process(this, collectionDailyBO, customerInfoExecutor);
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_CUST_INFO;
    }

    @Override
    public <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColFOverdueCustomerInfoExample example = new ColFOverdueCustomerInfoExample();
        PageHelper.startPage(pageNo, pageSize);
        example.createCriteria().andBatNoEqualTo(batchNo);
        example.setOrderByClause("cus_no");
        List<ColFOverdueCustomerInfo> customerInfoList = colFOverdueCustomerInfoMapper.selectByExample(example);

        return (List<T>) customerInfoList;
    }

    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return Lists.newArrayList();
    }

    @Override
    public int getBatchSum(Date cutDate) {

        String batchNo = CommonUtils.getBatchNo(cutDate);

        ColFOverdueCustomerInfoExample example = new ColFOverdueCustomerInfoExample();

        example.createCriteria().andBatNoEqualTo(batchNo);

        int count = colFOverdueCustomerInfoMapper.countByExample(example);
        if (count <= 0) {
            throw new CjjServerException(10000, "中间表数据表异常! 客户数据");
        }
        return count;
    }

    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<ColFOverdueCustomerInfo> customerInfoList = (List<ColFOverdueCustomerInfo>) dataList;

        mtCustInfoMapper.batchInsert(customerInfoList);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);

        MtCustInfoExample example = new MtCustInfoExample();

        example.createCriteria().andBatchNoEqualTo(batchNo);

        mtCustInfoMapper.countByExample(example);

    }
}

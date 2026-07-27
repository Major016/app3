package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtOrderInfoExample;
import cn.caijiajia.collection.amque.mapper.MtOrderInfoMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.ColFOverdueOrderInfo;
import cn.caijiajia.collection.datahub.domain.ColFOverdueOrderInfoExample;
import cn.caijiajia.collection.datahub.mapper.ColFOverdueOrderInfoMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.OrderInfoExecutor;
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
public class OrderInfoTaskImpl implements JobTask {
    @Autowired
    private ColFOverdueOrderInfoMapper colFOverdueOrderInfoMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtOrderInfoMapper mtOrderInfoMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private OrderInfoExecutor orderInfoExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        collectionBatchService.process(this, collectionDailyBO, orderInfoExecutor);
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_ORDER_INFO;
    }

    @Override
    public <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColFOverdueOrderInfoExample example = new ColFOverdueOrderInfoExample();
        PageHelper.startPage(pageNo, pageSize);
        example.createCriteria().andBatNoEqualTo(batchNo).andOrdNoIsNotNull();
        example.setOrderByClause("cus_no");
        List<ColFOverdueOrderInfo> orderInfoList = colFOverdueOrderInfoMapper.selectByExample(example);

        return (List<T>) orderInfoList;
    }

    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return Lists.newArrayList();
    }

    @Override
    public int getBatchSum(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColFOverdueOrderInfoExample example = new ColFOverdueOrderInfoExample();
        example.createCriteria().andBatNoEqualTo(batchNo).andOrdNoIsNotNull();
        int count = colFOverdueOrderInfoMapper.countByExample(example);
        if (count <= 0) {
            throw new CjjServerException(10000, "中间表数据表异常! 订单数据");
        }
        return count;
    }


    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<ColFOverdueOrderInfo> orderInfoList = (List<ColFOverdueOrderInfo>) dataList;
        mtOrderInfoMapper.batchInsert(orderInfoList);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtOrderInfoExample example = new MtOrderInfoExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        mtOrderInfoMapper.deleteByExample(example);
    }
}

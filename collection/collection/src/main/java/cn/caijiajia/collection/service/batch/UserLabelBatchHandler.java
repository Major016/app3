package cn.caijiajia.collection.service.batch;

import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.amque.domain.MtBatchInfo;
import cn.caijiajia.collection.amque.mapper.MtBatchInfoMapper;
import cn.caijiajia.collection.configuration.BatchDataConfContext;
import cn.caijiajia.collection.datahub.domain.CollectionCustRemark;
import cn.caijiajia.collection.datahub.mapper.CollectionCustRemarkMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;


@Service
public class UserLabelBatchHandler extends BatchTaskHandler{
    @Autowired
    CollectionCustRemarkMapper collectionCustRemarkMapper;

    @Autowired
    BatchExecutorService batchService;

    @Autowired
    BatchExecutor userLabelExecutor;

    @Autowired
    MtBatchInfoMapper mtBatchInfoMapper;

    public boolean checkDataReady(BatchDataConfContext batchDataConfContext) {
        Date current = DateUtils.currentDay();
        if(StringUtils.isNotBlank(batchDataConfContext.getDay())){
            current = DateUtils.parseDateTime(batchDataConfContext.getDay(),"yyyy-MM-dd");
        }
        Condition<CollectionCustRemark> custRemarkCondition = new Condition<>(CollectionCustRemark.class);
        custRemarkCondition.and().andEqual("day", DateFormatUtils.format(current,"yyyy-MM-dd"));
        CollectionCustRemark remark = collectionCustRemarkMapper.findOne(custRemarkCondition);
        if(remark != null){
            batchDataConfContext.setBatchNo(remark.getBatNo());
            return true;
        }
        return false;
    }

    public void afterProcess(BatchDataConfContext batchDataConfContext){
        super.afterProcess(batchDataConfContext);
        MtBatchInfo mtBatchInfo = new MtBatchInfo();
        mtBatchInfo.setBatchNo(batchDataConfContext.getBatchNo());
        mtBatchInfo.setBatchStatus("0");
        mtBatchInfo.setBatchType("3");
        mtBatchInfoMapper.insertSelective(mtBatchInfo);
    }

    @Override
    protected Object execute(BatchDataConfContext batchDataConfContext) {
        batchService.execute(userLabelExecutor, batchDataConfContext);
        return batchDataConfContext;
    }
}

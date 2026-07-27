package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtDialerResultExample;
import cn.caijiajia.collection.amque.mapper.MtDialerResultMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.datahub.domain.ColFDialerResult;
import cn.caijiajia.collection.datahub.domain.ColFDialerResultExample;
import cn.caijiajia.collection.datahub.mapper.ColFDialerResultMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.DailerResultExecutor;
import cn.caijiajia.collection.util.CommonUtils;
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
public class DailerResultTaskImpl implements JobTask {
    @Autowired
    private ColFDialerResultMapper colFDialerResultMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtDialerResultMapper mtDialerResultMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private DailerResultExecutor dailerResultExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        collectionBatchService.process(this, collectionDailyBO, dailerResultExecutor);
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_DIALER_RESULT;
    }

    @Override
    public <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColFDialerResultExample example = new ColFDialerResultExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        example.setOrderByClause("uid");
        PageHelper.startPage(pageNo, pageSize);
        List<ColFDialerResult> dataList
                = colFDialerResultMapper.selectByExample(example);

        return (List<T>) dataList;


    }

    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return null;
    }

    @Override
    public int getBatchSum(Date cutDate) {

        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColFDialerResultExample example = new ColFDialerResultExample();
        example.createCriteria().andBatNoEqualTo(batchNo).andUidIsNotNull();
        return colFDialerResultMapper.countByExample(example);
    }


    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<ColFDialerResult> contactInfoList = (List<ColFDialerResult>) dataList;

        mtDialerResultMapper.batchInsert(contactInfoList);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {

        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtDialerResultExample example = new MtDialerResultExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andUidIsNotNull();
        mtDialerResultMapper.deleteByExample(example);

    }
}

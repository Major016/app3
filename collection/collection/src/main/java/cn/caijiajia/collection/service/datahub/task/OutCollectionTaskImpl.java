package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtOutCollectionInfoExample;
import cn.caijiajia.collection.amque.mapper.MtOutCollectionInfoMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.ColFCollectionResult;
import cn.caijiajia.collection.datahub.domain.ColFCollectionResultExample;
import cn.caijiajia.collection.datahub.mapper.ColFCollectionResultMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.OutCollectionInfoExecutor;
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
public class OutCollectionTaskImpl implements JobTask {
    @Autowired
    private ColFCollectionResultMapper colFCollectionResultMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtOutCollectionInfoMapper mtOutCollectionInfoMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private OutCollectionInfoExecutor outCollectionInfoExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        collectionBatchService.process(this, collectionDailyBO, outCollectionInfoExecutor);
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_OUT_COLLECTION;
    }

    @Override
    public <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColFCollectionResultExample example = new ColFCollectionResultExample();
        PageHelper.startPage(pageNo, pageSize);
        example.createCriteria().andBatNoEqualTo(batchNo);
        List<ColFCollectionResult> dataList
                = colFCollectionResultMapper.selectByExample(example);

        return (List<T>) dataList;
    }

    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return Lists.newArrayList();
    }

    @Override
    public int getBatchSum(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColFCollectionResultExample example = new ColFCollectionResultExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        return colFCollectionResultMapper.countByExample(example);
    }


    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<ColFCollectionResult> list = (List<ColFCollectionResult>) dataList;

        mtOutCollectionInfoMapper.batchInsert(list);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {

        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtOutCollectionInfoExample example = new MtOutCollectionInfoExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        mtOutCollectionInfoMapper.deleteByExample(example);

    }
}

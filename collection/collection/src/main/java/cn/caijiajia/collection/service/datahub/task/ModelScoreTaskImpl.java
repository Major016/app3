package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtUserCmModelScoreAllExample;
import cn.caijiajia.collection.amque.mapper.MtUserCmModelScoreAllMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.CollectionFUserCmModelScoreAll;
import cn.caijiajia.collection.datahub.domain.CollectionFUserCmModelScoreAllExample;
import cn.caijiajia.collection.datahub.mapper.CollectionFUserCmModelScoreAllMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.ModelScoreInfoExecutor;
import cn.caijiajia.collection.util.CommonUtils;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ModelScoreTaskImpl implements JobTask {
    @Autowired
    private CollectionFUserCmModelScoreAllMapper collectionFUserCmModelScoreAllMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtUserCmModelScoreAllMapper mtUserCmModelScoreAllMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private ModelScoreInfoExecutor modelScoreInfoExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        collectionBatchService.process(this, collectionDailyBO, modelScoreInfoExecutor);
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_MODEL_SCORE;
    }

    @Override
    public <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        CollectionFUserCmModelScoreAllExample example = new CollectionFUserCmModelScoreAllExample();
        PageHelper.startPage(pageNo, pageSize);
        example.createCriteria().andBatNoEqualTo(batchNo);
        List<CollectionFUserCmModelScoreAll> dataList
                = collectionFUserCmModelScoreAllMapper.selectByExample(example);

        return (List<T>) dataList;
    }

    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return Lists.newArrayList();
    }

    @Override
    public int getBatchSum(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        CollectionFUserCmModelScoreAllExample example = new CollectionFUserCmModelScoreAllExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        return collectionFUserCmModelScoreAllMapper.countByExample(example);
    }


    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<CollectionFUserCmModelScoreAll> list = (List<CollectionFUserCmModelScoreAll>) dataList;

        mtUserCmModelScoreAllMapper.batchInsert(list);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {

        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtUserCmModelScoreAllExample example = new MtUserCmModelScoreAllExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        mtUserCmModelScoreAllMapper.deleteByExample(example);

    }
}

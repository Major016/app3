package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtContactExample;
import cn.caijiajia.collection.amque.mapper.MtContactMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.ColFContactInfo;
import cn.caijiajia.collection.datahub.domain.ColFContactInfoExample;
import cn.caijiajia.collection.datahub.mapper.ColFContactInfoMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.ContactInfoExecutor;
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
public class ContactTaskImpl implements JobTask {
    @Autowired
    private ColFContactInfoMapper colFContactInfoMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtContactMapper mtContactMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private ContactInfoExecutor contactInfoExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        collectionBatchService.process(this, collectionDailyBO, contactInfoExecutor);
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_CONTACT;
    }

    @Override
    public <T> List<T> getCommonData(int pageNum, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColFContactInfoExample example = new ColFContactInfoExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        example.setOrderByClause("cus_no");
        PageHelper.startPage(pageNum, pageSize);
        List<ColFContactInfo> dataList
                = colFContactInfoMapper.selectByExample(example);

        return (List<T>) dataList;
    }

    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return Lists.newArrayList();
    }

    @Override
    public int getBatchSum(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);

        ColFContactInfoExample example = new ColFContactInfoExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        return colFContactInfoMapper.countByExample(example);
    }


    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<ColFContactInfo> contactInfoList = (List<ColFContactInfo>) dataList;
        mtContactMapper.batchInsert(contactInfoList);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtContactExample example = new MtContactExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        mtContactMapper.deleteByExample(example);


    }
}

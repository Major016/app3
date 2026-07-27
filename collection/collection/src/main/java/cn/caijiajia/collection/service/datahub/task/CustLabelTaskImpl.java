package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtCustLabelExample;
import cn.caijiajia.collection.amque.mapper.MtCustLabelMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.ColDOverdueUserProfiles;
import cn.caijiajia.collection.datahub.domain.ColDOverdueUserProfilesExample;
import cn.caijiajia.collection.datahub.mapper.ColDOverdueUserProfilesMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.CustLabelExecutor;
import cn.caijiajia.collection.util.CommonUtils;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by xuhualong on 2017/2/24.
 */
@Service
@Slf4j
public class CustLabelTaskImpl implements JobTask {
    @Autowired
    private ColDOverdueUserProfilesMapper colDOverdueUserProfilesMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtCustLabelMapper mtCustLabelMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private CustLabelExecutor custLabelExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        try {
            collectionBatchService.process(this, collectionDailyBO, custLabelExecutor);
        } catch (Exception e) {
            log.error("mtCustLabel处理异常：{}", JSONObject.toJSONString(collectionDailyBO), e);
        }
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_CUST_LEBAL;
    }

    @Override
    public <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColDOverdueUserProfilesExample example = new ColDOverdueUserProfilesExample();
        PageHelper.startPage(pageNo, pageSize);

        example.createCriteria().andBatNoEqualTo(batchNo);
        List<ColDOverdueUserProfiles> dataList
                = colDOverdueUserProfilesMapper.selectByExample(null);

        return (List<T>) dataList;
    }


    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return Lists.newArrayList();
    }

    @Override
    public int getBatchSum(Date cutDate) {

        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColDOverdueUserProfilesExample example = new ColDOverdueUserProfilesExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        return colDOverdueUserProfilesMapper.countByExample(example);

    }


    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<ColDOverdueUserProfiles> contactInfoList = (List<ColDOverdueUserProfiles>) dataList;
        mtCustLabelMapper.batchInsert(contactInfoList);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtCustLabelExample example = new MtCustLabelExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        mtCustLabelMapper.deleteByExample(example);

    }

}

package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtLabel;
import cn.caijiajia.collection.amque.domain.MtLabelExample;
import cn.caijiajia.collection.amque.mapper.MtLabelMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.bo.Label;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.datahub.domain.ColDOverdueTagMeta;
import cn.caijiajia.collection.datahub.domain.ColDOverdueTagMetaExample;
import cn.caijiajia.collection.datahub.mapper.ColDOverdueTagMetaMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.LabelInfoExecutor;
import cn.caijiajia.collection.util.CommonUtils;
import com.alibaba.fastjson.JSONArray;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Created by xuhualong on 2017/2/24.
 */
@Service
public class LabelTaskImpl implements JobTask {
    @Autowired
    private ColDOverdueTagMetaMapper colDOverdueTagMetaMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtLabelMapper mtLabelMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private LabelInfoExecutor labelInfoExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        collectionBatchService.process(this, collectionDailyBO,labelInfoExecutor );
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_LABEL;
    }


    @Override
    public <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        ColDOverdueTagMetaExample example = new ColDOverdueTagMetaExample();
        PageHelper.startPage(pageNo, pageSize);
        List<ColDOverdueTagMeta> dataList
                = colDOverdueTagMetaMapper.selectByExample(example);
        List<MtLabel> labels = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(dataList)) {
            for (ColDOverdueTagMeta tagMeta : dataList) {
                MtLabel label = new MtLabel();
                label.setBatchNo(batchNo);
                label.setCode(tagMeta.getVal());
                label.setDelFlag("N");
                label.setDescription(tagMeta.getTag());
                label.setType("CSTL");
                labels.add(label);

            }
        }
        Map<String, String> map = configs.getLabelConfig();

        if (MapUtils.isNotEmpty(map)) {
            Set<String> keySet = map.keySet();
            Iterator<String> i = keySet.iterator();

            while (i.hasNext()) {
                String s = i.next();

                List<Label> values = JSONArray.parseArray((String) map.get(s), Label.class);
                for (Label label : values) {
                    MtLabel record = new MtLabel();
                    record.setBatchNo(batchNo);
                    record.setCode(label.getCode());
                    record.setDelFlag("N");
                    record.setDescription(label.getDesc());
                    record.setType(s);
                    labels.add(record);
                }
            }
        }


        return (List<T>) labels;
    }

    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return Lists.newArrayList();
    }

    @Override
    public int getBatchSum(Date cutDate) {
        return 1;
    }

    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<MtLabel> labels = (List<MtLabel>) dataList;


        mtLabelMapper.batchInsert(labels);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {

        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtLabelExample example = new MtLabelExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        mtLabelMapper.deleteByExample(example);


    }
}

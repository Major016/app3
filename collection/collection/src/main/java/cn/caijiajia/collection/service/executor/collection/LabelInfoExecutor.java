package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.collection.amque.domain.MtLabel;
import cn.caijiajia.collection.amque.mapper.MtLabelMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.bo.Label;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.ColDOverdueTagMeta;
import cn.caijiajia.collection.datahub.domain.ColDOverdueTagMetaExample;
import cn.caijiajia.collection.datahub.mapper.ColDOverdueTagMetaMapper;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.FluentIterable;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@Slf4j
public class LabelInfoExecutor extends BatchExecutor<ColDOverdueTagMeta, CollectionDailyBO> {
    @Autowired
    private ColDOverdueTagMetaMapper colDOverdueTagMetaMapper;
    @Autowired
    private MtLabelMapper mtLabelMapper;
    @Autowired
    private Configs configs;

    @Override
    public BatchData<ColDOverdueTagMeta, CollectionDailyBO> getBatchData(BatchData<ColDOverdueTagMeta, CollectionDailyBO> batchData) {
        ColDOverdueTagMetaExample example = new ColDOverdueTagMetaExample();
        example.createCriteria().andEtlIdGreaterThan(getLastId(batchData));
        List<ColDOverdueTagMeta> dataList = colDOverdueTagMetaMapper.selectByExample(example);
        batchData.setData(dataList);
        return batchData;
    }

    private Integer getLastId(BatchData<ColDOverdueTagMeta, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<ColDOverdueTagMeta, CollectionDailyBO> data) {
        List<MtLabel> labels = Lists.newArrayList();
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(data.getData())) {
            for (ColDOverdueTagMeta tagMeta : data.getData()) {
                MtLabel label = new MtLabel();
                label.setBatchNo(data.getParam().getBatchNo());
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
                    record.setBatchNo(data.getParam().getBatchNo());
                    record.setCode(label.getCode());
                    record.setDelFlag("N");
                    record.setDescription(label.getDesc());
                    record.setType(s);
                    labels.add(record);
                }
            }
        }


        mtLabelMapper.batchInsert(labels);
    }


}

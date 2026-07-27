package cn.caijiajia.collection.service.avaya;

import cn.caijiajia.collection.bo.avaya.RecordInfoSyncBeginTaskBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.AvayaDelegator;
import cn.caijiajia.collection.domain.AvayaRecord;
import cn.caijiajia.collection.domain.AvayaRecordExample;
import cn.caijiajia.collection.mapper.AvayaRecordMapper;
import cn.caijiajia.collection.mapper.RecordInfoMapper;
import cn.caijiajia.collection.service.RecordInfoService;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 *
 */
@Component
@Slf4j
public class AvayaRecordSyncExecutor extends BatchExecutor<AvayaRecord, RecordInfoSyncBeginTaskBo> {

    @Autowired
    private Configs configs;

    @Autowired
    AvayaRecordMapper avayaRecordMapper;

    @Autowired
    RecordInfoMapper recordInfoMapper;

    @Autowired
    RecordInfoService recordInfoService;

    @Autowired
    AvayaDelegator avayaDelegator;

    @Override
    protected int getThreadNum() {
        return configs.getRecordInfoSyncConf().getThreadNum();
    }

    @Override
    public BatchData<AvayaRecord, RecordInfoSyncBeginTaskBo> getBatchData(BatchData<AvayaRecord, RecordInfoSyncBeginTaskBo> batchData) {

        List<AvayaRecord> datas = batchData.getData();

        Long maxId = 0l;

        if (CollectionUtils.isNotEmpty(datas)) {
            maxId = datas.get(datas.size() - 1).getId();
        }

        AvayaRecordExample avayaRecordExample = new AvayaRecordExample();
        avayaRecordExample.createCriteria().andIdGreaterThan(maxId).andStatusEqualTo("DONE");
        avayaRecordExample.setOrderByClause(" id asc limit " + configs.getRecordInfoSyncConf().getPageSize());
        List<AvayaRecord> avayaRecords = avayaRecordMapper.selectByExample(avayaRecordExample);

        // 送下一页数据去处理
        batchData.setData(avayaRecords);

        return batchData;
    }

    @Override
    public void handle(AvayaRecord data, BatchData<AvayaRecord, RecordInfoSyncBeginTaskBo> batchData) {

        recordInfoService.avayaToRecordInfo(data);

    }

}

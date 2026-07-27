package cn.caijiajia.collection.service.executor.outsource;

import cn.caijiajia.collection.amque.domain.TOutSourceBatch;
import cn.caijiajia.collection.amque.domain.TOutSourceBatchExample;
import cn.caijiajia.collection.amque.mapper.TOutSourceBatchMapper;
import cn.caijiajia.collection.bo.OutSourceBeginTaskBo;
import cn.caijiajia.collection.bo.OutSourceSubTaskBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.OutSourceBatchStatusEnum;
import cn.caijiajia.collection.constant.OutSourceChannelEnum;
import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.collection.service.pipeline.outsource.SaveOutSourceBatchProcess;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.collection.constant.OutSourceChannelEnum.getChannelEnumByUnitId;

@Component
public class OutSourceCollectionExecutor extends BatchExecutor<TOutSourceBatch, OutSourceBeginTaskBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private TOutSourceBatchMapper tOutSourceBatchMapper;

    @Autowired
    private SaveOutSourceBatchProcess saveOutSourceBatchProcess;

    @Autowired
    private PipelineTaskService pipelineTaskService;

    private static final String TASK_NAME = "OUT_SOURCE_COLLECTION_SUB";


    @Override
    protected int getThreadNum() {
        return configs.getWeiweiParam().getThreadNum();
    }

    @Override
    public BatchData<TOutSourceBatch, OutSourceBeginTaskBo> getBatchData(BatchData<TOutSourceBatch, OutSourceBeginTaskBo> data) {
        TOutSourceBatchExample example = buildQueryExample(data);
        List<TOutSourceBatch> tOutSourceBatches = tOutSourceBatchMapper.selectByExample(example);
        data.setData(tOutSourceBatches);
        return data;
    }

    private TOutSourceBatchExample buildQueryExample(BatchData<TOutSourceBatch, OutSourceBeginTaskBo> data) {
        Integer batchLimit = configs.getWeiweiParam().getBatchLimit();
        OutSourceBeginTaskBo param = data.getParam();
        Date endDay = param.getUploadDate();
        Date startDay = new DateTime(endDay).minusDays(1).toDate();
        long lastId = getLastId(data);
        TOutSourceBatchExample example = new TOutSourceBatchExample();
        example.setOrderByClause("id ASC LIMIT " + batchLimit);
        example.createCriteria()
                .andCreateDateBetween(startDay, endDay)
                .andIdGreaterThan(lastId)
                .andUnitIdIn(OutSourceChannelEnum.getUnitIdList())
                .andStatusEqualTo(OutSourceBatchStatusEnum.OUTSOURCING.getSysCodeId());

        return example;
    }

    private long getLastId(BatchData<TOutSourceBatch, OutSourceBeginTaskBo> data) {
        List<TOutSourceBatch> tOutSourceBatches = data.getData();
        if (CollectionUtils.isNotEmpty(tOutSourceBatches)) {
            return tOutSourceBatches.get(tOutSourceBatches.size() - 1).getId();
        }
        return 0L;
    }

    public String genSubTaskName(Date uploadAt) {
        String dateStr = new DateTime(uploadAt).toString(DateUtils.YMDHMS);
        return TASK_NAME + "_" + dateStr;
    }

    private String genSubTaskSerial(TOutSourceBatch tOutSourceBatch, String subTaskName) {
        OutSourceChannelEnum channelEnum = getChannelEnumByUnitId(tOutSourceBatch.getUnitId());
        return subTaskName + "_" + channelEnum.toString() + "_" + tOutSourceBatch.getId();
    }


    @Override
    public void handle(TOutSourceBatch tOutSourceBatch, BatchData<TOutSourceBatch, OutSourceBeginTaskBo> batchData) throws Exception {
        Date uploadDate = batchData.getParam().getUploadDate();
        String subTaskName = genSubTaskName(uploadDate);
        String serial = genSubTaskSerial(tOutSourceBatch, subTaskName);
        OutSourceSubTaskBo subTaskBo = OutSourceSubTaskBo.builder()
                .uploadDate(uploadDate)
                .tOutSourceBatch(tOutSourceBatch)
                .build();
        pipelineTaskService.startPipelineTask(serial, subTaskName, saveOutSourceBatchProcess, subTaskBo);
    }


}

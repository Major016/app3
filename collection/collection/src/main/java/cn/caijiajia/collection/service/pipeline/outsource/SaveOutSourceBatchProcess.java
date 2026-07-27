package cn.caijiajia.collection.service.pipeline.outsource;

import cn.caijiajia.collection.amque.domain.TCollectionUnit;
import cn.caijiajia.collection.amque.domain.TOutSourceBatch;
import cn.caijiajia.collection.amque.mapper.TCollectionUnitMapper;
import cn.caijiajia.collection.bo.OutSourceSubTaskBo;
import cn.caijiajia.collection.common.constant.OutSourceBatchStatusEnum;
import cn.caijiajia.collection.constant.OutSourceChannelEnum;
import cn.caijiajia.collection.domain.OutSourceBatch;
import cn.caijiajia.collection.mapper.OutSourceBatchMapper;
import cn.caijiajia.collection.service.outsource.OutSourceCollectionService;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static cn.caijiajia.collection.common.constant.DistributedLockConstant.TANSFER_OUTSOURCE_BATCH_LOCK;
import static cn.caijiajia.collection.constant.OutSourceChannelEnum.getChannelEnumByChineseName;
import static cn.caijiajia.collection.constant.OutSourceChannelEnum.getChannelEnumByUnitId;

@Component
@Slf4j
public class SaveOutSourceBatchProcess extends AbstractPipelineProcess {

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private OutSourceBatchMapper outSourceBatchMapper;

    @Autowired
    private TCollectionUnitMapper tCollectionUnitMapper;

    @Autowired
    private OutSourceCollectionService outSourceCollectionService;

    @Autowired
    private SaveOutSourceCustomerProcess saveOutSourceCustomerProcess;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        OutSourceSubTaskBo subTaskBo = (OutSourceSubTaskBo) parameterMap.getRequestParam();
        TOutSourceBatch data = subTaskBo.getTOutSourceBatch();
        Long outSourceBatchId = data.getId();
        String key = TANSFER_OUTSOURCE_BATCH_LOCK + outSourceBatchId;

        try {
            distributedLock.lock(key);
            OutSourceChannelEnum channelEnum = getChannelEnumByUnitId(data.getUnitId());

            if (isBatchNotTransfered(outSourceBatchId)) {
                String batchCode = data.getBatchCode();
                OutSourceBatch batch = new OutSourceBatch();
                batch.setBatchNo(batchCode);
                batch.setOutSourceBatchId(outSourceBatchId);
                batch.setCaseCount(data.getUseCaseCount());
                batch.setUploadAt(subTaskBo.getUploadDate());
                batch.setStatus(OutSourceBatchStatusEnum.INIT.toString());
                batch.setOutSourceUnit(channelEnum.toString());
                //到期时间要少一天，业务核实
                batch.setEndDate(DateUtils.addDays(data.getEndDate(), -1));
                outSourceBatchMapper.insertSelective(batch);
            }

        } finally {
            distributedLock.unlock(key);
        }

        return ProcessResult.builder()
                .nextProcess(saveOutSourceCustomerProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    private boolean isBatchNotTransfered(Long outSourceBatchId) {
        OutSourceBatch outSourceBatch = outSourceCollectionService.getOutSourceBatch(outSourceBatchId);
        return outSourceBatch == null;
    }


    private OutSourceChannelEnum queryCollectionUnitName(long unitId) {
        TCollectionUnit collectionUnit = tCollectionUnitMapper.selectByPrimaryKey(unitId);
        Preconditions.checkNotNull(collectionUnit);
        String unitName = collectionUnit.getUnitName();
        OutSourceChannelEnum channelEnum = getChannelEnumByChineseName(unitName);
        if (channelEnum == null) {
            log.warn("无此催收外包实现:" + unitName);
        }
        return channelEnum;

    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

}

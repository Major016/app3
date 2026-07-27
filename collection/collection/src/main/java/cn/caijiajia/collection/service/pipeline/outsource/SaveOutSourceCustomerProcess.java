package cn.caijiajia.collection.service.pipeline.outsource;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.amque.domain.TOutSourceBatch;
import cn.caijiajia.collection.bo.OutSourceSubTaskBo;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.constant.OutSourceBatchStatusEnum;
import cn.caijiajia.collection.constant.OutSourceChannelEnum;
import cn.caijiajia.collection.domain.OutSourceBatch;
import cn.caijiajia.collection.domain.OutSourceCustomerExample;
import cn.caijiajia.collection.mapper.OutSourceBatchMapper;
import cn.caijiajia.collection.mapper.OutSourceCustomerMapper;
import cn.caijiajia.collection.service.executor.outsource.BatchTransferCustomerExecutor;
import cn.caijiajia.collection.service.outsource.OutSourceCollectionService;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class SaveOutSourceCustomerProcess extends AbstractPipelineProcess {

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private BatchTransferCustomerExecutor batchTransferCustomerExecutor;

    @Autowired
    private OutSourceCollectionService outSourceCollectionService;

    @Autowired
    private OutSourceCustomerMapper outSourceCustomerMapper;

    @Autowired
    private OutSourceBatchMapper outSourceBatchMapper;

    @Autowired
    ApplicationContext applicationContext;


    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        OutSourceSubTaskBo subTaskBo = (OutSourceSubTaskBo) parameterMap.getRequestParam();
        TOutSourceBatch tOutSourceBatch = subTaskBo.getTOutSourceBatch();
        OutSourceBatch sourceBatch = outSourceCollectionService.getOutSourceBatch(tOutSourceBatch.getId());
        Preconditions.checkNotNull(sourceBatch);

        batchService.execute(batchTransferCustomerExecutor, sourceBatch);
        checkTransferResult(sourceBatch);
        updateStatusCustomerSaved(sourceBatch.getId());

        AbstractOutSourceUploadProcess uploadProcess = OutSourceChannelEnum.valueOf(sourceBatch.getOutSourceUnit())
                .getOutSourceUploadProcess(applicationContext);

        return ProcessResult.builder()
                .nextProcess(uploadProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }


    private void updateStatusCustomerSaved(Integer sourceBatchId) {
        OutSourceBatch update = new OutSourceBatch();
        update.setStatus(OutSourceBatchStatusEnum.CUSTOMER_SAVED.toString());
        update.setId(sourceBatchId);
        outSourceBatchMapper.updateByPrimaryKeySelective(update);
    }


    private void checkTransferResult(OutSourceBatch sourceBatch) {
        OutSourceCustomerExample example = new OutSourceCustomerExample();
        example.createCriteria().andOutSourceBatchIdEqualTo(sourceBatch.getOutSourceBatchId());
        Integer count = outSourceCustomerMapper.countByExample(example);
        if (!count.equals(sourceBatch.getCaseCount())) {
            throw new CjjServerException(ErrorResponseConstants.TABLE_TRANSFER_ERROR_CODE,
                    String.format(ErrorResponseConstants.TABLE_TRANSFER_ERROR_MESSAGE, "OutSourceCustomer",
                            JSONObject.toJSONString(sourceBatch)));
        }

    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

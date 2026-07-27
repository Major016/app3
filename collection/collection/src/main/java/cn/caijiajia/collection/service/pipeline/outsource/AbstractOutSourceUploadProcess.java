package cn.caijiajia.collection.service.pipeline.outsource;

import cn.caijiajia.collection.amque.domain.TOutSourceBatch;
import cn.caijiajia.collection.bo.OutSourceSubTaskBo;
import cn.caijiajia.collection.common.constant.OutSourceBatchStatusEnum;
import cn.caijiajia.collection.common.constant.OutSourceCustomerStatusEnum;
import cn.caijiajia.collection.domain.OutSourceBatch;
import cn.caijiajia.collection.domain.OutSourceCustomer;
import cn.caijiajia.collection.domain.OutSourceCustomerExample;
import cn.caijiajia.collection.mapper.OutSourceBatchMapper;
import cn.caijiajia.collection.mapper.OutSourceCustomerMapper;
import cn.caijiajia.collection.service.outsource.OutSourceCollectionService;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static cn.caijiajia.collection.service.pipeline.PipelineTaskService.FINAL_PROCESS_RESULT;

public abstract class AbstractOutSourceUploadProcess extends AbstractPipelineProcess {

    @Autowired
    private OutSourceCustomerMapper outSourceCustomerMapper;

    @Autowired
    private OutSourceCollectionService outSourceCollectionService;

    @Autowired
    private OutSourceBatchMapper outSourceBatchMapper;

    protected abstract String uploadDataToOutSource(OutSourceBatch sourceBatch, List<OutSourceCustomer> outSourceCustomerList);


    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        OutSourceSubTaskBo subTaskBo = (OutSourceSubTaskBo) parameterMap.getRequestParam();
        TOutSourceBatch tOutSourceBatch = subTaskBo.getTOutSourceBatch();
        OutSourceBatch sourceBatch = outSourceCollectionService.getOutSourceBatch(tOutSourceBatch.getId());
        Long outSourceBatchId = sourceBatch.getOutSourceBatchId();
        List<OutSourceCustomer> outSourceCustomerList = getOutSourceCustomerList(outSourceBatchId);

        //该批次无需要上传案件，直接走完，不抛异常
        if(CollectionUtils.isNotEmpty(outSourceCustomerList)) {
            String batchId = uploadDataToOutSource(sourceBatch, outSourceCustomerList);

            //没上传成功继续走下一个批次，不更新
            if (StringUtils.isNotEmpty(batchId)) {
                updateCustomerStatusUploaded(outSourceBatchId);
                updateBatchStatusUploaded(sourceBatch.getId(), batchId);
            }
        }

        return FINAL_PROCESS_RESULT;
    }


    private List<OutSourceCustomer> getOutSourceCustomerList(Long outSourceBatchId) {
        OutSourceCustomerExample example = new OutSourceCustomerExample();
        example.createCriteria()
                .andOutSourceBatchIdEqualTo(outSourceBatchId)
                .andStatusEqualTo(OutSourceCustomerStatusEnum.INIT.toString());
        return outSourceCustomerMapper.selectByExampleWithBLOBs(example);

    }

    private void updateCustomerStatusUploaded(Long outSourceBatchId) {
        OutSourceCustomerExample example = new OutSourceCustomerExample();
        example.createCriteria()
                .andOutSourceBatchIdEqualTo(outSourceBatchId);

        OutSourceCustomer update = new OutSourceCustomer();
        update.setStatus(OutSourceCustomerStatusEnum.UPLOADED.toString());

        outSourceCustomerMapper.updateByExampleSelective(update, example);

    }

    private void updateBatchStatusUploaded(Integer sourceBatchId, String batchId) {
        OutSourceBatch update = new OutSourceBatch();
        update.setId(sourceBatchId);
        update.setStatus(OutSourceBatchStatusEnum.UPLOADED.toString());
        update.setOutSerial(batchId);
        outSourceBatchMapper.updateByPrimaryKeySelective(update);
    }


    @Override
    public String getName() {
        return getClass().getSimpleName();
    }


}

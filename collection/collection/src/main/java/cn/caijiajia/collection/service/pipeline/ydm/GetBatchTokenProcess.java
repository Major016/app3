package cn.caijiajia.collection.service.pipeline.ydm;

import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.common.resp.yundianmao.GetBatchTokenResp;
import cn.caijiajia.collection.delegator.YdmDelegator;
import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.loanutil.pipeline.*;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 2、获取云电猫批次号process
 */
@Component
@Slf4j
public class GetBatchTokenProcess extends AbstractPipelineProcess {

    @Autowired
    CollectionTaskBatchService collectionTaskBatchService;

    @Autowired
    TransferTaskAmq2ColProcess transferTaskAmq2ColProcess;

    @Autowired
    private PipelineMapper pipelineMapper;

    @Autowired
    private YdmDelegator ydmDelegator;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        GetBatchTokenResp batchToken = ydmDelegator.getBatchToken();

        Preconditions.checkArgument(batchToken.isSuccess());

        YdmTaskBatchBo taskBo = (YdmTaskBatchBo) parameterMap.getRequestParam();
        taskBo.setBatchToken(batchToken.getData());

        pipelineMapper.updateTaskRequestParam(parameterMap.getPipelineTask().getSerial(), taskBo);

        return ProcessResult.builder()
                .nextProcess(transferTaskAmq2ColProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

package cn.caijiajia.collection.service.pipeline.outsource;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.OutSourceBeginTaskBo;
import cn.caijiajia.collection.service.executor.outsource.OutSourceCollectionExecutor;
import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static cn.caijiajia.collection.service.pipeline.PipelineTaskService.FINAL_PROCESS_RESULT;

@Component
@Slf4j
public class OutSourceCollectionProcess extends AbstractPipelineProcess {

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private OutSourceCollectionExecutor outSourceCollectionExecutor;

    @Autowired
    private PipelineTaskService pipelineTaskService;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        OutSourceBeginTaskBo taskBo = (OutSourceBeginTaskBo) parameterMap.getRequestParam();
        batchService.execute(outSourceCollectionExecutor, taskBo);
        String subTaskName = outSourceCollectionExecutor.genSubTaskName(taskBo.getUploadDate());
        pipelineTaskService.checkSubTasksResult(subTaskName);
        return FINAL_PROCESS_RESULT;

    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

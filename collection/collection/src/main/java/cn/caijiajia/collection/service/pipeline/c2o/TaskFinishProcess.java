package cn.caijiajia.collection.service.pipeline.c2o;

import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static cn.caijiajia.collection.service.pipeline.PipelineTaskService.FINAL_PROCESS_RESULT;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 结束
 */
@Component
@Slf4j
public class TaskFinishProcess extends AbstractPipelineProcess {

    @Autowired
    CollectionTaskBatchService collectionTaskBatchService;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        return FINAL_PROCESS_RESULT;
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

}

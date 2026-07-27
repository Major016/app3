package cn.caijiajia.collection.service.pipeline.c2o;

import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.service.pipeline.c2o.outsource.AbstractOutSourceHandle;
import cn.caijiajia.loanutil.pipeline.*;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 2、生成批次号process
 *  有三方获取，或者自己生成
 */
@Component
@Slf4j
public class BatchNoProcess extends AbstractPipelineProcess {

    @Autowired
    TraTaskAmq2ColProcess traTaskAmq2ColProcess;

    @Autowired
    private PipelineMapper pipelineMapper;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        C2OTaskBatchBo taskBatchBo = (C2OTaskBatchBo) parameterMap.getRequestParam();
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        AbstractOutSourceHandle outSourceHandle = (AbstractOutSourceHandle) applicationContext.getBean(outSourceConf.getClazz());
        String batchNo = outSourceHandle.getBatchNo(taskBatchBo);

        Preconditions.checkNotNull(batchNo);

        taskBatchBo.setBatchNo(batchNo);

        pipelineMapper.updateTaskRequestParam(parameterMap.getPipelineTask().getSerial(), taskBatchBo);

        return ProcessResult.builder()
                .nextProcess(traTaskAmq2ColProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

package cn.caijiajia.collection.service.pipeline.c2o;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.service.executor.c2o.TraTaskAmq2ColExecutor;
import cn.caijiajia.collection.service.executor.c2o.TraTaskAres2ColExecutor;
import cn.caijiajia.collection.service.executor.c2o.TraTaskDatahub2ColExecutor;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 3、分页从amque迁移任务数据到collection中process
 */
@Component
@Slf4j
public class TraTaskAmq2ColProcess extends AbstractPipelineProcess {

    @Autowired
    UploadToOutProcess uploadToOutProcess;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;

    @Autowired
    private TraTaskAmq2ColExecutor traTaskAmq2ColExecutor;
    @Autowired
    private TraTaskAres2ColExecutor traTaskAres2ColExecutor;
    @Autowired
    private TraTaskDatahub2ColExecutor traTaskDatahub2ColExecutor;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        //获取参数
        C2OTaskBatchBo taskBatchBo = (C2OTaskBatchBo) parameterMap.getRequestParam();
        // 迁移amuqe数据到col
        if (taskBatchBo.getCaseSource().equals("amque")){
            batchService.execute(traTaskAmq2ColExecutor, taskBatchBo);
        }

        if (taskBatchBo.getCaseSource().equals("ares")){
            batchService.execute(traTaskAres2ColExecutor, taskBatchBo);
        }

        if (taskBatchBo.getCaseSource().equals("datahub")){
            batchService.execute(traTaskDatahub2ColExecutor, taskBatchBo);
        }

//        // 检查是否全部迁移完
//        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
//        example.createCriteria()
//                .andBatchNoEqualTo(taskBatchBo.getBatchNo())
//                .andOutsourceIdEqualTo(taskBatchBo.getOutSourceId());
//        int i = colOutsourceTaskMapper.countByExample(example);
//
//        if (i != taskBatchBo.getCount()) {
//            throw new CjjServerException(1024, "数据同步异常："+JSONObject.toJSONString(taskBatchBo)+"--"+i);
//        }

        return ProcessResult.builder()
                .nextProcess(uploadToOutProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

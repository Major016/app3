package cn.caijiajia.collection.service.pipeline.ydm;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.domain.CollectionTaskBatchExample;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.collection.service.executor.ydm.TransferTaskAmq2ColExecutor;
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
public class TransferTaskAmq2ColProcess extends AbstractPipelineProcess {

    @Autowired
    CollectionTaskBatchService collectionTaskBatchService;

    @Autowired
    TransferTaskAmq2ColExecutor transferTaskAmq2ColExecutor;

    @Autowired
    BatchUploadToYdmProcess batchUploadToYdmProcess;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private CollectionTaskBatchMapper collectionTaskBatchMapper;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        //获取参数
        YdmTaskBatchBo taskBo = (YdmTaskBatchBo) parameterMap.getRequestParam();

        // 迁移amuqe数据到col
        batchService.execute(transferTaskAmq2ColExecutor, taskBo);

        // 检查是否全部迁移完
//        CollectionTaskBatchExample example = new CollectionTaskBatchExample();
//        example.createCriteria().andBatchNoEqualTo(taskBo.getBatchToken());
//        int i = collectionTaskBatchMapper.countByExample(example);
//
//        if (i != taskBo.getCount()) {
//            throw new CjjServerException(1024, "数据同步异常："+JSONObject.toJSONString(taskBo)+"--"+i);
//        }

        return ProcessResult.builder()
                .nextProcess(batchUploadToYdmProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();

    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

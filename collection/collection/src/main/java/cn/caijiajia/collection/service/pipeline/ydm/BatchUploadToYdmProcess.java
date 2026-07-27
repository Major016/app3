package cn.caijiajia.collection.service.pipeline.ydm;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.domain.CollectionTaskBatchExample;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.collection.service.executor.ydm.TransferData2YdmExecutor;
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
 * @Description: 4、上传案件信息到云电猫process
 */
@Component
@Slf4j
public class BatchUploadToYdmProcess extends AbstractPipelineProcess {

    @Autowired
    CollectionTaskBatchService collectionTaskBatchService;

    @Autowired
    TransferData2YdmExecutor transferData2YdmExecutor;

    @Autowired
    BatchUpdateToYdmProcess batchUpdateToYdmProcess;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private CollectionTaskBatchMapper collectionTaskBatchMapper;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        //获取参数
        YdmTaskBatchBo taskBo = (YdmTaskBatchBo) parameterMap.getRequestParam();

        batchService.execute(transferData2YdmExecutor, taskBo);

        // 查询该批次所有状态，是否还有在INIT中的，有说明没上传完，抛异常
        CollectionTaskBatchExample example = new CollectionTaskBatchExample();
        example.createCriteria().andBatchNoEqualTo(taskBo.getBatchToken()).andStatusEqualTo(CollectionTaskBatchStatusEnum.INIT.name());
        int i = collectionTaskBatchMapper.countByExample(example);

        if (i > 0) {
            throw new CjjServerException(1024, "数据上传异常："+JSONObject.toJSONString(taskBo)+"---"+i);
        }

        return ProcessResult.builder()
                .nextProcess(batchUpdateToYdmProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

package cn.caijiajia.collection.service.pipeline.ydm;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.domain.CollectionTaskBatchExample;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.collection.service.executor.ydm.UpdateSyncExecutor;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 5、更新案件信息到云电猫process（包含过期停催）
 */
@Component
@Slf4j
public class BatchUpdateToYdmProcess extends AbstractPipelineProcess {

    @Autowired
    CollectionTaskBatchService collectionTaskBatchService;

    @Autowired
    UpdateSyncExecutor updateSyncExecutor;

    @Autowired
    YdmFinishProcess ydmFinishProcess;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private CollectionTaskBatchMapper collectionTaskBatchMapper;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        //获取参数
        YdmTaskBatchBo taskBo = (YdmTaskBatchBo) parameterMap.getRequestParam();

        batchService.execute(updateSyncExecutor, taskBo);

        // 查询该批次还有未处理完成的案件没
        //查询部分还款的和刚上传的
        List<String> status = new ArrayList<>();
        status.add(CollectionTaskBatchStatusEnum.UPDATE_CASE.name());
        status.add(CollectionTaskBatchStatusEnum.UPLOADED.name());
        status.add(CollectionTaskBatchStatusEnum.UPDATE_CASE_PART_TRADE.name());
        CollectionTaskBatchExample example = new CollectionTaskBatchExample();
        example.createCriteria()
                .andBatchNoEqualTo(taskBo.getBatchToken())
                .andStatusIn(status);
        int i = collectionTaskBatchMapper.countByExample(example);

        if (i > 0) {
            return ProcessResult.builder()
                    .processExecStatus(PipelineExecStatus.PAUSED)
                    .build();
        }

        return ProcessResult.builder()
                .nextProcess(ydmFinishProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

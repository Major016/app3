package cn.caijiajia.collection.service.pipeline.c2o;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.service.executor.c2o.TraAresData2OutExecutor;
import cn.caijiajia.collection.service.executor.c2o.TraData2OutExecutor;
import cn.caijiajia.collection.service.executor.c2o.TraTaskAres2ColExecutor;
import cn.caijiajia.loanutil.pipeline.*;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 4、上传案件信息到外包服务器process
 */
@Component
@Slf4j
public class UploadToOutProcess extends AbstractPipelineProcess {

    @Autowired
    UpdateToOutProcess updateToOutProcess;

    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;

    @Autowired
    TraData2OutExecutor traData2OutExecutor;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private PipelineMapper pipelineMapper;

    @Autowired
    TraAresData2OutExecutor traAresData2OutExecutor;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        C2OTaskBatchBo taskBatchBo = (C2OTaskBatchBo) parameterMap.getRequestParam();

        log.info("开始委外数据：{}", JSONObject.toJSONString(taskBatchBo));

        if (taskBatchBo.getCaseSource().equals("ares") || taskBatchBo.getCaseSource().equals("datahub")){
            batchService.execute(traAresData2OutExecutor, taskBatchBo);
        }
        if (taskBatchBo.getCaseSource().equals("amque")){
            batchService.execute(traData2OutExecutor, taskBatchBo);
        }
        // 上传数据到外包服务器

        // 查询该批次所有状态，是否还有在INIT中的，有说明没上传完，抛异常
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria()
                .andBatchNoEqualTo(taskBatchBo.getBatchNo())
                .andStatusEqualTo(CollectionTaskBatchStatusEnum.INIT.name())
                .andOutsourceIdEqualTo(taskBatchBo.getOutSourceId());

        int i = colOutsourceTaskMapper.countByExample(example);
        if (i > 0) {
            throw new CjjServerException(1024, "上传数据到外包服务器异常："+JSONObject.toJSONString(taskBatchBo));
        }

        pipelineMapper.updateTaskRequestParam(parameterMap.getPipelineTask().getSerial(), taskBatchBo);
        return ProcessResult.builder()
                .nextProcess(updateToOutProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

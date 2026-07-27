package cn.caijiajia.collection.service.pipeline.c2o;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.service.executor.c2o.UpdateCol2OutsourceExecutor;
import cn.caijiajia.loanutil.pipeline.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 5、更新案件信息到外包服务器process（包含过期停催）
 */
@Component
@Slf4j
public class UpdateToOutProcess extends AbstractPipelineProcess {

    @Autowired
    TaskFinishProcess taskFinishProcess;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    UpdateCol2OutsourceExecutor updateCol2OutsourceExecutor;

    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;
    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        //获取参数
        C2OTaskBatchBo taskBatchBo = (C2OTaskBatchBo) parameterMap.getRequestParam();

        log.info("开始更新委外数据：{}", JSONObject.toJSONString(taskBatchBo));
        //增加过期处理
        Integer endHour =Integer.valueOf(configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId()).getEndTime());
        Date date = new Date();
        Calendar instance = Calendar.getInstance();
        instance.setTime(date);
        int curHour = instance.get(Calendar.HOUR_OF_DAY);
        if(curHour > endHour){
            return ProcessResult.builder()
                    .nextProcess(taskFinishProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .build();
        }

        batchService.execute(updateCol2OutsourceExecutor, taskBatchBo);

        // 查询该批次还有未处理完成的案件没
        //查询部分还款的和刚上传的
        List<String> status = new ArrayList<>();
        status.add(Col2OutsourceTaskStatusEnum.UPDATE_CASE.name());
        status.add(Col2OutsourceTaskStatusEnum.UPLOADED.name());
        status.add(Col2OutsourceTaskStatusEnum.UPDATE_CASE_PART_TRADE.name());
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria()
                .andBatchNoEqualTo(taskBatchBo.getBatchNo())
                .andStatusIn(status)
                .andOutsourceIdEqualTo(taskBatchBo.getOutSourceId());
        int i = colOutsourceTaskMapper.countByExample(example);

        if (i > 0) {
            return ProcessResult.builder()
                    .processExecStatus(PipelineExecStatus.PAUSED)
                    .build();
        }

        return ProcessResult.builder()
                .nextProcess(taskFinishProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}

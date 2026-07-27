package cn.caijiajia.collection.service.pipeline;

import cn.caijiajia.collection.bo.CollectionTaskBatchProcessConf;
import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.domain.PipelineProcessExample;
import cn.caijiajia.collection.domain.PipelineTaskExample;
import cn.caijiajia.collection.mapper.PipelineProcessMapper;
import cn.caijiajia.collection.mapper.PipelineTaskMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.loanutil.pipeline.*;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.collection.common.constant.DistributedLockConstant.GET_PIPELINE_TASK_LOCK;

@Service
@Slf4j
public class PipelineTaskService {

    private static final List<String> RETRY_STATUS = Lists.newArrayList(PipelineExecStatus.PAUSED.toString(), PipelineExecStatus.INIT.toString());

    @Autowired
    protected PipelineTaskMapper pipelineTaskMapper;

    @Autowired
    protected PipelineProcessMapper pipelineProcessMapper;

    @Autowired
    protected PipelineTaskFactory pipelineTaskFactory;

    @Resource
    private TaskExecutor taskExecutor;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PipelineMapper pipelineMapper;

    public static final ProcessResult FINAL_PROCESS_RESULT = ProcessResult.builder()
            .nextProcess(new TerminalProcess())
            .processExecStatus(PipelineExecStatus.DONE)
            .build();

    public static final ProcessResult PAUSED_PROCESS_RESULT = ProcessResult.builder()
            .processExecStatus(PipelineExecStatus.PAUSED).build();

    private static final List<String> RESTORE_STATUS_LIST = Lists.newArrayList(PipelineExecStatus.INIT.toString(), PipelineExecStatus.PAUSED.toString());


    public PipelineTask getPipelineTask(String serial, String name, PipelineProcess headProcess, Object requestParam) {
        String key = GET_PIPELINE_TASK_LOCK + serial;

        try {
            distributedLock.lock(key);

            PipelineTaskExample example = new PipelineTaskExample();
            example.createCriteria().andSerialEqualTo(serial);
            List<cn.caijiajia.collection.domain.PipelineTask> pipelineTasks = pipelineTaskMapper.selectByExampleWithBLOBs(example);

            if (CollectionUtils.isNotEmpty(pipelineTasks)) {
                if (RESTORE_STATUS_LIST.contains(pipelineTasks.get(0).getExecStatus())) {
                    return pipelineTaskFactory.restoreTaskFromDatabase(serial);
                }

                return null;
            }

            return pipelineTaskFactory.newPipelineTask(serial, name, headProcess, requestParam);
        } finally {
            distributedLock.unlock(key);
        }
    }

    public void startPipelineTask(String serial, String name, PipelineProcess headProcess, Object requestParam) {
        PipelineTask task = getPipelineTask(serial, name, headProcess, requestParam);
        if (task != null) {
            task.run();
        }
    }

    public void resetPipelineTask(String serial) {
        PipelineTaskExample pipelineTaskExample = new PipelineTaskExample();
        pipelineTaskExample.createCriteria().andSerialEqualTo(serial);
        List<cn.caijiajia.collection.domain.PipelineTask> pipelineTasks = pipelineTaskMapper.selectByExampleWithBLOBs(pipelineTaskExample);
        if (CollectionUtils.isNotEmpty(pipelineTasks)) {
            cn.caijiajia.collection.domain.PipelineTask pipelineTask = pipelineTasks.get(0);
            if (PipelineExecStatus.DONE.name().equals(pipelineTask.getExecStatus())
                   || PipelineExecStatus.PAUSED.name().equals(pipelineTask.getExecStatus())) {

                // 更新参数
                if (serial.startsWith(CollectionTaskBatchProcessConf.TASK_NAME_V2)) {
                    YdmTaskBatchBo taskRequestParam = pipelineMapper.getTaskRequestParam(pipelineTask, YdmTaskBatchBo.class);
                    taskRequestParam.setExecuteDate(new Date());
                    pipelineMapper.updateTaskRequestParam(serial, taskRequestParam);
                } else if (serial.startsWith(CollectionTaskBatchProcessConf.REMINDER_TASK_NAME)) {
                    ReminderTaskBatchBo taskRequestParam = pipelineMapper.getTaskRequestParam(pipelineTask, ReminderTaskBatchBo.class);
                    taskRequestParam.setExecuteDate(new Date());
                    pipelineMapper.updateTaskRequestParam(serial, taskRequestParam);
                } else if (serial.startsWith(CollectionTaskBatchProcessConf.C2O_TASK_NAME)) {
                    C2OTaskBatchBo taskRequestParam = pipelineMapper.getTaskRequestParam(pipelineTask, C2OTaskBatchBo.class);
                    taskRequestParam.setExecuteDate(new Date());
                    pipelineMapper.updateTaskRequestParam(serial, taskRequestParam);
                } else {
                    return;
                }

                pipelineTask.setExecStatus(PipelineExecStatus.INIT.name());
                pipelineTaskMapper.updateByPrimaryKey(pipelineTask);

                PipelineProcessExample pipelineProcessExample = new PipelineProcessExample();
                pipelineProcessExample.createCriteria().andTaskSerialEqualTo(serial).andOrderNotEqualTo(0);
                pipelineProcessMapper.deleteByExample(pipelineProcessExample);

                pipelineProcessExample.clear();
                pipelineProcessExample.createCriteria().andTaskSerialEqualTo(serial);
                cn.caijiajia.collection.domain.PipelineProcess record = new cn.caijiajia.collection.domain.PipelineProcess();
                record.setExecStatus(PipelineExecStatus.INIT.name());
                pipelineProcessMapper.updateByExampleSelective(record, pipelineProcessExample);
            }
        }
    }

    public void repairPipelineTask(String serials) {
        if (StringUtils.isNotEmpty(serials)) {
            String[] serialArr = serials.split(";");
            for (String serial : serialArr) {
                try {
                    PipelineTaskExample pipelineTaskExample = new PipelineTaskExample();
                    pipelineTaskExample.createCriteria()
                            .andSerialEqualTo(serial);
                    List<cn.caijiajia.collection.domain.PipelineTask> pipelineTasks = pipelineTaskMapper.selectByExampleWithBLOBs(pipelineTaskExample);
                    if (CollectionUtils.isNotEmpty(pipelineTasks)) {
                        cn.caijiajia.collection.domain.PipelineTask pipelineTask = pipelineTasks.get(0);
                        if (PipelineExecStatus.RUNNING.name().equals(pipelineTask.getExecStatus())) {
                            pipelineTask.setExecStatus(PipelineExecStatus.PAUSED.name());
                            pipelineTaskMapper.updateByPrimaryKey(pipelineTask);

                            PipelineProcessExample pipelineProcessExample = new PipelineProcessExample();
                            pipelineProcessExample.createCriteria()
                                    .andTaskSerialEqualTo(serial)
                                    .andExecStatusEqualTo(PipelineExecStatus.RUNNING.name());

                            cn.caijiajia.collection.domain.PipelineProcess record = new cn.caijiajia.collection.domain.PipelineProcess();
                            record.setExecStatus(PipelineExecStatus.PAUSED.name());
                            pipelineProcessMapper.updateByExampleSelective(record, pipelineProcessExample);
                        }
                    }
                } catch (Exception e) {
                    log.warn("修复pipline异常：{}", serial, e);
                }
            }
        }

    }

    public void newPipelineTask(String serial, String name, PipelineProcess headProcess, Object requestParam) {
        getPipelineTask(serial, name, headProcess, requestParam);
    }

    public void checkSubTasksResult(String subTaskName) {
        PipelineTaskExample example = new PipelineTaskExample();
        example.createCriteria()
                .andNameEqualTo(subTaskName)
                .andExecStatusNotEqualTo(PipelineExecStatus.DONE.toString());

        if (pipelineTaskMapper.countByExample(example) > 0) {
            throw new CjjServerException(ErrorResponseConstants.SUB_TASK_ERROR_CODE,
                    ErrorResponseConstants.SUB_TASK_ERROR_MESSAGE + subTaskName);
        }

    }

    public void retryPipeline(String pipelineName) {

        // 修复两小时之前的job，说明已经卡死
        // 线上docker部署是直接kill调pod，导致在执行中的pipline无法改变状态，所以会出现卡死情况
        // 当天两小时之内，在running状态中的任务，被认为是卡死的任务，重置修复
        try {
            SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd");
            Date startD = sf.parse(sf.format(new Date()) + " 00:00:00");
            PipelineTaskExample exampleRepair = new PipelineTaskExample();
            exampleRepair.createCriteria()
                    .andExecStatusEqualTo(PipelineExecStatus.RUNNING.toString())
                    .andNameEqualTo(pipelineName)
                    .andUpdatedAtBetween(startD, new DateTime(new Date()).minusHours(2).toDate()); // 重置当天两小时之前的数据，任务不可能处理2小时以上
            exampleRepair.setOrderByClause("updated_at limit 100");
            List<cn.caijiajia.collection.domain.PipelineTask> taskListRepair = pipelineTaskMapper.selectByExampleWithBLOBs(exampleRepair);
            StringBuffer sb = new StringBuffer();
            taskListRepair.stream().forEach(item -> {
                sb.append(";");
                sb.append(item.getSerial());
            });
            if (sb != null && sb.length() > 0) {
                repairPipelineTask(sb.toString().replaceFirst(";", ""));
            }
        } catch (Exception e) {
            log.info("修复清理异常任务异常：{}", pipelineName, e);
        }

        // 根据传入的pipeline的name来重启相应的pipeline，name为job配置的外部参数
        PipelineTaskExample example = new PipelineTaskExample();
        example.createCriteria().andExecStatusIn(RETRY_STATUS).andNameEqualTo(pipelineName).andUpdatedAtGreaterThan(DateUtils.currentDay());
        example.setOrderByClause("updated_at limit 100");
        List<cn.caijiajia.collection.domain.PipelineTask> taskList = pipelineTaskMapper.selectByExampleWithBLOBs(example);

        if (CollectionUtils.isNotEmpty(taskList)) {
            ConcurrentLinkedQueue<cn.caijiajia.collection.domain.PipelineTask> queue = new ConcurrentLinkedQueue<>();
            queue.addAll(taskList);

            int threadNum = 5;
            CountDownLatch countDownLatch = new CountDownLatch(threadNum);

            for (int i = 0; i < threadNum; i++) {
                taskExecutor.execute(new BatchThread(queue, countDownLatch));
            }
            try {
                // 1小时超时
                countDownLatch.await(2, TimeUnit.HOURS);
            } catch (InterruptedException e) {
                log.error("retryPipeline执行任务超时异常：{}", pipelineName);
            }
        }

    }

    class BatchThread implements Runnable {
        private ConcurrentLinkedQueue<cn.caijiajia.collection.domain.PipelineTask> queue;
        private CountDownLatch countDownLatch;

        BatchThread(ConcurrentLinkedQueue<cn.caijiajia.collection.domain.PipelineTask> queue, CountDownLatch countDownLatch) {
            this.queue = queue;
            this.countDownLatch = countDownLatch;
        }

        @Override
        public void run() {
            try{
                cn.caijiajia.collection.domain.PipelineTask task;
                while (( task = queue.poll()) != null) {
                    try{
                        //process有两条paused情况修复后执行task
                        this.processRetryFix(task.getSerial());
                        pipelineTaskFactory.restoreTaskFromDatabase(task.getSerial()).run();
                    }catch (Exception e){
                        log.error("retry 异常，流水号:{}",task.getSerial(),e);
                        pipelineTaskMapper.updateTimeBySerial(task.getSerial());
                    }
                }
            } finally {
                countDownLatch.countDown();
            }
        }

        private void processRetryFix(String serial) {
            PipelineProcessExample example = new PipelineProcessExample();
            example.createCriteria()
                    .andTaskSerialEqualTo(serial)
                    .andExecStatusEqualTo(PipelineExecStatus.PAUSED.toString());
            example.setOrderByClause("id ASC LIMIT " + 100);
            List<cn.caijiajia.collection.domain.PipelineProcess> pipelineProcesses = pipelineProcessMapper.selectByExample(example);
            int size = pipelineProcesses.size();
            if(size <= 1){
                return;
            }
            //多条paused修复,仅保留最早的一条PAUSED
            for(int i = size-1;i>0;i--){
                cn.caijiajia.collection.domain.PipelineProcess pipelineProcess = pipelineProcesses.get(i);
                pipelineProcessMapper.deleteByPrimaryKey(pipelineProcess.getId());
            }
        }
    }

}
